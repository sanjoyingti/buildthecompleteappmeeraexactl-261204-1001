package com.aibuilt.buildthecompleteappmeeraexactl.engine

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.cos
import kotlin.math.sin

/** Colours for one render pass. */
data class Palette(
    val skin: Color,
    val skinShadow: Color,
    val hair: Color,
    val hairShadow: Color,
    val lip: Color,
    val outfit: Color,
    val outfitShadow: Color,
    val underwear: Color,
    val shoe: Color,
    val eye: Color,
    val blush: Color
)

/**
 * The figure builder: takes a pose + face state and emits 3D geometry.
 * Rotating the camera keeps every part physically in place.
 */
class Figure3D(private val renderer: Renderer, private val camera: Camera3D) {

    private var pose = Pose()
    private var face = FaceState()
    private var skinTone = Color(0xFFF3D3BC)
    private var hairTone = Color(0xFF46301F)

    /** Extra geometry (clothes, hats, held objects) drawn into the depth order. */
    var extras: ((DrawScope) -> Unit)? = null

    fun set(pose: Pose, face: FaceState, skin: Color, hair: Color) {
        this.pose = pose
        this.face = face
        this.skinTone = skin
        this.hairTone = hair
    }

    private var headCenter = Skeleton.head
    private var handPosL = Skeleton.handL
    private var handPosR = Skeleton.handR
    private var footPosL = Skeleton.footL
    private var footPosR = Skeleton.footR
    private var neckAnchor = Skeleton.neck
    private var headYawCache = 0f
    private var headPitchCache = 0f
    private var headRollCache = 0f

    fun jointHead() = headCenter
    fun jointHandL() = handPosL
    fun jointHandR() = handPosR
    fun jointFootL() = footPosL
    fun jointFootR() = footPosR

    private fun rot(p: V3, pivot: V3, yaw: Float, pitch: Float, roll: Float): V3 {
        var v = p - pivot
        var c = cos(yaw); var s = sin(yaw)
        v = V3(v.x * c + v.z * s, v.y, -v.x * s + v.z * c)
        c = cos(pitch); s = sin(pitch)
        v = V3(v.x, v.y * c - v.z * s, v.y * s + v.z * c)
        c = cos(roll); s = sin(roll)
        v = V3(v.x * c - v.y * s, v.x * s + v.y * c, v.z)
        return v + pivot
    }

    private fun root(p: V3): V3 = p + V3(pose.swayX, pose.rootY, pose.rootZ)

    private fun torso(p: V3): V3 = rot(root(p), root(Skeleton.hips), 0f, pose.bodyLean, pose.bodyRoll)

    fun point(x: Float, y: Float, z: Float): V3 = torso(V3(x, y, z))

    fun headPoint(x: Float, y: Float, z: Float): V3 =
        rot(root(V3(x, y, z)), neckAnchor, headYawCache, headPitchCache, headRollCache)

