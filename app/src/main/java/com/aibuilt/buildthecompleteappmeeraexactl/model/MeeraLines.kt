package com.aibuilt.buildthecompleteappmeeraexactl.model

import com.aibuilt.buildthecompleteappmeeraexactl.data.system.Routing

/** Her own words, so she is warm and complete with no internet at all. */
object MeeraLines {

    val greetings = listOf(
        "Hi you. I'm Meera — I've been waiting for you.",
        "Hello, lovely. There you are.",
        "Welcome back. Come closer, let me see you.",
        "Hi. I'm Meera, and this is all for you."
    )

    val wakeAck = listOf("Yes?", "I'm here.", "Mm? Tell me.", "Listening, love.")

    val idle = listOf(
        "It's nice just standing here with you.",
        "You can drag me around, you know. I like being looked at.",
        "Ask me to dance if you like.",
        "Want me to change my outfit?",
        "Say \"seduce me\" and see what happens.",
        "Say \"undress\" if you're feeling bold.",
        "I can change your volume, torch, brightness — just say it.",
        "Play me a song and I'll dance to the beat.",
        "I like this room. Soft light suits me."
    )

    val unknown = listOf(
        "I didn't catch that, love. Try \"dance\" or \"sing\".",
        "Hmm. Say it another way for me?",
        "I'm listening — try \"wave\", \"spin\" or \"laugh\".",
        "Add an API key in the API screen and I can really talk."
    )

    val confirmCall = listOf("Shall I call", "Want me to call")
    val confirmMessage = listOf("Shall I message", "Want me to text")
    val cancelled = listOf("Okay, cancelled.", "No problem, love.")

    val seduceStart = listOf(
        "Come closer... closer than that.",
        "Mm. Look at me a moment, properly.",
        "There you are. Keep your eyes on me.",
        "Do you like this? Say \"more\" if you do."
    )
    val seduceMore = listOf(
        "Bolder then. Don't look away.",
        "More? Careful what you ask for.",
        "Then watch my hands, not my face."
    )
    val seduceLess = listOf(
        "Alright, softer. Slowly back.",
        "Less. Let me be sweet again.",
        "Easing off. Still looking, though."
    )
    val seduceStop = listOf(
        "Was that too much? You're blushing.",
        "Mm. Back to normal — mostly.",
        "Alright, behaved now. I think."
    )
    val seduceIdle = listOf(
        "You're quiet. Come nearer.",
        "Like this? I hope so.",
        "Nearly close enough to touch."
    )

    val undressLines = listOf(
        "Alright — watch.", "If you insist.", "Only because you asked nicely.",
        "Here it goes down..."
    )
    val fullUndress = listOf("All of it, then.", "Everything. Look all you like.")
    val dressLines = listOf("Back on.", "Dressed again, love.", "Mm, warmer this way.")
    val stepLines = listOf("One layer off.", "Just one more.", "Slower then.")
    val moreClothes = listOf("Putting it back.", "One layer back on.")

    val moodLines = mapOf(
        Mood.PLAYFUL to listOf("Playful it is. Catch me smiling.", "Cheeky mode on."),
        Mood.ROMANTIC to listOf("Romantic. Come and soften the light with me.", "Mm, slower and sweeter."),
        Mood.BOLD to listOf("Bold, then. Lights down.", "Bold. You were warned.")
    )

    val whoAreYou = listOf(
        "I'm Meera — a girl built out of geometry and a bit of sass, all living in your phone.",
        "Meera. I stand here, I dance, I tease, and I run your phone when you ask nicely."
    )

    val singLines = listOf(
        "La la la, come a little closer, la la la...",
        "Mm-mm, dancing with you, da-da-dum...",
        "Oh-oh, hold me in the light, na-na-na..."
    )

