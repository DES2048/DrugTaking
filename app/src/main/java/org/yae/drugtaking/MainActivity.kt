package org.yae.drugtaking

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import dagger.hilt.android.AndroidEntryPoint
import org.yae.drugtaking.db.DrugDbBackupService
import org.yae.drugtaking.ui.AppBar
import org.yae.drugtaking.ui.MainScreen
import org.yae.drugtaking.ui.MainScreenViewModel
import org.yae.drugtaking.ui.theme.DrugTakingTheme
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var backupService: DrugDbBackupService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DrugTakingTheme {
                val vm:MainScreenViewModel = viewModel()
                Scaffold(modifier = Modifier.fillMaxSize(),
                    topBar = {
                        AppBar(backupService)
                    },
                   floatingActionButton = {
                       FloatingActionButton(onClick = vm::startAddDrug) {
                           Icon(Icons.Default.Add, "")
                       }
                   }
                ) { innerPadding ->
                    MainScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    DrugTakingTheme {
        Greeting("Android")
    }
}