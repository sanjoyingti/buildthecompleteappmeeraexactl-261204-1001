package com.aibuilt.buildthecompleteappmeeraexactl.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import com.aibuilt.buildthecompleteappmeeraexactl.MeeraApp

class MeeraReplyService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val text = intent?.getStringExtra("text").orEmpty()
        if (text.isNotBlank()) runCatching { MeeraApp.container?.speaker?.speak(text) }
        stopSelf()
        return START_NOT_STICKY
    }
}
