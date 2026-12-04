package com.aibuilt.buildthecompleteappmeeraexactl

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import com.aibuilt.buildthecompleteappmeeraexactl.data.AppContainer
import com.aibuilt.buildthecompleteappmeeraexactl.ui.MeeraRoot
import com.aibuilt.buildthecompleteappmeeraexactl.ui.theme.MeeraTheme
import com.aibuilt.buildthecompleteappmeeraexactl.viewmodel.MeeraViewModel

class MainActivity : ComponentActivity() {

    private lateinit var container: AppContainer
    private lateinit var viewModel: MeeraViewModel
    private var shutDown = false

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (this::viewModel.isInitialized) viewModel.onPermissionsResult(granted)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        container = AppContainer(applicationContext)
        viewModel = container.provideViewModel(this)

        setContent {
            MeeraTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    LaunchedEffect(Unit) { viewModel.onAppOpened() }
                    MeeraRoot(
                        viewModel = viewModel,
                        container = container,
                        onRequestPermissions = { requestAllNeeded() }
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (this::viewModel.isInitialized) viewModel.onActivityStart()
    }

    override fun onStop() {
        super.onStop()
        if (this::viewModel.isInitialized) viewModel.onActivityStop()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (this::container.isInitialized && !shutDown) {
            shutDown = true
            runCatching { container.shutdown() }
        }
    }

    private fun requestAllNeeded() {
        val perms = mutableListOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.CAMERA
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms.add(Manifest.permission.POST_NOTIFICATIONS)
            perms.add(Manifest.permission.READ_MEDIA_AUDIO)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            perms.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            perms.add(Manifest.permission.BLUETOOTH_CONNECT)
        }
        if (!this::container.isInitialized) return
        val missing = perms.filter { !container.permissions.has(it) }
        if (missing.isEmpty()) {
            viewModel.onPermissionsResult(perms.associateWith { true })
            return
        }
        runCatching { permissionLauncher.launch(missing.toTypedArray()) }
            .onFailure { viewModel.onPermissionsResult(missing.associateWith { false }) }
    }
}
