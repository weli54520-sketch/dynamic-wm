package com.wm.dynamic.island

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.PersistableBundle
import com.wm.dynamic.core.t

/**
 * صائد رموز التحقق: لو الإشعار فيه كلمة مثل "رمز" أو "OTP" ومعه رقم من 4 لين 8 خانات،
 * نطلعه كبير في الجزيرة ومعه زر نسخ. كل شي داخل الجوال، ما نحفظ الرمز.
 */
object Otp {
    const val KEY = "otp"

    /**
     * بس من الرسائل النصية (SMS). وعبارات تجي في رسائل الرموز بس، مو كلمة "رمز" أو "كود" لحالها،
     * عشان رسائل الناس العادية ما تنلقط.
     */
    private val WORDS = Regex(
        "رمز (ال)?(تحقق|تفعيل|دخول|مرور|تأكيد|عملية)|كود (ال)?(تحقق|تفعيل|دخول)|" +
            "رمزك|كلمة (ال)?مرور (لمرة واحدة|مؤقتة|المؤقتة)|الرقم السري المؤقت|لا ?تشارك|لا ?تعطي|صالح لمدة|" +
            "\\bOTP\\b|verification code|security code|login code|confirmation code|authentication code|one[- ]time (pass|code)|" +
            "passcode|your code is|is your .{0,20}code|do not share|don'?t share",
        RegexOption.IGNORE_CASE,
    )

    /** تطبيقات الرسائل النصية المعروفة (وفوقها تطبيق الرسائل الافتراضي بالجوال) */
    private val SMS_APPS = setOf(
        "com.samsung.android.messaging", "com.google.android.apps.messaging", "com.android.mms", "com.android.messaging",
    )

    fun isSms(ctx: Context, pkg: String): Boolean {
        if (pkg in SMS_APPS) return true
        val def = try { android.provider.Telephony.Sms.getDefaultSmsPackage(ctx) } catch (_: Exception) { null }
        return pkg == def
    }
    /** 4 لين 8 أرقام، أو 3+3 مفصولة بشرطة أو مسافة (123-456) */
    private val CODE = Regex("(?<![\\d.,])(\\d{3}[- ]\\d{3}|\\d{4,8})(?![\\d.,])")
    /** مبالغ وتواريخ: ما نحسبها رموز */
    private val MONEY = Regex("ريال|ر\\.س|SAR|SR|USD|\\$|٪|%|مبلغ|amount", RegexOption.IGNORE_CASE)

    /** نحول الأرقام العربية (٠١٢) لإنجليزية عشان البحث */
    private fun latin(s: String): String = buildString(s.length) {
        for (ch in s) append(
            when (ch) {
                in '\u0660'..'\u0669' -> '0' + (ch - '\u0660')
                in '\u06F0'..'\u06F9' -> '0' + (ch - '\u06F0')
                else -> ch
            },
        )
    }

    fun find(text: String): String? {
        val s = latin(text)
        if (!WORDS.containsMatchIn(s)) return null
        for (m in CODE.findAll(s)) {
            // الكلام اللي حول الرقم: لو فيه "ريال" أو "%" = مبلغ، نتخطاه
            val around = s.substring((m.range.first - 8).coerceAtLeast(0), (m.range.last + 9).coerceAtMost(s.length))
            if (MONEY.containsMatchIn(around)) continue
            return m.value.replace(Regex("[- ]"), "")
        }
        return null
    }

    fun copy(ctx: Context, code: String) {
        try {
            val cm = ctx.getSystemService(ClipboardManager::class.java)
            val clip = ClipData.newPlainText("OTP", code)
            // أندرويد 13+: ما يعرض الرمز في معاينة الحافظة
            if (Build.VERSION.SDK_INT >= 33) {
                clip.description.extras = PersistableBundle().apply { putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true) }
            }
            cm.setPrimaryClip(clip)
        } catch (_: Exception) {}
        Hub.remove(KEY)
        Hub.flash(Act("otp_ok", Kind.OTP, Pri.OTP, title = t("تم النسخ", "Copied"), text = code, level = 1), 1800)
    }
}
