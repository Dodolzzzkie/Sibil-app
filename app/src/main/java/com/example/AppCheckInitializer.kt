package com.example

import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

private const val TAG = "AppCheckInit"

private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"

fun configureAppCheck(context: Context, intent: Intent?) {
  try {
    ensureFirebaseInitialized(context)
    val app = FirebaseApp.getInstance()

    val intentDebugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)?.trim()
    val buildConfigDebugToken = BuildConfig.APP_CHECK_DEBUG_TOKEN.trim()
    val debugToken = when {
      !intentDebugToken.isNullOrEmpty() -> intentDebugToken
      buildConfigDebugToken.isNotEmpty() -> buildConfigDebugToken
      else -> null
    }

    if (!debugToken.isNullOrEmpty()) {
      context.getSharedPreferences(
        "$DEBUG_STORE_PREFIX${app.persistenceKey}",
        Context.MODE_PRIVATE
      ).edit()
        .putString(DEBUG_SECRET_KEY, debugToken)
        .commit()
      Log.d(TAG, "App Check debug secret configured successfully.")
    } else {
      Log.w(TAG, "No App Check debug token found in Intent extra or BuildConfig.")
    }

    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
      DebugAppCheckProviderFactory.getInstance()
    )
    Log.d(TAG, "DebugAppCheckProviderFactory installed.")
  } catch (e: Exception) {
    Log.e(TAG, "Failed to initialize Firebase App Check", e)
  }
}
