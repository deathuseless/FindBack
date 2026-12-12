package app.findback

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import app.findback.ui.FindBackApp
import app.findback.ui.MemoryViewModel

class MainActivity : ComponentActivity() {
    private val model by viewModels<MemoryViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { FindBackApp(model) }
    }
}
