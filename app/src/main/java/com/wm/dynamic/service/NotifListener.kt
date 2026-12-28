package com.wm.dynamic.service

import android.app.KeyguardManager
import android.app.Notification
import android.app.PendingIntent
import android.app.Person
import android.content.ComponentName
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSession
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.service.notification.NotificationListenerService
import android.service.notification.NotificationListenerService.Ranking
import android.service.notification.StatusBarNotification
import androidx.core.graphics.drawable.toBitmap
import androidx.palette.graphics.Palette
import com.wm.dynamic.core.P
import com.wm.dynamic.core.Prefs
import com.wm.dynamic.core.t
import com.wm.dynamic.island.Act
import com.wm.dynamic.island.Controls
import com.wm.dynamic.island.Hub
import com.wm.dynamic.island.Kind
import com.wm.dynamic.island.Otp
import com.wm.dynamic.island.Pri
import java.util.concurrent.Executors

/**
 * يقرأ الإشعارات (الموسيقى، المكالمات، المؤقتات، التحميل، الخرائط، الرسائل)
 * ويحولها لأنشطة في الجزيرة. ما يرسل أي شي برا الجوال.
 */
class NotifListener : NotificationListenerService() {
    private val main = Handler(Looper.getMainLooper())
    private val bg = Executors.newSingleThreadExecutor()

    private var msm: MediaSessionManager? = null
    private val controllers = HashMap<MediaSession.Token, Pair<MediaController, MediaController.Callback>>()
    /** لكل تطبيق موسيقى: متى توقف، وغلافه المصغر ولونه */
    private class ArtCache(var id: Int = -1, var bmp: Bitmap? = null, var color: Int = 0, var bg: Int = 0)
    private val pausedSince = HashMap<String, Long>()
    private val arts = HashMap<String, ArtCache>()
    /** لون شعار كل تطبيق (للفيديو اللي ما له صورة). -1 = يتحسب الحين */
    private val iconBg = HashMap<String, Int>()
    /** مفاتيح الموسيقى المعروضة الحين (media:<الحزمة>) */
    private val mediaKeys = HashSet<String>()

    /** متى بدأ التسجيل (للمسجلات اللي ما ترسل عداد) */
    private val recStart = HashMap<String, Long>()

    /** آخر محتوى انعرض لكل إشعار (بدون الأرقام) عشان التحديثات ما تفتح الجزيرة كل ثانية */
    private val shown = HashMap<String, String>()

    private val mediaTick = Runnable { updateMedia() }

    private val sessionsListener = MediaSessionManager.OnActiveSessionsChangedListener { list -> sessionsChanged(list) }

    override fun onListenerConnected() {
        instance = this
        Prefs.init(this)
        setupMedia()
        try {
            activeNotifications?.forEach { handle(it, initial = true) }
        } catch (_: Exception) {}
    }

    override fun onListenerDisconnected() {
        instance = null
        teardownMedia()
        Hub.removeIf { it.key.startsWith("n:") || it.key.startsWith("nb:") || it.key.startsWith("media") }
        try { requestRebind(ComponentName(this, NotifListener::class.java)) } catch (_: Exception) {}
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        try { handle(sbn, initial = false) } catch (_: Exception) {}
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        try {
            Hub.remove("n:" + sbn.key)
            Hub.remove("nb:" + sbn.key)
            shown.remove(sbn.key)
            recStart.remove(sbn.key)
        } catch (_: Exception) {}
    }

    override fun onDestroy() {
        teardownMedia()
        bg.shutdown()
        if (instance === this) instance = null
        super.onDestroy()
    }

    // ───────────── الإشعارات ─────────────

    private fun importance(sbn: StatusBarNotification): Int = try {
        val r = Ranking()
        if (currentRanking.getRanking(sbn.key, r)) r.importance else 3
    } catch (_: Exception) { 3 }

    private fun pendingExtra(ex: Bundle, key: String): PendingIntent? =
        if (Build.VERSION.SDK_INT >= 33) ex.getParcelable(key, PendingIntent::class.java)
        else @Suppress("DEPRECATION") ex.getParcelable<PendingIntent>(key)

    private fun actionLike(n: Notification, words: List<String>): PendingIntent? =
        n.actions?.firstOrNull { a -> val tt = a.title?.toString() ?: ""; words.any { tt.contains(it, ignoreCase = true) } }?.actionIntent

