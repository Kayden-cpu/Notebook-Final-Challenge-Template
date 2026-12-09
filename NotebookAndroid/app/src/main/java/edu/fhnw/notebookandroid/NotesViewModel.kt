package edu.fhnw.notebookandroid

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

val NOTE_COLORS = listOf("yellow", "blue", "green", "pink", "gray")

data class Note(val id: String, val title: String, val content: String, val color: String, val pinned: Boolean = false)

/** Which note the editor is showing: none, a new note, or an existing one. */
sealed interface Editing {
    data object None : Editing
    data object New : Editing
    data class Existing(val note: Note) : Editing
}

data class NotesUiState(
    val notes: List<Note> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null,
    val editing: Editing = Editing.None,
    val saving: Boolean = false,
    val editorError: String? = null,
)

class NotesViewModel : ViewModel() {
    private val _state = MutableStateFlow(NotesUiState())
    val state: StateFlow<NotesUiState> = _state.asStateFlow()

    // 10.0.2.2 is the emulator's alias for the host machine.
    private val apiBase = "http://10.0.2.2:3000"

    init { load() }

    fun load() {
        _state.value = _state.value.copy(loading = true, error = null)
        viewModelScope.launch {
            try {
                val (code, body) = call("GET", "/notes")
                if (code != 200) throw Exception("Request failed ($code)")
                val arr = JSONArray(body)
                val notes = List(arr.length()) { toNote(arr.getJSONObject(it)) }
                _state.value = _state.value.copy(notes = notes, loading = false)
            } catch (e: Exception) {
                _state.value = _state.value.copy(loading = false, error = e.message ?: "Could not load notes.")
            }
        }
    }

    fun open(editing: Editing) { _state.value = _state.value.copy(editing = editing, editorError = null) }
    fun close() { _state.value = _state.value.copy(editing = Editing.None, editorError = null) }

    fun save(title: String, content: String, color: String, pinned: Boolean) {
        if (title.isBlank()) { _state.value = _state.value.copy(editorError = "Give your note a title."); return }
        val current = _state.value.editing
        mutate {
            val json = JSONObject().put("title", title.trim()).put("content", content).put("color", color).put("pinned", pinned).toString()
            when (current) {
                is Editing.Existing -> call("PATCH", "/notes/${current.note.id}", json)
                else -> call("POST", "/notes", json)
            }
        }
    }

    fun togglePin(note: Note) {
        viewModelScope.launch {
            try {
                val (code, _) = call("PATCH", "/notes/${note.id}", JSONObject().put("pinned", !note.pinned).toString())
                if (code !in 200..299) throw Exception("Request failed ($code)")
                load()
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message ?: "Could not update the note.")
            }
        }
    }

    fun delete() {
        val current = _state.value.editing as? Editing.Existing ?: return
        mutate { call("DELETE", "/notes/${current.note.id}") }
    }

    private fun mutate(request: suspend () -> Pair<Int, String>) {
        _state.value = _state.value.copy(saving = true, editorError = null)
        viewModelScope.launch {
            try {
                val (code, _) = request()
                if (code !in 200..299) throw Exception("Request failed ($code)")
                _state.value = _state.value.copy(saving = false, editing = Editing.None)
                load() // the list reflects the change without restarting the app
            } catch (e: Exception) {
                _state.value = _state.value.copy(saving = false, editorError = e.message ?: "Something went wrong.")
            }
        }
    }

    private fun toNote(o: JSONObject) = Note(o.getString("id"), o.getString("title"), o.optString("content", ""), o.optString("color", "gray"), o.optBoolean("pinned", false))

    private suspend fun call(method: String, path: String, body: String? = null): Pair<Int, String> {
        val token = FirebaseAuth.getInstance().currentUser?.getIdToken(false)?.await()?.token
            ?: throw Exception("You are signed out.")
        return withContext(Dispatchers.IO) {
            val conn = URL("$apiBase$path").openConnection() as HttpURLConnection
            try {
                conn.requestMethod = method
                conn.connectTimeout = 5000
                conn.readTimeout = 10000
                conn.setRequestProperty("Authorization", "Bearer $token")
                if (body != null) {
                    conn.doOutput = true
                    conn.setRequestProperty("Content-Type", "application/json")
                    conn.outputStream.use { it.write(body.toByteArray()) }
                }
                val code = conn.responseCode
                val text = (if (code in 200..299) conn.inputStream else conn.errorStream)
                    ?.bufferedReader()?.readText().orEmpty()
                code to text
            } catch (e: java.io.IOException) {
                throw Exception("Could not reach the server. Is the API running?")
            } finally {
                conn.disconnect()
            }
        }
    }
}
