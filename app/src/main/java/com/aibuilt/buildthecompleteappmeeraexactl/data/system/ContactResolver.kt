package com.aibuilt.buildthecompleteappmeeraexactl.data.system

import android.content.Context
import android.provider.ContactsContract

/** Finds a contact's phone number by fuzzy name match. */
class ContactResolver(private val context: Context) {

    fun numberFor(name: String): String? {
        val wanted = name.trim().lowercase()
        if (wanted.isEmpty()) return null
        val resolver = context.contentResolver
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )
        runCatching {
            resolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
            )?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME
                )
                val numberIndex = cursor.getColumnIndex(
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                )
                var starts: String? = null
                while (cursor.moveToNext()) {
                    if (nameIndex < 0 || numberIndex < 0) continue
                    val display = cursor.getString(nameIndex)?.lowercase() ?: continue
                    val number = cursor.getString(numberIndex) ?: continue
                    val digits = number.filter { it.isDigit() || it == '+' }
                    if (digits.length < 3) continue
                    if (display == wanted) return digits
                    if (starts == null && display.startsWith(wanted)) starts = digits
                }
                if (starts != null) return starts
            }
        }
        // second pass: contains match
        runCatching {
            resolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                null
            )?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME
                )
                val numberIndex = cursor.getColumnIndex(
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                )
                while (cursor.moveToNext()) {
                    if (nameIndex < 0 || numberIndex < 0) continue
                    val display = cursor.getString(nameIndex)?.lowercase() ?: continue
                    if (display.contains(wanted)) {
                        val digits = (cursor.getString(numberIndex) ?: continue)
                            .filter { it.isDigit() || it == '+' }
                        if (digits.length >= 3) return digits
                    }
                }
            }
        }
        return null
    }
}
