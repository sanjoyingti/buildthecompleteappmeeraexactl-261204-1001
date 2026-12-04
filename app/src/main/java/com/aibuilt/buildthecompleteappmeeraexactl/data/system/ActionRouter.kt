package com.aibuilt.buildthecompleteappmeeraexactl.data.system

import android.content.Context
import com.aibuilt.buildthecompleteappmeeraexactl.model.Motion

/** What a sentence resolved to. */
sealed interface Routing {
    data class MotionCmd(val motion: Motion) : Routing
    data class ExpressionCmd(val expression: com.aibuilt.buildthecompleteappmeeraexactl.model.Expression) : Routing
    data object Undress : Routing
    data object UndressOne : Routing
    data object FullUndress : Routing
    data object Dress : Routing
    data object DressOne : Routing
    data object Seduce : Routing
    data object More : Routing
    data object Less : Routing
    data object StopSeduce : Routing
    data class MoodChange(val mood: com.aibuilt.buildthecompleteappmeeraexactl.model.Mood) : Routing
    data class PlaySong(val query: String) : Routing
    data object NextSong : Routing
    data object PrevSong : Routing
    data object PauseSong : Routing
    data object ResumeSong : Routing
    data object StopSong : Routing
    data class VolumeUp(val steps: Int) : Routing
    data class SetVolume(val percent: Int) : Routing
    data object Mute : Routing
    data class Brightness(val delta: Int) : Routing
    data class SetBrightness(val percent: Int) : Routing
    data class Torch(val on: Boolean) : Routing
    data class Dnd(val on: Boolean) : Routing
    data class OpenApp(val name: String) : Routing
    data class Call(val name: String) : Routing
    data class Message(val name: String) : Routing
    data class Alarm(val hour: Int, val minute: Int, val label: String) : Routing
    data class Timer(val seconds: Int) : Routing
    data class Reminder(val text: String, val atMillis: Long) : Routing
    data class CalendarEvent(val title: String, val atMillis: Long) : Routing
    data class Search(val query: String) : Routing
    data class OpenSite(val url: String) : Routing
    data class OpenSwitch(val which: String) : Routing
    data class Wear(val objectName: String, val slot: com.aibuilt.buildthecompleteappmeeraexactl.model.WearSlot) : Routing
    data class Adjust(val direction: String, val amount: Float) : Routing
    data class TakeOff(val objectName: String) : Routing
    data object WakeWordOn : Routing
    data object WhoAreYou : Routing
    data class Unknown(val raw: String) : Routing
}

/** Pure matcher: every sentence is checked against the full action list. */
class CommandRouter {

