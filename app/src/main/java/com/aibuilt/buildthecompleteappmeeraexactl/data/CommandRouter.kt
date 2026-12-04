package com.aibuilt.buildthecompleteappmeeraexactl.data

import com.aibuilt.buildthecompleteappmeeraexactl.model.Expression
import com.aibuilt.buildthecompleteappmeeraexactl.model.Mood
import com.aibuilt.buildthecompleteappmeeraexactl.model.Motion

sealed interface Routing {
    data class Gesture(val motion: Motion) : Routing
    data class Face(val expression: Expression) : Routing
    data class ChangeMood(val mood: Mood) : Routing
    data object Undress : Routing
    data object UndressOne : Routing
    data object FullUndress : Routing
    data object Dress : Routing
    data object DressOne : Routing
    data object Seduce : Routing
    data object More : Routing
    data object Less : Routing
    data object StopSeduce : Routing
    data class Wear(val item: String) : Routing
    data class TakeOff(val item: String) : Routing
    data class Adjust(val direction: String) : Routing
    data class Volume(val percent: Int?, val direction: Int) : Routing
    data object Mute : Routing
    data class Brightness(val percent: Int?, val delta: Int) : Routing
    data object TorchOn : Routing
    data object TorchOff : Routing
    data object DndOn : Routing
    data object DndOff : Routing
    data class LaunchApp(val name: String) : Routing
    data class Call(val name: String) : Routing
    data class Message(val name: String) : Routing
    data class Alarm(val hour: Int, val minute: Int) : Routing
    data class Timer(val seconds: Int) : Routing
    data class Reminder(val text: String) : Routing
    data class CalendarEntry(val text: String) : Routing
    data class WebSearch(val query: String) : Routing
    data class OpenSite(val address: String) : Routing
    data class SettingsSwitch(val which: String) : Routing
    data class PlaySong(val name: String) : Routing
    data class Media(val action: String) : Routing
    data object WhoAreYou : Routing
    data class Dance(val style: String?) : Routing
}

/** Pure text matcher, no side effects. */
class CommandRouter {

    fun route(raw: String): Routing? {
        val text = raw.lowercase().trim().removeSuffix(".").removeSuffix("!").removeSuffix("?")
        if (text.isBlank()) return null
        val t = text.removePrefix("meera ").removePrefix("meera, ").trim()

        gestures(t)?.let { return it }
        faces(t)?.let { return it }

        when {
            t == "who are you" || t == "what are you" || t == "tell me about yourself" -> return Routing.WhoAreYou
            t == "undress" || t == "strip" || t == "take off your dress" || t == "undress yourself" -> return Routing.Undress
            t == "undress one step" || t == "undress a step" -> return Routing.UndressOne
            t == "dress" || t == "dress yourself" || t == "put your dress back on" -> return Routing.Dress
            t == "dress one step" -> return Routing.DressOne
            t == "full undress" || t == "fully undress" || t == "all the way" -> return Routing.FullUndress
            t == "seduce me" || t == "seduce" -> return Routing.Seduce
            t == "more" || t == "go bolder" -> return Routing.More
            t == "less" || t == "pull back" -> return Routing.Less
            t == "stop seducing" || t == "that's enough" || t == "thats enough" || t == "stop it" -> return Routing.StopSeduce
            t == "mood playful" || t == "be playful" -> return Routing.ChangeMood(Mood.PLAYFUL)
            t == "mood romantic" || t == "be romantic" -> return Routing.ChangeMood(Mood.ROMANTIC)
            t == "mood bold" || t == "be bold" -> return Routing.ChangeMood(Mood.BOLD)
        }

        media(t)?.let { return it }

        if (t.startsWith("volume") || t == "louder" || t == "quieter" || t == "turn it down" || t == "turn it up") {
            val percent = Regex("(\\d{1,3})").find(t)?.groupValues?.get(1)?.toIntOrNull()
            val direction = if (t.contains("up") || t.contains("louder")) 1 else -1
            return Routing.Volume(percent, direction)
        }
        if (t == "mute" || t == "silence") return Routing.Mute

        if (t.contains("bright")) {
            val percent = Regex("(\\d{1,3})").find(t)?.groupValues?.get(1)?.toIntOrNull()
            return Routing.Brightness(percent, if (t.contains("dim") || t.contains("darker")) -40 else 40)
        }
        if (t == "torch on" || t == "flashlight on" || t == "light on") return Routing.TorchOn
        if (t == "torch off" || t == "flashlight off" || t == "light off") return Routing.TorchOff
        if (t.contains("do not disturb") || t.contains("dnd")) {
            return if (t.contains("off") || t.contains("stop")) Routing.DndOff else Routing.DndOn
        }

        if (t.startsWith("open ")) {
            val target = t.removePrefix("open ").trim()
            return when {
                target.contains("wifi") || target.contains("wi-fi") -> Routing.SettingsSwitch("wifi")
                target.contains("bluetooth") -> Routing.SettingsSwitch("bluetooth")
                target.contains("mobile data") || target == "data" -> Routing.SettingsSwitch("data")
                target.contains("hotspot") || target.contains("tether") -> Routing.SettingsSwitch("hotspot")
                target.contains(".") -> Routing.OpenSite(target)
                else -> Routing.LaunchApp(target)
            }
        }
        if (t.startsWith("search for ") || t.startsWith("google ")) {
            return Routing.WebSearch(t.removePrefix("search for ").removePrefix("google ").trim())
        }
        if (t.startsWith("call ")) return Routing.Call(t.removePrefix("call ").trim())
        if (t.startsWith("message ") || t.startsWith("text ")) {
            return Routing.Message(t.removePrefix("message ").removePrefix("text ").trim().substringBefore(" saying ").trim())
        }
        if (t.startsWith("play ")) return Routing.PlaySong(t.removePrefix("play ").trim())
        if (t.startsWith("set volume to")) return Routing.Volume(Regex("(\\d{1,3})").find(t)?.groupValues?.get(1)?.toIntOrNull(), 0)
        if (t.startsWith("set brightness to")) return Routing.Brightness(Regex("(\\d{1,3})").find(t)?.groupValues?.get(1)?.toIntOrNull(), 0)

        if (t.startsWith("alarm")) {
            val time = Regex("(\\d{1,2})[:. ]?(\\d{2})?").find(t.substringAfter("alarm"))
            val hour = time?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 7
            val minute = time?.groupValues?.getOrNull(2)?.toIntOrNull() ?: 0
            return Routing.Alarm(hour, minute)
        }
        if (t.startsWith("timer")) {
            val minutes = Regex("(\\d{1,3})").find(t)?.groupValues?.get(1)?.toIntOrNull() ?: 5
            return Routing.Timer(minutes * 60)
        }
        if (t.startsWith("remind me to ")) return Routing.Reminder(t.removePrefix("remind me to ").trim())
        if (t.startsWith("reminder ")) return Routing.Reminder(t.removePrefix("reminder ").trim())
        if (t.startsWith("calendar ")) return Routing.CalendarEntry(t.removePrefix("calendar ").trim())

        if (t.startsWith("put ") || t.startsWith("give yourself") || t.startsWith("hold ") || t.startsWith("wear ")) {
            return Routing.Wear(cleanItem(t))
        }
        if (t.startsWith("take off the ") || t.startsWith("remove the ") || t.startsWith("take the ")) {
            return Routing.TakeOff(cleanItem(t))
        }
        if (t.startsWith("make it bigger") || t.startsWith("bigger") || t.startsWith("make it smaller") ||
            t.startsWith("move it up") || t.startsWith("move it down") || t.startsWith("turn it")
        ) {
            return Routing.Adjust(t)
        }
        if (t.startsWith("swap that") || t.startsWith("swap the")) return Routing.Wear(cleanItem(t))
        return null
    }

