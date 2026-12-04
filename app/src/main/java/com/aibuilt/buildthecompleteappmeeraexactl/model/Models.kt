package com.aibuilt.buildthecompleteappmeeraexactl.model

import kotlinx.serialization.Serializable

@Serializable
enum class Mood { PLAYFUL, ROMANTIC, BOLD }

@Serializable
enum class Expression { NEUTRAL, HAPPY, LAUGH, SAD, SURPRISED, ANGRY, CONFUSED, SHY, WINK, FLIRTY, BITE }

@Serializable
enum class Motion { IDLE, WAVE, JUMP, SPIN, DANCE, WALK, SIT, BOW, CLAP, NOD, SHAKE, POINT, SLEEP, WAKE }

@Serializable
enum class DanceStyle { PARTY, SLOW, FUNNY, HIPHOP }

@Serializable
enum class Slot { HAND, HEAD, FACE, BODY, BACK, INTERNAL }

/** A thing she can wear or hold. Stock items are bundled, fetched items are downloaded models. */
@Serializable
data class WearItem(
    val id: String,
    val name: String,
    val slot: Slot,
    val stock: Boolean = true,
    val modelFile: String? = null,
    val colorArgb: Long = 0xFFE58AA6,
    val fitX: Float = 0f,
    val fitY: Float = 0f,
    val fitZ: Float = 0f,
    val fitScale: Float = 1f,
    val fitTwist: Float = 0f,
    val wearing: Boolean = false
)

@Serializable
data class AppSettings(
    val apiUrl: String = "https://api.openai.com/v1",
    val apiKey: String = "",
    val modelName: String = "gpt-4o-mini",
    val systemPrompt: String = "",
    val temperature: Float = 0.8f,
    val hairArgb: Long = 0xFF3B2A22,
    val outfitArgb: Long = 0xFFE58AA6,
    val underwearArgb: Long = 0xFF2B2B33,
    val skinArgb: Long = 0xFFF3C6A8,
    val roomArgb: Long = 0xFFF6E3D6,
    val pitch: Float = 1f,
    val speechRate: Float = 1f,
    val intensity: Float = 1f,
    val reactsToVoice: Boolean = true,
    val defaultMood: Mood = Mood.PLAYFUL,
    val modelSiteKey: String = "",
    val standby: Boolean = false
) {
    /** Same value as [apiUrl], under the name the network code uses. */
    val apiAddress: String get() = apiUrl

    /** Same value as [modelName], under the name the network code uses. */
    val apiModel: String get() = modelName

    /** True only when an address, a key and a model are all filled in. */
    val apiReady: Boolean
        get() = apiUrl.isNotBlank() && apiKey.isNotBlank() && modelName.isNotBlank()
}

@Serializable
data class ChatMessage(val fromMeera: Boolean, val text: String, val time: Long = 0L)

@Serializable
data class ConnectionResult(val ok: Boolean, val message: String)

data class ConfirmAction(val kind: String, val target: String, val label: String)

data class SceneInput(
    val mood: Mood = Mood.PLAYFUL,
    val expression: Expression = Expression.NEUTRAL,
    val motion: Motion = Motion.IDLE,
    val motionStart: Long = 0L,
    val layer: Int = 0,
    val undressProgress: Float = 0f,
    val seducing: Boolean = false,
    val dancing: Boolean = false,
    val intensity: Float = 1f,
    val mouth: Float = 0f,
    val beating: Boolean = false,
    val beat: Float = 0f,
    val danceStyle: DanceStyle = DanceStyle.PARTY,
    val danceSpeed: Float = 1f,
    val hairArgb: Long = 0xFF3B2A22,
    val outfitArgb: Long = 0xFFE58AA6,
    val underwearArgb: Long = 0xFF2B2B33,
    val skinArgb: Long = 0xFFF3C6A8,
    val roomArgb: Long = 0xFFF6E3D6,
    val wearing: List<WearItem> = emptyList()
)