    fun route(raw: String): Routing? {
        val s = raw.trim().lowercase()
        if (s.isEmpty()) return null
        val t = " " + s.replace(Regex("[.,!?]"), " ") + " "
        fun has(vararg words: String) = words.any { t.contains(" $it ") }

        // Seduction control first
        if (has("stop seducing", "that s enough", "thats enough", "enough seducing")) return Routing.StopSeduce
        if (t.contains("more") && t.length < 30) return Routing.More
        if (t.contains("less") && t.length < 30) return Routing.Less
        if (has("seduce me", "seduce", "be seductive")) return Routing.Seduce
        if (has("full undress", "all the way undressed", "completely undressed")) return Routing.FullUndress
        if (has("undress one step", "one step off")) return Routing.UndressOne
        if (has("dress one step", "one step on")) return Routing.DressOne
        if (has("undress", "take off your dress", "strip", "take your dress off")) return Routing.Undress
        if (has("put your dress back", "dress up", "dress", "put it back on")) return Routing.Dress

        // Moods
        if (has("playful mood", "be playful", "playful")) return Routing.MoodChange(com.aibuilt.buildthecompleteappmeeraexactl.model.Mood.PLAYFUL)
        if (has("romantic mood", "be romantic", "romantic")) return Routing.MoodChange(com.aibuilt.buildthecompleteappmeeraexactl.model.Mood.ROMANTIC)
        if (has("bold mood", "be bold", "bold")) return Routing.MoodChange(com.aibuilt.buildthecompleteappmeeraexactl.model.Mood.BOLD)

        // Extras / wardrobe
        if (t.contains("wake word")) return if (has("off", "stop")) Routing.Unknown("wakeword off") else Routing.WakeWordOn
        if (has("take the") || (has("take off") && has("hat", "glasses", "rose", "phone", "cup"))) {
            val obj = listOf("hat", "glasses", "rose", "phone", "cup", "bag", "handbag")
                .firstOrNull { t.contains(it) }
            if (obj != null) return Routing.TakeOff(obj)
        }
        if (has("make it bigger", "make it larger", "bigger")) return Routing.Adjust("bigger", 0.15f)
        if (has("make it smaller", "smaller")) return Routing.Adjust("smaller", 0.15f)
        if (has("move it up")) return Routing.Adjust("up", 0.08f)
        if (has("move it down")) return Routing.Adjust("down", 0.08f)
        if (has("move it left")) return Routing.Adjust("left", 0.08f)
        if (has("move it right")) return Routing.Adjust("right", 0.08f)
        if (has("swap that dress", "different dress", "other dress")) return Routing.Wear("dress", com.aibuilt.buildthecompleteappmeeraexactl.model.WearSlot.ON_BODY)

        if (t.contains("put") || t.contains("give yourself") || t.contains("hold") ||
            t.contains("wear") || t.contains("put on")
        ) {
            val slots = listOf(
                Triple(listOf("hat", "cap", "beanie", "crown"), com.aibuilt.buildthecompleteappmeeraexactl.model.WearSlot.HAT, "hat"),
                Triple(listOf("glasses", "spectacles", "sunglasses"), com.aibuilt.buildthecompleteappmeeraexactl.model.WearSlot.GLASSES, "glasses"),
                Triple(listOf("rose", "flower", "phone", "cup", "mug", "handbag", "bag"), com.aibuilt.buildthecompleteappmeeraexactl.model.WearSlot.HAND, "rose"),
                Triple(listOf("vibrator", "toy"), com.aibuilt.buildthecompleteappmeeraexactl.model.WearSlot.INTERNAL, "vibrator"),
                Triple(listOf("backpack", "wings", "sword"), com.aibuilt.buildthecompleteappmeeraexactl.model.WearSlot.BACK, "backpack"),
                Triple(
                    listOf("dress", "skirt", "top", "suit", "nightdress", "swimsuit", "swimwear", "gown"),
                    com.aibuilt.buildthecompleteappmeeraexactl.model.WearSlot.ON_BODY, "dress"
                )
            )
            for ((words, slot, fallback) in slots) {
                val hit = words.firstOrNull { t.contains(it) }
                if (hit != null) return Routing.Wear(hit, slot)
                if (fallback == "dress" && (t.contains("dress") || t.contains("this dress"))) {
                    return Routing.Wear("dress", slot)
                }
            }
        }

        // Media
        val playMatch = Regex("\\b(?:play|put on|start)\\s+(?:the\\s+)?(?:song\\s+)?(.+)").find(s)
        if (playMatch != null && !s.contains("play a game")) {
            val q = playMatch.groupValues[1].trim()
            if (q.isNotEmpty()) return Routing.PlaySong(q)
        }
        if (has("next song", "next track", "skip song", "skip")) return Routing.NextSong
        if (has("previous song", "last song", "go back a song")) return Routing.PrevSong
        if (has("pause", "pause music", "hold on the music")) return Routing.PauseSong
        if (has("resume", "resume music", "continue music")) return Routing.ResumeSong
        if (has("stop music", "stop the song", "stop song")) return Routing.StopSong

        // Volume
        val volMatch = Regex("(?:volume|sound)(?:\\s+(?:up|to))?\\s*(\\d{1,3})").find(s)
        if (volMatch != null) return Routing.SetVolume(volMatch.groupValues[1].toIntOrNull() ?: 50)
        if (has("mute", "silence", "silent")) return Routing.Mute
        if (has("volume up", "louder", "turn it up", "turn up the volume")) return Routing.VolumeUp(1)
        if (has("volume down", "quieter", "turn it down")) return Routing.VolumeUp(-1)

        // Brightness
        val brightMatch = Regex("brightness(?:\\s+to)?\\s*(\\d{1,3})").find(s)
        if (brightMatch != null) return Routing.SetBrightness(brightMatch.groupValues[1].toIntOrNull() ?: 50)
        if (has("brighter", "brightness up", "more brightness")) return Routing.Brightness(20)
        if (has("dimmer", "brightness down", "less brightness", "darker screen")) return Routing.Brightness(-20)
        if (has("auto brightness")) return Routing.OpenSwitch("brightness")

        // Toggles
        if (has("torch on", "turn on the torch", "torch")) {
            return Routing.Torch(!has("off", "torch off"))
        }
        if (has("torch off", "turn off the torch")) return Routing.Torch(false)
        if (has("do not disturb on", "dnd on", "turn on do not disturb")) return Routing.Dnd(true)
        if (has("do not disturb off", "dnd off", "turn off do not disturb")) return Routing.Dnd(false)
        if (has("wi fi", "wifi", "bluetooth", "mobile data", "hotspot", "tethering", "airplane mode")) {
            val which = when {
                t.contains("wi fi") || t.contains("wifi") -> "wifi"
                t.contains("bluetooth") -> "bluetooth"
                t.contains("hotspot") || t.contains("tethering") -> "hotspot"
                t.contains("airplane") -> "airplane"
                else -> "data"
            }
            return Routing.OpenSwitch(which)
        }

        // Calls / messages
        val callMatch = Regex("\\bcall\\s+([a-z0-9 ]+)").find(s)
        if (callMatch != null) return Routing.Call(callMatch.groupValues[1].trim())
        val msgMatch = Regex("\\b(?:message|text|whatsapp)\\s+([a-z0-9 ]+)").find(s)
        if (msgMatch != null) return Routing.Message(msgMatch.groupValues[1].trim())

        // Time things
        val alarmMatch = Regex("(?:alarm|wake me)\\s*(?:for|at)?\\s*(\\d{1,2})[:. ]?(\\d{2})?").find(s)
        if (alarmMatch != null && (s.contains("alarm") || s.contains("wake me"))) {
            val h = alarmMatch.groupValues[1].toIntOrNull() ?: 7
            val m = alarmMatch.groupValues[2].toIntOrNull() ?: 0
            return Routing.Alarm(h, m, "Meera alarm")
        }
        val timerMatch = Regex("timer\\s*(?:for)?\\s*(\\d+)\\s*(second|minute|hour)?").find(s)
        if (timerMatch != null && s.contains("timer")) {
            val n = timerMatch.groupValues[1].toIntOrNull() ?: 1
            val unit = timerMatch.groupValues[2]
            val secs = when (unit) {
                "minute" -> n * 60
                "hour" -> n * 3600
                else -> n
            }
            return Routing.Timer(secs)
        }
        val remindMatch = Regex("remind me(?: to)? (.+)").find(s)
        if (remindMatch != null) return Routing.Reminder(remindMatch.groupValues[1].trim(), System.currentTimeMillis() + 3_600_000)
        val calMatch = Regex("(?:calendar|schedule)(?: an? (?:event|entry))?(?: called| for| about)? (.+)").find(s)
        if (calMatch != null && (s.contains("calendar") || s.contains("schedule"))) {
            return Routing.CalendarEvent(calMatch.groupValues[1].trim(), System.currentTimeMillis() + 3_600_000)
        }

        // Web
        val searchMatch = Regex("(?:search for|search|google|look up)\\s+(.+)").find(s)
        if (searchMatch != null) return Routing.Search(searchMatch.groupValues[1].trim())
        val openSiteMatch = Regex("open\\s+([a-z0-9\\-.]+\\.[a-z]{2,}\\S*)").find(s)
        if (openSiteMatch != null) return Routing.OpenSite(openSiteMatch.groupValues[1])
        val openAppMatch = Regex("\\bopen\\s+([a-z0-9 ]+)").find(s)
        if (openAppMatch != null) {
            val name = openAppMatch.groupValues[1].trim()
            if (name.isNotEmpty()) return Routing.OpenApp(name)
        }

        if (has("who are you", "what are you", "what s your name", "your name")) return Routing.WhoAreYou

        // Motions and expressions
        val motions = listOf(
            Motion.WAVE to listOf("wave", "wave hello"),
            Motion.JUMP to listOf("jump", "hop"),
            Motion.SPIN to listOf("spin", "twirl", "turn around"),
            Motion.DANCE to listOf("dance", "dancing"),
            Motion.WALK to listOf("walk", "walk in place"),
            Motion.SIT to listOf("sit", "sit down"),
            Motion.BOW to listOf("bow"),
            Motion.CLAP to listOf("clap", "applaud"),
            Motion.NOD to listOf("nod"),
            Motion.SHAKE_HEAD to listOf("shake your head", "shake head", "say no"),
            Motion.POINT to listOf("point", "point at"),
            Motion.SLEEP to listOf("sleep", "go to sleep"),
            Motion.WAKE to listOf("wake", "wake up")
        )
        for ((motion, words) in motions) {
            if (words.any { t.contains(" $it ") }) return Routing.MotionCmd(motion)
        }

        val expressions = listOf(
            com.aibuilt.buildthecompleteappmeeraexactl.model.Expression.LAUGH to listOf("laugh", "big laugh"),
            com.aibuilt.buildthecompleteappmeeraexactl.model.Expression.SMILE to listOf("smile", "happy", "be happy"),
            com.aibuilt.buildthecompleteappmeeraexactl.model.Expression.SAD to listOf("sad", "be sad"),
            com.aibuilt.buildthecompleteappmeeraexactl.model.Expression.SURPRISED to listOf("surprised", "surprise"),
            com.aibuilt.buildthecompleteappmeeraexactl.model.Expression.ANGRY to listOf("angry"),
            com.aibuilt.buildthecompleteappmeeraexactl.model.Expression.THINKING to listOf("thinking", "confused", "think"),
            com.aibuilt.buildthecompleteappmeeraexactl.model.Expression.SHY to listOf("shy"),
            com.aibuilt.buildthecompleteappmeeraexactl.model.Expression.WINK to listOf("wink")
        )
        for ((expr, words) in expressions) {
            if (words.any { t.contains(" $it ") }) return Routing.ExpressionCmd(expr)
        }
        return null
    }

