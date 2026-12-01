package com.itg.devconfig.utils

import android.content.Context

/**
 * Reads/writes the "is organic" flag directly in the ad libraries' SharedPreferences,
 * so DevConfig does not depend on any ad library.
 *
 * Both libraries store the flag under the same key, in different prefs files:
 * - NKH-Studio / NKH-NextGen (com.ads.nkh)  -> "nkh_ad_pref"
 * - ERain-Studio (com.ads.module)           -> "e_rain_ad_pref"
 *
 * Note: NKH-Studio 7.x and NKH-NextGen cache the value in memory after the first read,
 * so a direct write only takes effect after the app process restarts.
 */
internal object OrganicPrefs {

    private const val KEY_IS_ORGANIC = "KEY_IS_ORGANIC"
    private const val DEFAULT_IS_ORGANIC = false

    private val PREF_NAMES = listOf(
        "nkh_ad_pref",
        "e_rain_ad_pref"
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
        for (name in PREF_NAMES) {
            app.getSharedPreferences(name, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_IS_ORGANIC, isOrganic)
                .commit()
        }
    }
}
