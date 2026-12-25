package com.wm.dynamic.island

import android.icu.util.IslamicCalendar
import android.os.Handler
import android.os.Looper
import com.wm.dynamic.core.P
import com.wm.dynamic.core.Prefs
import com.wm.dynamic.core.t
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/**
 * أوقات الصلاة (اختيارية، `P.prayer`) بتقويم أم القرى: الفجر 18.5°، والعشاء بعد المغرب بـ 90 دقيقة (120 في رمضان).
 * الحساب كله داخل الجوال على المدينة اللي يختارها المستخدم، بدون إذن الموقع.
 * جربناه على جداول أم القرى للرياض: نفس الدقيقة تقريباً (فرق دقيقة بالكثير).
 */
object Prayer {
    data class City(val id: String, val ar: String, val en: String, val lat: Double, val lng: Double)

    val CITIES = listOf(
        City("riyadh", "الرياض", "Riyadh", 24.7136, 46.6753),
        City("jeddah", "جدة", "Jeddah", 21.5433, 39.1728),
        City("makkah", "مكة", "Makkah", 21.3891, 39.8579),
        City("madinah", "المدينة", "Madinah", 24.5247, 39.5692),
        City("dammam", "الدمام", "Dammam", 26.4207, 50.0888),
        City("khobar", "الخبر", "Khobar", 26.2172, 50.1971),
        City("ahsa", "الأحساء", "Al-Ahsa", 25.3833, 49.5864),
        City("qassim", "بريدة", "Buraydah", 26.3592, 43.9818),
        City("taif", "الطائف", "Taif", 21.2703, 40.4158),
        City("tabuk", "تبوك", "Tabuk", 28.3835, 36.5662),
        City("hail", "حائل", "Hail", 27.5114, 41.6900),
        City("abha", "أبها", "Abha", 18.2164, 42.5053),
        City("jazan", "جازان", "Jazan", 16.8892, 42.5511),
        City("najran", "نجران", "Najran", 17.4933, 44.1277),
        City("kharj", "الخرج", "Al-Kharj", 24.1556, 47.3346),
        City("yanbu", "ينبع", "Yanbu", 24.0895, 38.0618),
    )

    fun city(): City = CITIES.firstOrNull { it.id == P.prayerCity.v } ?: CITIES[0]

    /** اسم الصلاة (الظهر يوم الجمعة = الجمعة) */
    fun name(i: Int, friday: Boolean): String = when (i) {
        0 -> t("الفجر", "Fajr")
        1 -> t("الشروق", "Sunrise")
        2 -> if (friday) t("الجمعة", "Jumuah") else t("الظهر", "Dhuhr")
        3 -> t("العصر", "Asr")
        4 -> t("المغرب", "Maghrib")
        else -> t("العشاء", "Isha")
    }

