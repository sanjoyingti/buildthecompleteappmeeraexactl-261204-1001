package com.aibuilt.buildthecompleteappmeeraexactl.data.system

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

/** Bridges the background wake-word service to the app while both run in one process. */
object StandbyBus {
    val sentences = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val serviceListening = MutableStateFlow(false)
    val serviceActive = MutableStateFlow(false)

    fun push(sentence: String) {
        sentences.tryEmit(sentence)
    }
}
