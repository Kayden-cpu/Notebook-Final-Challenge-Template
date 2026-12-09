import { Controller, Get, Req, UseGuards } from '@nestjs/common';
import { FirebaseAuthGuard } from './firebase-auth.guard.js';

@Controller()
export class AuthController {
  /** Temporary endpoint to verify authentication works. */
  @Get('authed')
  @UseGuards(FirebaseAuthGuard)
  authed(@Req() req: { user: { uid: string; email?: string } }) {
    return { message: 'Authenticated', uid: req.user.uid, email: req.user.email };
  }
}
