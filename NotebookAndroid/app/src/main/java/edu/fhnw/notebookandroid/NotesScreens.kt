package edu.fhnw.notebookandroid

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Brand = Color(0xFF3B4BD8)
private val Danger = Color(0xFFB42318)

fun noteColor(name: String): Color = when (name) {
    "yellow" -> Color(0xFFFBEEB5)
    "blue" -> Color(0xFFCFE2FF)
    "green" -> Color(0xFFD4F0DB)
    "pink" -> Color(0xFFFAD4E0)
    else -> Color(0xFFE6E7EB)
}

private val NoteInk = Color(0xFF16181D)

/** Reusable card: title plus a clamped preview of the content. */
@Composable
fun NoteCard(note: Note, onClick: () -> Unit, onTogglePin: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = noteColor(note.color), contentColor = NoteInk),
    ) {
        Box(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(start = 16.dp, top = 16.dp, bottom = 16.dp, end = 44.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(note.title, fontWeight = FontWeight.Bold, fontSize = 17.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (note.content.isNotBlank()) {
                    Text(note.content, maxLines = 4, overflow = TextOverflow.Ellipsis,
                        color = Color(0xFF3A3F4A))
                }
            }
            IconButton(onClick = onTogglePin, modifier = Modifier.align(Alignment.TopEnd)) {
                Text("📌", modifier = Modifier.alpha(if (note.pinned) 1f else 0.35f)
                    .semantics { contentDescription = if (note.pinned) "Unpin note" else "Pin note" })
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
}

@Composable
fun NotesScreen(state: NotesUiState, onOpen: (Editing) -> Unit, onTogglePin: (Note) -> Unit, onRetry: () -> Unit, onLogout: () -> Unit) {
    Column(Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onLogout) { Text("Log out", color = Danger) }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { onOpen(Editing.New) }) { Text("+ New note", color = Brand, fontSize = 17.sp) }
        }
        Text("Notes", fontSize = 34.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 8.dp))
        when {
            state.loading && state.notes.isEmpty() ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            state.error != null ->
                Column(Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(state.error, color = Danger)
                    Button(onClick = onRetry) { Text("Try again") }
                }
            state.notes.isEmpty() ->
                Column(Modifier.fillMaxWidth().padding(48.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("No notes yet", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    Text("Tap + New note to create your first one.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            else -> LazyVerticalGrid(
                columns = GridCells.Adaptive(160.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                val (pinned, others) = state.notes.partition { it.pinned }
                if (pinned.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "pinned-header") { SectionLabel("Pinned") }
                    items(pinned, key = { it.id }) { note -> NoteCard(note, onClick = { onOpen(Editing.Existing(note)) }, onTogglePin = { onTogglePin(note) }) }
                    item(span = { GridItemSpan(maxLineSpan) }, key = "others-header") { SectionLabel("Others") }
                }
                items(others, key = { it.id }) { note -> NoteCard(note, onClick = { onOpen(Editing.Existing(note)) }, onTogglePin = { onTogglePin(note) }) }
            }
        }
    }
}

@Composable
fun NoteEditorScreen(
    editing: Editing, state: NotesUiState,
    onSave: (String, String, String, Boolean) -> Unit, onDelete: () -> Unit, onClose: () -> Unit,
) {
    val existing = (editing as? Editing.Existing)?.note
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var content by remember { mutableStateOf(existing?.content ?: "") }
    var color by remember { mutableStateOf(existing?.color ?: "gray") }
    var pinned by remember { mutableStateOf(existing?.pinned ?: false) }
    var confirmDelete by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().systemBarsPadding().imePadding().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onClose) { Text("‹ Notes", color = Brand, fontSize = 17.sp) }
            Spacer(Modifier.weight(1f))
            if (existing != null) TextButton(onClick = { confirmDelete = true }) { Text("Delete", color = Danger) }
        }
        OutlinedTextField(title, { title = it }, label = { Text("Title") }, singleLine = true,
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences))
        OutlinedTextField(content, { content = it }, label = { Text("Note") },
            modifier = Modifier.fillMaxWidth().weight(1f), shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Color", fontWeight = FontWeight.SemiBold)
            NOTE_COLORS.forEach { name ->
                Box(
                    Modifier.size(34.dp)
                        .background(noteColor(name), CircleShape)
                        .border(if (name == color) 3.dp else 1.dp, if (name == color) Color(0xFF16181D) else Color(0x33000000), CircleShape)
                        .clickable { color = name }
                        .semantics { contentDescription = "$name color" },
                )
            }
            Spacer(Modifier.weight(1f))
            Text("📌", fontSize = 24.sp,
                modifier = Modifier.alpha(if (pinned) 1f else 0.35f)
                    .clickable { pinned = !pinned }
                    .semantics { contentDescription = if (pinned) "Unpin note" else "Pin note" })
        }
        state.editorError?.let { Text(it, color = Danger) }
        Button(onClick = { onSave(title, content, color, pinned) }, enabled = !state.saving,
            modifier = Modifier.fillMaxWidth().height(52.dp).padding(bottom = 0.dp), shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Brand, contentColor = Color.White)) {
            if (state.saving) CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
            else Text("Save", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(8.dp))
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete this note?") },
            text = { Text("This can't be undone.") },
            confirmButton = { TextButton(onClick = { confirmDelete = false; onDelete() }) { Text("Delete", color = Danger) } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Keep") } },
        )
    }
}