    private fun largeIcon(n: Notification): Bitmap? = try {
        n.getLargeIcon()?.loadDrawable(this)?.toBitmap(128, 128)
    } catch (_: Exception) { null }

    /** أزرار الإشعار اللي تشتغل بضغطة (بدون كتابة رد) */
    private fun buttons(n: Notification): List<Pair<String, () -> Unit>> =
        n.actions.orEmpty()
            .filter { it.actionIntent != null && it.remoteInputs.isNullOrEmpty() && !it.title.isNullOrBlank() }
            .take(3)
            .map { a -> a.title.toString().trim() to { a.actionIntent.fire(); Unit } }

    private fun handle(sbn: StatusBarNotification, initial: Boolean) {
        val pkg = sbn.packageName
        if (pkg == packageName) return
        val n = sbn.notification ?: return
        val ex = n.extras ?: Bundle()
        val template = ex.getString(Notification.EXTRA_TEMPLATE) ?: ""
        // الموسيقى نقرأها من جلسة الوسائط مباشرة
        if (template.contains("MediaStyle") || ex.containsKey(Notification.EXTRA_MEDIA_SESSION)) return

        val key = "n:" + sbn.key
        val title = (ex.getCharSequence(Notification.EXTRA_TITLE) ?: ex.getCharSequence(Notification.EXTRA_TITLE_BIG))
            ?.toString()?.trim().orEmpty()
        val text = (ex.getCharSequence(Notification.EXTRA_TEXT) ?: ex.getCharSequence(Notification.EXTRA_BIG_TEXT))
            ?.toString()?.trim().orEmpty()
        val app = Apps.label(this, pkg)
        val flags = n.flags
        val ongoing = flags and Notification.FLAG_ONGOING_EVENT != 0 || flags and Notification.FLAG_FOREGROUND_SERVICE != 0
        val blocked = pkg in P.blockedApps.v
        val color = if (n.color != Notification.COLOR_DEFAULT && n.color != 0) n.color or 0xFF000000.toInt() else 0
        val open: () -> Unit = { if (n.contentIntent?.fire() != true) openApp(this, pkg) }
        val chrono = ex.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER)
        val countDown = ex.getBoolean(Notification.EXTRA_CHRONOMETER_COUNT_DOWN)

        // 1) المكالمات
        val isCall = n.category == Notification.CATEGORY_CALL || template.endsWith("CallStyle")
        if (isCall) {
            val answer = pendingExtra(ex, "android.answerIntent") ?: actionLike(n, ANSWER)
            val decline = pendingExtra(ex, "android.declineIntent") ?: actionLike(n, DECLINE)
            val hangUp = pendingExtra(ex, "android.hangUpIntent") ?: actionLike(n, HANGUP)
            val incoming = answer != null && !chrono
            val person: Person? = if (Build.VERSION.SDK_INT >= 33) ex.getParcelable("android.callPerson", Person::class.java)
            else @Suppress("DEPRECATION") ex.getParcelable<Person>("android.callPerson")
            val name = person?.name?.toString()?.takeIf { it.isNotBlank() } ?: title
            val ctl = Controls(
                answer = { Calls.answer(this, answer) },
                decline = { Calls.end(this, decline ?: hangUp) },
                hangUp = { Calls.end(this, hangUp ?: decline) },
                open = open,
            )
            Hub.remove("nb:" + sbn.key)
            Hub.put(Act(key, if (incoming) Kind.CALL_IN else Kind.CALL_ON, if (incoming) Pri.CALL_IN else Pri.CALL_ON,
                title = name, text = text, app = app, pkg = pkg, icon = largeIcon(n),
                chrono = if (!incoming && chrono) n.`when` else 0L, controls = ctl, autoExpand = incoming))
            return
        }

        // 2) مكالمة فايتة: تبقى لين تنمسح من الإشعارات، وفيها أزرار الإشعار (اتصال، رسالة)
        if (isMissed(pkg, n, title, text)) {
            Hub.remove("nb:" + sbn.key)
            if (!blocked) {
                Hub.put(Act(key, Kind.MISSED, Pri.MISSED, title = title.ifEmpty { app },
                    text = text.ifEmpty { t("مكالمة فائتة", "Missed call") }, app = app, pkg = pkg, icon = largeIcon(n),
                    controls = Controls(open = open, actions = buttons(n))))
            }
            return
        }

