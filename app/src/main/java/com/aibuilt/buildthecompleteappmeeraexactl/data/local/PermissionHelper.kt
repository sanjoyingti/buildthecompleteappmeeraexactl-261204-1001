package com.aibuilt.buildthecompleteappmeeraexactl.data.local

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

class PermissionHelper(private val context: Context) {

    fun has(permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    val hasMic: Boolean
        get() = has(android.Manifest.permission.RECORD_AUDIO)

    val hasContacts: Boolean
        get() = has(android.Manifest.permission.READ_CONTACTS)

    val hasCall: Boolean
        get() = has(android.Manifest.permission.CALL_PHONE)

    val hasWriteSettings: Boolean
        get() = Build.VERSION.SDK_INT < Build.VERSION_CODES.M ||
            android.provider.Settings.System.canWrite(context)
}
