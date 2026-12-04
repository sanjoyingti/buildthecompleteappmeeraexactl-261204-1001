package com.aibuilt.buildthecompleteappmeeraexactl.data

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.ContactsContract
import android.provider.Settings
import androidx.core.content.ContextCompat
import java.util.Calendar

class SystemController(private val context: Context) {

    private val audio: AudioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    fun volumeUp() = stepVolume(1)
    fun volumeDown() = stepVolume(-1)

    private fun stepVolume(direction: Int) {
        runCatching {
            audio.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                if (direction > 0) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER,
                AudioManager.FLAG_SHOW_UI
            )
        }
    }

    fun setVolumePercent(percent: Int) {
        runCatching {
            val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val value = (max * (percent.coerceIn(0, 100) / 100f)).toInt()
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, value, AudioManager.FLAG_SHOW_UI)
        }
    }

    fun mute() {
        runCatching { audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, AudioManager.FLAG_SHOW_UI) }
    }

    fun canWriteSettings(): Boolean = runCatching { Settings.System.canWrite(context) }.getOrDefault(false)

    fun openWriteSettings() {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:" + context.packageName))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    fun canSetDoNotDisturb(): Boolean =
        runCatching {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.isNotificationPolicyAccessGranted
        }.getOrDefault(false)

    fun openDoNotDisturbAccess() {
        runCatching {
            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    fun brightnessBy(delta: Int) {
        changeBrightness { (it + delta).coerceIn(0, 255) }
    }

    fun setBrightness(percent: Int) {
        changeBrightness { (255 * (percent.coerceIn(0, 100) / 100f)).toInt() }
    }

    private fun changeBrightness(block: (Int) -> Int) {
        runCatching {
            val current = Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)
            val next = block(current)
            if (canWriteSettings()) {
                Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, next)
            } else {
                openWriteSettings()
            }
        }
    }

    fun torch(on: Boolean): Boolean = runCatching {
        val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val id = manager.cameraIdList.firstOrNull() ?: return false
        manager.setTorchMode(id, on)
        true
    }.getOrDefault(false)

    fun dnd(on: Boolean): Boolean = runCatching {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (!manager.isNotificationPolicyAccessGranted) {
            openDoNotDisturbAccess()
            return false
        }
        manager.setInterruptionFilter(
            if (on) NotificationManager.INTERRUPTION_FILTER_NONE else NotificationManager.INTERRUPTION_FILTER_ALL
        )
        true
    }.getOrDefault(false)

    fun openSwitch(which: String) {
        val action = when (which) {
            "wifi" -> Settings.ACTION_WIFI_SETTINGS
            "bluetooth" -> Settings.ACTION_BLUETOOTH_SETTINGS
            "data" -> Settings.ACTION_DATA_USAGE_SETTINGS
            "hotspot" -> "android.settings.TETHER_SETTINGS"
            else -> Settings.ACTION_SETTINGS
        }
        runCatching { context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }

    fun openApp(name: String): Boolean = runCatching {
        val manager = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = manager.queryIntentActivities(intent, 0)
        val needle = name.lowercase().trim()
        val found = apps.firstOrNull { it.loadLabel(manager).toString().lowercase().contains(needle) }
            ?: apps.firstOrNull { it.activityInfo.packageName.lowercase().contains(needle) }
            ?: return false
        context.startActivity(
            Intent().setClassName(found.activityInfo.packageName, found.activityInfo.name)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        true
    }.getOrDefault(false)

    fun installedApps(): List<String> = runCatching {
        val manager = context.packageManager
        manager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .map { it.loadLabel(manager).toString() }
            .distinct()
            .sorted()
    }.getOrDefault(emptyList())

    fun call(number: String) {
        val hasPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) ==
            PackageManager.PERMISSION_GRANTED
        val uri = Uri.parse("tel:" + Uri.encode(number))
        val intent = Intent(if (hasPermission) Intent.ACTION_CALL else Intent.ACTION_DIAL, uri)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun message(number: String, text: String) {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + Uri.encode(number)))
            .putExtra("sms_body", text)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun alarm(hour: Int, minute: Int, label: String) {
        runCatching {
            context.startActivity(
                Intent(AlarmClock.ACTION_SET_ALARM)
                    .putExtra(AlarmClock.EXTRA_HOUR, hour)
                    .putExtra(AlarmClock.EXTRA_MINUTES, minute)
                    .putExtra(AlarmClock.EXTRA_MESSAGE, label)
                    .putExtra(AlarmClock.EXTRA_SKIP_UI, true)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    fun timer(seconds: Int, label: String) {
        runCatching {
            context.startActivity(
                Intent(AlarmClock.ACTION_SET_TIMER)
                    .putExtra(AlarmClock.EXTRA_LENGTH, seconds)
                    .putExtra(AlarmClock.EXTRA_MESSAGE, label)
                    .putExtra(AlarmClock.EXTRA_SKIP_UI, true)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    fun reminder(text: String, minutesFromNow: Int) {
        val begin = Calendar.getInstance().apply { add(Calendar.MINUTE, minutesFromNow) }.timeInMillis
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_INSERT)
                    .setData(CalendarContract.Events.CONTENT_URI)
                    .putExtra(CalendarContract.Events.TITLE, text)
                    .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, begin)
                    .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, begin + 30 * 60 * 1000)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    fun calendarEntry(text: String) {
        val begin = Calendar.getInstance().timeInMillis + 60 * 60 * 1000
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_INSERT)
                    .setData(CalendarContract.Events.CONTENT_URI)
                    .putExtra(CalendarContract.Events.TITLE, text)
                    .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, begin)
                    .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, begin + 60 * 60 * 1000)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    fun webSearch(query: String) {
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(query)))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    fun openSite(address: String) {
        val url = if (address.startsWith("http")) address else "https://$address"
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }

    fun say(message: String) {
        runCatching {
            android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show()
        }
    }
}

class MediaBridge(private val context: Context) {

    private val audio: AudioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var player: android.media.MediaPlayer? = null
    private var playing = false

    fun playSong(name: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=" + Uri.encode(name)))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching {
            intent.setPackage("com.google.android.youtube")
            context.startActivity(intent)
        }.onFailure {
            runCatching {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=" + Uri.encode(name)))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }

    fun playLocal(uri: Uri): String {
        stopPlayback()
        return runCatching {
            val mp = android.media.MediaPlayer().apply {
                setDataSource(context, uri)
                prepare()
                start()
            }
            player = mp
            playing = true
            uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.') ?: "your song"
        }.getOrDefault("your song")
    }

    fun stopPlayback() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
        playing = false
    }

    fun isPlaying(): Boolean = playing

    fun next() = tap(android.view.KeyEvent.KEYCODE_MEDIA_NEXT)
    fun previous() = tap(android.view.KeyEvent.KEYCODE_MEDIA_PREVIOUS)
    fun pause() {
        if (playing) runCatching { player?.pause() } else tap(android.view.KeyEvent.KEYCODE_MEDIA_PAUSE)
    }

    fun resume() {
        if (playing) runCatching { player?.start() } else tap(android.view.KeyEvent.KEYCODE_MEDIA_PLAY)
    }

    fun stop() {
        if (playing) stopPlayback() else tap(android.view.KeyEvent.KEYCODE_MEDIA_STOP)
    }

    private fun tap(keyCode: Int) {
        runCatching {
            audio.dispatchMediaKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, keyCode))
            audio.dispatchMediaKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, keyCode))
        }
    }
}

class ContactResolver(private val context: Context) {

    fun numberFor(name: String): String? = runCatching {
        val uri = Uri.withAppendedPath(ContactsContract.CommonDataKinds.Phone.CONTENT_FILTER_URI, Uri.encode(name))
        context.contentResolver.query(
            uri,
            arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }.getOrNull()
}
