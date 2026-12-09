import { NestFactory } from '@nestjs/core';
import { AppModule } from './app.module.js';

async function bootstrap() {
  const app = await NestFactory.create(AppModule);
  app.enableCors(); // lets the Next.js front end call the API; tighten origins later
  await app.listen(process.env.PORT ?? 3000);
}
await bootstrap();
