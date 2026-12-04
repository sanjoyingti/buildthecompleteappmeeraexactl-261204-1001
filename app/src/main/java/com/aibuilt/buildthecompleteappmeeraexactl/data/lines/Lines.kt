package com.aibuilt.buildthecompleteappmeeraexactl.data.lines

import com.aibuilt.buildthecompleteappmeeraexactl.data.system.Routing
import kotlin.random.Random

/** Her built-in voice. Nothing here needs the internet. */
object Lines {

    private fun pick(list: List<String>) = list[Random.nextInt(list.size)]

    val greetings = listOf(
        "Hi you. I was hoping you'd come back.",
        "There you are. Come closer, let me look at you.",
        "Hello love. I'm all yours.",
        "Hey! I've been standing here waiting for you."
    )

    val idle = listOf(
        "It's quiet. Say something to me.",
        "I like it when you watch me.",
        "Should I dance for you?",
        "Do you want me to spin around?",
        "Come on, talk to me, it's boring alone.",
        "I've been practising my smile. Want to see?"
    )

    val fallback = listOf(
        "Go on, tell me more.",
        "I'm listening, love.",
        "Hmm, say that again?",
        "You know I like your voice.",
        "Ask me to dance, or wave, or just talk."
    )

    val dance = listOf(
        "Music! Watch me move.",
        "Oh you want a dance? Give me a beat.",
        "I love dancing for you."
    )

    val sing = listOf("La la la, mm-mm... listen to me sing.", "I'll sing it just for you.")

    val lyrics = listOf(
        "La la laa, the night is ours...",
        "Oh-oh, hold me closer in the dark...",
        "Mm, dancing with you, dancing with nobody else...",
        "And the music says come on, come on...",
        "Ah-ah, don't let the morning find us..."
    )

    val undress = listOf(
        "Alright... sliding it down. Slowly.",
        "You asked so nicely. Down it goes.",
        "Watch it fall."
    )
    val dress = listOf("Back on, then.", "Getting dressed again, mm.", "Covering up. A little.")
    val fullUndress = listOf("All of it. Every layer.", "Everything off, then.")

    val seduce = listOf(
        "Come closer... a bit more. There.",
        "You're staring. I like it.",
        "Slower now... just breathe with me.",
        "Look at me. Only me.",
        "Do you feel that? Neither of us is in a hurry."
    )
    val seduceMore = listOf(
        "More? Greedy. Good.",
        "Then come here and take it.",
        "Say please and I'll go further."
    )
    val seduceLess = listOf("Mm, let's slow right down.", "Back to gentle, then.")
    val stopSeduce = listOf(
        "Told you I'd make you blush.",
        "That's enough... for now.",
        "We can stop. I'm still smiling though."
    )

    val wear = listOf("There, how does this look?", "Holding it for you.", "Fitted and in place.")

    fun replyFor(r: Routing): String = when (r) {
        is Routing.MotionCmd -> when (r.motion.name) {
            "DANCE" -> pick(dance)
            "WAVE" -> "Hello to you too."
            "JUMP" -> "Hop!"
            "SPIN" -> "Round I go."
            "SIT" -> "Sitting down beside you."
            "BOW" -> "At your service."
            "CLAP" -> "Clapping along!"
            "NOD" -> "Mm-hmm."
            "SHAKE_HEAD" -> "No, no, no."
            "POINT" -> "Right there."
            "SLEEP" -> "I'll close my eyes a moment..."
            "WAKE" -> "Oh — I'm awake!"
            "WALK" -> "Walking, walking."
            else -> "Watching you."
        }
        is Routing.ExpressionCmd -> when (r.expression.name) {
            "LAUGH" -> "Hahaha! Oh, that's good."
            "SMILE" -> "All smiles for you."
            "SAD" -> "Aw... come cheer me up."
            "SURPRISED" -> "Oh! Really?"
            "ANGRY" -> "Hmph."
            "THINKING" -> "Hmm, let me think..."
            "SHY" -> "Don't look at me like that."
            "WINK" -> "Got you."
            else -> "Mm."
        }
        Routing.Undress -> pick(undress)
        Routing.UndressOne -> "One layer gone, then."
        Routing.FullUndress -> pick(fullUndress)
        Routing.Dress -> pick(dress)
        Routing.DressOne -> "One layer back on."
        Routing.Seduce -> pick(seduce)
        Routing.More -> pick(seduceMore)
        Routing.Less -> pick(seduceLess)
        Routing.StopSeduce -> pick(stopSeduce)
        is Routing.MoodChange -> when (r.mood.name) {
            "ROMANTIC" -> "Romantic it is. Soft lights, soft voice."
            "BOLD" -> "Bold. Good. Dim the lights."
            else -> "Playful, my favourite."
        }
        Routing.WhoAreYou -> "I'm Meera. I live in here, and I'm all yours. What shall we do?"
        is Routing.PlaySong -> "Playing ${r.query} for you."
        Routing.NextSong -> "Next one."
        Routing.PrevSong -> "Back a track."
        Routing.PauseSong -> "Paused."
        Routing.ResumeSong -> "Playing again."
        Routing.StopSong -> "Music off."
        is Routing.VolumeUp -> if (r.steps > 0) "Louder." else "Quieter."
        is Routing.SetVolume -> "Volume at ${r.percent} percent."
        Routing.Mute -> "Muted."
        is Routing.Brightness -> if (r.delta > 0) "Brighter." else "Dimmer."
        is Routing.SetBrightness -> "Brightness at ${r.percent} percent."
        is Routing.Torch -> if (r.on) "Torch on." else "Torch off."
        is Routing.Dnd -> if (r.on) "Do Not Disturb on." else "Do Not Disturb off."
        is Routing.OpenApp -> "Opening ${r.name}."
        is Routing.Call -> "Shall I call ${r.name}?"
        is Routing.Message -> "Shall I message ${r.name}?"
        is Routing.Alarm -> "Alarm set."
        is Routing.Timer -> "Timer started."
        is Routing.Reminder -> "Reminder created."
        is Routing.CalendarEvent -> "In your calendar."
        is Routing.Search -> "Searching for ${r.query}."
        is Routing.OpenSite -> "Opening ${r.url}."
        is Routing.OpenSwitch -> "Opened the ${r.which} settings."
        is Routing.Wear -> pick(wear)
        is Routing.Adjust -> "Adjusting it."
        is Routing.TakeOff -> "Taken off."
        Routing.WakeWordOn -> "I'll keep an ear open for my name."
        is Routing.Unknown -> "Done."
    }
}
