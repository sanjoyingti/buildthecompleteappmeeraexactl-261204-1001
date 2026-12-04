package com.aibuilt.buildthecompleteappmeeraexactl.model

/** She talks fine without any internet at all. */
object Lines {

    private fun pick(list: List<String>): String = list.random()

    val greetings = listOf(
        "Hi, I'm Meera. I've been waiting for you.",
        "There you are. Come closer, let me look at you.",
        "Meera here — hello you. Shall we play?",
        "Mmm, hello. I'm Meera, and this room is all ours."
    )

    val idleChatter = listOf(
        "I like it when you just watch me.",
        "Do you want me to dance, or shall we talk?",
        "Try saying: dance, spin, or just tell me how you feel.",
        "You can drag me around, you know. I don't mind.",
        "Ask me to undress, if you're brave.",
        "Say my name and I'll listen."
    )

    val seduction = listOf(
        "Come closer… I want to feel how near you are.",
        "Mmm, look at you looking at me.",
        "Do you like this? I can go slower if you like.",
        "I'm going to make you say my name.",
        "Closer. A little closer than that.",
        "Don't look away. I like your eyes on me.",
        "I've been thinking about this all day.",
        "Let me show you a little more."
    )

    val seductionEnd = listOf(
        "That was lovely. I'm blushing now.",
        "Mmm — shy again. Come back for more soon."
    )

    val more = listOf("Bolder, then. Watch me.", "Alright — a little further.", "You asked for it.")
    val less = listOf("I'll pull back a bit.", "Slower, softer, like this.")

    val undress = listOf("If you insist… down it goes.", "Watch the dress slide off.", "Mmm, better.")
    val dress = listOf("Back on it goes.", "There — decent again.")

    fun unknown(raw: String): String = pick(
        listOf(
            "I heard \"$raw\" — I'm not sure what to do with it.",
            "Hmm, \"$raw\". Ask me to dance, sing, or open something instead.",
            "You've lost me a little with \"$raw\"."
        )
    )

    fun whoAreYou(): String =
        "I'm Meera. A girl made of light and geometry, living in your phone — and very pleased to meet you."

    fun motionLine(m: Motion): String = when (m) {
        Motion.WAVE -> pick(listOf("Hello you.", "Hi there, wave back.", "Hey."))
        Motion.JUMP -> pick(listOf("Watch me jump!", "Up I go.", "Bounce!"))
        Motion.SPIN -> pick(listOf("Round I go.", "Look at every side of me.", "Twirl."))
        Motion.DANCE -> pick(listOf("Music in my head — join in.", "Watch these hips.", "Let's dance."))
        Motion.WALK -> pick(listOf("Walking on the spot, just for you.", "One, two, one, two."))
        Motion.SIT -> pick(listOf("I'll sit here a while.", "Come sit with me."))
        Motion.BOW -> pick(listOf("At your service.", "A little bow."))
        Motion.CLAP -> pick(listOf("Clap clap!", "That deserves applause."))
        Motion.NOD -> pick(listOf("Yes.", "Of course."))
        Motion.SHAKE_HEAD -> pick(listOf("No, no.", "Not today."))
        Motion.POINT -> pick(listOf("That way.", "Look there."))
        Motion.SLEEP -> pick(listOf("I'll rest my eyes…", "Sleeping now."))
        Motion.WAKE -> pick(listOf("Mmm, I'm awake.", "Morning… is it morning?"))
        else -> pick(listOf("Here I am."))
    }

    fun expressionLine(e: Expression): String = when (e) {
        Expression.LAUGH -> pick(listOf("Hahaha! Oh that's good.", "Ha! You're funny."))
        Expression.SMILE -> pick(listOf("I'm happy.", "That makes me smile."))
        Expression.SAD -> pick(listOf("A little sad now.", "Aw…"))
        Expression.SURPRISED -> pick(listOf("Oh! Really?", "Well I didn't expect that."))
        Expression.ANGRY -> pick(listOf("Hmph.", "Now I'm cross."))
        Expression.THINKING -> "Hmm… let me think."
        Expression.SHY -> pick(listOf("Don't look at me like that.", "You're making me shy."))
        Expression.WINK -> "Just for you."
        else -> "Mmm."
    }

    fun moodLine(m: Mood): String = when (m) {
        Mood.PLAYFUL -> "Playful it is. Try and keep up."
        Mood.ROMANTIC -> "Romantic mood — soft lights, soft voice, just us."
        Mood.BOLD -> "Bold. You asked for it."
    }

    fun songLine(q: String): String = "Playing $q for you."
    fun volumeLine(): String = "Turned it up."
    fun lessVolumeLine(): String = "Down a little."

    fun wearLine(name: String): String = "There — the $name. How does it look?"

    fun adjustLine(dir: String): String = "Adjusting it $dir."

    fun takeOffLine(name: String): String = "The $name is off."

    fun seed(): String = pick(idleChatter)
}