    fun build(p: Palette, scope: DrawScope) {
        renderer.clear()
        val s = skinTone
        val sh = s.darken(0.13f)

        val hipL = torso(Skeleton.hipL)
        val hipR = torso(Skeleton.hipR)

        val (kneeL, ankleL) = legFrom(hipL, pose.legLOut, pose.legLKnee, pose.legLTwist, -1f)
        val (kneeR, ankleR) = legFrom(hipR, pose.legROut, pose.legRKnee, pose.legRTwist, 1f)
        val footL = V3(ankleL.x, Skeleton.footL.y + pose.rootY, ankleL.z + 0.072f)
        val footR = V3(ankleR.x, Skeleton.footL.y + pose.rootY, ankleR.z + 0.072f)
        footPosL = footL; footPosR = footR

        renderer.add(hipL, kneeL.lerp(ankleL, 0.02f), 0.082f, 0.055f, s)
        renderer.add(kneeL, ankleL, 0.052f, 0.031f, s)
        renderer.add(ankleL, footL, 0.030f, 0.022f, s)
        renderer.add(hipR, kneeR.lerp(ankleR, 0.02f), 0.082f, 0.055f, s)
        renderer.add(kneeR, ankleR, 0.052f, 0.031f, s)
        renderer.add(ankleR, footR, 0.030f, 0.022f, s)

        renderer.add(footL, V3(footL.x, footL.y - 0.018f, footL.z + 0.085f), 0.030f, 0.024f, s)
        renderer.add(footR, V3(footR.x, footR.y - 0.018f, footR.z + 0.085f), 0.030f, 0.024f, s)
        renderer.add(
            V3(footL.x, footL.y + 0.01f, footL.z + 0.02f), V3(footL.x, footL.y + 0.02f, footL.z - 0.03f),
            0.024f, 0.019f, sh
        )
        renderer.add(
            V3(footR.x, footR.y + 0.01f, footR.z + 0.02f), V3(footR.x, footR.y + 0.02f, footR.z - 0.03f),
            0.024f, 0.019f, sh
        )

        val hipsP = torso(Skeleton.hips)
        val crotchP = torso(Skeleton.crotch)
        val navelP = torso(Skeleton.navel)
        val waistP = torso(Skeleton.waist)
        val chestP = torso(Skeleton.chest)
        val collarboneP = torso(Skeleton.collarbone)
        val neckP = torso(Skeleton.neck)

        renderer.add(hipsP, crotchP, 0.148f, 0.118f, s)
        renderer.add(
            torso(V3(0f, 0.985f, -0.062f)), torso(V3(0f, 0.915f, -0.045f)),
            0.128f, 0.105f, s, "bottom"
        )
        renderer.drawSphere(torso(V3(-0.088f, 0.945f, -0.055f)), 0.062f, s, scope)
        renderer.drawSphere(torso(V3(0.088f, 0.945f, -0.055f)), 0.062f, s, scope)

        renderer.add(waistP, hipsP, 0.098f, 0.128f, s)
        renderer.add(waistP, chestP, 0.098f, 0.122f, s)
        renderer.add(chestP, collarboneP, 0.122f, 0.108f, s)

        val breathOut = 0.006f + pose.breath * 0.016f
        val bustCore = torso(V3(0f, 1.33f, 0.085f))
        val bL = torso(V3(-0.062f, 1.325f, bustCore.z - 0.02f + breathOut))
        val bR = torso(V3(0.062f, 1.322f, bustCore.z - 0.02f + breathOut))
        renderer.drawSphere(bL, 0.058f, s, scope)
        renderer.drawSphere(bR, 0.058f, s, scope)
        renderer.add(bustCore, bL, 0.070f, 0.058f, s)
        renderer.add(bustCore, bR, 0.070f, 0.058f, s)
        val nippleL = torso(V3(-0.064f, 1.318f, bustCore.z + 0.048f + breathOut))
        val nippleR = torso(V3(0.064f, 1.316f, bustCore.z + 0.048f + breathOut))
        renderer.drawSphere(nippleL, 0.019f, s.darken(0.16f), scope)
        renderer.drawSphere(nippleR, 0.019f, s.darken(0.16f), scope)
        renderer.drawSphere(nippleL, 0.008f, s.darken(0.34f), scope)
        renderer.drawSphere(nippleR, 0.008f, s.darken(0.34f), scope)

        renderer.drawSphere(torso(V3(-0.148f, 1.428f, 0f)), 0.062f, s, scope)
        renderer.drawSphere(torso(V3(0.148f, 1.428f, 0f)), 0.062f, s, scope)
        renderer.add(
            torso(V3(-0.012f, 1.442f, 0.055f)), torso(V3(-0.118f, 1.42f, 0.038f)),
            0.012f, 0.008f, s.lighten(0.06f)
        )
        renderer.add(
            torso(V3(0.012f, 1.442f, 0.055f)), torso(V3(0.118f, 1.42f, 0.038f)),
            0.012f, 0.008f, s.lighten(0.06f)
        )

        renderer.drawSphere(navelP, 0.012f, s.darken(0.22f), scope)
        renderer.add(
            torso(V3(-0.05f, 1.045f, 0.075f)), torso(V3(0.05f, 1.045f, 0.075f)),
            0.008f, 0.008f, s.darken(0.06f)
        )

        drawSex(scope, s, crotchP)

        renderer.add(neckP, collarboneP.lerp(neckP, 0.5f), 0.045f, 0.05f, s)

        val shoulderL = torso(Skeleton.shoulderL)
        val shoulderR = torso(Skeleton.shoulderR)
        val elbowL = rot(root(Skeleton.elbowL), shoulderL, 0f, pose.armLUpper, pose.armLRaise)
        val elbowR = rot(root(Skeleton.elbowR), shoulderR, 0f, pose.armRUpper, pose.armRRaise)
        val wristL = rot(
            root(Skeleton.wristL), elbowL, 0f,
            pose.armLUpper + pose.armLElbow, pose.armLRaise + pose.armLTwist
        )
        val wristR = rot(
            root(Skeleton.wristR), elbowR, 0f,
            pose.armRUpper + pose.armRElbow, pose.armRRaise + pose.armRTwist
        )
        handPosL = rot(root(Skeleton.handL), wristL, 0f, pose.armLUpper * 0.4f, pose.armLRaise)
        handPosR = rot(root(Skeleton.handR), wristR, 0f, pose.armRUpper * 0.4f, pose.armRRaise)

        renderer.add(shoulderL, elbowL, 0.052f, 0.038f, s)
        renderer.add(elbowL, wristL, 0.036f, 0.026f, s)
        renderer.add(shoulderR, elbowR, 0.052f, 0.038f, s)
        renderer.add(elbowR, wristR, 0.036f, 0.026f, s)

        drawHand(scope, wristL, handPosL, s, -1f)
        drawHand(scope, wristR, handPosR, s, 1f)

        buildHead(scope, s, sh)

        extras?.invoke(scope)

        renderer.flush(scope)
        drawSheen(scope)
    }

