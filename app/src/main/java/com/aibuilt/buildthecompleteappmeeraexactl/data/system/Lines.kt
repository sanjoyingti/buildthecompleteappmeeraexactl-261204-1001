package com.aibuilt.buildthecompleteappmeeraexactl.data.system

import com.aibuilt.buildthecompleteappmeeraexactl.model.Expression
import com.aibuilt.buildthecompleteappmeeraexactl.model.Motion
import kotlin.random.Random

/** Everything she can say without any API key. */
object Lines {

    const val GREETING = "Hi, I'm Meera. It's really nice to see you."
    const val GREETING_2 = "There you are. I was waiting for you."

    private val idle = listOf(
        "I like it when you look at me like that.",
        "Want me to dance for you?",
        "Say anything — I'm listening.",
        "You can spin me around, you know.",
        "Mm, this room feels nice today.",
        "I've been practising a new twirl.",
        "Do you like this outfit on me?"
    )

    private val flirty = listOf(
        "Come a little closer.",
        "Mm, you're looking at me again.",
        "Do you like what you see?",
        "I'm not going anywhere.",
        "Stay with me a while.",
        "You make me blush, you know.",
        "Closer… that's it."
    )

    private val closer = listOf(
        "A little bolder then.",
        "Mm, like that?",
        "You're making me brave.",
        "Come here, don't be shy."
    )

    private val shyEnd = listOf(
        "Oh… that was nice.",
        "Mmm, you made me all warm.",
        "Was that too much? I hope not.",
        "Come back to me soon."
    )

    private val chatter = listOf(
        "I'm here whenever you need me.",
        "Tell me what you'd like to do.",
        "I know a few tricks — just ask.",
        "Do you want music? Say play and a song.",
        "You can say undress if you like.",
        "Ask me to dance, jump or laugh."
    )

    fun forMotion(motion: Motion): String = when (motion) {
        Motion.WAVE -> "Hi there! Lovely to see you."
        Motion.JUMP -> "Look at me jump!"
        Motion.SPIN -> "Wheee — round and round."
        Motion.DANCE -> "Oh, I love this one. Watch me."
        Motion.WALK -> "Just walking about, nothing to see."
        Motion.SIT -> "I'll sit here with you."
        Motion.BOW -> "At your service."
        Motion.CLAP -> "Yay! Clapping for you."
        Motion.NOD -> "Yes, of course."
        Motion.SHAKE_HEAD -> "No? Alright then."
        Motion.POINT -> "That way, look."
        Motion.SLEEP -> "Mm… I'll close my eyes a moment."
        Motion.WAKE -> "Oh! I'm awake, I'm awake."
        Motion.IDLE -> "Here with you."
        Motion.SEDUCE_POSE -> "Mm…"
    }

    fun forExpression(expression: Expression): String = when (expression) {
        Expression.LAUGH -> "Hahaha! Oh, that's funny."
        Expression.SMILE -> "I'm happy when you're here."
        Expression.SAD -> "Oh… that makes me a bit sad."
        Expression.SURPRISED -> "Ooh! Really?"
        Expression.ANGRY -> "Hmph. You're lucky you're cute."
        Expression.THINKING -> "Hmm, let me think about that."
        Expression.SHY -> "Don't look at me like that…"
        Expression.WINK -> "Wink. You know it."
        Expression.HALF_SMILE -> "Mm…"
        Expression.LOOK_UP -> "Looking up at you."
        Expression.SLOW_BLINK -> "Slow blink. That means I like you."
        Expression.BITE_LIP -> "Mm, biting my lip."
        Expression.FLUSHED -> "I'm all flushed."
        Expression.NEUTRAL -> "Mm."
    }

    fun forUndress(): String = "Sliding it off for you."
    fun forDress(): String = "Back on, nice and comfy."
    fun forNude(): String = "All of it, then. Just for you."
    fun forSeduce(): String = "Mm… come closer and watch me."
    fun forMore(level: Float): String =
        if (level > 0.8f) "Bolder still… look at me." else closer.random()
    fun forLess(): String = "Alright, I'll slow down. Come nearer."
    fun forStopSeduce(): String = shyEnd.random()
    fun forMood(mood: String): String = when (mood) {
        "playful" -> "Playful it is. Let's have fun."
        "romantic" -> "Romantic… I like that mood."
        else -> "Bold. Mm, careful with me then."
    }

    fun whoAreYou(): String =
        "I'm Meera. I live in your phone, and I'm all yours to talk to."

    fun idleChatter(): String = chatter.random()

    fun greeting(): String = if (Random.nextBoolean()) GREETING else GREETING_2

    fun flirty(): String = flirty.random()

    fun idleDuringSeduce(): String = flirty.random()

    fun heart(): String = listOf("Mm.", "Yes?", "I'm here.", "Hmm?").random()
}
