package com.aibuilt.buildthecompleteappmeeraexactl.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import com.aibuilt.buildthecompleteappmeeraexactl.MainActivity
import com.aibuilt.buildthecompleteappmeeraexactl.MeeraApp
import com.aibuilt.buildthecompleteappmeeraexactl.R
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object StandbyBus {
    private val _heard = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val heard: SharedFlow<String> = _heard.asSharedFlow()

    fun push(text: String) {
        _heard.tryEmit(text)
    }
}

class MeeraStandbyService : Service() {

    private var running = false
    private val handler = Handler(Looper.getMainLooper())

    private val restart = Runnable {
        if (running) {
            runCatching { MeeraApp.container?.recognizer?.start() }
            handler.postDelayed(restart, 12000)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(4711, buildNotification())
        if (!running) {
            running = true
            listen()
            handler.postDelayed(restart, 12000)
        }
        return START_STICKY
    }

    private fun listen() {
        val container = MeeraApp.container ?: return
        val recognizer = container.recognizer
        recognizer.onResult = { text ->
            val lower = text.lowercase()
            if (lower.contains("meera")) {
                val command = lower.substringAfter("meera").trim().trimStart(',', '.', ' ')
                StandbyBus.push(if (command.isBlank()) "hello" else command)
            }
            if (running) handler.postDelayed({ runCatching { recognizer.start() } }, 700)
        }
        recognizer.onPartial = { Unit }
        recognizer.onError = {
            if (running) handler.postDelayed({ runCatching { recognizer.start() } }, 1200)
        }
        runCatching { recognizer.start() }
    }

    override fun onDestroy() {
        running = false
        handler.removeCallbacksAndMessages(null)
        runCatching { MeeraApp.container?.recognizer?.stop() }
        super.onDestroy()
    }

    private fun createChannel() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL, "Meera listening",
                NotificationManager.IMPORTANCE_LOW
            )
            channel.description = "Shows while Meera waits for her name"
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val open = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder
            .setContentTitle("Meera is listening")
            .setContentText("Say \"Meera\" then your command")
            .setSmallIcon(R.drawable.ic_launcher_meera)
            .setContentIntent(open)
            .setOngoing(true)
            .build()
    }

    companion object {
        private const val CHANNEL = "meera_standby"

        fun start(context: Context) {
            runCatching {
                val intent = Intent(context, MeeraStandbyService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent)
                else context.startService(intent)
            }
        }

        fun stop(context: Context) {
            runCatching { context.stopService(Intent(context, MeeraStandbyService::class.java)) }
        }
    }
}
