import { IsBoolean, IsIn, IsOptional, IsString, MaxLength, MinLength } from 'class-validator';
import { NOTE_COLORS, type NoteColor } from '../note.schema.js';

export class UpdateNoteDto {
  @IsOptional()
  @IsString()
  @MinLength(1)
  @MaxLength(200)
  title?: string;

  @IsOptional()
  @IsString()
  @MaxLength(20000)
  content?: string;

  @IsOptional()
  @IsIn(NOTE_COLORS)
  color?: NoteColor;

  @IsOptional()
  @IsBoolean()
  pinned?: boolean;
}
