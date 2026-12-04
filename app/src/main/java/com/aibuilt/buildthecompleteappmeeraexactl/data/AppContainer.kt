package com.aibuilt.buildthecompleteappmeeraexactl.data

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import com.aibuilt.buildthecompleteappmeeraexactl.MeeraApp
import com.aibuilt.buildthecompleteappmeeraexactl.data.local.PermissionHelper
import com.aibuilt.buildthecompleteappmeeraexactl.data.system.ContactResolver
import com.aibuilt.buildthecompleteappmeeraexactl.data.system.MediaBridge
import com.aibuilt.buildthecompleteappmeeraexactl.data.system.SystemController
import com.aibuilt.buildthecompleteappmeeraexactl.engine.BeatEngine
import com.aibuilt.buildthecompleteappmeeraexactl.viewmodel.MeeraViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Holds the single instances the whole app shares.
 *
 * The helpers are written with their full package path on purpose: the project has an older
 * second copy of several of them (SettingsStore, WardrobeStore, ApiClient, ModelFetcher,
 * Speaker, SpeechRecognizerHelper) and naming the full path removes any doubt about which
 * one is created here.
 */
class AppContainer(val context: Context) {

    private val mainScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val settingsStore = com.aibuilt.buildthecompleteappmeeraexactl.data.local.SettingsStore(context)
    val wardrobeStore = com.aibuilt.buildthecompleteappmeeraexactl.data.local.WardrobeStore(context)
    val lookStore = com.aibuilt.buildthecompleteappmeeraexactl.data.local.LookStore(settingsStore)
    val permissions = PermissionHelper(context)
    val apiClient = com.aibuilt.buildthecompleteappmeeraexactl.data.net.ApiClient()
    val modelFetcher = com.aibuilt.buildthecompleteappmeeraexactl.data.net.ModelFetcher(context, ioScope)
    val speaker = com.aibuilt.buildthecompleteappmeeraexactl.data.speech.Speaker(context, settingsStore)
    val recognizer = com.aibuilt.buildthecompleteappmeeraexactl.data.speech.SpeechRecognizerHelper(context)
    val system = SystemController(context)
    val media = MediaBridge(context)
    val contacts = ContactResolver(context)
    val router = CommandRouter()
    val beatEngine = BeatEngine(context)

    private var vm: MeeraViewModel? = null

    fun provideViewModel(owner: ViewModelStoreOwner): MeeraViewModel {
        vm?.let { return it }
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                MeeraViewModel(this@AppContainer) as T
        }
        val created = ViewModelProvider(owner, factory)[MeeraViewModel::class.java]
        vm = created
        MeeraApp.container = this
        mainScope.launch { created.bootstrap() }
        return created
    }

    fun shutdown() {
        runCatching { speaker.shutdown() }
        runCatching { recognizer.destroy() }
        runCatching { beatEngine.stop() }
        runCatching { media.stopPlayback() }
    }
}