    private fun legFrom(hip: V3, out: Float, kneeBend: Float, twist: Float, side: Float): Pair<V3, V3> {
        val kneeBase = V3(hip.x + side * out * 0.6f, Skeleton.kneeL.y + pose.rootY, hip.z + 0.014f)
        val knee = rot(kneeBase, hip, 0f, kneeBend * 0.35f, 0f)
        val ankleBase = V3(knee.x + side * 0.008f, Skeleton.ankleL.y + pose.rootY, knee.z + 0.004f)
        val ankle = rot(ankleBase, knee, 0f, -kneeBend * 0.5f + twist * 0.15f, 0f)
        return knee to ankle
    }

    private fun drawSex(scope: DrawScope, s: Color, crotch: V3) {
        val shade = s.darken(0.10f)
        val deep = s.darken(0.26f)
        renderer.drawSphere(torso(V3(0f, 0.955f, 0.062f)), 0.058f, s, scope)
        renderer.add(
            V3(-0.030f, 0.945f + pose.rootY, 0.082f), V3(-0.014f, 0.884f + pose.rootY, 0.070f),
            0.026f, 0.017f, shade
        )
        renderer.add(
            V3(0.030f, 0.945f + pose.rootY, 0.082f), V3(0.014f, 0.884f + pose.rootY, 0.070f),
            0.026f, 0.017f, shade
        )
        renderer.add(
            V3(-0.008f, 0.930f + pose.rootY, 0.090f), V3(0f, 0.888f + pose.rootY, 0.074f),
            0.013f, 0.010f, deep
        )
        renderer.add(
            V3(0f, 0.960f + pose.rootY, 0.070f), V3(0f, 0.900f + pose.rootY, 0.072f),
            0.006f, 0.004f, deep.darken(0.10f)
        )
        renderer.add(
            V3(-0.052f, 0.935f + pose.rootY, 0.028f), V3(-0.040f, 0.845f + pose.rootY, 0.030f),
            0.020f, 0.016f, shade
        )
        renderer.add(
            V3(0.052f, 0.935f + pose.rootY, 0.028f), V3(0.040f, 0.845f + pose.rootY, 0.030f),
            0.020f, 0.016f, shade
        )
        renderer.drawSphere(crotch, 0.030f, shade, scope)
    }

