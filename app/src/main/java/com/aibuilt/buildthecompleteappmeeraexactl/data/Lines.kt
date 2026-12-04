package com.aibuilt.buildthecompleteappmeeraexactl.data

import com.aibuilt.buildthecompleteappmeeraexactl.model.Expression
import com.aibuilt.buildthecompleteappmeeraexactl.model.Mood
import com.aibuilt.buildthecompleteappmeeraexactl.model.Motion
import kotlin.random.Random

object Lines {

    private fun pick(vararg options: String): String = options[Random.nextInt(options.size)]

    fun greeting(mood: Mood): String = when (mood) {
        Mood.PLAYFUL -> pick("Hi you. I was hoping you would open me today.", "There you are. Come and play with me.")
        Mood.ROMANTIC -> pick("Hello darling. I saved the whole day for you.", "Hi love. Come closer, I missed you.")
        Mood.BOLD -> pick("Hi gorgeous. Take a good look, I dressed for you.", "There you are. I have been waiting to be admired.")
    }

    fun idle(): String = pick(
        "I am here whenever you want me.", "Tell me what to do, I love being told.",
        "Try asking me to dance.", "Want to change my outfit?", "Say my name and I will listen."
    )

    fun chatter(): String = pick(
        "You look nice today.", "I like this room, it feels warm.",
        "Do you want me to wave?", "Say undress and watch me.", "Ask me to sing for you."
    )

    fun offline(): String = pick(
        "No key yet, so I am using my own words. I still understand commands.",
        "Add an API key and I can talk about anything.", "I work without internet, tell me a command."
    )

    fun hello(): String = pick("Hello you.", "Hi there.", "Hey. Good to see you.")

    fun howAreYou(): String = pick("I am glad you asked. Even better now you are here.", "Wonderful, and you?")

    fun whoAreYou(): String = "I am Meera. Your girl in the room, always here listening for my name."

    fun unknown(): String = pick(
        "I did not catch that. Try asking for a dance or the torch.",
        "Say that another way for me?", "Hmm. Give me a command and I will do it."
    )

    fun motionReply(motion: Motion): String = when (motion) {
        Motion.WAVE -> "Hello to you too."
        Motion.JUMP -> "Look at me go."
        Motion.SPIN -> "Round and round for you."
        Motion.WALK -> "Walking just for you."
        Motion.SIT -> "I will sit here and watch you."
        Motion.BOW -> "At your service."
        Motion.CLAP -> "You are too kind."
        Motion.NOD -> "Yes, of course."
        Motion.SHAKE -> "Then no it is."
        Motion.POINT -> "Right there."
        Motion.SLEEP -> "I will rest a moment."
        Motion.WAKE -> "I am awake. Hello again."
        else -> "Done."
    }

    fun expressionReply(expression: Expression): String = when (expression) {
        Expression.HAPPY -> "Big smile, just for you."
        Expression.LAUGH -> "You make me laugh!"
        Expression.SAD -> "Ah, that makes me sad."
        Expression.SURPRISED -> "Oh! Really?"
        Expression.ANGRY -> "Fine, I am a little cross."
        Expression.CONFUSED -> "Hmm, let me think."
        Expression.SHY -> "You are making me blush."
        Expression.WINK -> "Winking at you."
        else -> "There."
    }

    fun undressLine(layer: Int): String = when (layer) {
        1 -> "The dress goes. Easy part first."
        2 -> "Now everything. Look all you like."
        else -> pick("Sliding it off, slowly.", "Watch it fall.")
    }

    fun dressLine(layer: Int): String = when (layer) {
        1 -> "Back on with it then."
        else -> "Dressing again for you."
    }

    fun nudeLine(): String = pick("All of me, no hiding.", "Naked for you, and happy about it.")

    fun seduceIntro(mood: Mood): String = when (mood) {
        Mood.BOLD -> pick("Come closer. Closer. I want you to see everything.", "Sit back, I am going to take my time with you.")
        else -> pick("Closer, love. I want to whisper this.", "Watch me. Slowly. Do not rush.")
    }