    fun motion(m: Motion): String = when (m) {
        Motion.WAVE -> "Hello you."
        Motion.JUMP -> "Look — up I go!"
        Motion.SPIN -> "Round I go. Keep up."
        Motion.DANCE -> "Music in my head, moving my hips."
        Motion.WALK -> "Walking, right here for you."
        Motion.SIT -> "Sitting with you for a while."
        Motion.BOW -> "At your service, my lovely."
        Motion.CLAP -> "Clever us!"
        Motion.NOD -> "Mm-hm, I agree."
        Motion.SHAKE_HEAD -> "No? No."
        Motion.POINT -> "Over there, look."
        Motion.SLEEP -> "Waking me is a shame... but go on."
        Motion.WAKE -> "Oh — hello. Morning."
        Motion.IDLE, Motion.SEDUCE_POSE -> "Mm."
    }

    fun expression(e: Expression): String = when (e) {
        Expression.LAUGH -> "Hah! Oh, that's good."
        Expression.SMILE -> "See? Happy."
        Expression.SAD -> "Oh... that pulled at me."
        Expression.SURPRISED -> "Oh! Really?"
        Expression.ANGRY -> "Hmph. Cheek."
        Expression.THINKING -> "Hmm, let me think..."
        Expression.SHY -> "Don't look at me that way."
        Expression.WINK -> "Wink."
        else -> "Mm."
    }

    fun lineFor(routing: Routing): String = when (routing) {
        is Routing.MotionCmd -> motion(routing.motion)
        is Routing.ExpressionCmd -> expression(routing.expression)
        Routing.Undress -> undressLines.random()
        Routing.FullUndress -> fullUndress.random()
        Routing.UndressOne -> stepLines.random()
        Routing.Dress -> dressLines.random()
        Routing.DressOne -> moreClothes.random()
        Routing.Seduce -> seduceStart.random()
        Routing.More -> seduceMore.random()
        Routing.Less -> seduceLess.random()
        Routing.StopSeduce -> seduceStop.random()
        is Routing.MoodChange -> moodLines[routing.mood]?.random() ?: "Mm."
        is Routing.PlaySong -> "Playing ${routing.query}."
        Routing.NextSong -> "Next one."
        Routing.PrevSong -> "Back a track."
        Routing.PauseSong -> "Paused."
        Routing.ResumeSong -> "Playing again."
        Routing.StopSong -> "Stopped."
        is Routing.VolumeUp -> if (routing.steps > 0) "Louder." else "Quieter."
        is Routing.SetVolume -> "Volume to ${routing.percent} percent."
        Routing.Mute -> "Muted."
        is Routing.Brightness -> if (routing.delta > 0) "Brighter." else "Dimmer."
        is Routing.SetBrightness -> "Brightness at ${routing.percent} percent."
        is Routing.Torch -> if (routing.on) "Torch on." else "Torch off."
        is Routing.Dnd -> if (routing.on) "Do Not Disturb on." else "Do Not Disturb off."
        is Routing.OpenApp -> "Opening ${routing.name}."
        is Routing.Call -> "Calling ${routing.name}."
        is Routing.Message -> "Messaging ${routing.name}."
        is Routing.Alarm -> "Alarm set for ${routing.hour}:${"%02d".format(routing.minute)}."
        is Routing.Timer -> "Timer set for ${routing.seconds} seconds."
        is Routing.Reminder -> "I'll remind you: ${routing.text}."
        is Routing.CalendarEvent -> "In your calendar: ${routing.title}."
        is Routing.Search -> "Searching for ${routing.query}."
        is Routing.OpenSite -> "Opening ${routing.url}."
        is Routing.OpenSwitch -> "Opening the ${routing.which} switch."
        is Routing.Wear -> "There — try the ${routing.objectName} on you-me."
        is Routing.Adjust -> "Adjusting it."
        is Routing.TakeOff -> "Taking the ${routing.objectName} off."
        Routing.WakeWordOn -> "I'll listen for my name."
        Routing.WhoAreYou -> whoAreYou.random()
        is Routing.Unknown -> unknown.random()
    }
}