    /** أوقات اليوم بالملي ثانية: الفجر، الشروق، الظهر، العصر، المغرب، العشاء */
    fun times(day: Calendar, c: City = city()): LongArray {
        val y = day.get(Calendar.YEAR); val m = day.get(Calendar.MONTH) + 1; val d = day.get(Calendar.DAY_OF_MONTH)
        val tz = day.timeZone.getOffset(day.timeInMillis) / 3_600_000.0
        val h = hours(y, m, d, c.lat, c.lng, tz)
        val base = (day.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        // أم القرى تقرّب للدقيقة اللي بعدها + دقيقة احتياط (طابقنا فيها جداولهم)
        fun at(hh: Double): Long = base + (ceil(hh * 60.0) + 1).toLong() * 60_000L
        val maghrib = at(h[4])
        val isha = maghrib + (if (ramadan(day)) 120 else 90) * 60_000L
        return longArrayOf(at(h[0]), at(h[1]), at(h[2]), at(h[3]), maghrib, isha)
    }

    private fun ramadan(day: Calendar): Boolean = try {
        val ic = IslamicCalendar()
        ic.calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
        ic.timeInMillis = day.timeInMillis
        ic.get(IslamicCalendar.MONTH) == IslamicCalendar.RAMADAN
    } catch (_: Exception) { false }

    // ───── الحساب الفلكي (نفس طريقة PrayTimes) ─────

    private const val R = Math.PI / 180.0
    private fun fix(a: Double, b: Double) = a - b * floor(a / b)

    private fun sun(jd: Double): DoubleArray {
        val dd = jd - 2451545.0
        val g = fix(357.529 + 0.98560028 * dd, 360.0)
        val q = fix(280.459 + 0.98564736 * dd, 360.0)
        val l = fix(q + 1.915 * sin(g * R) + 0.020 * sin(2 * g * R), 360.0)
        val e = 23.439 - 0.00000036 * dd
        val ra = atan2(cos(e * R) * sin(l * R), cos(l * R)) / R / 15.0
        val eqt = q / 15.0 - fix(ra, 24.0)
        val decl = asin(sin(e * R) * sin(l * R)) / R
        return doubleArrayOf(decl, eqt)
    }

    private fun julian(y0: Int, m0: Int, d: Int): Double {
        var y = y0; var m = m0
        if (m <= 2) { y -= 1; m += 12 }
        val a = y / 100; val b = 2 - a + a / 4
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + d + b - 1524.5
    }

    private fun hours(y: Int, m: Int, d: Int, lat: Double, lng: Double, tz: Double): DoubleArray {
        val jd = julian(y, m, d) - lng / (15.0 * 24.0)
        fun mid(t: Double) = fix(12 - sun(jd + t)[1], 24.0)
        fun angle(a: Double, t: Double, ccw: Boolean): Double {
            val decl = sun(jd + t)[0]
            val v = (-sin(a * R) - sin(decl * R) * sin(lat * R)) / (cos(decl * R) * cos(lat * R))
            val h = acos(v.coerceIn(-1.0, 1.0)) / R / 15.0
            return if (ccw) mid(t) - h else mid(t) + h
        }
        fun asr(t: Double): Double {
            val decl = sun(jd + t)[0]
            val a = -atan(1.0 / (1.0 + tan(kotlin.math.abs(lat - decl) * R))) / R
            return angle(a, t, false)
        }
        var tt = doubleArrayOf(5.0, 6.0, 12.0, 13.0, 18.0)
        repeat(2) {
            val p = tt.map { it / 24.0 }
            tt = doubleArrayOf(angle(18.5, p[0], true), angle(0.833, p[1], true), mid(p[2]), asr(p[3]), angle(0.833, p[4], false))
        }
        return tt.map { it + tz - lng / 15.0 }.toDoubleArray()
    }

    // ───── الجزيرة ─────

    const val KEY_SOON = "prayer"
    const val KEY_NOW = "prayer_now"
    private val main = Handler(Looper.getMainLooper())
    private var scope: CoroutineScope? = null
    private var watch: Job? = null
    private var announced = 0L
    private val tick = Runnable { update() }

    fun start() {
        if (scope != null) return
        scope = CoroutineScope(SupervisorJob() + Dispatchers.Main).also { sc ->
            // أي تغيير بالإعدادات (تشغيل، المدينة، المدة) = نحسب من جديد
            watch = sc.launch { Prefs.rev.collectLatest { update() } }
        }
    }

    fun stop() {
        watch?.cancel(); scope = null; watch = null
        main.removeCallbacks(tick)
        Hub.remove(KEY_SOON); Hub.remove(KEY_NOW)
    }

    /** الصلاة الجاية (بدون الشروق): رقمها ووقتها */
    fun next(now: Long): Pair<Int, Long> {
        val today = Calendar.getInstance()
        val ts = times(today)
        for (i in intArrayOf(0, 2, 3, 4, 5)) if (ts[i] > now) return i to ts[i]
        val tomorrow = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
        return 0 to times(tomorrow)[0]
    }

    private fun update() {
        main.removeCallbacks(tick)
        if (!P.prayer.v) { Hub.remove(KEY_SOON); Hub.remove(KEY_NOW); return }
        val now = System.currentTimeMillis()
        val friday = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
        val (i, at) = next(now)
        val lead = P.prayerLead.v.coerceIn(5, 60) * 60_000L
        val left = at - now

        // دخل الوقت قبل شوي (لين دقيقتين): تنبيه كبير مرة وحدة
        val ts = times(Calendar.getInstance())
        val just = intArrayOf(0, 2, 3, 4, 5).firstOrNull { now - ts[it] in 0..120_000L }
        if (just != null && announced != ts[just]) {
            announced = ts[just]
            Hub.remove(KEY_SOON)
            Hub.flash(Act(KEY_NOW, Kind.PRAYER, Pri.PRAYER_NOW, title = t("حان وقت صلاة ${name(just, friday)}", "Time for ${name(just, friday)}"),
                text = city().let { t(it.ar, it.en) }, level = just, autoExpand = true, chrono = ts[just]), 60_000L)
        }

        if (left in 1..lead) {
            Hub.put(Act(KEY_SOON, Kind.PRAYER, Pri.PRAYER, title = name(i, friday), text = city().let { t(it.ar, it.en) },
                level = i, chrono = at, countDown = true))
            main.postDelayed(tick, 30_000L)
        } else {
            Hub.remove(KEY_SOON)
            // ننام لين يبدأ وقت التنبيه (بالكثير 30 دقيقة، عشان لو تغير الوقت أو المنطقة)
            main.postDelayed(tick, (left - lead).coerceIn(30_000L, 30 * 60_000L))
        }
    }
}
