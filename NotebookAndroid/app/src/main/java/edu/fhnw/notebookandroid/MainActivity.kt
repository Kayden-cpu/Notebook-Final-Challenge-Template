package edu.fhnw.notebookandroid

import android.os.Bundle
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
        setContent { NotebookAndroidTheme { AppRoot() } }
    }
}

/** Home when signed in; otherwise Login or Register. */
@Composable
fun AppRoot(vm: AuthViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    var registering by rememberSaveable { mutableStateOf(false) }
    when {
        state.user != null -> HomeScreen(state, vm::callAuthed, vm::logout)
        registering -> RegisterScreen(state, vm::register) { vm.clearError(); registering = false }
        else -> LoginScreen(state, vm::login) { vm.clearError(); registering = true }
    }
}