        // 3) تسجيل الشاشة أو الصوت (مسجل سامسونج يرسل إشعاره كأنه خرائط، فنمسكه قبلها)
        if (ongoing && isRecorder(pkg, title, n)) {
            val clock = listOf(text, title).firstOrNull { TIME.matches(it) }.orEmpty()
            val start = when {
                chrono -> n.`when`
                clock.isNotEmpty() -> 0L // العداد من الإشعار نفسه
                else -> recStart.getOrPut(sbn.key) { System.currentTimeMillis() }
            }
            Hub.put(Act(key, Kind.RECORD, Pri.RECORD, title = if (TIME.matches(title)) app else title.ifEmpty { app },
                text = clock, app = app, pkg = pkg, chrono = start, controls = Controls(open = open, actions = buttons(n))))
            return
        }

        // 4) المنبه: وقت ما يرن يكبر لحاله مع أزراره (إيقاف، غفوة)
        val isClock = pkg in CLOCKS
        if (!chrono && (n.category == Notification.CATEGORY_ALARM || (isClock && (n.channelId ?: "").contains("alarm", ignoreCase = true)))) {
            val ringing = n.fullScreenIntent != null || ongoing
            Hub.put(Act(key, Kind.ALARM, if (ringing) Pri.ALARM_RING else Pri.ALARM, title = title.ifEmpty { t("المنبه", "Alarm") },
                text = text, app = app, pkg = pkg, autoExpand = ringing, controls = Controls(open = open, actions = buttons(n))))
            return
        }

        // 5) الخرائط
        if (n.category == "navigation" && ongoing) {
            Hub.put(Act(key, Kind.NAV, Pri.NAV, title = title, text = text, app = app, pkg = pkg,
                icon = Apps.icon(this, pkg), accent = color, controls = Controls(open = open, actions = buttons(n))))
            return
        }

        // 6) المؤقت والساعة
        if ((chrono && ongoing) || (isClock && ongoing)) {
            Hub.put(Act(key, Kind.TIMER, Pri.TIMER, title = title.ifEmpty { app }, text = text, app = app, pkg = pkg,
                chrono = if (chrono) n.`when` else 0L, countDown = countDown, controls = Controls(open = open, actions = buttons(n))))
            return
        }

        // 6.5) بيانات حية بأرقام (MetricStyle، أندرويد 17): مثل التمرين أو الرحلة
        if (template.contains("MetricStyle")) {
            val ms = metrics(n)
            if (ms.isNotEmpty() && !blocked) {
                Hub.put(Act(key, Kind.METRIC, Pri.METRIC, title = title.ifEmpty { app }, text = text, app = app, pkg = pkg,
                    icon = Apps.icon(this, pkg), accent = color, metrics = ms, controls = Controls(open = open, actions = buttons(n))))
                return
            }
        }

