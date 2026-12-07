const Router = require('@koa/router');
const db = require('./database');
const multer = require('@koa/multer');
const fs = require('fs');
const path = require('path');
const crypto = require('crypto');

const router = new Router();

const uploadDir = path.join(__dirname, 'uploads');

fs.mkdirSync(uploadDir, { recursive: true });

const upload = multer({
    storage: multer.memoryStorage(),
    limits: {
        fileSize: 5 * 1024 * 1024,
        files: 1
    }
});

function formatPet(pet) {
    return {
        id: pet.id,
        name: pet.name,
        imageUrl: pet.image_path,
        owner: {
            id: pet.owner_id,
            username: pet.username
        },
        voteCount: pet.vote_count,
        createdAt: new Date(
    		pet.created_at.replace(' ', 'T') + 'Z'
	).toISOString()
    };
}

router.get('/api/pets', (ctx) => {
    const pets = db.prepare(`
        SELECT pets.*, users.username,
        (SELECT COUNT(*) FROM votes
         WHERE votes.pet_id = pets.id) AS vote_count
        FROM pets
        JOIN users ON pets.owner_id = users.id
        ORDER BY pets.created_at DESC, pets.id DESC
    `).all();

    ctx.body = {
        items: pets.map(formatPet)
    };
});
router.post('/api/pets', async (ctx) => {
    try {
        await upload.single('photo')(ctx, async () => {});
    } catch (error) {
        ctx.status = 400;
        ctx.body = { error: 'Invalid photo or file exceeds 5 MB.' };
        return;
    }

    const { name } = ctx.request.body || {};
    const photo = ctx.request.file;

    if (typeof name !== 'string' ||
        name.trim().length < 1 ||
        name.trim().length > 40) {
        ctx.status = 400;
        ctx.body = { error: 'Pet name must be 1 to 40 characters.' };
        return;
    }

    if (!photo || photo.size === 0) {
        ctx.status = 400;
        ctx.body = { error: 'A photo is required.' };
        return;
    }

    const isJPEG = photo.mimetype === 'image/jpeg' &&
        photo.buffer.subarray(0, 3).equals(
            Buffer.from([0xff, 0xd8, 0xff])
        );

    const isPNG = photo.mimetype === 'image/png' &&
        photo.buffer.subarray(0, 8).equals(
            Buffer.from([137, 80, 78, 71, 13, 10, 26, 10])
        );

    if (!isJPEG && !isPNG) {
        ctx.status = 400;
        ctx.body = { error: 'Only JPEG and PNG photos are allowed.' };
        return;
    }

    const extension = isPNG ? '.png' : '.jpg';
    const filename = crypto.randomUUID() + extension;
    const imagePath = '/uploads/' + filename;
    const filePath = path.join(uploadDir, filename);

    fs.writeFileSync(filePath, photo.buffer);

    let result;

    try {
        result = db.prepare(`
            INSERT INTO pets (name, image_path, owner_id)
            VALUES (?, ?, ?)
        `).run(name.trim(), imagePath, ctx.state.user.id);
    } catch (error) {
        fs.unlinkSync(filePath);
        throw error;
    }

    const pet = db.prepare(`
        SELECT pets.*, users.username,
        0 AS vote_count
        FROM pets
        JOIN users ON pets.owner_id = users.id
        WHERE pets.id = ?
    `).get(Number(result.lastInsertRowid));

    ctx.status = 201;
    ctx.body = formatPet(pet);
});
router.get('/uploads/:filename', (ctx) => {
    const filename = ctx.params.filename;

    if (!/^[a-f0-9-]{36}\.(jpg|png)$/.test(filename)) {
        ctx.status = 404;
        ctx.body = { error: 'Photo not found.' };
        return;
    }

    const filePath = path.join(uploadDir, filename);

    if (!fs.existsSync(filePath)) {
        ctx.status = 404;
        ctx.body = { error: 'Photo not found.' };
        return;
    }

    ctx.type = path.extname(filename);
    ctx.body = fs.createReadStream(filePath);
});
router.put('/api/pets/:id/vote', (ctx) => {
    const petId = Number(ctx.params.id);
    const userId = ctx.state.user.id;

    const existingPet = db.prepare(
        'SELECT id FROM pets WHERE id = ?'
    ).get(petId);

    if (!existingPet) {
        ctx.status = 404;
        ctx.body = { error: 'Pet not found.' };
        return;
    }

    db.prepare(`
        INSERT INTO votes (user_id, pet_id)
        VALUES (?, ?)
        ON CONFLICT(user_id, pet_id) DO NOTHING
    `).run(userId, petId);

    const pet = db.prepare(`
        SELECT pets.*, users.username,
        (SELECT COUNT(*) FROM votes
         WHERE votes.pet_id = pets.id) AS vote_count
        FROM pets
        JOIN users ON pets.owner_id = users.id
        WHERE pets.id = ?
    `).get(petId);

    ctx.status = 200;
    ctx.body = formatPet(pet);
});
router.get('/api/leaderboard', (ctx) => {
    const pets = db.prepare(`
        SELECT pets.*, users.username,
        (SELECT COUNT(*) FROM votes
         WHERE votes.pet_id = pets.id) AS vote_count
        FROM pets
        JOIN users ON pets.owner_id = users.id
        ORDER BY vote_count DESC,
                 pets.created_at ASC,
                 pets.id ASC
        LIMIT 10
    `).all();

    ctx.body = {
        items: pets.map(formatPet)
    };
});

module.exports = router;
