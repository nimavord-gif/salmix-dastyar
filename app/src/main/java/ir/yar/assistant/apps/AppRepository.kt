package ir.yar.assistant.apps

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import ir.yar.assistant.matcher.PersianTextNormalizer

data class LaunchableApp(
    val packageName: String,
    val label: String,
    val icon: Drawable?,
    val aliases: List<String>
)

class AppRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("yar_custom_aliases", Context.MODE_PRIVATE)

    /**
     * Built-in Persian & colloquial aliases for common apps on Iranian phones.
     * Keys are package-name substrings or exact package names.
     */
    private val defaultAliasMap: Map<String, List<String>> = mapOf(
        "com.whatsapp" to listOf("واتساپ", "واتس اپ", "وتساپ", "وسپ"),
        "org.telegram" to listOf("تلگرام", "تلگرم", "تله گرام"),
        "ir.resaneh1.iptv" to listOf("روبیکا", "روبی کا"),
        "ir.eitaa" to listOf("ایتا", "ای تا"),
        "ir.nasim" to listOf("بله", "پیام رسان بله"),
        "ir.medu.shad" to listOf("شاد", "برنامه شاد"),
        "cab.snapp" to listOf("اسنپ", "تاکسی", "آژانس", "ماشین"),
        "taxi.tap30" to listOf("تپسی", "تبسی", "تاکسی"),
        "com.google.android.youtube" to listOf("یوتیوب", "یوتوب", "ویدیو"),
        "com.instagram.android" to listOf("اینستا", "اینستاگرام", "انستا"),
        "com.android.chrome" to listOf("کروم", "اینترنت", "مرورگر", "گوگل"),
        "com.google.android.googlequicksearchbox" to listOf("گوگل", "جستجو"),
        "com.android.settings" to listOf("تنظیمات", "ستینگ"),
        "com.android.camera" to listOf("دوربین", "عکس گرفتن"),
        "sec.android.app.camera" to listOf("دوربین", "عکس گرفتن"),
        "gallery" to listOf("گالری", "عکسا", "عکس ها", "تصاویر", "آلبوم"),
        "photos" to listOf("گالری", "عکسا", "عکس ها", "تصاویر"),
        "dialer" to listOf("تلفن", "شماره", "زنگ", "تماس", "شماره گیر"),
        "contacts" to listOf("مخاطبین", "شماره ها", "دفترچه تلفن"),
        "messaging" to listOf("پیامک", "پیام ها", "اس ام اس", "پیام"),
        "mms" to listOf("پیامک", "پیام ها", "اس ام اس", "پیام"),
        "clock" to listOf("ساعت", "آلارم", "زنگ ساعت"),
        "calculator" to listOf("ماشین حساب", "حساب"),
        "calendar" to listOf("تقویم", "تاریخ")
    )

    fun loadLaunchableApps(): List<LaunchableApp> {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = pm.queryIntentActivities(mainIntent, PackageManager.MATCH_ALL)

        return resolveInfos
            .filter { it.activityInfo.packageName != context.packageName }
            .distinctBy { it.activityInfo.packageName }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val label = info.loadLabel(pm).toString()
                val icon = runCatching { info.loadIcon(pm) }.getOrNull()
                val aliases = buildAliasesFor(pkg, label)
                LaunchableApp(
                    packageName = pkg,
                    label = label,
                    icon = icon,
                    aliases = aliases
                )
            }
            .sortedBy { it.label }
    }

    fun getCustomAliases(packageName: String): List<String> {
        val raw = prefs.getString(packageName, "").orEmpty()
        return raw.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }

    fun saveCustomAliases(packageName: String, aliases: List<String>) {
        val cleaned = aliases.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        prefs.edit().putString(packageName, cleaned.joinToString(",")).apply()
    }

    fun launchApp(packageName: String): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        return true
    }

    private fun buildAliasesFor(packageName: String, label: String): List<String> {
        val result = mutableListOf(label)
        val pkgLower = packageName.lowercase()
        defaultAliasMap.forEach { (key, words) ->
            if (pkgLower.contains(key)) {
                result.addAll(words)
            }
        }
        result.addAll(getCustomAliases(packageName))
        return result
            .map { PersianTextNormalizer.normalize(it) }
            .filter { it.isNotEmpty() }
            .distinct()
    }
}
