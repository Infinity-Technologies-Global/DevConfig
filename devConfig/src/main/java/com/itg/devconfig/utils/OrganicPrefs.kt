package com.itg.devconfig.utils

import android.content.Context

/**
 * Reads/writes the "is organic" flag without a compile-time dependency on any ad library.
 *
 * Both libraries store the flag under the same key, in different prefs files:
 * - NKH-Studio / NKH-NextGen (com.ads.nkh)  -> "nkh_ad_pref"
 * - ERain-Studio (com.ads.module)           -> "e_rain_ad_pref"
 *
 * Writing:
 * 1. If an ad library is on the classpath, its own `SharePreferenceUtils.setIsOrganic` is
 *    called via reflection, so its in-memory cache (NKH-Studio 7.x / NKH-NextGen) is updated
 *    together with the prefs file and the change applies without restarting the app.
 * 2. The flag is also written directly into both prefs files as a fallback
 *    (library missing, renamed or obfuscated).
 */
internal object OrganicPrefs {

    private const val KEY_IS_ORGANIC = "KEY_IS_ORGANIC"
    private const val DEFAULT_IS_ORGANIC = false

    private val PREF_NAMES = listOf(
        "nkh_ad_pref",
        "e_rain_ad_pref"
    )

    private val LIB_PREF_UTILS_CLASSES = listOf(
        "com.ads.nkh.util.SharePreferenceUtils",
        "com.ads.module.util.SharePreferenceUtils"
    )

    fun isOrganic(context: Context): Boolean {
        val app = context.applicationContext
        for (name in PREF_NAMES) {
            val prefs = app.getSharedPreferences(name, Context.MODE_PRIVATE)
            if (prefs.contains(KEY_IS_ORGANIC)) {
                return prefs.getBoolean(KEY_IS_ORGANIC, DEFAULT_IS_ORGANIC)
            }
        }
        return DEFAULT_IS_ORGANIC
    }

    fun setOrganic(context: Context, isOrganic: Boolean) {
        val app = context.applicationContext
        LIB_PREF_UTILS_CLASSES.forEach { className ->
            invokeLibSetIsOrganic(className, app, isOrganic)
        }
        for (name in PREF_NAMES) {
            app.getSharedPreferences(name, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_IS_ORGANIC, isOrganic)
                .commit()
        }
    }

    private fun invokeLibSetIsOrganic(className: String, context: Context, isOrganic: Boolean) {
        try {
            Class.forName(className)
                .getMethod(
                    "setIsOrganic",
                    Context::class.java,
                    Boolean::class.javaPrimitiveType
                )
                .invoke(null, context, isOrganic)
        } catch (_: Throwable) {
            // Library not present, renamed or obfuscated: fall back to the direct prefs write.
        }
    }
}