    /** Tags the API may append to its reply, mapped to the same movements. */
    fun fromTag(tag: String): Routing? {
        val t = tag.trim().lowercase()
        return when (t) {
            "dance" -> Routing.MotionCmd(Motion.DANCE)
            "wave" -> Routing.MotionCmd(Motion.WAVE)
            "laugh" -> Routing.ExpressionCmd(com.aibuilt.buildthecompleteappmeeraexactl.model.Expression.LAUGH)
            "jump" -> Routing.MotionCmd(Motion.JUMP)
            "spin" -> Routing.MotionCmd(Motion.SPIN)
            "sit" -> Routing.MotionCmd(Motion.SIT)
            "bow" -> Routing.MotionCmd(Motion.BOW)
            "clap" -> Routing.MotionCmd(Motion.CLAP)
            "sleep" -> Routing.MotionCmd(Motion.SLEEP)
            "wake" -> Routing.MotionCmd(Motion.WAKE)
            "nod" -> Routing.MotionCmd(Motion.NOD)
            "point" -> Routing.MotionCmd(Motion.POINT)
            "happy" -> Routing.ExpressionCmd(com.aibuilt.buildthecompleteappmeeraexactl.model.Expression.SMILE)
            "sad" -> Routing.ExpressionCmd(com.aibuilt.buildthecompleteappmeeraexactl.model.Expression.SAD)
            "angry" -> Routing.ExpressionCmd(com.aibuilt.buildthecompleteappmeeraexactl.model.Expression.ANGRY)
            "undress" -> Routing.Undress
            "dress" -> Routing.Dress
            "seduce" -> Routing.Seduce
            "wink" -> Routing.ExpressionCmd(com.aibuilt.buildthecompleteappmeeraexactl.model.Expression.WINK)
            "shy" -> Routing.ExpressionCmd(com.aibuilt.buildthecompleteappmeeraexactl.model.Expression.SHY)
            else -> null
        }
    }
}
