import { Prop, Schema, SchemaFactory } from '@nestjs/mongoose';
import { HydratedDocument } from 'mongoose';

export type NoteDocument = HydratedDocument<Note>;

export const NOTE_COLORS = ['yellow', 'blue', 'green', 'pink', 'gray'] as const;
export type NoteColor = (typeof NOTE_COLORS)[number];

@Schema({ timestamps: true }) // adds createdAt and updatedAt
export class Note {
  /** Firebase UID of the owner; always set from the verified token. */
  @Prop({ required: true, index: true })
  ownerUid!: string;

  @Prop({ required: true, trim: true, maxlength: 200 })
  title!: string;

  @Prop({ default: '', maxlength: 20000 })
  content!: string;

  @Prop({ type: String, enum: NOTE_COLORS, default: 'gray' })
  color!: NoteColor;

  @Prop({ default: false })
  pinned!: boolean;

  createdAt!: Date;
  updatedAt!: Date;
}

export const NoteSchema = SchemaFactory.createForClass(Note);
