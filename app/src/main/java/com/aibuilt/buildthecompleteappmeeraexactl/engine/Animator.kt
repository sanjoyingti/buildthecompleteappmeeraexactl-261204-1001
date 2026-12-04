package com.aibuilt.buildthecompleteappmeeraexactl.engine

import com.aibuilt.buildthecompleteappmeeraexactl.model.Expression
import com.aibuilt.buildthecompleteappmeeraexactl.model.Mood
import com.aibuilt.buildthecompleteappmeeraexactl.model.Motion
import com.aibuilt.buildthecompleteappmeeraexactl.model.UndressStage
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/** Everything the animator needs for one moment. */
data class AnimInput(
    val motion: Motion = Motion.IDLE,
    val expression: Expression = Expression.SMILE,
    val seducing: Boolean = false,
    val seductionLevel: Int = 1,
    val mood: Mood = Mood.PLAYFUL,
    val intensity: Float = 1f,
    val mouth: Float = 0f,
    val beat: Float = 0f,
    val motionStart: Float = 0f,
    val stage: UndressStage = UndressStage.DRESSED,
    val legsApart: Boolean = false
)

/** One rendered moment: time, pose, face and the extra spin of the whole body. */
data class Scene(
    val t: Float = 0f,
    val pose: Pose = Pose(),
    val face: FaceState = FaceState(),
    val spin: Float = 0f
)

/**
 * Turns time + state into a pose and a face. Everything is a smooth function of
 * time so she never snaps or freezes.
 */
object Animator {

    const val SEDUCE_STEP = 4.4f

    private fun blink(t: Float): Float {
        val period = 3.4f + (t * 0.37f) % 2.6f
        val p = t % period
        val closed = 0.13f
        return when {
            p < closed -> p / closed
            p < closed * 2.4f -> 1f - (p - closed) / (closed * 1.4f)
            else -> 0f
        }
    }

    private fun slowBlink(t: Float): Float {
        val period = 5.6f
        val p = t % period
        val closed = 0.9f
        return when {
            p < closed -> p / closed
            p < closed * 2.2f -> 1f - (p - closed) / (closed * 1.2f)
            else -> 0f
        }
    }

    fun spin(a: AnimInput, t: Float): Float {
        val m = if (a.motionStart <= t) (t - a.motionStart) else 0f
        if (a.motion == Motion.SPIN) {
            val c = (m % 1.7f) / 1.7f
            return c * PI.toFloat() * 2f
        }
        if (a.seducing && a.motion == Motion.IDLE) {
            val index = ((t / SEDUCE_STEP).toInt()) % 6
            if (index == 2) {
                val local = (t % SEDUCE_STEP) / SEDUCE_STEP
                return sin(local * PI.toFloat()).coerceAtLeast(0f) * PI.toFloat() * 2f
            }
        }
        return 0f
    }

    /** A slow alluring pose that never repeats the same thing twice in a row. */
    fun seducePose(base: Pose, t: Float, level: Int): Pose {
        val step = ((t / SEDUCE_STEP).toInt()) % 6
        val local = (t % SEDUCE_STEP) / SEDUCE_STEP
        val w = sin(local * PI.toFloat()).coerceIn(0f, 1f) * (0.6f + 0.12f * level.coerceAtMost(3))
        val hip = 0.06f * w
        return when (step) {
            0 -> base.copy(
                hipRoll = base.hipRoll + hip,
                armLUpper = 0.06f - 0.85f * w,
                armLElbow = 0.18f + 1.05f * w,
                armLRaise = 0.05f + 0.22f * w,
                headRoll = 0.08f * w,
                headPitch = base.headPitch + 0.04f * w
            )
            1 -> base.copy(
                armRUpper = -0.06f - 0.85f * w,
                armRElbow = 0.18f + 1.6f * w,
                armRRaise = 0.05f + 0.12f * w,
                headPitch = base.headPitch + 0.06f * w,
                hipRoll = base.hipRoll + hip
            )
            2 -> base.copy(
                armRRaise = 0.05f + 1.85f * w,
                armRElbow = 0.18f + 0.35f * w,
                headPitch = base.headPitch - 0.04f * w,
                headRoll = base.headRoll + 0.06f * w,
                hipRoll = base.hipRoll + hip * 0.6f
            )
            3 -> base.copy(
                armLUpper = 0.06f - 1.35f * w,
                armLElbow = 0.18f + 1.5f * w,
                armLRaise = 0.05f + 0.9f * w,
                headPitch = base.headPitch - 0.03f * w,
                headRoll = base.headRoll + 0.05f * w
            )
            4 -> base.copy(
                bodyLean = base.bodyLean - 0.13f * w,
                rootZ = base.rootZ - 0.05f * w,
                hipRoll = base.hipRoll + hip,
                headPitch = base.headPitch + 0.05f * w,
                armLRaise = 0.05f + 0.35f * w,
                armRRaise = 0.05f + 0.35f * w,
                armLElbow = 0.18f + 0.6f * w,
                armRElbow = 0.18f + 0.6f * w
            )
            else -> base.copy(
                rootZ = base.rootZ - 0.16f * w,
                headPitch = base.headPitch + 0.07f * w,
                armLRaise = 0.05f + 0.5f * w,
                armRRaise = 0.05f + 0.5f * w,
                armLUpper = 0.06f - 0.3f * w,
                armRUpper = -0.06f + 0.3f * w,
                hipRoll = base.hipRoll + hip * 0.4f
            )
        }
    }

