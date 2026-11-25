package br.guaranalabs.leitura_android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.guaranalabs.leitura_android.core.navigation.NavigationRoot
import br.guaranalabs.leitura_android.ui.theme.LeituraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LeituraTheme {
                NavigationRoot()
            }
        }
    }
}
