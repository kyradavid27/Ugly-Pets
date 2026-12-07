const jwt = require('jsonwebtoken');

async function requireAuth(ctx, next) {
    const header = ctx.get('Authorization');

    if (!header.startsWith('Bearer ')) {
        ctx.status = 401;
        ctx.body = { error: 'Authentication required.' };
        return;
    }

    const token = header.slice(7);

    try {
        ctx.state.user = jwt.verify(
            token,
            process.env.JWT_SECRET,
            { algorithms: ['HS256'] }
        );
    } catch (error) {
        ctx.status = 401;
        ctx.body = { error: 'Invalid or expired token.' };
        return;
    }

    await next();
}

module.exports = requireAuth;
