package pl.testowanie.baism_3

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import pl.testowanie.baism_3.ui.MainScreen
import pl.testowanie.baism_3.ui.theme.RmTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Ciemny motyw aplikacji -> jasne ikony na pasku statusu i nawigacji
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        val viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        setContent {
            RmTheme {
                MainScreen(viewModel)
            }
        }
    }
}