        // 7) التحميل والتقدم
        val max = ex.getInt(Notification.EXTRA_PROGRESS_MAX, 0)
        val prog = ex.getInt(Notification.EXTRA_PROGRESS, 0)
        val indet = ex.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE)
        if ((max > 0 && prog < max) || (indet && ongoing)) {
            if (!blocked) {
                // التحديثات الحية (أندرويد 16): مراحل ونقاط على الشريط + نص قصير (مثل وقت الوصول)
                val live = liveUpdate(ex, max)
                Hub.put(Act(key, Kind.PROGRESS, Pri.PROGRESS, title = title.ifEmpty { app }, text = text, app = app, pkg = pkg,
                    icon = Apps.icon(this, pkg), accent = color, indeterminate = indet || max <= 0,
                    progress = if (max > 0) prog.toFloat() / max else -1f, controls = Controls(open = open, actions = buttons(n)),
                    segments = live.first, points = live.second, chip = ex.getCharSequence(EXTRA_SHORT_TEXT)?.toString()?.trim().orEmpty()))
            }
            return
        }
        Hub.remove(key)

        // 8) التطبيقات اللي تشتغل بالخلفية
        if (ongoing) {
            if (!blocked && pkg !in SYSTEM && importance(sbn) > 1 && (title.isNotEmpty() || text.isNotEmpty())) {
                Hub.put(Act(key, Kind.ONGOING, Pri.ONGOING, title = title.ifEmpty { app }, text = text, app = app, pkg = pkg,
                    icon = Apps.icon(this, pkg), accent = color, controls = Controls(open = open, actions = buttons(n))))
            }
            return
        }

        // 8.5) رمز تحقق: يطلع كبير ومعه زر نسخ (حتى لو الإشعارات العادية مطفية)
        // بس من الرسائل النصية: المحادثات (واتس، تيليجرام) فيها أرقام كثير ما تخصك
        if (!initial && !blocked && P.otp.v && importance(sbn) >= 3 && Otp.isSms(this, pkg)) {
            val code = Otp.find(title + "\n" + text)
            if (code != null) {
                if (shown[sbn.key] == "otp:$code") return
                shown[sbn.key] = "otp:$code"
                val locked = try { getSystemService(KeyguardManager::class.java).isKeyguardLocked } catch (_: Exception) { false }
                val hide = locked && P.notifHideLocked.v
                Hub.remove("nb:" + sbn.key)
                Hub.flash(Act(Otp.KEY, Kind.OTP, Pri.OTP, title = app, text = if (hide) "" else code, app = app, pkg = pkg,
                    icon = Apps.icon(this, pkg), autoExpand = !hide,
                    controls = Controls(open = open, actions = if (hide) emptyList() else listOf(t("نسخ", "Copy") to { Otp.copy(this, code) }))),
                    60_000L)
                return
            }
        }

        // 9) الإشعارات العادية (تطلع شوي وتختفي)
        if (initial || blocked || !P.notif.v) return
        if (flags and Notification.FLAG_GROUP_SUMMARY != 0) return
        if (title.isEmpty() && text.isEmpty()) return
        if (importance(sbn) < 3) return // الإشعارات الصامتة
        if (P.notifSkipOpen.v && pkg == Hub.foregroundPkg) return
        // نفس الإشعار تحدّث (مثل عداد التسجيل أو نسبة): ما نفتح الجزيرة مرة ثانية
        val sig = (title + "\u0001" + text).replace(DIGITS, "")
        val prev = shown[sbn.key]
        if (prev != null && (prev == sig || flags and Notification.FLAG_ONLY_ALERT_ONCE != 0)) return
        if (chrono) return // فيه عداد يمشي = مو رسالة
        shown[sbn.key] = sig

        val locked = try { getSystemService(KeyguardManager::class.java).isKeyguardLocked } catch (_: Exception) { false }
        val hide = locked && P.notifHideLocked.v
        Hub.flash(
            Act("nb:" + sbn.key, Kind.NOTIF, Pri.NOTIF,
                title = if (hide) app else title, text = if (hide) t("إشعار جديد", "New notification") else text,
                app = if (hide) "" else app, pkg = pkg,
                icon = (if (hide) null else largeIcon(n)) ?: Apps.icon(this, pkg),
                accent = color, controls = Controls(open = open)),
            P.notifSec.v.coerceIn(2, 15) * 1000L,
        )
    }

    /** نقرأ مراحل ونقاط ProgressStyle (أندرويد 16). أي شي ناقص = نرجع فاضي ويطلع شريط عادي */
    private fun liveUpdate(ex: android.os.Bundle, max: Int): Pair<List<Pair<Float, Int>>, List<Pair<Float, Int>>> = try {
        val segs = bundles(ex, "android.progressSegments").map { it.getInt("length", 0) to segColor(it) }.filter { it.first > 0 }
        val total = segs.sumOf { it.first }.takeIf { it > 0 } ?: max
        val segments = if (total > 0) segs.map { it.first.toFloat() / total to it.second } else emptyList()
        val points = if (total > 0) bundles(ex, "android.progressPoints")
            .map { (it.getInt("position", -1).toFloat() / total) to segColor(it) }.filter { it.first in 0f..1f } else emptyList()
        segments to points
    } catch (_: Exception) { emptyList<Pair<Float, Int>>() to emptyList() }

    /**
     * أرقام MetricStyle. الكلاس جديد (أندرويد 17) وما نبني عليه، فنقراه بالانعكاس (reflection):
     * لو أي شي ما لقيناه، نرجع فاضي ويطلع الإشعار عادي.
     */
    private fun metrics(n: Notification): List<Pair<String, String>> = try {
        val b = Notification.Builder.recoverBuilder(this, n)
        val style = call(b, "getStyle")
        if (style == null || !style.javaClass.name.endsWith("MetricStyle")) emptyList()
        else (style.javaClass.getMethod("getMetrics").invoke(style) as? List<*>).orEmpty().mapNotNull { m ->
            if (m == null) return@mapNotNull null
            val label = call(m, "getLabel")?.toString().orEmpty()
            val v = call(m, "getValue")
            val value = (v?.let { call(it, "getValue") ?: call(it, "getText") })?.toString().orEmpty()
            val unit = call(m, "getUnit")?.toString().orEmpty()
            if (value.isEmpty()) null else label to (if (unit.isNotEmpty()) "$value $unit" else value)
        }.take(3)
    } catch (_: Throwable) { emptyList() }

    private fun call(o: Any, name: String): Any? = try { o.javaClass.getMethod(name).invoke(o) } catch (_: Throwable) { null }

    @Suppress("DEPRECATION")
    private fun bundles(ex: android.os.Bundle, k: String): List<android.os.Bundle> =
        ex.getParcelableArrayList<android.os.Bundle>(k) ?: emptyList()

    private fun segColor(b: android.os.Bundle): Int = when {
        b.containsKey("colorInt") -> b.getInt("colorInt")
        b.containsKey("color") -> b.getInt("color")
        else -> 0
    }

    private fun isMissed(pkg: String, n: Notification, title: String, text: String): Boolean {
        if (n.category == "missed_call") return true
        if ((n.channelId ?: "").contains("missed", ignoreCase = true)) return true
        val p = pkg.lowercase()
        if (DIALERS.none { p.contains(it) }) return false
        return MISSED_WORDS.any { title.contains(it, ignoreCase = true) || text.contains(it, ignoreCase = true) }
    }

    private fun isRecorder(pkg: String, title: String, n: Notification): Boolean {
        val p = pkg.lowercase()
        if (RECORDERS.any { p.contains(it) }) return true
        if ((n.channelId ?: "").contains("record", ignoreCase = true)) return true
        return REC_WORDS.any { title.contains(it, ignoreCase = true) }
    }

    // ───────────── الموسيقى ─────────────

    private fun setupMedia() {
        try {
            val m = getSystemService(MediaSessionManager::class.java)
            msm = m
            val comp = ComponentName(this, NotifListener::class.java)
            m.addOnActiveSessionsChangedListener(sessionsListener, comp, main)
            sessionsChanged(m.getActiveSessions(comp))
        } catch (_: Exception) {}
    }

    private fun teardownMedia() {
        try { msm?.removeOnActiveSessionsChangedListener(sessionsListener) } catch (_: Exception) {}
        controllers.values.forEach { (c, cb) -> try { c.unregisterCallback(cb) } catch (_: Exception) {} }
        controllers.clear()
        main.removeCallbacks(mediaTick)
    }

    private fun sessionsChanged(list: List<MediaController>?) {
        try { sessionsChangedInner(list) } catch (_: Exception) {}
    }

    private fun sessionsChangedInner(list: List<MediaController>?) {
        val now = list.orEmpty()
        val tokens = now.map { it.sessionToken }.toSet()
        controllers.keys.filter { it !in tokens }.forEach { tk ->
            controllers.remove(tk)?.let { (c, cb) -> try { c.unregisterCallback(cb) } catch (_: Exception) {} }
        }
        now.forEach { c ->
            if (c.sessionToken !in controllers) {
                val cb = object : MediaController.Callback() {
                    override fun onPlaybackStateChanged(state: PlaybackState?) = updateMedia()
                    override fun onMetadataChanged(metadata: MediaMetadata?) = updateMedia()
                    override fun onSessionDestroyed() {
                        controllers.remove(c.sessionToken)?.let { (cc, cb2) -> try { cc.unregisterCallback(cb2) } catch (_: Exception) {} }
                        updateMedia()
                    }
                }
                try { c.registerCallback(cb, main); controllers[c.sessionToken] = c to cb } catch (_: Exception) {}
            }
        }
        updateMedia()
    }

    private fun isPaused(c: MediaController): Boolean = c.playbackState?.state == PlaybackState.STATE_PAUSED

    private fun isPlaying(c: MediaController): Boolean {
        val s = c.playbackState?.state
        return s == PlaybackState.STATE_PLAYING || s == PlaybackState.STATE_BUFFERING
    }

    private fun updateMedia() {
        try { updateMediaInner() } catch (_: Exception) {}
    }

    private fun updateMediaInner() {
        main.removeCallbacks(mediaTick)
        val list = controllers.values.map { it.first }.filter { it.metadata != null && (isPlaying(it) || isPaused(it)) }
        // تطبيق واحد ممكن يكون عنده أكثر من جلسة: ناخذ الشغالة أول
        val byPkg = list.groupBy { it.packageName }.mapValues { (_, cs) -> cs.firstOrNull { isPlaying(it) } ?: cs.first() }
        val nowT = SystemClock.elapsedRealtime()
        val keep = P.mediaKeep.v.coerceIn(0, 300) * 1000L
        var nextCheck = Long.MAX_VALUE
        val alive = HashSet<String>()
        byPkg.forEach { (pkg, c) ->
            val key = "media:$pkg"
            val playing = isPlaying(c)
            // الإيقاف المؤقت: تبقى شوي وبعدها تختفي
            if (playing) pausedSince.remove(pkg) else {
                val since = pausedSince.getOrPut(pkg) { nowT }
                val left = keep - (nowT - since)
                if (left <= 0) return@forEach
                nextCheck = minOf(nextCheck, left + 300)
            }
            val md = c.metadata ?: return@forEach
            alive += key
            Hub.put(mediaAct(key, pkg, c, md, playing))
        }
        pausedSince.keys.retainAll(byPkg.keys)
        arts.keys.retainAll(byPkg.keys)
        (mediaKeys - alive).forEach { Hub.remove(it) }
        mediaKeys.clear(); mediaKeys += alive
        if (nextCheck != Long.MAX_VALUE) main.postDelayed(mediaTick, nextCheck)
    }

    private fun mediaAct(key: String, pkg: String, c: MediaController, md: MediaMetadata, playing: Boolean): Act {
        val title = md.getString(MediaMetadata.METADATA_KEY_TITLE) ?: md.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE) ?: ""
        val artist = md.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: md.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: md.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE) ?: ""
        val art = md.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: md.getBitmap(MediaMetadata.METADATA_KEY_ART)
            ?: md.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)
        val cache = prepareArt(pkg, art, "$title\u0001$artist")

        val st = c.playbackState
        val tc = c.transportControls
        val acts = st?.actions ?: 0L
        val canSeek = acts and PlaybackState.ACTION_SEEK_TO != 0L
        val ctl = Controls(
            playPause = { if (isPlaying(c)) tc.pause() else tc.play() },
            next = { tc.skipToNext() },
            prev = { tc.skipToPrevious() },
            seek = if (canSeek) ({ p: Long -> tc.seekTo(p) }) else null,
            open = { if (c.sessionActivity?.fire() != true) openApp(this, pkg) },
        )
        return Act(
            key, Kind.MEDIA, if (playing) Pri.MEDIA else Pri.MEDIA_PAUSED,
            title = title, text = artist, app = Apps.label(this, pkg), pkg = pkg,
            icon = cache.bmp ?: Apps.icon(this, pkg), accent = if (cache.bmp != null) cache.color else 0,
            bg = if (cache.bmp != null) cache.bg else appColor(pkg),
            playing = playing, position = st?.position ?: 0L,
            duration = md.getLong(MediaMetadata.METADATA_KEY_DURATION).coerceAtLeast(0L),
            posAt = st?.lastPositionUpdateTime ?: 0L,
            speed = (st?.playbackSpeed ?: 1f).let { if (it <= 0f) 1f else it },
            controls = ctl,
        )
    }

    /**
     * نصغّر صورة الغلاف ونطلع لونها: مرة وحدة لكل أغنية/فيديو، ولكل تطبيق لحاله.
     * التطبيقات ترسل الصورة كنسخة جديدة كل مرة، فنعرف إنها نفسها من العنوان وعينة من بكسلاتها
     * (مو من النسخة)، وإلا الحساب يتكرر بدون نهاية واللون ما يوصل.
     */
    private fun prepareArt(pkg: String, art: Bitmap?, name: String): ArtCache {
        val cache = arts.getOrPut(pkg) { ArtCache() }
        if (art == null) { cache.id = -1; cache.bmp = null; cache.color = 0; cache.bg = 0; return cache }
        val id = name.hashCode() * 31 + sample(art)
        if (id == cache.id) return cache
        cache.id = id
        cache.bmp = try {
            val w = art.width.coerceAtLeast(1); val h = art.height.coerceAtLeast(1)
            val s = 160f / maxOf(w, h)
            if (s < 1f) Bitmap.createScaledBitmap(art, (w * s).toInt().coerceAtLeast(1), (h * s).toInt().coerceAtLeast(1), true)
            else art.copy(art.config ?: Bitmap.Config.ARGB_8888, false)
        } catch (_: Exception) { null }
        cache.color = 0; cache.bg = 0
        val src = cache.bmp ?: return cache
        bg.execute {
            var col = 0
            var back = 0
            try {
                val p = Palette.from(src).maximumColorCount(16).generate()
                col = p.getVibrantColor(p.getLightVibrantColor(p.getDominantColor(0)))
                back = bgFrom(p)
            } catch (_: Exception) {}
            main.post { if (cache.id == id) { cache.color = col; cache.bg = back; updateMedia() } }
        }
        return cache
    }

    /** بصمة خفيفة للصورة: مقاسها و16 بكسل منها */
    private fun sample(b: Bitmap): Int {
        var h = b.width * 31 + b.height
        try {
            for (i in 1..4) for (j in 1..4) {
                h = h * 31 + b.getPixel(b.width * i / 5, b.height * j / 5)
            }
        } catch (_: Exception) {}
        return h
    }

    /** لون شعار التطبيق (لو الفيديو ما له صورة). يتحسب مرة وحدة لكل تطبيق */
    private fun appColor(pkg: String): Int {
        iconBg[pkg]?.let { return if (it == -1) 0 else it }
        iconBg[pkg] = -1
        val icon = Apps.icon(this, pkg) ?: return 0
        bg.execute {
            val c = try { bgFrom(Palette.from(icon).maximumColorCount(12).generate()) } catch (_: Exception) { 0 }
            main.post { iconBg[pkg] = c; updateMedia() }
        }
        return 0
    }

    companion object {
        /** لون الخلفية من الصورة: نفضّل اللون الحي (مو الغالب، لأن الغالب بالفيديو غالباً أسود) */
        private fun bgFrom(p: Palette): Int {
            val c = p.vibrantSwatch?.rgb ?: p.darkVibrantSwatch?.rgb ?: p.mutedSwatch?.rgb
                ?: p.dominantSwatch?.rgb ?: return 0
            return deep(c)
        }

        /** نغمّق اللون لدرجة يبان فيها لونه والكتابة البيضاء تنقرى */
        private fun deep(c: Int): Int {
            val hsv = FloatArray(3)
            android.graphics.Color.colorToHSV(c, hsv)
            hsv[1] = (hsv[1] * 1.15f).coerceAtMost(0.85f)
            hsv[2] = hsv[2].coerceIn(0.32f, 0.48f)
            return android.graphics.Color.HSVToColor(hsv)
        }

        @Volatile var instance: NotifListener? = null
        private val ANSWER = listOf("answer", "accept", "رد", "إجابة", "اجابة", "قبول")
        private val DECLINE = listOf("decline", "reject", "رفض")
        private val HANGUP = listOf("hang up", "end call", "إنهاء", "انهاء")
        private val CLOCKS = setOf(
            "com.sec.android.app.clockpackage", "com.google.android.deskclock", "com.android.deskclock",
        )
        /** Notification.EXTRA_SHORT_CRITICAL_TEXT (أندرويد 16) */
        private const val EXTRA_SHORT_TEXT = "android.shortCriticalText"
        private val DIALERS = listOf("dialer", "incallui", "contacts", "telecom", ".phone")
        private val MISSED_WORDS = listOf("فائت", "فايت", "missed", "لم يتم الرد")
        private val RECORDERS = listOf("screenrecord", "screen_record", "smartcapture", "voicenote", "recorder")
        private val REC_WORDS = listOf("تسجيل الشاشة", "مسجل الشاشة", "screen record", "جاري التسجيل", "جارٍ التسجيل", "recording")
        /** عداد مثل 00:12 أو 1:02:33 (بالأرقام العربية أو الإنجليزية) */
        private val TIME = Regex("[0-9\u0660-\u0669]{1,2}(:[0-9\u0660-\u0669]{2}){1,2}")
        private val DIGITS = Regex("[0-9\u0660-\u0669:.,٫%]")
        private val SYSTEM = setOf("android", "com.android.systemui", "com.android.providers.downloads.ui")
    }
}