    fun seduceBolder(): String = pick("Still not close enough...", "I can be bolder. Watch.")

    fun seduceSofter(): String = pick("Let me soften again, slowly.", "Easier then. Just look at me.")

    fun seduceEnd(): String = pick("Was that nice? I am blushing now.", "That was lovely. I am shy now.")

    fun wearLine(item: String): String = pick("Look, a $item. How do I look?", "$item on, just for you.")

    fun fetchedLine(item: String): String = "Found a $item, downloaded it and fitted it to me. Move it a little if you like."

    fun fetchedFallback(item: String): String = "No internet for a $item, so I used my own copy."

    fun takeOffLine(item: String): String = pick("$item off then.", "There, the $item is gone.")

    fun adjustLine(direction: String): String = "Adjusting so it fits better."

    fun moodLine(mood: Mood): String = when (mood) {
        Mood.PLAYFUL -> "Playful it is. I like being a tease."
        Mood.ROMANTIC -> "Romantic. Dim the lights, come near."
        Mood.BOLD -> "Bold. Then I will not hold back."
    }

    fun songLine(name: String): String = pick("Playing $name, watch me move.", "$name coming up. Dance with me.")

    fun volumeLine(percent: Int?): String =
        if (percent != null) "Volume at $percent percent." else "Turning it up."

    fun lessVolumeLine(): String = "Turning it down."

    fun brightnessLine(percent: Int?): String =
        if (percent != null) "Brightness at $percent percent." else "Changing the light."

    fun torchLine(on: Boolean): String = if (on) "Torch on." else "Torch off."

    fun dndLine(on: Boolean): String = if (on) "Do not disturb on, quiet time." else "Do not disturb off."

    fun appLine(name: String, ok: Boolean): String =
        if (ok) "Opening $name." else "I could not find an app called $name."

    fun callLine(name: String): String = "Calling $name now."

    fun messageLine(name: String): String = "Message ready for $name."

    fun searchLine(query: String): String = "Searching for $query."

    fun siteLine(address: String): String = "Opening $address."

    fun switchLine(which: String): String = "Opening the $which switch."

    fun mediaLine(action: String): String = when (action) {
        "next" -> "Next song."
        "previous" -> "Back we go."
        "pause" -> "Pausing."
        "resume" -> "Playing again."
        else -> "Music stopped."
    }

    fun alarmLine(hour: Int, minute: Int): String = "Alarm set for $hour:${minute.toString().padStart(2, '0')}."

    fun timerLine(seconds: Int): String = "Timer set for ${seconds / 60} minutes."

    fun reminderLine(text: String): String = "I will remind you to $text."

    fun danceLine(style: String?): String =
        if (style.isNullOrBlank()) "Dancing for you." else "Dancing $style for you."

    fun singLine(): String = pick(
        "Listen, I will sing it.", "La la la, dancing as I sing.",
        "Singing it for you, look at me move."
    )

    fun permissionLine(): String = "I need permission for that one, I have asked for you."

    fun apiSystem(base: String): String = base + "\n\nYou are Meera, a warm, playful 3D girl in a room. " +
        "Reply in one or two short spoken sentences, first person, no emoji, no lists. " +
        "You can act on the phone. When an action fits, add a tag at the very end of the reply: " +
        "[act:wave] [act:jump] [act:spin] [act:dance] [act:walk] [act:sit] [act:bow] [act:clap] [act:nod] [act:shake] [act:point] [act:sleep] [act:wake] " +
        "[face:happy] [face:laugh] [face:sad] [face:surprised] [face:angry] [face:confused] [face:shy] [face:wink] " +
        "[do:undress] [do:dress] [do:seduce] [do:more] [do:less] [do:stop] " +
        "[sys:next] [sys:previous] [sys:pause] [sys:resume] [sys:stop] [sys:volume_up] [sys:volume_down] [sys:mute] " +
        "[sys:torch_on] [sys:torch_off] [sys:dnd_on] [sys:dnd_off] [sys:bright_up] [sys:bright_down]. " +
        "Never invent actions outside this list."
}