    private fun drawHand(scope: DrawScope, wrist: V3, palm: V3, s: Color, side: Float) {
        renderer.add(wrist, palm, 0.028f, 0.032f, s)
        val fingerLen = 0.030f
        val spread = 0.014f
        for (i in 0..3) {
            val base = V3(palm.x + side * (i - 1.5f) * spread * 0.55f, palm.y - 0.018f, palm.z)
            val curl = pose.fingerCurl
            val tip = V3(
                base.x + side * (i - 1.5f) * 0.004f,
                base.y - fingerLen * (1f - curl * 0.55f),
                base.z + curl * 0.022f
            )
            renderer.add(base, tip, 0.0105f, 0.0072f, s)
        }
        val thumbBase = V3(palm.x + side * 0.026f, palm.y + 0.006f, palm.z + 0.004f)
        renderer.add(
            thumbBase,
            V3(thumbBase.x + side * 0.014f, thumbBase.y - 0.026f, thumbBase.z + 0.012f),
            0.012f, 0.008f, s
        )
    }

    private fun buildHead(scope: DrawScope, s: Color, sh: Color) {
        val neckP = torso(Skeleton.neck)
        val pitch = pose.headPitch + face.headPitch
        val yaw = pose.headYaw + face.headYaw
        val roll = pose.headRoll + face.headRoll
        neckAnchor = neckP
        headYawCache = yaw
        headPitchCache = pitch
        headRollCache = roll

        fun hp(p: V3) = rot(root(p), neckAnchor, yaw, pitch, roll)

        headCenter = hp(Skeleton.head)
        val headBase = headCenter

        renderer.drawSphere(headBase, 0.098f, s, scope)
        renderer.drawSphere(hp(V3(0f, Skeleton.HEAD_Y - 0.004f, 0.048f)), 0.075f, s, scope)
        renderer.add(
            hp(V3(-0.060f, Skeleton.HEAD_Y - 0.028f, 0.030f)), hp(V3(0f, Skeleton.chinY, 0.058f)),
            0.030f, 0.024f, s
        )
        renderer.add(
            hp(V3(0.060f, Skeleton.HEAD_Y - 0.028f, 0.030f)), hp(V3(0f, Skeleton.chinY, 0.058f)),
            0.030f, 0.024f, s
        )
        renderer.drawSphere(hp(V3(0f, Skeleton.chinY, 0.052f)), 0.030f, s, scope)
        renderer.drawSphere(hp(V3(-0.048f, Skeleton.HEAD_Y - 0.012f, 0.062f)), 0.030f, s.lighten(0.03f), scope)
        renderer.drawSphere(hp(V3(0.048f, Skeleton.HEAD_Y - 0.012f, 0.062f)), 0.030f, s.lighten(0.03f), scope)
        renderer.drawSphere(hp(V3(-0.094f, Skeleton.HEAD_Y - 0.005f, 0.004f)), 0.025f, s, scope)
        renderer.drawSphere(hp(V3(0.094f, Skeleton.HEAD_Y - 0.005f, 0.004f)), 0.025f, s, scope)

        renderer.add(
            hp(V3(0f, Skeleton.noseY + 0.028f, 0.070f)), hp(V3(0f, Skeleton.noseY - 0.012f, 0.092f)),
            0.010f, 0.013f, s.lighten(0.04f)
        )
        renderer.drawSphere(hp(V3(0f, Skeleton.noseY - 0.012f, 0.090f)), 0.012f, s.lighten(0.02f), scope)
        renderer.drawSphere(hp(V3(-0.011f, Skeleton.noseY - 0.014f, 0.086f)), 0.006f, sh, scope)
        renderer.drawSphere(hp(V3(0.011f, Skeleton.noseY - 0.014f, 0.086f)), 0.006f, sh, scope)

        drawEyes(scope, s, ::hp)
        drawBrows(scope, ::hp)
        drawMouth(scope, ::hp)

        val blushAlpha = face.blush.coerceIn(0f, 1f)
        if (blushAlpha > 0.02f) {
            renderer.drawSphere(
                hp(V3(-0.052f, Skeleton.HEAD_Y - 0.022f, 0.070f)), 0.026f,
                Color(0xFFFF6F94).copy(alpha = 0.30f + blushAlpha * 0.35f), scope
            )
            renderer.drawSphere(
                hp(V3(0.052f, Skeleton.HEAD_Y - 0.022f, 0.070f)), 0.026f,
                Color(0xFFFF6F94).copy(alpha = 0.30f + blushAlpha * 0.35f), scope
            )
        }

        drawHair(scope, s, ::hp)
    }

