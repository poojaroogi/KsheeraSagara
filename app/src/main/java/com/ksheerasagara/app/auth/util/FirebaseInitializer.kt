package com.ksheerasagara.app.auth.util

import android.content.Context

object FirebaseInitializer {
    fun apiKey(context: Context): String? {
        val resources = context.resources
        val packageName = context.packageName
        fun res(name: String): String? {
            val id = resources.getIdentifier(name, "string", packageName)
            return if (id == 0) null else resources.getString(id).takeIf { it.isNotBlank() }
        }
        return res("google_api_key")?.takeUnless { it == "REPLACE_WITH_FIREBASE_API_KEY" }
    }
}
