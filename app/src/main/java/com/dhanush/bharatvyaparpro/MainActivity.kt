package com.dhanush.bharatvyaparpro

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dhanush.bharatvyaparpro.ui.screens.MainGameScreen
import com.dhanush.bharatvyaparpro.ui.screens.SetupScreen
import com.dhanush.bharatvyaparpro.ui.theme.BharatVyaparTheme
import com.dhanush.bharatvyaparpro.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BharatVyaparTheme {
                val vm: GameViewModel = viewModel()
                val context = LocalContext.current

                LaunchedEffect(vm.toastMessage) {
                    vm.toastMessage?.let { msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        vm.clearToast()
                    }
                }

                if (vm.isGameStarted) {
                    MainGameScreen(vm = vm)
                } else {
                    SetupScreen(vm = vm)
                }
            }
        }
    }
}