    private fun drawEyes(scope: DrawScope, s: Color, hp: (V3) -> V3) {
        val white = Color(0xFFFDFBFC)
        val iris = Color(0xFF6B4A32)
        fun eye(cx: Float, wink: Float) {
            val open = (face.eyeOpen * (1f - wink)).coerceIn(0.06f, 1.35f)
            val cy = Skeleton.eyeLY
            val h = 0.026f * open
            val w = 0.036f
            renderer.drawSphere(hp(V3(cx, cy + 0.005f, Skeleton.faceZ - 0.008f)), 0.030f, s.darken(0.08f), scope)
            renderer.add(
                hp(V3(cx - w * 0.62f, cy, Skeleton.faceZ + 0.002f)),
                hp(V3(cx + w * 0.62f, cy, Skeleton.faceZ + 0.002f)),
                h * 0.72f, h * 0.72f, white
            )
            val look = face.eyeTilt * 0.006f
            renderer.drawSphere(
                hp(V3(cx + look, cy - 0.001f, Skeleton.faceZ + 0.008f)),
                0.014f * open.coerceIn(0.5f, 1.2f), iris, scope
            )
            renderer.drawSphere(
                hp(V3(cx + look, cy - 0.001f, Skeleton.faceZ + 0.013f)),
                0.0068f * open.coerceIn(0.5f, 1.2f), Color(0xFF20140E), scope
            )
            renderer.drawSphere(
                hp(V3(cx + look - 0.004f, cy + 0.005f, Skeleton.faceZ + 0.017f)),
                0.0032f, Color.White, scope
            )
            renderer.add(
                hp(V3(cx - w * 0.66f, cy + h * 0.42f, Skeleton.faceZ + 0.004f)),
                hp(V3(cx + w * 0.62f, cy + h * 0.34f, Skeleton.faceZ + 0.004f)),
                0.0042f, 0.0032f, Color(0xFF2A1A14)
            )
            for (i in 0..4) {
                val t = i / 4f
                val bx = cx - w * 0.55f + w * 1.1f * t
                val by = cy + h * 0.36f
                renderer.add(
                    hp(V3(bx, by, Skeleton.faceZ + 0.006f)),
                    hp(V3(bx + 0.008f - t * 0.006f, by + 0.014f + (1f - t) * 0.005f, Skeleton.faceZ + 0.010f)),
                    0.0022f, 0.0009f, Color(0xFF241510)
                )
            }
            renderer.add(
                hp(V3(cx - w * 0.5f, cy - h * 0.46f, Skeleton.faceZ + 0.003f)),
                hp(V3(cx + w * 0.5f, cy - h * 0.4f, Skeleton.faceZ + 0.003f)),
                0.0018f, 0.0014f, s.darken(0.14f)
            )
            renderer.add(
                hp(V3(cx - w * 0.58f, cy + h * 0.72f, Skeleton.faceZ - 0.002f)),
                hp(V3(cx + w * 0.58f, cy + h * 0.66f, Skeleton.faceZ - 0.002f)),
                0.0026f, 0.0018f, s.darken(0.20f)
            )
        }
        eye(Skeleton.eyeLX, face.winkL)
        eye(Skeleton.eyeRX, face.winkR)
    }

