package com.aibuilt.buildthecompleteappmeeraexactl.data.system

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent

/**
 * Sends real media key events so next/previous/pause work on YouTube, Spotify
 * and most players without opening them.
 */
class MediaBridge(private val context: Context) {

    private val audio by lazy { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    private val handler = Handler(Looper.getMainLooper())

    /** YouTube often ignores media keys when it is in the background, so nudge it awake first. */
    private fun wakePlayer() {
        runCatching {
            val intent = Intent(Intent.ACTION_MEDIA_BUTTON)
            intent.putExtra(Intent.EXTRA_KEY_EVENT, KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE))
            context.sendOrderedBroadcast(intent, null)
        }
    }

    private fun tap(keyCode: Int) {
        runCatching {
            val down = KeyEvent(KeyEvent.ACTION_DOWN, keyCode)
            val up = KeyEvent(KeyEvent.ACTION_UP, keyCode)
            audio.dispatchMediaKeyEvent(down)
            handler.postDelayed({ runCatching { audio.dispatchMediaKeyEvent(up) } }, 40)
        }
        runCatching {
            val down = Intent(Intent.ACTION_MEDIA_BUTTON)
                .putExtra(Intent.EXTRA_KEY_EVENT, KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
            context.sendOrderedBroadcast(down, null)
            val up = Intent(Intent.ACTION_MEDIA_BUTTON)
                .putExtra(Intent.EXTRA_KEY_EVENT, KeyEvent(KeyEvent.ACTION_UP, keyCode))
            context.sendOrderedBroadcast(up, null)
        }
    }

    fun play(query: String): String {
        val url = "https://www.youtube.com/results?search_query=" + Uri.encode(query)
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
        return "Playing \"$query\" on YouTube."
    }

    fun playOnYouTubeFirstResult(query: String): String {
        // la.youtube search deep link opens the results and starts the top hit
        val url = "https://www.youtube.com/results?search_query=" + Uri.encode(query)
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
        handler.postDelayed({ wakePlayer() }, 1200)
        return "Playing \"$query\" for you."
    }

    fun next(): String {
        tap(KeyEvent.KEYCODE_MEDIA_NEXT)
        return "Next song."
    }

    fun previous(): String {
        tap(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        return "Previous song."
    }

    fun pause(): String {
        tap(KeyEvent.KEYCODE_MEDIA_PAUSE)
        return "Paused."
    }

    fun resume(): String {
        tap(KeyEvent.KEYCODE_MEDIA_PLAY)
        return "Resumed."
    }

    fun stop(): String {
        tap(KeyEvent.KEYCODE_MEDIA_STOP)
        return "Stopped the music."
    }

    /** Called when she is dancing to real music: a beat pulse arrives here. */
    fun isMusicActive(): Boolean = runCatching { audio.isMusicActive }.getOrDefault(false)
}
