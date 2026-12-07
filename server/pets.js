const Router = require('@koa/router');
const db = require('./database');

const router = new Router();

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
        createdAt: pet.created_at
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

module.exports = router;