    fun pose(a: AnimInput, t: Float): Pose {
        val k = a.intensity.coerceIn(0.2f, 2f)
        val breathSpeed = if (a.seducing) 0.62f else 1.15f
        val breath = sin(t * breathSpeed) * 0.5f + 0.5f
        val sway = sin(t * if (a.seducing) 0.30f else 0.42f) * 0.012f * k
        val base = Pose(
            breath = breath * k,
            swayX = sway,
            armLUpper = 0.06f,
            armLRaise = 0.05f + sin(t * 0.5f) * 0.02f,
            armRUpper = -0.06f,
            armRRaise = 0.05f + sin(t * 0.47f + 1f) * 0.02f,
            armLElbow = 0.18f + sin(t * 0.6f) * 0.03f,
            armRElbow = 0.18f + sin(t * 0.55f + 2f) * 0.03f,
            headYaw = sin(t * 0.31f) * 0.06f,
            headPitch = sin(t * 0.27f) * 0.03f - breath * 0.012f,
            hipRoll = sin(t * 0.42f) * 0.02f,
            fingerCurl = 0.15f
        )
        val apart = if (a.legsApart) 0.055f else 0f
        var p = base.copy(legLOut = 0.03f + apart, legROut = 0.03f + apart)
        if (a.legsApart) p = p.copy(legLKnee = 0.10f, legRKnee = 0.10f)

        if (a.seducing && a.motion == Motion.IDLE) p = seducePose(p, t, a.seductionLevel)

        val m = if (a.motionStart <= t) (t - a.motionStart) else 0f
        p = when (a.motion) {
            Motion.IDLE, Motion.SEDUCE_POSE -> p
            Motion.WAVE -> {
                val w = sin(m * 7.2f) * 0.28f
                p.copy(
                    armRRaise = 2.05f + w, armRElbow = 0.45f, armRUpper = -0.12f,
                    armRTwist = 0.25f, headRoll = -0.05f
                )
            }
            Motion.JUMP -> {
                val cycle = (m % 1.25f) / 1.25f
                val lift = when {
                    cycle < 0.22f -> -0.10f * (cycle / 0.22f)
                    cycle < 0.62f -> -0.10f + ((cycle - 0.22f) / 0.40f) * 0.50f
                    cycle < 0.88f -> 0.40f - ((cycle - 0.62f) / 0.26f) * 0.50f
                    else -> -0.10f * (1f - (cycle - 0.88f) / 0.12f)
                }
                p.copy(
                    rootY = lift,
                    legLKnee = if (cycle < 0.22f || cycle > 0.88f) 0.55f else 0.10f,
                    legRKnee = if (cycle < 0.22f || cycle > 0.88f) 0.55f else 0.10f,
                    armLRaise = 1.6f, armRRaise = 1.6f, armLElbow = 0.5f, armRElbow = 0.5f,
                    fingerCurl = 0.05f
                )
            }
            Motion.SPIN -> p.copy(armLRaise = 0.55f, armRRaise = 0.55f, fingerCurl = 0.05f)
            Motion.DANCE -> {
                val b = 1f + a.beat * 1.4f
                p.copy(
                    rootY = -0.02f + sin(m * 8f) * 0.022f * b,
                    hipRoll = sin(m * 4f) * 0.10f * b,
                    bodyRoll = sin(m * 4f + 1f) * 0.05f * b,
                    armLRaise = 1.5f + sin(m * 4f) * 0.7f,
                    armRRaise = 1.5f + sin(m * 4f + PI.toFloat()) * 0.7f,
                    armLElbow = 1.1f + sin(m * 6f) * 0.5f,
                    armRElbow = 1.1f + sin(m * 6f + 1f) * 0.5f,
                    headRoll = sin(m * 4f) * 0.10f,
                    legLKnee = 0.18f + sin(m * 8f) * 0.18f,
                    legRKnee = 0.18f - sin(m * 8f) * 0.18f,
                    fingerCurl = 0.05f
                )
            }
            Motion.WALK -> {
                val s = sin(m * 5f)
                p.copy(
                    legLKnee = 0.28f + s * 0.28f, legRKnee = 0.28f - s * 0.28f,
                    armLRaise = 0.16f + s * 0.12f, armRRaise = 0.16f - s * 0.12f,
                    rootY = abs(sin(m * 5f)) * 0.02f
                )
            }
            Motion.SIT -> p.copy(
                rootY = -0.36f, legLKnee = 1.35f, legRKnee = 1.35f,
                legLOut = 0.10f, legROut = 0.10f,
                armLElbow = 0.75f, armRElbow = 0.75f,
                armLRaise = 0.1f, armRRaise = 0.1f
            )
            Motion.BOW -> {
                val w = sin(m * 2.2f).coerceAtLeast(0f)
                p.copy(
                    bodyLean = 0.62f * w, headPitch = 0.22f * w,
                    rootZ = -0.03f * w,
                    armLRaise = 0.1f + 0.25f * w, armRRaise = 0.1f + 0.25f * w
                )
            }
            Motion.CLAP -> {
                val w = (sin(m * 9f) * 0.5f + 0.5f)
                p.copy(
                    armLRaise = 0.95f, armRRaise = 0.95f,
                    armLElbow = 1.25f + w * 0.25f, armRElbow = 1.25f + w * 0.25f,
                    armLUpper = 0.55f, armRUpper = -0.55f,
                    fingerCurl = 0.05f
                )
            }
            Motion.NOD -> p.copy(headPitch = 0.18f + sin(m * 6.5f) * 0.20f)
            Motion.SHAKE_HEAD -> p.copy(headYaw = sin(m * 6f) * 0.34f)
            Motion.POINT -> p.copy(
                armRRaise = 1.42f, armRElbow = 0.12f, armRUpper = -0.35f,
                headYaw = 0.10f, fingerCurl = 0.0f
            )
            Motion.SLEEP -> p.copy(
                rootY = -0.30f, legLKnee = 1.15f, legRKnee = 1.15f,
                legLOut = 0.08f, legROut = 0.08f,
                bodyLean = 0.10f, headPitch = 0.32f, headRoll = 0.14f,
                armLRaise = 0.02f, armRRaise = 0.02f,
                armLElbow = 0.30f, armRElbow = 0.30f
            )
            Motion.WAKE -> {
                val w = (sin(m * 3.4f) * 0.5f + 0.5f)
                p.copy(
                    armLRaise = 1.9f * w, armRRaise = 1.9f * w,
                    armLElbow = 0.35f, armRElbow = 0.35f,
                    headPitch = -0.14f * w, rootY = 0.02f * w
                )
            }
        }
        return p
    }

