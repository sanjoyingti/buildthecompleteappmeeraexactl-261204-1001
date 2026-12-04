package com.aibuilt.buildthecompleteappmeeraexactl.data.system

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.Settings
import android.util.Log
import androidx.core.content.ContextCompat

/** All silent-capable phone actions. Returns a friendly result line. */
class SystemController(private val context: Context) {

    private val audio by lazy { context.getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager }

    fun volumeBy(steps: Int): String {
        val stream = android.media.AudioManager.STREAM_MUSIC
        audio.adjustStreamVolume(stream, if (steps > 0) android.media.AudioManager.ADJUST_RAISE else android.media.AudioManager.ADJUST_LOWER, android.media.AudioManager.FLAG_SHOW_UI)
        return if (steps > 0) "Louder." else "Quieter."
    }

    fun setVolumePercent(percent: Int): String {
        val p = percent.coerceIn(0, 100)
        val stream = android.media.AudioManager.STREAM_MUSIC
        val max = audio.getStreamMaxVolume(stream)
        audio.setStreamVolume(stream, (max * p / 100f).toInt(), android.media.AudioManager.FLAG_SHOW_UI)
        return "Volume at $p percent."
    }

    fun mute(): String {
        audio.adjustStreamVolume(android.media.AudioManager.STREAM_MUSIC, android.media.AudioManager.ADJUST_MUTE, android.media.AudioManager.FLAG_SHOW_UI)
        return "Muted."
    }

    fun brightness(delta: Int): String = changeBrightness(delta)

    fun setBrightness(percent: Int): String {
        val p = percent.coerceIn(1, 100)
        val target = (255 * p / 100f).toInt().coerceIn(1, 255)
        return applyBrightness(target).let { "Brightness at $p percent." }
    }

    private fun changeBrightness(delta: Int): String {
        val resolver = context.contentResolver
        val current = runCatching {
            Settings.System.getInt(resolver, Settings.System.SCREEN_BRIGHTNESS)
        }.getOrDefault(128)
        val target = (current + delta * 3).coerceIn(1, 255)
        applyBrightness(target)
        return if (delta > 0) "Brighter." else "Dimmer."
    }

