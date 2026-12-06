package com.dhanush.bharatvyaparpro

import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dhanush.bharatvyaparpro.ui.screens.MainGameScreen
import com.dhanush.bharatvyaparpro.ui.screens.SetupScreen
import com.dhanush.bharatvyaparpro.ui.theme.BharatVyaparTheme
import com.dhanush.bharatvyaparpro.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {

    private fun enableHighRefreshRate90Fps() {
        runCatching {
            val currentDisplay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                display
            } else {
                @Suppress("DEPRECATION")
                windowManager.defaultDisplay
            }
            val supportedModes = currentDisplay?.supportedModes ?: return
            val targetMode = supportedModes
                .filter { it.refreshRate >= 89.5f }
                .maxByOrNull { it.refreshRate }
                ?: supportedModes.maxByOrNull { it.refreshRate }

            val lp = window.attributes
            if (targetMode != null) {
                lp.preferredDisplayModeId = targetMode.modeId
                lp.preferredRefreshRate = targetMode.refreshRate
            } else {
                lp.preferredRefreshRate = 90f
            }
            window.attributes = lp
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableHighRefreshRate90Fps()
        enableEdgeToEdge()
        setContent {
            BharatVyaparTheme {
                val vm: GameViewModel = viewModel()
                val context = LocalContext.current
                val lifecycleOwner = LocalLifecycleOwner.current

                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_RESUME -> vm.onAppResumed()
                            Lifecycle.Event.ON_PAUSE -> vm.onAppPaused()
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                LaunchedEffect(vm.toastMessage) {
                    vm.toastMessage?.let { msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        vm.clearToast()
                    }
                }

                AnimatedContent(
                    targetState = vm.isGameStarted,
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(360, easing = FastOutSlowInEasing)) +
                            scaleIn(initialScale = 0.97f, animationSpec = tween(360, easing = FastOutSlowInEasing))) togetherWith
                            fadeOut(animationSpec = tween(220))
                    },
                    label = "root_screen_transition"
                ) { started ->
                    if (started) {
                        MainGameScreen(vm = vm)
                    } else {
                        SetupScreen(vm = vm)
                    }
                }
            }
        }
    }
}
