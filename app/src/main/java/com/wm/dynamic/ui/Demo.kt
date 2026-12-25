package com.wm.dynamic.ui

import android.content.Context
import android.os.BatteryManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import com.wm.dynamic.core.Accents
import com.wm.dynamic.core.t
import com.wm.dynamic.island.Act
import com.wm.dynamic.island.Controls
import com.wm.dynamic.island.Hub
import com.wm.dynamic.island.Kind
import com.wm.dynamic.island.Otp
import com.wm.dynamic.island.Prayer
import com.wm.dynamic.island.Pri

/** أحداث تجريبية عشان تشوف شكل الجزيرة بدون ما تنتظر شي حقيقي */
object Demo {
    private const val PRI = Pri.CALL_IN + 5

    fun music() {
        var playing = true
        fun act(): Act = Act(
            "demo_media", Kind.MEDIA, PRI, title = t("أغنية تجريبية", "Demo song"), text = "Dynamic WM",
            app = t("تجربة", "Demo"), accent = Accents.current, playing = playing,
            position = 42_000, duration = 214_000, posAt = SystemClock.elapsedRealtime(),
            controls = Controls(
                playPause = { playing = !playing; Hub.flash(act(), 15_000) },
                next = {}, prev = {}, seek = {},
            ),
        )
        Hub.flash(act(), 15_000)
    }

    fun call() {
        val name = t("متصل تجريبي", "Demo caller")
        Hub.flash(Act(
            "demo_call", Kind.CALL_IN, PRI, title = name, app = t("تجربة", "Demo"), autoExpand = true,
            controls = Controls(
                answer = {
                    Hub.flash(Act("demo_call", Kind.CALL_ON, PRI, title = name, chrono = System.currentTimeMillis(),
                        controls = Controls(hangUp = { Hub.remove("demo_call") })), 15_000)
                },
                decline = { Hub.remove("demo_call") },
            ),
        ), 15_000)
    }

    fun timer() {
        Hub.flash(Act("demo_timer", Kind.TIMER, PRI, title = t("مؤقت الشاي", "Tea timer"),
            chrono = System.currentTimeMillis() + 5 * 60_000, countDown = true), 12_000)
    }

    fun charge(ctx: Context) {
        val lv = try {
            ctx.getSystemService(BatteryManager::class.java).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        } catch (_: Exception) { 80 }
        Hub.flash(Act("demo_charge", Kind.CHARGE, PRI, title = t("جاري الشحن", "Charging"), text = "$lv%",
            level = lv, accent = Accents.GREEN, chip = t("يكتمل بعد 1س 10د", "Full in 1h 10m"), autoExpand = true), 4_500)
    }

    fun otp(ctx: Context) {
        Hub.flash(Act(Otp.KEY, Kind.OTP, PRI, title = t("البنك", "Bank"), text = "482913", autoExpand = true,
            controls = Controls(actions = listOf(t("نسخ", "Copy") to { Otp.copy(ctx, "482913") }))), 20_000)
    }

    fun prayer() {
        Hub.flash(Act("demo_prayer", Kind.PRAYER, PRI, title = Prayer.name(3, false), text = Prayer.city().let { t(it.ar, it.en) },
            level = 3, chrono = System.currentTimeMillis() + 12 * 60_000L, countDown = true, autoExpand = true), 8_000)
    }

    fun assist() {
        Hub.flash(Act("demo_assist", Kind.ASSIST, PRI, title = t("المساعد يسمعك", "Assistant is listening"),
            text = t("تكلم الحين", "Go ahead"), accent = Accents.PURPLE), 5_000)
    }

    fun download() {
        Hub.flash(Act("demo_dl", Kind.PROGRESS, PRI, title = t("تحميل ملف", "Downloading"), text = "video.mp4",
            app = t("تجربة", "Demo"), progress = 0.62f), 8_000)
    }

    fun notif() {
        Hub.flash(Act("demo_notif", Kind.NOTIF, PRI, title = "Dynamic WM",
            text = t("هذا إشعار تجريبي، كذا بتطلع رسايلك.", "This is a demo notification."),
            app = t("تجربة", "Demo")), 5_000)
    }

    fun bluetooth() {
        Hub.flash(Act("demo_bt", Kind.BT, PRI, title = "Galaxy Buds", text = t("متصل", "Connected"),
            accent = Accents.BLUE), 3_000)
    }

    /** 3 أنشطة بنفس الوقت عشان تجرب الدوائر والتبديل (20 ثانية) */
    fun multi() {
        val now = SystemClock.elapsedRealtime()
        Hub.put(Act("demo_m1", Kind.MEDIA, Pri.MEDIA, title = t("أغنية تجريبية", "Demo song"), text = "Dynamic WM",
            app = "Music", accent = Accents.current, playing = true, position = 30_000, duration = 200_000, posAt = now,
            controls = Controls(playPause = {}, next = {}, prev = {})))
        Hub.put(Act("demo_m2", Kind.TIMER, Pri.TIMER, title = t("مؤقت", "Timer"), app = t("الساعة", "Clock"),
            chrono = System.currentTimeMillis() + 3 * 60_000, countDown = true))
        Hub.put(Act("demo_m3", Kind.PROGRESS, Pri.PROGRESS, title = t("تحميل ملف", "Downloading"), text = "video.mp4",
            app = t("تجربة", "Demo"), progress = 0.4f))
        Handler(Looper.getMainLooper()).postDelayed({
            Hub.remove("demo_m1"); Hub.remove("demo_m2"); Hub.remove("demo_m3")
        }, 20_000)
    }
}