    private fun cleanItem(text: String): String {
        var t = text
        for (prefix in listOf("put a", "put on", "put", "give yourself a", "give yourself", "hold", "wear", "take off the", "take the", "remove the", "swap that dress for the", "swap that", "swap the")) {
            if (t.startsWith(prefix)) t = t.removePrefix(prefix)
        }
        for (suffix in listOf(" in your vagina", " in you", " for me", " please", " on", " off")) {
            if (t.endsWith(suffix)) t = t.removeSuffix(suffix)
        }
        return t.trim()
    }

    private fun gestures(t: String): Routing? = when {
        t == "wave" || t == "wave hello" || t == "wave at me" -> Routing.Gesture(Motion.WAVE)
        t == "jump" || t == "jump up" -> Routing.Gesture(Motion.JUMP)
        t == "spin" || t == "spin around" -> Routing.Gesture(Motion.SPIN)
        t == "walk" || t == "walk for me" -> Routing.Gesture(Motion.WALK)
        t == "sit" || t == "sit down" -> Routing.Gesture(Motion.SIT)
        t == "bow" || t == "take a bow" -> Routing.Gesture(Motion.BOW)
        t == "clap" || t == "applause" -> Routing.Gesture(Motion.CLAP)
        t == "nod" || t == "nod your head" -> Routing.Gesture(Motion.NOD)
        t == "shake your head" || t == "shake head" -> Routing.Gesture(Motion.SHAKE)
        t == "point" || t == "point at me" -> Routing.Gesture(Motion.POINT)
        t == "sleep" || t == "go to sleep" -> Routing.Gesture(Motion.SLEEP)
        t == "wake" || t == "wake up" -> Routing.Gesture(Motion.WAKE)
        t == "dance" -> Routing.Dance(null)
        t.startsWith("dance ") -> Routing.Dance(t.removePrefix("dance ").trim())
        else -> null
    }

    private fun faces(t: String): Routing? = when {
        t == "happy" || t == "smile" || t == "be happy" -> Routing.Face(Expression.HAPPY)
        t == "laugh" || t == "big laugh" -> Routing.Face(Expression.LAUGH)
        t == "sad" || t == "be sad" -> Routing.Face(Expression.SAD)
        t == "surprised" || t == "surprise" -> Routing.Face(Expression.SURPRISED)
        t == "angry" || t == "be angry" -> Routing.Face(Expression.ANGRY)
        t == "confused" || t == "thinking" || t == "think" -> Routing.Face(Expression.CONFUSED)
        t == "shy" || t == "be shy" -> Routing.Face(Expression.SHY)
        t == "wink" || t == "wink at me" -> Routing.Face(Expression.WINK)
        else -> null
    }

    private fun media(t: String): Routing? = when (t) {
        "next song", "next", "next track" -> Routing.Media("next")
        "previous song", "previous", "last song" -> Routing.Media("previous")
        "pause", "pause music", "pause the song" -> Routing.Media("pause")
        "resume", "resume music", "continue the song" -> Routing.Media("resume")
        "stop", "stop music", "stop the song" -> Routing.Media("stop")
        else -> null
    }
}