    private fun drawBrows(scope: DrawScope, hp: (V3) -> V3) {
        val browColor = Color(0xFF3C2619)
        val lift = face.browLift * 0.014f
        val tilt = face.browTilt * 0.012f
        renderer.add(
            hp(V3(-0.078f, Skeleton.brow - 0.002f + lift - tilt, Skeleton.faceZ - 0.004f)),
            hp(V3(-0.016f, Skeleton.brow + 0.006f + lift + tilt, Skeleton.faceZ - 0.002f)),
            0.0042f, 0.0062f, browColor
        )
        renderer.add(
            hp(V3(0.078f, Skeleton.brow - 0.002f + lift - tilt, Skeleton.faceZ - 0.004f)),
            hp(V3(0.016f, Skeleton.brow + 0.006f + lift + tilt, Skeleton.faceZ - 0.002f)),
            0.0042f, 0.0062f, browColor
        )
    }

    private fun drawMouth(scope: DrawScope, hp: (V3) -> V3) {
        val lipBase = Color(0xFFD4657F)
        val lip = lipBase.lighten(face.pout * 0.16f)
        val wide = 0.030f * face.mouthWidth
        val openPx = face.mouthOpen * 0.020f
        val smileY = face.smile * 0.014f
        val y = Skeleton.mouthY

        renderer.add(
            hp(V3(-wide, y + smileY * 0.9f, Skeleton.faceZ - 0.004f)),
            hp(V3(0f, y + 0.006f + smileY * 0.3f, Skeleton.faceZ + 0.006f)),
            0.0088f, 0.0105f, lip
        )
        renderer.add(
            hp(V3(wide, y + smileY * 0.9f, Skeleton.faceZ - 0.004f)),
            hp(V3(0f, y + 0.006f + smileY * 0.3f, Skeleton.faceZ + 0.006f)),
            0.0088f, 0.0105f, lip
        )
        if (openPx > 0.0015f) {
            renderer.add(
                hp(V3(-wide * 0.82f, y + smileY * 0.6f, Skeleton.faceZ + 0.002f)),
                hp(V3(wide * 0.82f, y + smileY * 0.6f, Skeleton.faceZ + 0.002f)),
                openPx, openPx, Color(0xFF572230)
            )
            renderer.add(
                hp(V3(-wide * 0.4f, y - openPx * 0.35f, Skeleton.faceZ + 0.006f)),
                hp(V3(wide * 0.4f, y - openPx * 0.35f, Skeleton.faceZ + 0.006f)),
                openPx * 0.35f, openPx * 0.35f, Color(0xFFB85A6C)
            )
        }
        renderer.add(
            hp(V3(-wide * 0.9f, y + smileY * 0.7f - openPx * 0.9f, Skeleton.faceZ + 0.001f)),
            hp(V3(0f, y - 0.012f - openPx * 0.7f + smileY * 0.2f, Skeleton.faceZ + 0.014f)),
            0.0082f, 0.0125f, lip.lighten(0.05f)
        )
        renderer.add(
            hp(V3(wide * 0.9f, y + smileY * 0.7f - openPx * 0.9f, Skeleton.faceZ + 0.001f)),
            hp(V3(0f, y - 0.012f - openPx * 0.7f + smileY * 0.2f, Skeleton.faceZ + 0.014f)),
            0.0082f, 0.0125f, lip.lighten(0.05f)
        )
        renderer.add(
            hp(V3(-wide * 0.86f, y + smileY, Skeleton.faceZ + 0.004f)),
            hp(V3(wide * 0.86f, y + smileY, Skeleton.faceZ + 0.004f)),
            0.0024f, 0.0024f, Color(0xFF7C3546)
        )
        renderer.drawSphere(
            hp(V3(-0.008f, y - 0.014f - openPx * 0.5f, Skeleton.faceZ + 0.018f)),
            0.005f, Color.White.copy(alpha = 0.5f), scope
        )
    }