    private fun applyBrightness(value: Int): Boolean {
        if (!Settings.System.canWrite(context)) return false
        return runCatching {
            Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, value)
            true
        }.getOrDefault(false)
    }

    fun torch(on: Boolean): String {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return "No torch here."
        return runCatching {
            val id = cm.cameraIdList.firstOrNull { camId ->
                val chars = cm.getCameraCharacteristics(camId)
                chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true &&
                    chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
            } ?: cm.cameraIdList.firstOrNull() ?: return "No torch here."
            cm.setTorchMode(id, on)
            if (on) "Torch on." else "Torch off."
        }.getOrElse { "Torch unavailable: ${it.message?.take(40)}" }
    }

    fun dnd(on: Boolean): String {
        val nm = ContextCompat.getSystemService(context, NotificationManager::class.java)
            ?: return "No notification service."
        return runCatching {
            if (nm.isNotificationPolicyAccessGranted) {
                nm.setInterruptionFilter(
                    if (on) NotificationManager.INTERRUPTION_FILTER_PRIORITY
                    else NotificationManager.INTERRUPTION_FILTER_ALL
                )
                if (on) "Do Not Disturb on." else "Do Not Disturb off."
            } else {
                openDndAccess()
                "I opened the Do Not Disturb permission — allow it and ask again."
            }
        }.getOrElse { "Do Not Disturb needs permission." }
    }

    fun openDndAccess() {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    fun openSwitch(which: String): String {
        val action = when (which) {
            "wifi" -> Settings.ACTION_WIFI_SETTINGS
            "bluetooth" -> Settings.ACTION_BLUETOOTH_SETTINGS
            "data" -> Settings.ACTION_DATA_ROAMING_SETTINGS
            "hotspot" -> "android.settings.TETHER_SETTINGS"
            "airplane" -> Settings.ACTION_AIRPLANE_MODE_SETTINGS
            "brightness" -> Settings.ACTION_DISPLAY_SETTINGS
            else -> Settings.ACTION_SETTINGS
        }
        launch(action)
        return "Opened ${if (which == "data") "mobile data" else which} settings."
    }

    fun openApp(name: String): String {
        val pm = context.packageManager
        val main = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = pm.queryIntentActivities(main, 0)
        val cleaned = name.lowercase().replace("app", "").trim()
        val best = apps.minByOrNull { info ->
            val label = info.loadLabel(pm).toString().lowercase()
            when {
                label == cleaned -> 0
                label.contains(cleaned) -> 1
                cleaned.contains(label) -> 2
                else -> 99
            }
        }?.takeIf { info ->
            val label = info.loadLabel(pm).toString().lowercase()
            label.contains(cleaned) || cleaned.contains(label)
        }
        if (best == null) {
            launch(Settings.ACTION_SETTINGS)
            return "I couldn't find \"$name\" — opened settings."
        }
        runCatching {
            context.startActivity(
                pm.getLaunchIntentForPackage(best.activityInfo.packageName)?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
        return "Opening ${best.loadLabel(pm)}."
    }

    fun searchWeb(query: String): String {
        val url = "https://www.google.com/search?q=" + Uri.encode(query)
        launchIntent(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        return "Searching for \"$query\"."
    }

    fun openSite(raw: String): String {
        val url = if (raw.startsWith("http")) raw else "https://${raw}"
        launchIntent(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        return "Opening $raw."
    }

    fun dial(name: String, placeCall: Boolean): Intent? = null

    fun call(name: String): String {
        val number = ContactResolver(context).numberFor(name)
        return if (number != null) {
            launchIntent(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(number)}")))
            "Calling $name."
        } else {
            launchIntent(Intent(Intent.ACTION_DIAL))
            "I couldn't find $name — opened the dialler."
        }
    }

    fun message(name: String): String {
        val number = ContactResolver(context).numberFor(name)
        return if (number != null) {
            val sms = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${Uri.encode(number)}"))
            launchIntent(sms)
            "Messaging $name."
        } else {
            launchIntent(Intent(Intent.ACTION_VIEW, Uri.parse("sms:")))
            "I couldn't find $name — opened messages."
        }
    }

    fun alarm(hour: Int, minute: Int, label: String): String {
        val safeHour = hour.coerceIn(0, 23)
        val safeMin = minute.coerceIn(0, 59)
        launchIntent(
            Intent(AlarmClock.ACTION_SET_ALARM)
                .putExtra(AlarmClock.EXTRA_HOUR, safeHour)
                .putExtra(AlarmClock.EXTRA_MINUTES, safeMin)
                .putExtra(AlarmClock.EXTRA_MESSAGE, label)
                .putExtra(AlarmClock.EXTRA_SKIP_UI, false)
        )
        return "Alarm set for ${"%02d:%02d".format(safeHour, safeMin)}."
    }

    fun timer(seconds: Int): String {
        launchIntent(
            Intent(AlarmClock.ACTION_SET_TIMER)
                .putExtra(AlarmClock.EXTRA_LENGTH, seconds.coerceIn(1, 86_400))
                .putExtra(AlarmClock.EXTRA_MESSAGE, "Meera timer")
                .putExtra(AlarmClock.EXTRA_SKIP_UI, false)
        )
        return "Timer set for $seconds seconds."
    }

    fun reminder(text: String, atMillis: Long): String {
        launchIntent(
            Intent(CalendarContract.ACTION_INSERT)
                .setData(CalendarContract.Events.CONTENT_URI)
                .putExtra(CalendarContract.Events.TITLE, text)
                .putExtra(CalendarContract.Events.DESCRIPTION, "Asked Meera")
                .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, atMillis)
                .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, atMillis + 1_800_000)
        )
        return "Reminder created: $text."
    }

    fun calendarEvent(title: String, atMillis: Long): String {
        launchIntent(
            Intent(CalendarContract.ACTION_INSERT)
                .setData(CalendarContract.Events.CONTENT_URI)
                .putExtra(CalendarContract.Events.TITLE, title)
                .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, atMillis)
                .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, atMillis + 3_600_000)
        )
        return "Calendar entry: $title."
    }

    private fun launch(action: String) {
        runCatching {
            context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure { Log.w("Meera", "settings $action failed: ${it.message}") }
    }

    private fun launchIntent(intent: Intent) {
        runCatching {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure { Log.w("Meera", "intent failed: ${it.message}") }
    }
}
