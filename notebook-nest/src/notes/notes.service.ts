import { Injectable, NotFoundException } from '@nestjs/common';
import { InjectModel } from '@nestjs/mongoose';
import { Model } from 'mongoose';
import { CreateNoteDto } from './dto/create-note.dto.js';
import { UpdateNoteDto } from './dto/update-note.dto.js';
import { Note, NoteDocument } from './note.schema.js';

/**
 * Every query filters by ownerUid. A note that belongs to someone else is
 * indistinguishable from one that doesn't exist, so it returns 404.
 */
@Injectable()
export class NotesService {
  constructor(@InjectModel(Note.name) private readonly model: Model<NoteDocument>) {}

  create(ownerUid: string, dto: CreateNoteDto) {
    return this.model.create({ ownerUid, title: dto.title, content: dto.content ?? '', ...(dto.color && { color: dto.color }), ...(dto.pinned !== undefined && { pinned: dto.pinned }) });
  }

  /** Pinned first, then newest. Sorted here so notes saved before pinning existed (no field) count as unpinned. */
  async findAll(ownerUid: string) {
    const notes = await this.model.find({ ownerUid }).sort({ updatedAt: -1 }).exec();
    return [...notes.filter((n) => n.pinned), ...notes.filter((n) => !n.pinned)];
  }

  async findOne(ownerUid: string, id: string) {
    const note = await this.model.findOne({ _id: id, ownerUid }).exec();
    if (!note) throw new NotFoundException('Note not found');
    return note;
  }

  async update(ownerUid: string, id: string, dto: UpdateNoteDto) {
    const note = await this.model
      .findOneAndUpdate({ _id: id, ownerUid }, { $set: dto }, { returnDocument: 'after', runValidators: true })
      .exec();
    if (!note) throw new NotFoundException('Note not found');
    return note;
  }

  async remove(ownerUid: string, id: string) {
    const result = await this.model.deleteOne({ _id: id, ownerUid }).exec();
    if (result.deletedCount === 0) throw new NotFoundException('Note not found');
  }
}
