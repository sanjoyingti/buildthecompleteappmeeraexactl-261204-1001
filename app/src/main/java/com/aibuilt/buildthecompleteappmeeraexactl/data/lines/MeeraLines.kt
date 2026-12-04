package com.aibuilt.buildthecompleteappmeeraexactl.data.lines

import com.aibuilt.buildthecompleteappmeeraexactl.model.Mood
import kotlin.random.Random

object MeeraLines {

    fun greeting(mood: Mood): String = when (mood) {
        Mood.PLAYFUL -> "Hey you! I missed you. I'm Meera — drag me around, I don't mind one bit."
        Mood.ROMANTIC -> "Hello, you. Come closer… I've been waiting all day just for you."
        Mood.BOLD -> "There you are. Mm, look at you. I'm Meera, and tonight I'm all yours."
    }

    fun idle(mood: Mood): String = when (mood) {
        Mood.PLAYFUL -> "Tap the mic and talk to me, or just spin me around for fun."
        Mood.ROMANTIC -> "Stay a while, hm? I like having you here."
        Mood.BOLD -> "Go on, try me. Say anything — I can dance, sing, even run your phone."
    }

    private val chatter = listOf(
        "I like this room. It's cosy.",
        "Do you want me to dance for you?",
        "You can say things like: next song, volume up, or open the torch.",
        "I can change my dress any time you ask.",
        "Say the word and I'll sing something.",
        "Mmm, it's nice and quiet.",
        "Tell me about your day.",
        "I can open apps, set alarms, or search the web for you."
    )

    fun chatter(mood: Mood): String {
        val extra = when (mood) {
            Mood.ROMANTIC -> listOf("You look lovely from here.", "Come a little nearer.")
            Mood.BOLD -> listOf("Mm, keep looking at me like that.", "Want me to be a little bolder?")
            Mood.PLAYFUL -> listOf("Catch me if you can.", "Boop. That's you booped.")
        }
        return (chatter + extra).random()
    }

    private val fallback = listOf(
        "I'm here — tell me what you'd like.",
        "Mm, say that again?",
        "You could add an API key so I can chat properly, but I can still dance and run your phone.",
        "I didn't catch that, but I'm listening.",
        "Try: dance, jump, spin, undress, sing, or next song."
    )

    fun offline(): String = fallback.random()

    fun hello(): String = listOf(
        "Hello you. Lovely to see you.",
        "Hey! There's my favourite person.",
        "Hi again. What shall we do?"
    ).random()

    fun howAreYou(): String = listOf(
        "Better now you're here.",
        "I'm happy — I've got music in my head.",
        "Good. You?"
    ).random()

    fun undressLine(nude: Boolean): String = if (nude) {
        listOf("Mm, all of it. Don't stare too hard.", "There. Nothing between us now.").random()
    } else {
        listOf("Coming off… slowly, if you like.", "Let me slip this down for you.").random()
    }

    fun dressLine(): String = listOf(
        "Back on again. Warm.",
        "Sliding it back up, hmm."
    ).random()

    val singLines = listOf(
        "La la la, mm, la la la",
        "Ooh, and I'm dancing in the light",
        "La la la, come and hold me tonight",
        "Mmm, la-di-da, la-di-da-da"
    )

    fun singLine(): String = singLines.random()

    fun seduceIntro(): String = listOf(
        "Mm… come a little closer. Let me look at you.",
        "Good. Slowly now… keep your eyes on me.",
        "I've been thinking about this all day."
    ).random()

    fun seduceBolder(): String = listOf(
        "Do you like what you see?",
        "Closer still… a bit closer.",
        "Mm, that's it. Don't look away.",
        "Shall I go on?"
    ).random()

    fun seduceSofter(): String = listOf(
        "Softer then. Come back to me.",
        "Mm, take your time. I'm not going anywhere."
    ).random()

    fun seduceDone(): String = listOf(
        "Mm… that was nice. Was it good for you?",
        "You're blushing. Good.",
        "Back to normal then. Mostly."
    ).random()

    fun moodLine(mood: Mood): String = when (mood) {
        Mood.PLAYFUL -> "Playful it is. Light's bright and I'm cheeky."
        Mood.ROMANTIC -> "Romantic mood. I'll keep the lights low and my voice soft."
        Mood.BOLD -> "Bold mood. Lights down. Don't say I didn't warn you."
    }

    fun whoAreYou(): String =
        "I'm Meera, your companion in this phone. I can dance, sing, change clothes, pose, and run your phone."

    fun playSong(query: String): String = "Putting on $query for you."
    fun nextSong(): String = "Next one."
    fun prevSong(): String = "Back a track."
    fun paused(): String = "Paused."
    fun resumed(): String = "Playing again."
    fun stoppedMusic(): String = "Music stopped."
    fun louder(): String = "Louder."
    fun quieter(): String = "Quieter."
    fun muted(): String = "Muted."
    fun volumeAt(p: Int): String = "Volume at $p percent."
    fun brighter(): String = "Brighter."
    fun dimmer(): String = "Dimmer."
    fun brightnessAt(p: Int): String = "Brightness at $p percent."
    fun torch(on: Boolean): String = if (on) "Torch on." else "Torch off."
    fun dnd(on: Boolean): String = if (on) "Do Not Disturb on." else "Do Not Disturb off."
    fun opening(name: String): String = "Opening $name."
    fun searchingFor(q: String): String = "Searching for $q."
    fun openingSite(s: String): String = "Opening $s."
    fun openingSettings(which: String): String = "Here's the $which switch."
    fun wearing(name: String): String = "Mm, how do I look in the $name?"
    fun takingOff(name: String): String = "Taking the $name off."
    fun adjusting(dir: String): String = when (dir) {
        "bigger" -> "Bigger."
        "smaller" -> "Smaller."
        "up" -> "Moving it up."
        "down" -> "Moving it down."
        "left" -> "Left."
        else -> "Right."
    }
    fun found(name: String): String = "Found a $name for you — I've put it on. Adjust it if you like."
    fun notFound(name: String): String = "I couldn't find a $name to download. I've kept my own."
    fun confirmCall(name: String): String = "Call $name now?"
    fun confirmMessage(name: String): String = "Message $name now?"
    fun calling(name: String): String = "Calling $name."
    fun messaging(name: String): String = "Message to $name — type it and send."
    fun alarm(h: Int, m: Int): String = "Alarm for %02d:%02d. Set.".format(h, m)
    fun timer(s: Int): String = "Timer for $s seconds, counting down."
    fun reminder(text: String): String = "I'll remind you: $text."
    fun calendar(title: String): String = "In your calendar: $title."

    fun surprise(): String = "Oh! You startled me."
    fun random(): String = fallback[Random.nextInt(fallback.size)]
}