    fun face(a: AnimInput, t: Float): FaceState {
        val bl = blink(t)
        val base = FaceState(
            eyeOpen = (1f - bl).coerceIn(0.06f, 1f),
            smile = 0.34f,
            pout = 0.35f,
            blush = 0.22f + if (a.mood == Mood.BOLD) 0.14f else 0f,
            headPitch = sin(t * 0.27f) * 0.02f,
            headYaw = sin(t * 0.31f) * 0.03f
        )
        val e = when (a.expression) {
            Expression.NEUTRAL -> base.copy(smile = 0.12f)
            Expression.SMILE -> base.copy(smile = 0.62f, browLift = 0.22f)
            Expression.LAUGH -> base.copy(
                smile = 0.95f, mouthOpen = 0.55f + a.beat * 0.25f + sin(t * 11f) * 0.12f,
                eyeOpen = 0.12f, browLift = 0.38f,
                headPitch = -0.20f, blush = 0.55f
            )
            Expression.SAD -> base.copy(
                smile = -0.28f, browTilt = 0.85f, eyeOpen = 0.72f,
                headPitch = 0.13f, blush = 0.12f, pout = 0.6f
            )
            Expression.SURPRISED -> base.copy(
                eyeOpen = 1.35f, mouthOpen = 0.6f, browLift = 1f,
                mouthWidth = 0.75f, headPitch = -0.05f
            )
            Expression.ANGRY -> base.copy(
                browTilt = -1f, eyeOpen = 0.78f, smile = -0.2f,
                mouthWidth = 1.08f, blush = 0.35f, headPitch = 0.05f
            )
            Expression.THINKING -> base.copy(
                eyeTilt = 0.85f, browTilt = 0.42f, smile = 0.1f,
                headRoll = 0.11f, headYaw = 0.12f
            )
            Expression.SHY -> base.copy(
                smile = 0.3f, blush = 0.92f, eyeOpen = 0.6f,
                headPitch = 0.15f, headYaw = 0.14f
            )
            Expression.WINK -> base.copy(winkR = 1f, smile = 0.68f, blush = 0.5f)
            Expression.HALF_SMILE -> base.copy(smile = 0.4f, eyeOpen = 0.58f, blush = 0.55f)
            Expression.LOOK_UP -> base.copy(
                headPitch = -0.16f, eyeTilt = -0.65f, eyeOpen = 0.74f, smile = 0.3f
            )
            Expression.SLOW_BLINK -> base.copy(eyeOpen = (1f - slowBlink(t)).coerceIn(0.05f, 1f), smile = 0.24f)
            Expression.BITE_LIP -> base.copy(pout = 1f, smile = 0.2f, mouthOpen = 0.1f, blush = 0.7f)
            Expression.FLUSHED -> base.copy(blush = 1f, eyeOpen = 0.68f, smile = 0.45f)
        }
        val mouth = a.mouth.coerceIn(0f, 1f)
        return if (mouth > 0.02f) {
            e.copy(mouthOpen = mouth, mouthWidth = 1f + mouth * 0.12f)
        } else e
    }

    fun scene(a: AnimInput, t: Float): Scene =
        Scene(t, pose(a, t), face(a, t), spin(a, t))
}
