import {
  BadRequestException, Body, Controller, Delete, Get, HttpCode, Param, Patch, Post, Req, UseGuards,
} from '@nestjs/common';
import { isValidObjectId } from 'mongoose';
import { FirebaseAuthGuard } from '../auth/firebase-auth.guard.js';
import { CreateNoteDto } from './dto/create-note.dto.js';
import { UpdateNoteDto } from './dto/update-note.dto.js';
import { NoteDocument } from './note.schema.js';
import { NotesService } from './notes.service.js';

type AuthedRequest = { user: { uid: string } };

const toResponse = (n: NoteDocument) => ({
  id: n.id as string,
  title: n.title,
  content: n.content,
  color: n.color,
  pinned: n.pinned,
  createdAt: n.createdAt,
  updatedAt: n.updatedAt,
});

function checkId(id: string) {
  if (!isValidObjectId(id)) throw new BadRequestException('Invalid note id');
  return id;
}

@Controller('notes')
@UseGuards(FirebaseAuthGuard)
export class NotesController {
  constructor(private readonly notes: NotesService) {}

  @Post()
  async create(@Req() req: AuthedRequest, @Body() dto: CreateNoteDto) {
    return toResponse(await this.notes.create(req.user.uid, dto)); // 201
  }

  @Get()
  async findAll(@Req() req: AuthedRequest) {
    return (await this.notes.findAll(req.user.uid)).map(toResponse);
  }

  @Get(':id')
  async findOne(@Req() req: AuthedRequest, @Param('id') id: string) {
    return toResponse(await this.notes.findOne(req.user.uid, checkId(id)));
  }

  @Patch(':id')
  async update(@Req() req: AuthedRequest, @Param('id') id: string, @Body() dto: UpdateNoteDto) {
    return toResponse(await this.notes.update(req.user.uid, checkId(id), dto));
  }

  @Delete(':id')
  @HttpCode(204)
  async remove(@Req() req: AuthedRequest, @Param('id') id: string) {
    await this.notes.remove(req.user.uid, checkId(id));
  }
}
