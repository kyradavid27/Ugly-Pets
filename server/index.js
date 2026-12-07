const Koa = require('koa');
const Router = require('@koa/router');
const bodyParser = require('koa-bodyparser');
const authRouter = require('./auth');
const requireAuth = require('./middleware');
const petsRouter = require('./pets');

const app = new Koa();
const router = new Router();

const PORT = 3000;

app.use(async (ctx, next) => {
    try {
        await next();

        if (ctx.status >= 400 && !ctx.body) {
            const status = ctx.status;
            ctx.body = { error: ctx.message };
            ctx.status = status;
        }
    } catch (error) {
        const status = error.status || 500;
        ctx.body = {
            error: status >= 500
                ? 'Internal server error.'
                : error.message
        };
        ctx.status = status;
    }
});

app.use(bodyParser());

app.use(async (ctx, next) => {
    if (
        (ctx.method === 'POST' &&
        (ctx.path === '/api/auth/register' ||
         ctx.path === '/api/auth/login')) ||
        (ctx.method === 'GET' &&
         ctx.path.startsWith('/uploads/'))
    ) {
        return next();
    }

    return requireAuth(ctx, next);
});

app.use(authRouter.routes());
app.use(authRouter.allowedMethods());

app.use(petsRouter.routes());
app.use(petsRouter.allowedMethods());

router.get('/', (ctx) => {
    ctx.body = { message: 'Ugly Pets API is running' };
});

app.use(router.routes());
app.use(router.allowedMethods());

app.listen(PORT, () => {
    console.log(`Server running on port ${PORT}`);
});
