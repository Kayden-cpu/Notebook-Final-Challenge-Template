import { CanActivate, UnauthorizedException, ExecutionContext, INestApplication, ValidationPipe } from '@nestjs/common';
import { Test } from '@nestjs/testing';
import { getConnectionToken } from '@nestjs/mongoose';
import request from 'supertest';
import { App } from 'supertest/types.js';
import { FirebaseAuthGuard } from '../src/auth/firebase-auth.guard.js';

process.env.MONGODB_URI = 'mongodb://localhost:27017/pocket-notebook-test';
const { AppModule } = await import('../src/app.module.js');

/** Stand-in for Firebase: "Authorization: Bearer <uid>" means that user is signed in. */
class FakeGuard implements CanActivate {
  canActivate(ctx: ExecutionContext) {
    const req = ctx.switchToHttp().getRequest();
    const token = (req.headers.authorization ?? '').replace('Bearer ', '');
    if (!token) throw new UnauthorizedException();
    req.user = { uid: token };
    return true;
  }
}

describe('Notes API (e2e)', () => {
  let app: INestApplication<App>;
  const as = (uid: string) => ({ Authorization: `Bearer ${uid}` });

  beforeAll(async () => {
    const mod = await Test.createTestingModule({ imports: [AppModule] })
      .overrideGuard(FirebaseAuthGuard).useClass(FakeGuard)
      .compile();
    app = mod.createNestApplication();
    app.useGlobalPipes(new ValidationPipe({ whitelist: true, forbidNonWhitelisted: true, transform: true }));
    await app.init();
    await app.get(getConnectionToken()).dropDatabase();
  });
  afterAll(async () => { await app.close(); });

  it('creates, lists, reads, updates and deletes a note', async () => {
    const created = await request(app.getHttpServer()).post('/notes').set(as('alice'))
      .send({ title: 'Trip', content: 'Moab' }).expect(201);
    expect(created.body).toMatchObject({ title: 'Trip', content: 'Moab' });
    expect(created.body.ownerUid).toBeUndefined();
    const id = created.body.id;

    const list = await request(app.getHttpServer()).get('/notes').set(as('alice')).expect(200);
    expect(list.body).toHaveLength(1);
    await request(app.getHttpServer()).get(`/notes/${id}`).set(as('alice')).expect(200);

    const updated = await request(app.getHttpServer()).patch(`/notes/${id}`).set(as('alice'))
      .send({ content: 'Arches' }).expect(200);
    expect(updated.body.content).toBe('Arches');

    await request(app.getHttpServer()).delete(`/notes/${id}`).set(as('alice')).expect(204);
    await request(app.getHttpServer()).get(`/notes/${id}`).set(as('alice')).expect(404);
  });

  it("hides, blocks edits to and blocks deletes of another user's note", async () => {
    const { body } = await request(app.getHttpServer()).post('/notes').set(as('alice'))
      .send({ title: 'Private' }).expect(201);
    await request(app.getHttpServer()).get('/notes').set(as('bob')).expect(200).expect([]);
    await request(app.getHttpServer()).get(`/notes/${body.id}`).set(as('bob')).expect(404);
    await request(app.getHttpServer()).patch(`/notes/${body.id}`).set(as('bob')).send({ title: 'x' }).expect(404);
    await request(app.getHttpServer()).delete(`/notes/${body.id}`).set(as('bob')).expect(404);
    await request(app.getHttpServer()).get(`/notes/${body.id}`).set(as('alice')).expect(200);
  });

  it('stores a color, defaults to gray, and rejects unknown colors', async () => {
    const plain = await request(app.getHttpServer()).post('/notes').set(as('alice')).send({ title: 'a' }).expect(201);
    expect(plain.body.color).toBe('gray');
    const pink = await request(app.getHttpServer()).post('/notes').set(as('alice'))
      .send({ title: 'b', color: 'pink' }).expect(201);
    expect(pink.body.color).toBe('pink');
    const changed = await request(app.getHttpServer()).patch(`/notes/${pink.body.id}`).set(as('alice'))
      .send({ color: 'green' }).expect(200);
    expect(changed.body.color).toBe('green');
    await request(app.getHttpServer()).post('/notes').set(as('alice')).send({ title: 'c', color: 'purple' }).expect(400);
  });

  it('pins notes, defaults to unpinned, and lists pinned notes first', async () => {
    const a = await request(app.getHttpServer()).post('/notes').set(as('alice')).send({ title: 'older' }).expect(201);
    expect(a.body.pinned).toBe(false);
    await request(app.getHttpServer()).post('/notes').set(as('alice')).send({ title: 'newer' }).expect(201);
    const pinned = await request(app.getHttpServer()).patch(`/notes/${a.body.id}`).set(as('alice'))
      .send({ pinned: true }).expect(200);
    expect(pinned.body.pinned).toBe(true);
    const list = await request(app.getHttpServer()).get('/notes').set(as('alice')).expect(200);
    expect(list.body[0].title).toBe('older');
    await request(app.getHttpServer()).patch(`/notes/${a.body.id}`).set(as('alice')).send({ pinned: 'yes' }).expect(400);
  });

  it('requires authentication', async () => {
    await request(app.getHttpServer()).get('/notes').expect(401);
    await request(app.getHttpServer()).post('/notes').send({ title: 'x' }).expect(401);
  });

  it('ignores an owner supplied in the body', async () => {
    await request(app.getHttpServer()).post('/notes').set(as('alice'))
      .send({ title: 'x', ownerUid: 'bob' }).expect(400);
  });

  it('rejects invalid data and ids with 400 and unknown notes with 404', async () => {
    await request(app.getHttpServer()).post('/notes').set(as('alice')).send({}).expect(400);
    await request(app.getHttpServer()).post('/notes').set(as('alice')).send({ title: '' }).expect(400);
    await request(app.getHttpServer()).get('/notes/not-an-id').set(as('alice')).expect(400);
    await request(app.getHttpServer()).get('/notes/64b7f0f0f0f0f0f0f0f0f0f0').set(as('alice')).expect(404);
  });
});
