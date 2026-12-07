
const Koa = require('koa');
const Router = require('@koa/router');
const bodyParser = require('koa-bodyparser');
const authRouter = require('./auth');

const app = new Koa();
const router = new Router();

const PORT = 3000;

app.use(bodyParser());

app.use(authRouter.routes());
app.use(authRouter.allowedMethods());

router.get('/', (ctx) => {
    ctx.body = { message: 'Ugly Pets API is running' };
});

app.use(router.routes());
app.use(router.allowedMethods());

app.listen(PORT, () => {
    console.log(`Server running on port ${PORT}`);
});
