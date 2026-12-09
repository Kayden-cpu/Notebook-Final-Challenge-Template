package edu.fhnw.notebookandroid

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.fhnw.notebookandroid.ui.theme.NotebookAndroidTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        askForLocalNetworkAccess()
        setContent { NotebookAndroidTheme { AppRoot() } }
    }
}

/** Android 17+ requires a runtime grant before the app can reach the dev API on the local network. */
private fun MainActivity.askForLocalNetworkAccess() {
    val permission = "android.permission.ACCESS_LOCAL_NETWORK"
    if (android.os.Build.VERSION.SDK_INT < 37) return
    if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) return
    registerForActivityResult(ActivityResultContracts.RequestPermission()) { }.launch(permission)
}

/** Home when signed in; otherwise Login or Register. */
@Composable
fun AppRoot(vm: AuthViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    var registering by rememberSaveable { mutableStateOf(false) }
    when {
        state.user != null -> NotesRoot(onLogout = vm::logout)
        registering -> RegisterScreen(state, vm::register) { vm.clearError(); registering = false }
        else -> LoginScreen(state, vm::login) { vm.clearError(); registering = true }
    }
}

/** Notes list, or the editor when a note is open. Only exists while signed in, so notes load per user. */
@Composable
fun NotesRoot(onLogout: () -> Unit, vm: NotesViewModel = viewModel(key = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid)) {
    val notes by vm.state.collectAsStateWithLifecycle()
    val editing = notes.editing
    if (editing == Editing.None) {
        NotesScreen(notes, onOpen = vm::open, onTogglePin = vm::togglePin, onRetry = vm::load, onLogout = onLogout)
    } else {
        // key() gives each opened note a fresh editor state
        androidx.compose.runtime.key(editing) {
            NoteEditorScreen(editing, notes, onSave = vm::save, onDelete = vm::delete, onClose = vm::close)
        }
    }
}
