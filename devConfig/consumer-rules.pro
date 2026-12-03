# DevConfig calls the ad libraries' SharePreferenceUtils.setIsOrganic via reflection
# (no compile-time dependency). Keep these names in the host app when it is minified.
-keep class com.ads.nkh.util.SharePreferenceUtils {
    public static void setIsOrganic(android.content.Context, boolean);
}
-keep class com.ads.module.util.SharePreferenceUtils {
    public static void setIsOrganic(android.content.Context, boolean);
}
-dontwarn com.ads.nkh.util.SharePreferenceUtils
-dontwarn com.ads.module.util.SharePreferenceUtils
