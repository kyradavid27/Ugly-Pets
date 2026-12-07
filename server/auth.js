require('dotenv').config();

const Router = require('@koa/router');
const bcrypt = require('bcrypt');
const jwt = require('jsonwebtoken');
const db = require('./database');

const router = new Router();

router.post('/api/auth/register', async (ctx) => {
    const { username, password } = ctx.request.body || {};

    if (typeof username !== 'string' ||
        username.length < 3 ||
        username.length > 20 ||
        typeof password !== 'string' ||
        password.length < 8 ||
        Buffer.byteLength(password, 'utf8') > 72) {
        ctx.status = 400;
        ctx.body = { error: 'Invalid username or password.' };
        return;
    }

    const hash = await bcrypt.hash(password, 10);

    const result = db.prepare(
        'INSERT INTO users (username, password_hash) VALUES (?, ?) ON CONFLICT(username) DO NOTHING'
    ).run(username, hash);

    if (result.changes === 0) {
        ctx.status = 409;
        ctx.body = { error: 'That username is already taken.' };
        return;
    }

    const user = {
        id: Number(result.lastInsertRowid),
        username: username
    };

    const token = jwt.sign(
        { id: user.id },
        process.env.JWT_SECRET,
        { expiresIn: '7d' }
    );

    ctx.status = 201;
    ctx.body = { token, user };
});
router.post('/api/auth/login', async (ctx) => {
    const { username, password } = ctx.request.body || {};

    if (typeof username !== 'string' ||
        typeof password !== 'string' ||
        Buffer.byteLength(password, 'utf8') > 72) {
        ctx.status = 401;
        ctx.body = { error: 'Invalid username or password.' };
        return;
    }

    const account = db.prepare(
        'SELECT * FROM users WHERE username = ?'
    ).get(username);

    if (!account || !(await bcrypt.compare(password, account.password_hash))) {
        ctx.status = 401;
        ctx.body = { error: 'Invalid username or password.' };
        return;
    }

    const user = {
        id: account.id,
        username: account.username
    };

    const token = jwt.sign(
        { id: user.id },
        process.env.JWT_SECRET,
        { expiresIn: '7d' }
    );

    ctx.status = 200;
    ctx.body = { token, user };
});
module.exports = router;
