package com.example.core

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"

private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

@Volatile
internal var appCheckSourceLabel: String = "مقداردهی‌نشده"
    private set

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            checkNotNull(FirebaseApp.initializeApp(context)) {
                "Firebase default app could not be initialized. Check google-services.json."
            }
        }

        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = FirebaseApp.getInstance().persistenceKey
                val prefs = context.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                // Must use commit() synchronously before DebugAppCheckProviderFactory reads it.
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                Log.d(TAG, "App Check debug secret configured successfully.")
            } else {
                Log.w(TAG, "No debug token found in Intent extra.")
            }

            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            appCheckSourceLabel = "DebugAppCheckProviderFactory"
            Log.d(TAG, "DebugAppCheckProviderFactory installed.")
        } else {
            val overrideSiteKey = BuildConfig.RECAPTCHA_SITE_KEY.trim()
            val (siteKey, sourceLabel) = if (overrideSiteKey.isNotEmpty()) {
                overrideSiteKey to "BuildConfig.RECAPTCHA_SITE_KEY (...${overrideSiteKey.takeLast(6)})"
            } else {
                val resId = context.resources.getIdentifier(
                    RECAPTCHA_SITE_KEY_RES,
                    "string",
                    context.packageName
                )
                check(resId != 0) {
                    "recaptcha_site_key resource not found. Check firebase_applet_config.xml."
                }
                val resourceSiteKey = context.getString(resId).trim()
                check(resourceSiteKey.isNotEmpty()) {
                    "recaptcha_site_key resource is blank. Check firebase_applet_config.xml."
                }
                resourceSiteKey to "firebase_applet_config.xml (...${resourceSiteKey.takeLast(6)})"
            }

            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                RecaptchaAppCheckProviderFactory.getInstance(siteKey)
            )
            appCheckSourceLabel = sourceLabel
            Log.i(TAG, "RECAPTCHA_APP_CHECK_PROVIDER_INSTALLED source=$sourceLabel")
        }
    } catch (e: Exception) {
        appCheckSourceLabel = "خطای راه‌اندازی: ${e.javaClass.simpleName}"
        Log.e(TAG, "APPCHECK_INIT_FAILED: exceptionType=${e.javaClass.simpleName}")
    }
}
