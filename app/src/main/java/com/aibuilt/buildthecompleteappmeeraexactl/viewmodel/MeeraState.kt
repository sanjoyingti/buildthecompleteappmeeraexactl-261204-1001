package com.aibuilt.buildthecompleteappmeeraexactl.viewmodel

import com.aibuilt.buildthecompleteappmeeraexactl.model.AppSettings
import com.aibuilt.buildthecompleteappmeeraexactl.model.ChatMessage
import com.aibuilt.buildthecompleteappmeeraexactl.model.ConnectionResult
import com.aibuilt.buildthecompleteappmeeraexactl.model.Expression
import com.aibuilt.buildthecompleteappmeeraexactl.model.Mood
import com.aibuilt.buildthecompleteappmeeraexactl.model.Motion
import com.aibuilt.buildthecompleteappmeeraexactl.model.UndressStage
import com.aibuilt.buildthecompleteappmeeraexactl.model.WearItem
import com.aibuilt.buildthecompleteappmeeraexactl.ui.theme.Look

enum class DanceStyle(val label: String, val bpm: Float) {
    PARTY("Party", 122f),
    SLOW("Slow", 78f),
    FUNNY("Funny", 104f),
    HIPHOP("Hip-hop", 96f)
}

enum class DanceSource { NONE, SONG, MIC }

data class ConfirmAction(
    val kind: Kind,
    val who: String,
    val title: String,
    val detail: String
) {
    enum class Kind { CALL, MESSAGE }
}

data class MeeraUiState(
    val ready: Boolean = false,
    val settings: AppSettings = AppSettings(),
    val look: Look = Look(),
    val messages: List<ChatMessage> = emptyList(),
    val lastLine: String = "",
    val expression: Expression = Expression.SMILE,
    val motion: Motion = Motion.IDLE,
    val motionStart: Float = 0f,
    val spinOffset: Float = 0f,
    val seducing: Boolean = false,
    val intensityBoost: Float = 1f,
    val stage: UndressStage = UndressStage.DRESSED,
    val outfitSlide: Float = 0f,
    val underwearSlide: Float = 0f,
    val mood: Mood = Mood.PLAYFUL,
    val thinking: Boolean = false,
    val danceSource: DanceSource = DanceSource.NONE,
    val danceStyle: DanceStyle = DanceStyle.PARTY,
    val worn: List<WearItem> = emptyList(),
    val wardrobe: List<WearItem> = emptyList(),
    val fitting: WearItem? = null,
    val wardrobeBusy: Boolean = false,
    val toast: String? = null,
    val confirm: ConfirmAction? = null,
    val connection: ConnectionResult? = null,
    val testing: Boolean = false
)
