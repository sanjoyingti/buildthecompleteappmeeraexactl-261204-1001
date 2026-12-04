package com.aibuilt.buildthecompleteappmeeraexactl.engine

/** A point in 3D space. */
data class V3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: V3) = V3(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: V3) = V3(x - o.x, y - o.y, z - o.z)
    operator fun times(s: Float) = V3(x * s, y * s, z * s)
    fun len() = kotlin.math.sqrt(x * x + y * y + z * z)
    fun norm(): V3 { val l = len(); return if (l < 1e-5f) V3(0f, 0f, 0f) else V3(x / l, y / l, z / l) }
    fun cross(o: V3) = V3(y * o.z - z * o.y, z * o.x - x * o.z, x * o.y - y * o.x)
    fun dot(o: V3) = x * o.x + y * o.y + z * o.z
    fun lerp(o: V3, t: Float) = V3(x + (o.x - x) * t, y + (o.y - y) * t, z + (o.z - z) * t)
}

/** The skeleton: named joints in body space, y up, metres-ish, feet at y = 0. */
object Skeleton {
    const val HEAD_Y = 1.66f
    val head = V3(0f, HEAD_Y, 0f)
    val neck = V3(0f, 1.52f, 0.005f)
    val collarbone = V3(0f, 1.44f, 0.01f)
    val chest = V3(0f, 1.32f, 0.012f)
    val waist = V3(0f, 1.13f, 0.004f)
    val navel = V3(0f, 1.07f, 0.055f)
    val hips = V3(0f, 0.98f, 0.002f)
    val crotch = V3(0f, 0.89f, 0.015f)
    val shoulderL = V3(-0.145f, 1.435f, 0f)
    val shoulderR = V3(0.145f, 1.435f, 0f)
    val elbowL = V3(-0.195f, 1.15f, 0.015f)
    val elbowR = V3(0.195f, 1.15f, 0.015f)
    val wristL = V3(-0.215f, 0.895f, 0.045f)
    val wristR = V3(0.215f, 0.895f, 0.045f)
    val handL = V3(-0.225f, 0.80f, 0.055f)
    val handR = V3(0.225f, 0.80f, 0.055f)
    val hipL = V3(-0.085f, 0.95f, 0f)
    val hipR = V3(0.085f, 0.95f, 0f)
    val kneeL = V3(-0.075f, 0.50f, 0.012f)
    val kneeR = V3(0.078f, 0.50f, 0.012f)
    val ankleL = V3(-0.068f, 0.075f, 0.005f)
    val ankleR = V3(0.072f, 0.075f, 0.005f)
    val footL = V3(-0.068f, 0.02f, 0.075f)
    val footR = V3(0.072f, 0.02f, 0.075f)

    // Face anchors (body space, in front of the head)
    val faceZ = 0.088f
    val eyeLY = HEAD_Y + 0.025f
    val eyeRY = HEAD_Y + 0.025f
    val eyeLX = -0.036f
    val eyeRX = 0.036f
    val brow = HEAD_Y + 0.058f
    val noseY = HEAD_Y + 0.004f
    val mouthY = HEAD_Y - 0.042f
    val chinY = HEAD_Y - 0.088f
    val jawL = V3(-0.062f, HEAD_Y - 0.045f, 0.03f)
    val jawR = V3(0.062f, HEAD_Y - 0.045f, 0.03f)
}

/** Expression parameters driving the face geometry. */
data class FaceState(
    val browLift: Float = 0f,
    val browTilt: Float = 0f,
    val eyeOpen: Float = 1f,
    val eyeTilt: Float = 0f,
    val smile: Float = 0.35f,
    val mouthOpen: Float = 0f,
    val mouthWidth: Float = 1f,
    val pout: Float = 0.35f,
    val headPitch: Float = 0f,
    val headYaw: Float = 0f,
    val headRoll: Float = 0f,
    val blush: Float = 0.25f,
    val winkL: Float = 0f,
    val winkR: Float = 0f
)

/** Whole-body pose: a rotation per limb plus a root offset. */
data class Pose(
    val rootY: Float = 0f,
    val rootZ: Float = 0f,
    val bodyYaw: Float = 0f,
    val bodyLean: Float = 0f,
    val bodyRoll: Float = 0f,
    val hipRoll: Float = 0f,
    val armLUpper: Float = 0.06f,
    val armLRaise: Float = 0.05f,
    val armLElbow: Float = 0.18f,
    val armLTwist: Float = 0f,
    val armRUpper: Float = -0.06f,
    val armRRaise: Float = 0.05f,
    val armRElbow: Float = 0.18f,
    val armRTwist: Float = 0f,
    val legLOut: Float = 0.03f,
    val legROut: Float = 0.03f,
    val legLKnee: Float = 0.02f,
    val legRKnee: Float = 0.02f,
    val legLTwist: Float = 0f,
    val legRTwist: Float = 0f,
    val headYaw: Float = 0f,
    val headPitch: Float = 0f,
    val headRoll: Float = 0f,
    val breath: Float = 0f,
    val swayX: Float = 0f,
    val fingerCurl: Float = 0.15f
)