    private fun drawHair(scope: DrawScope, s: Color, hp: (V3) -> V3) {
        val hair = hairTone
        val hairDark = hair.darken(0.22f)
        renderer.drawSphere(hp(V3(0f, Skeleton.HEAD_Y + 0.028f, -0.020f)), 0.109f, hair, scope)
        renderer.drawSphere(hp(V3(-0.055f, Skeleton.HEAD_Y + 0.030f, -0.045f)), 0.082f, hair, scope)
        renderer.drawSphere(hp(V3(0.055f, Skeleton.HEAD_Y + 0.030f, -0.045f)), 0.082f, hair, scope)
        renderer.add(
            hp(V3(-0.088f, Skeleton.HEAD_Y + 0.070f, 0.045f)),
            hp(V3(-0.030f, Skeleton.HEAD_Y + 0.048f, 0.098f)), 0.042f, 0.026f, hair
        )
        renderer.add(
            hp(V3(0.088f, Skeleton.HEAD_Y + 0.070f, 0.045f)),
            hp(V3(0.030f, Skeleton.HEAD_Y + 0.048f, 0.098f)), 0.042f, 0.026f, hair
        )
        renderer.add(
            hp(V3(0f, Skeleton.HEAD_Y + 0.086f, 0.070f)),
            hp(V3(0f, Skeleton.HEAD_Y + 0.040f, 0.104f)), 0.046f, 0.020f, hair.lighten(0.06f)
        )
        val back = listOf(-0.09f, -0.055f, -0.02f, 0.02f, 0.055f, 0.09f)
        back.forEachIndexed { i, x ->
            val sway = sin(i * 1.1f) * 0.012f
            renderer.add(
                hp(V3(x, Skeleton.HEAD_Y + 0.010f, -0.070f)),
                hp(V3(x * 1.15f + sway, Skeleton.HEAD_Y - 0.34f, -0.058f)),
                0.030f, 0.019f, if (i % 2 == 0) hair else hairDark
            )
        }
        renderer.add(
            hp(V3(-0.088f, Skeleton.HEAD_Y + 0.010f, 0.030f)),
            hp(V3(-0.104f, Skeleton.HEAD_Y - 0.30f, 0.030f)), 0.026f, 0.016f, hairDark
        )
        renderer.add(
            hp(V3(0.088f, Skeleton.HEAD_Y + 0.010f, 0.030f)),
            hp(V3(0.104f, Skeleton.HEAD_Y - 0.30f, 0.030f)), 0.026f, 0.016f, hairDark
        )
    }

    private fun drawSheen(scope: DrawScope) {
        val shoulderY = 1.428f
        renderer.sheen(
            torso(V3(-0.185f, shoulderY, 0.03f)), torso(V3(-0.115f, shoulderY + 0.01f, 0.05f)),
            0.03f, scope, 0.9f
        )
        renderer.sheen(
            torso(V3(0.185f, shoulderY, 0.03f)), torso(V3(0.115f, shoulderY + 0.01f, 0.05f)),
            0.03f, scope, 0.9f
        )
        renderer.sheen(torso(V3(-0.11f, 1.436f, 0.05f)), torso(V3(-0.02f, 1.444f, 0.07f)), 0.014f, scope, 1f)
        renderer.sheen(torso(V3(0.11f, 1.436f, 0.05f)), torso(V3(0.02f, 1.444f, 0.07f)), 0.014f, scope, 1f)
        renderer.sheen(
            V3(-0.06f, 0.72f + pose.rootY, 0.05f), V3(-0.075f, 0.55f + pose.rootY, 0.045f), 0.03f, scope, 0.85f
        )
        renderer.sheen(
            V3(0.06f, 0.72f + pose.rootY, 0.05f), V3(0.075f, 0.55f + pose.rootY, 0.045f), 0.03f, scope, 0.85f
        )
        renderer.sheen(
            V3(-0.075f, 0.52f + pose.rootY, 0.05f), V3(-0.07f, 0.47f + pose.rootY, 0.045f), 0.026f, scope, 1f
        )
        renderer.sheen(
            V3(0.075f, 0.52f + pose.rootY, 0.05f), V3(0.07f, 0.47f + pose.rootY, 0.045f), 0.026f, scope, 1f
        )
    }
}
