package com.wm.dynamic.island

import android.graphics.Bitmap
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.style.TextAlign
import kotlin.math.cos
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PhoneMissed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.platform.LocalContext
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Rect
import android.graphics.Shader
import android.os.Build
import android.os.SystemClock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wm.dynamic.core.Accents
import com.wm.dynamic.core.MediaVol
import com.wm.dynamic.core.P
import com.wm.dynamic.core.Prefs
import com.wm.dynamic.core.Saver
import com.wm.dynamic.core.isAr
import com.wm.dynamic.core.t
import com.wm.dynamic.ui.Plex
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/** يخلي الأجزاء تتحدث لما تتغير الإعدادات */
private val PrefRev = compositionLocalOf { 0 }

/** توفير البطارية شغال: الموجة تثبت، الغلاف ما يدور، والتحديثات أقل */
private val LocalSaver = compositionLocalOf { false }

/** نفس اللون بس أغمق */
private fun Color.dim(f: Float) = Color(red * f, green * f, blue * f, alpha)

private data class Face(val mode: Int, val key: String)

private val Gray = Color(0xFFA1A1AA)

private fun ts(size: Float, weight: FontWeight = FontWeight.Normal, color: Color = Color.White) =
    TextStyle(fontFamily = Plex, fontSize = size.sp, fontWeight = weight, color = color)

/** وش تبي الجزيرة من النوافذ: ارتفاع نافذة الرسم (px) ومكان اللمس (px) */
data class IslandReq(val drawH: Int, val touch: Rect?, val watchOutside: Boolean, val idle: Boolean = false)

/** أرقام النابض حسب نمط الحركة */
private fun springOf(motion: String): Pair<Float, Float> = when (motion) {
    "smooth" -> 1f to 210f
    "fast" -> 0.84f to 650f
    else -> 0.72f to 280f // iOS: ارتداد خفيف
}

/**
 * الجزيرة كلها.
 * النافذة ما يتغير مقاسها أبداً وقت الحركة (هذا سبب الاهتزاز القديم).
 * الشكل يترسم بالقلم (Canvas) بأرقام متحركة بنابض واحد: العرض، الطول، المكان، الزوايا.
 * المحتوى فوقه بمقاس الشكل نفسه، ويطلع بعد ما يتمدد الشكل.
 */
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun IslandView(st: IslandState, fullH: Int, onReq: (IslandReq) -> Unit) {
    val rev by Prefs.rev.collectAsState()
    val all by Hub.list.collectAsState()
    val saverRaw by Saver.on.collectAsState()
    val saver = saverRaw && P.autoSaver.v
    val g = st.geo
    val dens = LocalDensity.current
    val d = dens.density
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    // ملء الشاشة (فيديو، ألعاب): نخفيها، إلا المكالمة الواردة
    val acts0 = if (st.fullscreen && P.hideFullscreen.v) all.filter {
        it.kind == Kind.CALL_IN || it.kind == Kind.CONTROLS || (it.kind == Kind.ALARM && it.autoExpand)
    } else all
    // الحيوان الصغير: يطلع بس لما ما فيه أي شي ثاني (ما يصير دائرة جانبية)
    val petOn = P.pet.v && acts0.isEmpty() && !st.fullscreen && SystemClock.uptimeMillis() >= Pet.hideUntil
    val acts = if (petOn) listOf(PET_ACT) else acts0
    // أي نشاط جديد يصحّي الحيوان
    val sig = all.joinToString(",") { it.key }
    LaunchedEffect(sig) { if (sig.isNotEmpty()) Pet.poke() }
    LaunchedEffect(Pet.hideUntil) {
        val left = Pet.hideUntil - SystemClock.uptimeMillis()
        if (left > 0) { delay(left); Pet.hideUntil = 0L }
    }

    // نحفظ آخر نسخة من كل نشاط عشان حركة الرجوع تلقى شي ترسمه
    val latest = remember { HashMap<String, Act>() }
    all.forEach { latest[it.key] = it }

    // بالعرض: كبسولة صغيرة (مثل iOS 27)، إلا لو المستخدم طفاها
    val off = rev < 0 || !st.screenOn || !P.enabled.v || (g.landscape && !P.landMini.v)
    // الأحداث المؤقتة والمكالمات تغطي على أي شي. غير كذا: اللي اختاره المستخدم، أو الأهم
    val first = if (off) null else acts.firstOrNull()
    val picked = if (off) null else acts.firstOrNull { it.key == st.selected }
    val top = if (first != null && (first.until > 0 || first.priority >= Pri.CALL_ON)) first else picked ?: first
    val maxActs = P.maxActs.v.coerceIn(1, 3)
    val others = if (off || top == null) emptyList()
    else acts.filter { it.key != top.key && it.kind != Kind.PREVIEW }.take(maxActs - 1)
    val picks = if (off) emptyList() else acts.filter { it.until == 0L && it.kind != Kind.PREVIEW }
    val keepIdle = P.idle.v == "pill"
    val appear = P.appear.v
    val black = P.style.v != "glass"

    // بالعرض ما تكبر لحالها إلا للمكالمة والمنبه (عشان ما تغطي على اللي تشوفه)
    // الشاشة الداخلية للفولد شبه مربعة: ما نحسبها "بالعرض" إلا لو العرض أكبر بوضوح
    val wideLand = g.landscape && g.wDp > g.hDp * 1.3f
    val autoExp = top != null && (
        if (wideLand) top.kind == Kind.CALL_IN || (top.kind == Kind.ALARM && top.autoExpand)
        else top.autoExpand || top.kind == Kind.NOTIF || top.kind == Kind.GREETING || top.kind == Kind.CALL_IN
    )
    LaunchedEffect(top?.key) {
        if (st.keepOpen) st.keepOpen = false else st.expanded = autoExp
    }
    val expanded = st.expanded && top != null
    val popCtx = LocalContext.current

    // انتقال سائل: لما يتبدل النشاط وهي بنفس الحجم، المحتوى يذوب (تغبيش) ويتشكل من جديد
    val morph = remember { Animatable(0f) }
    var lastFace by remember { mutableStateOf(Face(0, "")) }
    val faceNow = Face(if (top == null) 0 else if (expanded) 2 else 1, top?.key ?: "")
    LaunchedEffect(faceNow) {
        val prev = lastFace
        lastFace = faceNow
        if (P.morph.v && !saver && prev.mode != 0 && prev.mode == faceNow.mode && prev.key != faceNow.key) {
            morph.snapTo(1f); morph.animateTo(0f, tween(460))
        } else if (morph.value != 0f) {
            // مهم: لو انقطعت الحركة (مثلاً كبرت الجزيرة بنصها) نرجع التغبيش صفر، وإلا يعلق المحتوى مغبش
            morph.snapTo(0f)
        }
    }

    // ترجع صغيرة لحالها بعد شوي لو ما لمستها
    LaunchedEffect(expanded, top?.key, st.touchTick) {
        val ringing = top?.kind == Kind.ALARM && top?.autoExpand == true
        if (expanded && P.autoCollapse.v && top?.kind != Kind.CALL_IN && top?.kind != Kind.NOTIF && !ringing) {
            delay(7000); st.expanded = false
        }
    }
    // لوحة السطوع والصوت: لو صغّرتها تختفي (ما لها شكل صغير)
    LaunchedEffect(expanded, top?.key) {
        if (!expanded && top?.kind == Kind.CONTROLS) { delay(450); if (!st.expanded) Quick.hide() }
    }

    val face = Face(if (top == null) 0 else if (expanded) 2 else 1, top?.key ?: "")
    val hidden = face.mode == 0 && !keepIdle

    // ───── الأهداف (وين لازم يوصل الشكل) ─────
    val H = g.compactH()
    val seed = g.seed()
    var content by remember { mutableStateOf(IntSize.Zero) }
    val cx = g.centerX() * d
    val tW: Float
    val tH: Float
    val tTop: Float
    when {
        face.mode != 0 || keepIdle -> { tW = content.width.toFloat(); tH = content.height.toFloat(); tTop = g.top() * d }
        appear == "drop" -> { tW = g.compactW() * d; tH = H * d; tTop = -(H + 12f) * d }
        appear == "fade" -> { tW = g.compactW() * d; tH = H * d; tTop = g.top() * d }
        else -> { tW = seed * d; tH = seed * d; tTop = (g.top() + (H - seed) / 2f) * d }
    }
    val tCorner = if (face.mode == 2) 40f * d else minOf(tW, tH) / 2f

    // ───── نابض واحد للعرض والطول والمكان والزوايا ─────
    // توفير البطارية: حركة أسرع وأقصر
    val (damp, stiff) = springOf(if (saver) "fast" else P.motion.v)
    val aw = remember { Animatable(tW) }
    val ah = remember { Animatable(tH) }
    val aTop = remember { Animatable(tTop) }
    val aCorner = remember { Animatable(tCorner) }
    LaunchedEffect(tW, tH, tTop, tCorner, damp, stiff) {
        if (tW <= 0f || tH <= 0f) return@LaunchedEffect
        val grow = tW * tH >= aw.value * ah.value
        // الكبر بارتداد، والرجوع أهدأ شوي (مثل iOS)
        val sp = spring<Float>(if (grow) damp else minOf(1f, damp + 0.14f), stiff, 0.5f)
        launch { aw.animateTo(tW, sp) }
        launch { ah.animateTo(tH, sp) }
        launch { aTop.animateTo(tTop, sp) }
        launch { aCorner.animateTo(tCorner, sp) }
    }
    val moving = aw.isRunning || ah.isRunning || aTop.isRunning

    // الظهور: تبان على طول (تطلع من الكاميرا أو من فوق)، والتلاشي بشفافية
    val alpha = remember { Animatable(if (hidden) 0f else 1f) }
    LaunchedEffect(hidden, appear, off) {
        when {
            off -> alpha.snapTo(0f)
            !hidden -> if (appear == "fade") alpha.animateTo(1f, tween(220)) else alpha.snapTo(1f)
            appear == "fade" -> alpha.animateTo(0f, tween(240))
            else -> {
                // ننتظر الشكل يرجع للكاميرا، وبعدين يختفي
                delay(48)
                snapshotFlow { aw.isRunning || ah.isRunning || aTop.isRunning }.first { !it }
                alpha.snapTo(0f)
            }
        }
    }

    // ───── الدوائر الجانبية (على اليسار) ─────
    // نشاط ثاني = دائرة يسار الجزيرة. نشاط ثالث = دائرة فوقها مايلة شوي.
    // ضغطة على الدوائر المكدسة = تنفرد جنب بعض، وتختار وحدة فتلتحم مع الجزيرة.
    val B = H * d
    val bGap = 7f * d
    val showBubbles = !expanded && top != null
    val slotA = rememberSlot(others.getOrNull(0), showBubbles, damp, stiff)
    val slotB = rememberSlot(others.getOrNull(1), showBubbles, damp, stiff)
    val bTop = g.top() * d
    var fan by remember { mutableStateOf(false) }
    val canFan = showBubbles && others.size >= 2
    LaunchedEffect(canFan) { if (!canFan) fan = false }
    // ترجع مكدسة لحالها لو ما اخترت شي
    LaunchedEffect(fan, st.touchTick) { if (fan) { delay(4000); fan = false } }
    val aFan = remember { Animatable(0f) }
    LaunchedEffect(fan, damp, stiff) { aFan.animateTo(if (fan) 1f else 0f, spring(damp, stiff * 0.9f, 0.002f)) }
    val bubbleSc = 0.84f
    /** مركز الدائرة الأولى */
    fun xA(sep: Float): Float = cx - aw.value / 2f + B / 2f - (bGap + B) * sep
    /** بُعد الدائرة الثانية عن الأولى: مكدسة (متداخلة) أو منفردة (جنبها) */
    fun offB(f: Float): Float = B * 0.62f + (bGap + B * 0.38f) * f
    fun xB(sep: Float, f: Float): Float = cx - aw.value / 2f + B / 2f - (bGap + B + offB(f)) * sep
    /** الثانية نازلة شوي (مايلة) وهي مكدسة */
    fun yB(sep: Float, f: Float): Float = bTop + B * 0.14f * (1f - f) * sep
    fun scB(f: Float): Float = bubbleSc + (1f - bubbleSc) * f

    // ───── النوافذ: وين اللمس ─────
    val pad = 4f * d
    // مخفية: نخلي مكان صغير على الكاميرا بس (ضغطة = السطوع والصوت، سحب لتحت = الإشعارات)
    val idleZone = hidden && !off && P.camTap.v && !st.fullscreen
    val touch: Rect? = if (off) null else if (hidden) {
        if (idleZone) {
            val r = (maxOf(seed, 22f) / 2f + 6f) * d
            val cy = (g.top() + H / 2f) * d
            Rect((cx - r).roundToInt(), (cy - r).roundToInt().coerceAtLeast(0), (cx + r).roundToInt(), (cy + r).roundToInt())
        } else null
    } else {
        val r = Rect(
            (cx - tW / 2f - pad).roundToInt(), (tTop - pad).roundToInt(),
            (cx + tW / 2f + pad).roundToInt(), (tTop + tH + pad).roundToInt(),
        )
        if (!expanded && slotA.act != null) {
            var left = cx - tW / 2f - bGap - B - pad
            if (slotB.act != null) {
                left -= offB(if (fan) 1f else 0f)
                r.bottom = maxOf(r.bottom, (bTop + B * 1.16f + pad).roundToInt())
            }
            r.left = left.roundToInt()
        }
        r
    }
    val busy = moving || slotA.sep.isRunning || slotB.sep.isRunning || aFan.isRunning || alpha.isRunning
    val drawH = when {
        alpha.value <= 0f && hidden && !busy -> 1
        busy || expanded -> fullH
        else -> ((g.top() + H + 10f) * d).roundToInt().coerceAtMost(fullH)
    }
    SideEffect { onReq(IslandReq(drawH, touch, expanded, idle = hidden && touch != null)) }

    // ───── تأثير الزئبق (يشتغل بس وقت الانفصال والالتحام) ─────
    val goo = remember(d) { gooEffect(d) }
    val gooOn = black && P.goo.v && goo != null && !saver &&
        (slotA.sep.isRunning || slotB.sep.isRunning || aFan.isRunning)

    // ───── اللون واللمعة ─────
    val glowTarget = if (P.glow.v && top != null && top.kind != Kind.PREVIEW && top.kind != Kind.PET && top.kind != Kind.ASSIST)
        tint(top).copy(alpha = 0.7f) else Color.Transparent
    val glow by animateColorAsState(glowTarget, tween(300), label = "glow")
    // الكبسولة المكبرة بلون غلاف الأغنية
    val tintTarget = when {
        !expanded || top == null || top.kind != Kind.MEDIA || !P.mediaTintBg.v -> Color.Transparent
        top.bg != 0 -> Color(top.bg)
        top.accent != 0 -> Color(top.accent).copy(alpha = 0.32f)
        else -> Color.Transparent
    }
    val bgTint by animateColorAsState(tintTarget, tween(450), label = "tint")

    // ───── اللمس ─────
    val cur by rememberUpdatedState(top)
    val isExp by rememberUpdatedState(expanded)
    val pickList by rememberUpdatedState(picks)
    val othersNow by rememberUpdatedState(others)
    val showNow by rememberUpdatedState(showBubbles)
    fun buzz() { if (P.haptics.v) haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
    /** ضغطة على دائرة: لو مكدسة تنفرد، وإلا تلتحم مع الجزيرة وتصير هي المعروضة */
    fun tapBubble(s: Slot, a: Act) {
        st.touchTick++
        if (othersNow.size >= 2 && !fan) { buzz(); fan = true; return }
        buzz(); fan = false
        scope.launch {
            s.sep.animateTo(0f, spring(minOf(1f, damp + 0.14f), stiff, 0.002f))
            st.keepOpen = false; st.selected = a.key
            // لو بقت نفس الدائرة (مثلاً فيه مكالمة تغطي) نرجعها
            delay(60)
            if (showNow && othersNow.any { it.key == s.act?.key } && s.sep.value < 0.99f && !s.sep.isRunning) {
                s.sep.animateTo(1f, spring(damp, stiff * 0.8f, 0.002f))
            }
        }
    }
    fun switchBy(dir: Int) {
        val list = pickList
        val a = cur ?: return
        if (list.size < 2) return
        val i = list.indexOfFirst { it.key == a.key }.coerceAtLeast(0)
        val n = list.size
        buzz(); st.keepOpen = isExp; st.selected = list[(i + dir + n) % n].key
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Ltr,
        LocalDensity provides Density(d, dens.fontScale.coerceAtMost(1.1f)),
        PrefRev provides rev,
        LocalSaver provides saver,
    ) {
        Box(Modifier.fillMaxSize().graphicsLayer { this.alpha = alpha.value }) {
            // 1) الشكل (أسود أو زجاج) بالقلم
            Canvas(Modifier.fillMaxSize().graphicsLayer { renderEffect = if (gooOn) goo else null }) {
                val brush = if (black) Brush.verticalGradient(listOf(Color.Black, Color.Black))
                else Brush.verticalGradient(listOf(Color(0xF22A2C34), Color(0xF7111216)))
                val w = aw.value.coerceAtLeast(0f); val h = ah.value.coerceAtLeast(0f)
                val c = aCorner.value.coerceIn(0f, minOf(w, h) / 2f)
                drawRoundRect(brush, Offset(cx - w / 2f, aTop.value), Size(w, h), CornerRadius(c, c))
                val f = aFan.value
                if (slotA.act != null && slotA.sep.value > 0.001f) {
                    drawCircle(brush, B / 2f, Offset(xA(slotA.sep.value), bTop + B / 2f))
                }
                if (slotB.act != null && slotB.sep.value > 0.001f) {
                    val sb = slotB.sep.value
                    drawCircle(brush, B / 2f * scB(f), Offset(xB(sb, f), yB(sb, f) + B / 2f))
                }
            }

            // 2) المحتوى بمقاس الشكل بالضبط
            Box(
                Modifier
                    .offset { IntOffset((cx - aw.value / 2f).roundToInt(), aTop.value.roundToInt()) }
                    .layout { m, _ ->
                        val w = aw.value.roundToInt().coerceAtLeast(0)
                        val h = ah.value.roundToInt().coerceAtLeast(0)
                        val p = m.measure(Constraints.fixed(w, h))
                        layout(w, h) { p.place(0, 0) }
                    }
                    .clip(RoundedCornerShape(aCorner.value.coerceAtLeast(0f)))
                    .background(Brush.verticalGradient(listOf(bgTint, bgTint.dim(0.62f))))
                    .then(
                        if (glow.alpha > 0.02f) Modifier.border(1.dp, Brush.verticalGradient(listOf(glow, glow.copy(alpha = glow.alpha * 0.3f))), RoundedCornerShape(aCorner.value.coerceAtLeast(0f)))
                        else if (!black) Modifier.border(1.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.30f), Color.White.copy(alpha = 0.06f))), RoundedCornerShape(aCorner.value.coerceAtLeast(0f)))
                        else Modifier
                    )
                    // أي لمسة = نأجل التصغير التلقائي
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) { awaitPointerEvent(PointerEventPass.Initial); st.touchTick++ }
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = {
                                val a = cur ?: return@detectTapGestures
                                if (a.kind == Kind.PREVIEW) return@detectTapGestures
                                if (a.kind == Kind.PET) { buzz(); Pet.poke(); return@detectTapGestures }
                                when {
                                    isExp -> { a.controls?.open?.invoke(); st.expanded = false }
                                    P.tapAction.v == "open" -> { buzz(); a.controls?.open?.invoke() }
                                    else -> { buzz(); st.expanded = true }
                                }
                            },
                            onLongPress = {
                                val a = cur ?: return@detectTapGestures
                                if (a.kind == Kind.PREVIEW) return@detectTapGestures
                                if (a.kind == Kind.PET) { buzz(); Quick.show(); return@detectTapGestures }
                                buzz()
                                if (!isExp && P.tapAction.v == "open") st.expanded = true
                                else { a.controls?.open?.invoke(); st.expanded = false }
                            },
                        )
                    }
                    .pointerInput(Unit) {
                        var dx = 0f; var dy = 0f
                        detectDragGestures(
                            onDragStart = { dx = 0f; dy = 0f },
                            onDragEnd = {
                                val a = cur ?: return@detectDragGestures
                                if (abs(dx) > abs(dy)) {
                                    // على الأغنية: يسار = الجاية، يمين = اللي قبلها. غير كذا: التطبيق اللي بعده
                                    val c = a.controls
                                    if (abs(dx) > 50f) {
                                        if (a.kind == Kind.MEDIA && P.swipeSong.v && c?.next != null) {
                                            buzz(); if (dx < 0) c?.next?.invoke() else c?.prev?.invoke()
                                        } else switchBy(if (dx < 0) 1 else -1)
                                    }
                                } else if (dy < -40f) {
                                    // الحيوان: سحب لفوق = يروح ينام ساعة
                                    if (a.kind == Kind.PET) Pet.hideUntil = SystemClock.uptimeMillis() + 3_600_000L
                                    else if (isExp) st.expanded = false else Hub.dismiss(a.key)
                                                } else if (dy > 170.dp.toPx() && P.popup.v && a.pkg != null && a.kind != Kind.PREVIEW && a.kind != Kind.PET) {
                                    // سحب قوي لتحت = التطبيق في نافذة عائمة
                                    buzz(); st.expanded = false
                                    if (!Popup.open(popCtx, a.pkg)) a.controls?.open?.invoke()
                                } else if (dy > 40f && !isExp && a.kind != Kind.PREVIEW && a.kind != Kind.PET) {
                                    buzz(); st.expanded = true
                                }
                            },
                        ) { change, drag -> dx += drag.x; dy += drag.y; change.consume() }
                    },
            ) {
                // لمعة الزجاج: ضوء خفيف من فوق، مثل الزجاج الحقيقي
                if (!black) {
                    Canvas(Modifier.matchParentSize()) {
                        drawRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.15f), Color.Transparent), endY = size.height * 0.5f))
                        drawRect(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.07f), Color.Transparent),
                            center = Offset(size.width * 0.25f, 0f), radius = size.width * 0.6f))
                    }
                }
                // المحتوى بمقاسه الطبيعي (يتقص بالشكل لين يكبر)
                Box(
                    Modifier.wrapContentSize(Alignment.TopCenter, unbounded = true).onSizeChanged { content = it }
                        .graphicsLayer {
                            val m = morph.value
                            if (m > 0.01f) {
                                scaleX = 1f - m * 0.06f; scaleY = 1f - m * 0.06f
                                if (Build.VERSION.SDK_INT >= 31) {
                                    val r = m * 14.dp.toPx()
                                    renderEffect = android.graphics.RenderEffect.createBlurEffect(r, r, Shader.TileMode.CLAMP).asComposeRenderEffect()
                                }
                            } else renderEffect = null
                        },
                ) {
                    AnimatedContent(
                        targetState = face,
                        transitionSpec = {
                            if (initialState.mode == targetState.mode && initialState.key != targetState.key && P.morph.v) {
                                // نفس الحجم ونشاط ثاني: القديم ينكمش ويذوب، والجديد يطلع من الوسط
                                (fadeIn(tween(220, delayMillis = 50)) + scaleIn(tween(300, delayMillis = 40), initialScale = 1.08f))
                                    .togetherWith(fadeOut(tween(140)) + scaleOut(tween(180), targetScale = 0.9f))
                                    .using(SizeTransform(clip = false) { _, _ -> snap() })
                            } else {
                                // الشكل يتمدد أول، والمحتوى يبان بعده
                                (fadeIn(tween(200, delayMillis = 90)) + scaleIn(tween(260, delayMillis = 60), initialScale = 0.9f))
                                    .togetherWith(fadeOut(tween(80)) + scaleOut(tween(120), targetScale = 0.94f))
                                    .using(SizeTransform(clip = false) { _, _ -> snap() })
                            }
                        },
                        contentAlignment = Alignment.TopCenter,
                        label = "face",
                    ) { f ->
                        val a = latest[f.key] ?: if (f.key == PET_ACT.key) PET_ACT else null
                        when {
                            f.mode == 0 || a == null -> IdleBox(g, keepIdle, appear)
                            f.mode == 1 && a.kind == Kind.PET -> PetFace(g)
                            f.mode == 1 -> Compact(a, g)
                            else -> Expanded(a, g, st, pickList)
                        }
                    }
                }
            }

            // 3) فوق الشكل: حلقة المؤقت، وتوهج المساعد
            val t0 = top
            if (t0 != null && !expanded && t0.kind == Kind.TIMER && t0.countDown && t0.chrono > 0 && P.timerRing.v) {
                TimerRing(t0, aw, ah, aTop, aCorner, cx)
            }
            if (t0 != null && t0.kind == Kind.ASSIST) AssistHalo(aw, ah, aTop, aCorner, cx, saver, thin = true)

            // 3) محتوى الدوائر الجانبية (الأولى، وبعدها الثانية فوقها)
            listOf(slotA, slotB).forEach { s ->
                val a = s.act
                if (a != null && s.sep.value > 0.001f) {
                    val second = s === slotB
                    Box(
                        Modifier
                            .offset {
                                val sep = s.sep.value
                                val f = aFan.value
                                val x = if (second) xB(sep, f) else xA(sep)
                                val y = if (second) yB(sep, f) else bTop
                                IntOffset((x - B / 2f).roundToInt(), y.roundToInt())
                            }
                            .size((B / d).dp)
                            .graphicsLayer {
                                val sc = if (second) scB(aFan.value) else 1f
                                scaleX = sc; scaleY = sc
                                this.alpha = ((s.sep.value - 0.4f) / 0.6f).coerceIn(0f, 1f)
                            }
                            .clip(CircleShape)
                            .pointerInput(a.key) {
                                detectTapGestures(
                                    onTap = { tapBubble(s, a) },
                                    onLongPress = { buzz(); a.controls?.open?.invoke() },
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) { Lead(a, (B / d * 0.62f).dp) }
                }
            }
        }
    }
}

/** خانة دائرة جانبية: تحفظ آخر نشاط عشان تقدر تتحرك وهي راجعة */
private class Slot(val sep: Animatable<Float, AnimationVector1D>) { var act by mutableStateOf<Act?>(null) }

@Composable
private fun rememberSlot(a: Act?, show: Boolean, damp: Float, stiff: Float): Slot {
    val slot = remember { Slot(Animatable(0f)) }
    if (a != null) slot.act = a
    val want = a != null && show
    LaunchedEffect(want, a?.key) {
        slot.sep.animateTo(if (want) 1f else 0f, spring(if (want) damp else minOf(1f, damp + 0.14f), stiff * 0.8f, 0.002f))
        if (!want && a == null) slot.act = null
    }
    return slot
}

/** تأثير الزئبق: تضبيب + حد للشفافية = الأشكال القريبة تلتحم */
private fun gooEffect(d: Float): RenderEffect? {
    if (Build.VERSION.SDK_INT < 31) return null
    return try {
        val r = 6f * d
        val m = ColorMatrix(floatArrayOf(
            1f, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, 0f,
            0f, 0f, 0f, 28f, -3400f,
        ))
        android.graphics.RenderEffect.createChainEffect(
            android.graphics.RenderEffect.createColorFilterEffect(ColorMatrixColorFilter(m)),
            android.graphics.RenderEffect.createBlurEffect(r, r, Shader.TileMode.DECAL),
        ).asComposeRenderEffect()
    } catch (_: Throwable) { null }
}

@Composable
private fun IdleBox(g: Geo, pill: Boolean, appear: String) {
    val H = g.compactH()
    when {
        pill -> Box(Modifier.size(max(H, g.gap() + H * 0.9f).dp, H.dp))
        appear == "camera" -> { val s = g.seed(); Box(Modifier.size(s.dp, s.dp)) }
        else -> Box(Modifier.size(g.compactW().dp, H.dp))
    }
}

/** صورة الغلاف: ساكنة أو تدور مثل الأسطوانة */
@Composable
private fun Art(bmp: Bitmap, size: Dp, corner: Dp, playing: Boolean) {
    PrefRev.current
    val spin = P.mediaArtSpin.v && !LocalSaver.current
    val rot = remember { Animatable(0f) }
    LaunchedEffect(spin && playing) {
        if (spin && playing) while (true) {
            rot.snapTo(rot.value % 360f)
            rot.animateTo(rot.value + 360f, tween(9000, easing = LinearEasing))
        } else if (!spin) rot.snapTo(0f)
    }
    Image(
        bmp.asImageBitmap(), null, contentScale = ContentScale.Crop,
        modifier = Modifier.size(size).graphicsLayer { rotationZ = rot.value }
            .clip(if (spin) CircleShape else RoundedCornerShape(corner)),
    )
}

// ───────────── الألوان والأيقونات ─────────────

private fun tint(a: Act): Color = Color(
    when {
        a.kind == Kind.RECORD || a.kind == Kind.MISSED -> Accents.RED
        a.kind == Kind.ALARM -> Accents.ORANGE
        a.kind == Kind.PRAYER -> 0xFF64D2A0.toInt()
        a.kind == Kind.OTP -> Accents.BLUE
        a.accent != 0 && !(a.kind == Kind.MEDIA && !P.mediaArtColor.v) -> a.accent
        a.kind == Kind.CALL_IN || a.kind == Kind.CALL_ON -> Accents.GREEN
        a.kind == Kind.TIMER -> Accents.ORANGE
        else -> Accents.current
    }
)

private fun glyph(a: Act): ImageVector = when (a.kind) {
    Kind.CALL_IN -> Icons.Rounded.Call
    Kind.CALL_ON -> Icons.Rounded.PhoneInTalk
    Kind.MEDIA -> Icons.Rounded.MusicNote
    Kind.TIMER -> Icons.Rounded.Timer
    Kind.NAV -> Icons.Rounded.Navigation
    Kind.PROGRESS -> Icons.Rounded.Download
    Kind.ONGOING -> Icons.Rounded.Sync
    Kind.NOTIF -> Icons.Rounded.Notifications
    Kind.CHARGE -> Icons.Rounded.BatteryChargingFull
    Kind.UNPLUG -> Icons.Rounded.BatteryFull
    Kind.BATTERY_LOW -> Icons.Rounded.BatteryAlert
    Kind.BT -> Icons.Rounded.Bluetooth
    Kind.HEADSET -> Icons.Rounded.Headphones
    Kind.RINGER -> when (a.level) { 0 -> Icons.Rounded.NotificationsOff; 1 -> Icons.Rounded.Vibration; else -> Icons.Rounded.NotificationsActive }
    Kind.TORCH -> Icons.Rounded.FlashlightOn
    Kind.DND -> Icons.Rounded.DoNotDisturbOn
    Kind.UNLOCK -> Icons.Rounded.LockOpen
    Kind.VOLUME -> Icons.AutoMirrored.Rounded.VolumeUp
    Kind.GREETING -> Icons.Rounded.WavingHand
    Kind.PREVIEW -> Icons.Rounded.AutoAwesome
    Kind.RECORD -> Icons.Rounded.FiberManualRecord
    Kind.MISSED -> Icons.Rounded.PhoneMissed
    Kind.ALARM -> Icons.Rounded.Alarm
    Kind.CONTROLS -> Icons.Rounded.Tune
    Kind.ASSIST -> Icons.Rounded.AutoAwesome
    Kind.PRIVACY -> if (a.level and 1 != 0) Icons.Rounded.Videocam else Icons.Rounded.Mic
    Kind.PET -> Icons.Rounded.Pets
    Kind.OTP -> Icons.Rounded.Key
    Kind.PRAYER -> Icons.Rounded.Mosque
    Kind.METRIC -> Icons.Rounded.Speed
}

// ───────────── الوقت ─────────────

@Composable
private fun rememberNow(active: Boolean, period: Long = 1000L): Long {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(active, period) {
        now = System.currentTimeMillis()
        while (active) {
            delay(period - System.currentTimeMillis() % period)
            now = System.currentTimeMillis()
        }
    }
    return now
}

fun fmtTime(ms: Long): String {
    val s = max(0L, ms) / 1000
    val h = s / 3600; val m = (s % 3600) / 60; val sec = s % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, sec) else "%d:%02d".format(m, sec)
}

private fun chronoText(a: Act, now: Long): String {
    if (a.chrono <= 0L) return a.text
    return fmtTime(if (a.countDown) a.chrono - now else now - a.chrono)
}

private fun mediaPos(a: Act): Long {
    var p = a.position
    if (a.playing && a.posAt > 0) p += ((SystemClock.elapsedRealtime() - a.posAt) * a.speed).toLong()
    return if (a.duration > 0) p.coerceIn(0L, a.duration) else max(0L, p)
}

// ───────────── الحالات ─────────────

@Composable
private fun Compact(a: Act, g: Geo) {
    PrefRev.current
    val H = g.compactH()
    val side = (g.compactW() - g.gap()) / 2f
    Row(Modifier.size(g.compactW().dp, H.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(side.dp).padding(start = (H * 0.2f).dp), contentAlignment = Alignment.CenterStart) {
            Lead(a, (H * 0.62f).dp)
        }
        Spacer(Modifier.width(g.gap().dp))
        Box(Modifier.width(side.dp).padding(end = (H * 0.24f).dp), contentAlignment = Alignment.CenterEnd) {
            Trail(a, H, side - H * 0.3f)
        }
    }
}

@Composable
private fun Lead(a: Act, size: Dp) {
    val icon = a.icon
    val photoKinds = a.kind == Kind.MEDIA || a.kind == Kind.NOTIF || a.kind == Kind.PROGRESS || a.kind == Kind.ONGOING ||
        a.kind == Kind.MISSED || a.kind == Kind.METRIC || (a.kind == Kind.OTP && a.level != 1)
    if (a.kind == Kind.RECORD) {
        RecDot(size)
    } else if (a.kind == Kind.BATTERY_LOW) {
        BatteryAnim(a.level, size)
    } else if (a.kind == Kind.PRIVACY) {
        PrivacyDots(a.level, size)
    } else if (a.kind == Kind.ASSIST) {
        Orb(size)
    } else if (a.kind == Kind.CHARGE && P.chargeAnim.v) {
        LiquidBattery(a.level, size)
    } else if (icon != null && a.kind == Kind.MEDIA) {
        Art(icon, size, size * 0.28f, a.playing)
    } else if (icon != null && photoKinds) {
        Image(
            bitmap = icon.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Crop,
            modifier = Modifier.size(size).clip(CircleShape),
        )
    } else {
        Icon(glyph(a), null, tint = tint(a), modifier = Modifier.size(size))
    }
}

@Composable
private fun Trail(a: Act, H: Float, maxW: Float) {
    PrefRev.current
    val c = tint(a)
    val textSize = H * 0.37f
    val txt: @Composable (String, Color) -> Unit = { s, col ->
        Text(s, style = ts(textSize, FontWeight.Bold, col), maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = maxW.coerceAtLeast(10f).dp))
    }
    when (a.kind) {
        Kind.MEDIA -> Wave(c, a.playing && P.mediaWave.v, (H * 0.5f).dp)
        Kind.CALL_ON, Kind.TIMER, Kind.RECORD -> {
            val now = rememberNow(a.chrono > 0)
            txt(chronoText(a, now), c)
        }
        Kind.MISSED -> Icon(Icons.Rounded.PhoneMissed, null, tint = c, modifier = Modifier.size((H * 0.5f).dp))
        Kind.ALARM -> txt(a.text.ifEmpty { a.title }, c)
        Kind.CONTROLS -> Unit
        Kind.CALL_IN -> txt(a.title.substringBefore(' '), Color.White)
        Kind.PROGRESS -> if (a.chip.isNotEmpty()) txt(a.chip, c) else if (a.indeterminate || a.progress < 0) Ring(-1f, c, (H * 0.55f).dp) else Ring(a.progress, c, (H * 0.55f).dp)
        Kind.CHARGE, Kind.UNPLUG -> txt(a.text, c)
        Kind.BATTERY_LOW -> txt(if (a.level >= 0) "${a.level}%" else a.text, c)
        Kind.ASSIST -> Wave(c, true, (H * 0.5f).dp)
        Kind.PRIVACY -> txt(a.title, c)
        Kind.PET -> Unit
        Kind.OTP -> if (a.level == 1) Icon(Icons.Rounded.Check, null, tint = Color(Accents.GREEN), modifier = Modifier.size((H * 0.5f).dp))
            else txt(a.text.ifEmpty { "••••" }, c)
        Kind.PRAYER -> {
            val now = rememberNow(a.countDown)
            if (a.countDown) txt(t("${((a.chrono - now) / 60_000L + 1).coerceAtLeast(1)} د", "${((a.chrono - now) / 60_000L + 1).coerceAtLeast(1)}m"), c)
            else txt(Prayer.name(a.level, false), c)
        }
        Kind.METRIC -> txt(a.metrics.firstOrNull()?.second.orEmpty(), c)
        Kind.VOLUME -> LevelBar(a.level / 100f, c, Modifier.width((maxW * 0.8f).coerceAtMost(48f).dp).height((H * 0.18f).dp))
        Kind.UNLOCK -> Unit
        Kind.PREVIEW -> txt("WM", c)
        // التطبيقات الشغالة بالخلفية: نقطة بلونها بدل نص طويل يتقص
        Kind.ONGOING -> Box(Modifier.size((H * 0.24f).dp).clip(CircleShape).background(c))
        Kind.NAV, Kind.NOTIF, Kind.GREETING -> txt(a.text.ifEmpty { a.title }, Color.White)
        else -> txt(a.text, c)
    }
}

/**
 * موجة الصوت. أشكالها: أعمدة، موجة، نقاط، طيف ([P.waveStyle]).
 * تتحرك بنعومة (موجات متداخلة بدل قفزات عشوائية)، وتكبر وتصغر مع مستوى الصوت،
 * وتهدأ لما يوقف المقطع. بدون ميكروفون: كلها من حالة التشغيل ومستوى الصوت.
 */
@Composable
private fun Wave(color: Color, live: Boolean, h: Dp) {
    PrefRev.current
    // وقت توفير البطارية الموجة تثبت
    val playing = live && !LocalSaver.current
    val style = P.waveStyle.v
    val vol by MediaVol.level.collectAsState()
    // الطاقة: تكبر وقت التشغيل وتهدأ وقت الإيقاف
    val energy by animateFloatAsState(if (playing) 1f else 0f, tween(500), label = "energy")
    val clock = remember { mutableFloatStateOf(0f) }
    val beat = remember { mutableFloatStateOf(0.75f) }
    LaunchedEffect(playing) {
        if (!playing) return@LaunchedEffect
        var last = SystemClock.uptimeMillis()
        var target = 0.75f
        var nextBeat = 0L
        while (true) {
            delay(33) // 30 صورة بالثانية تكفي، وأوفر للبطارية
            val now = SystemClock.uptimeMillis()
            clock.floatValue = (clock.floatValue + (now - last) / 1000f) % 3600f
            last = now
            // نبضة: تتغير كل شوي عشان تحس بإيقاع
            if (now >= nextBeat) { target = 0.55f + Random.nextFloat() * 0.45f; nextBeat = now + 340 + Random.nextLong(220) }
            beat.floatValue += (target - beat.floatValue) * 0.22f
        }
    }
    val amp = (0.35f + 0.65f * vol) * energy
    Canvas(Modifier.width(h * 1.25f).height(h)) {
        val t = clock.floatValue
        val a = amp * beat.floatValue
        val W = size.width
        val H = size.height
        /** حركة ناعمة لكل عنصر: موجتين متداخلتين (0 - 1) */
        fun lvl(i: Int): Float {
            val x = 0.5f + 0.32f * sin(t * (5.1f + i * 1.3f) + i * 1.7f) + 0.18f * sin(t * (8.3f - i * 0.9f) + i * 0.6f)
            return x.coerceIn(0f, 1f)
        }
        when (style) {
            "wave" -> {
                // موجة متموجة: خطين، الثاني خفيف وراه
                for (k in 0..1) {
                    val path = Path()
                    val steps = 24
                    for (j in 0..steps) {
                        val fx = j / steps.toFloat()
                        val env = sin(fx * PI.toFloat()) // تصغر عند الأطراف
                        val y = H / 2f + sin(fx * 2f * PI.toFloat() * 1.4f + t * (6f + k * 1.5f) + k * 1.2f) * H * 0.38f * a * env
                        if (j == 0) path.moveTo(fx * W, y) else path.lineTo(fx * W, y)
                    }
                    drawPath(path, color.copy(alpha = if (k == 0) 1f else 0.4f),
                        style = Stroke(width = H * 0.12f, cap = StrokeCap.Round))
                }
            }
            "dots" -> {
                // نقاط تنبض وتطلع وتنزل شوي
                val n = 4
                val gap = W / n
                for (i in 0 until n) {
                    val v = lvl(i)
                    val r = H * (0.09f + 0.11f * v * a)
                    val y = H / 2f - (v - 0.5f) * H * 0.35f * a
                    drawCircle(color.copy(alpha = 0.55f + 0.45f * v), r, Offset(gap * (i + 0.5f), y))
                }
            }
            "mirror" -> {
                // طيف متماثل: أعمدة من النص لفوق وتحت، الوسط أطول
                val prof = floatArrayOf(0.55f, 0.8f, 1f, 0.8f, 0.55f)
                val n = prof.size
                val bw = W / (n * 1.6f)
                val step = (W - bw) / (n - 1)
                for (i in 0 until n) {
                    val hh = H * (0.14f + 0.86f * lvl(i) * a * prof[i])
                    val x = bw / 2f + step * i
                    drawLine(color, Offset(x, H / 2f - hh / 2f), Offset(x, H / 2f + hh / 2f), bw, StrokeCap.Round)
                }
            }
            else -> {
                // أعمدة ناعمة (الافتراضي)
                val n = 4
                val bw = W / (n * 1.75f)
                val step = (W - bw) / (n - 1)
                for (i in 0 until n) {
                    val hh = H * (0.22f + 0.78f * lvl(i) * a)
                    val x = bw / 2f + step * i
                    drawLine(color, Offset(x, (H + hh) / 2f - bw / 2f), Offset(x, (H - hh) / 2f + bw / 2f), bw, StrokeCap.Round)
                }
            }
        }
    }
}

@Composable
private fun Ring(p: Float, color: Color, size: Dp) {
    Canvas(Modifier.size(size)) {
        val sw = this.size.minDimension * 0.16f
        val r = Size(this.size.width - sw, this.size.height - sw)
        val tl = Offset(sw / 2, sw / 2)
        drawArc(color.copy(alpha = 0.25f), 0f, 360f, false, tl, r, style = Stroke(sw))
        val sweep = if (p < 0f) 90f else 360f * p.coerceIn(0f, 1f)
        drawArc(color, -90f, sweep, false, tl, r, style = Stroke(sw, cap = StrokeCap.Round))
    }
}

@Composable
private fun LevelBar(p: Float, color: Color, modifier: Modifier) {
    Box(modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.18f))) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(p.coerceIn(0f, 1f)).clip(RoundedCornerShape(50)).background(color))
    }
}

// ───────────── الجزيرة المكبرة ─────────────

@Composable
private fun Expanded(a: Act, g: Geo, st: IslandState, picks: List<Act>) {
    PrefRev.current
    CompositionLocalProvider(LocalLayoutDirection provides if (isAr) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        Column(Modifier.width(g.expandedW().dp).padding(horizontal = 18.dp, vertical = 16.dp)) {
            when (a.kind) {
                Kind.MEDIA -> MediaFull(a, st)
                Kind.CALL_IN, Kind.CALL_ON -> CallFull(a)
                Kind.TIMER, Kind.RECORD -> TimerFull(a)
                Kind.CONTROLS -> QuickFull(st)
                Kind.BATTERY_LOW -> BatteryFull(a)
                Kind.OTP -> OtpFull(a, st)
                Kind.PRAYER -> PrayerFull(a)
                Kind.METRIC -> MetricFull(a)
                Kind.CHARGE -> if (P.chargeAnim.v) ChargeFull(a) else GenericFull(a)
                Kind.ASSIST -> AssistFull(a)
                Kind.TORCH -> TorchFull(a, st)
                else -> GenericFull(a)
            }
            // أزرار التطبيق نفسه (إيقاف المؤقت، إلغاء التحميل، إنهاء التسجيل ...)
            val btns = a.controls?.actions.orEmpty()
            if (btns.isNotEmpty() && a.kind != Kind.MEDIA && a.kind != Kind.CALL_IN && a.kind != Kind.CALL_ON && a.kind != Kind.OTP) ActionRow(btns, st)
            // أكثر من تطبيق شغال: صف أيقونات تختار منه
            if (picks.size > 1 && picks.any { it.key == a.key }) Switcher(a, picks, st)
        }
    }
}

@Composable
private fun Switcher(cur: Act, picks: List<Act>, st: IslandState) {
    val haptic = LocalHapticFeedback.current
    Spacer(Modifier.height(12.dp))
    Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.08f)))
    Spacer(Modifier.height(10.dp))
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        picks.take(6).forEach { p ->
            val on = p.key == cur.key
            val ring by animateColorAsState(if (on) tint(p) else Color.Transparent, tween(220), label = "ring")
            val sc by animateFloatAsState(if (on) 1f else 0.86f, spring(0.6f, 700f), label = "chip")
            Box(
                Modifier.size(38.dp).graphicsLayer { scaleX = sc; scaleY = sc; alpha = if (on) 1f else 0.65f }
                    .clip(CircleShape).border(2.dp, ring, CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .clickable {
                        if (!on) {
                            if (P.haptics.v) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            st.keepOpen = true; st.selected = p.key
                        }
                        st.touchTick++
                    },
                contentAlignment = Alignment.Center,
            ) { Lead(p, 28.dp) }
        }
    }
}

/** صف أزرار من التطبيق نفسه */
@Composable
private fun ActionRow(btns: List<Pair<String, () -> Unit>>, st: IslandState) {
    Spacer(Modifier.height(12.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        btns.take(3).forEach { (label, run) ->
            Box(
                Modifier.weight(1f).height(38.dp).clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.13f))
                    .clickable { st.touchTick++; run() },
                contentAlignment = Alignment.Center,
            ) {
                Text(label, style = ts(13.5f, FontWeight.Medium), maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp))
            }
        }
    }
}

/** الكشاف: شدة الضوء (لو الجوال يسمح) وزر إطفاء */
@Composable
private fun TorchFull(a: Act, st: IslandState) {
    val c = tint(a)
    val ctl = a.controls
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(44.dp).clip(CircleShape).background(c.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.FlashlightOn, null, tint = c, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(a.title, style = ts(15.5f, FontWeight.Bold), maxLines = 1)
            if (a.text.isNotEmpty()) Text(a.text, style = ts(13.5f, color = Gray), maxLines = 1)
        }
        ctl?.off?.let { off ->
            Box(
                Modifier.size(46.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.14f)).clickable { off() },
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Rounded.FlashlightOff, null, tint = Color.White, modifier = Modifier.size(24.dp)) }
        }
    }
    val set = ctl?.setLevel
    if (a.levelMax > 1 && set != null) {
        val max = a.levelMax
        var drag by remember(a.key) { mutableStateOf<Float?>(null) }
        var sent by remember(a.key) { mutableStateOf(-1) }
        val frac = drag ?: ((a.level.coerceIn(1, max) - 1).toFloat() / (max - 1))
        Spacer(Modifier.height(10.dp))
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Slider(
                value = frac,
                onValueChange = {
                    drag = it; st.touchTick++
                    val lv = 1 + (it * (max - 1)).roundToInt()
                    if (lv != sent) { sent = lv; set(lv) }
                },
                onValueChangeFinished = { drag = null },
                colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = c, inactiveTrackColor = Color.White.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth().height(28.dp),
            )
        }
    } else {
        Spacer(Modifier.height(8.dp))
        Text(t("جوالك ما يسمح للتطبيقات تغيّر شدة الكشاف", "Your phone doesn't let apps change flashlight strength"),
            style = ts(12f, color = Gray))
    }
}

@Composable
private fun AppLine(a: Act) {
    if (a.app.isNotEmpty()) Text(a.app, style = ts(11.5f, FontWeight.Medium, Gray), maxLines = 1)
}

@Composable
private fun MediaFull(a: Act, st: IslandState) {
    val c = tint(a)
    rememberNow(a.playing, if (LocalSaver.current) 1000L else 500L)
    Row(verticalAlignment = Alignment.CenterVertically) {
        val icon = a.icon
        if (icon != null) {
            Art(icon, 58.dp, 15.dp, a.playing)
        } else {
            Box(Modifier.size(58.dp).clip(RoundedCornerShape(15.dp)).background(c.copy(alpha = 0.22f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.MusicNote, null, tint = c, modifier = Modifier.size(30.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            AppLine(a)
            Text(a.title.ifEmpty { t("بدون عنوان", "Untitled") }, style = ts(16.5f, FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (a.text.isNotEmpty()) Text(a.text, style = ts(13.5f, color = Gray), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.width(8.dp))
        Wave(c, a.playing && P.mediaWave.v, 26.dp)
    }
    val ctl = a.controls
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        if (a.duration > 0 && ctl?.seek != null) {
            var drag by remember(a.key) { mutableStateOf<Float?>(null) }
            val pos = mediaPos(a)
            val frac = drag ?: (pos.toFloat() / a.duration).coerceIn(0f, 1f)
            Spacer(Modifier.height(6.dp))
            Slider(
                value = frac,
                onValueChange = { drag = it; st.touchTick++ },
                onValueChangeFinished = { drag?.let { ctl.seek?.invoke((it * a.duration).toLong()) }; drag = null },
                colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = c, inactiveTrackColor = Color.White.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth().height(26.dp),
            )
            val shown = (frac * a.duration).toLong()
            Row(Modifier.fillMaxWidth()) {
                Text(fmtTime(shown), style = ts(11f, color = Gray))
                Spacer(Modifier.weight(1f))
                Text("-" + fmtTime(a.duration - shown), style = ts(11f, color = Gray))
            }
        } else Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            CtlBtn(Icons.Rounded.SkipPrevious, 30.dp, ctl?.prev)
            CtlBtn(if (a.playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, 40.dp, ctl?.playPause)
            CtlBtn(Icons.Rounded.SkipNext, 30.dp, ctl?.next)
        }
    }
}

@Composable
private fun CtlBtn(icon: ImageVector, size: Dp, onClick: (() -> Unit)?) {
    Box(
        Modifier.size(size + 18.dp).clip(CircleShape).clickable(enabled = onClick != null) { onClick?.invoke() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, tint = if (onClick != null) Color.White else Color.White.copy(alpha = 0.3f), modifier = Modifier.size(size))
    }
}

@Composable
private fun RoundBtn(icon: ImageVector, color: Color, onClick: () -> Unit) {
    Box(
        Modifier.size(50.dp).clip(CircleShape).background(color).clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = Color.White, modifier = Modifier.size(26.dp)) }
}

@Composable
private fun Avatar(a: Act, size: Dp) {
    val icon = a.icon
    if (icon != null) {
        Image(icon.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.size(size).clip(CircleShape))
    } else {
        val c = tint(a)
        Box(Modifier.size(size).clip(CircleShape).background(c.copy(alpha = 0.22f)), contentAlignment = Alignment.Center) {
            val letter = a.title.trim().firstOrNull()
            if (letter != null && letter.isLetter()) Text(letter.uppercase(), style = ts(size.value * 0.42f, FontWeight.Bold, c))
            else Icon(Icons.Rounded.Person, null, tint = c, modifier = Modifier.size(size * 0.55f))
        }
    }
}

@Composable
private fun CallFull(a: Act) {
    PrefRev.current
    val incoming = a.kind == Kind.CALL_IN
    val now = rememberNow(!incoming && a.chrono > 0)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Avatar(a, 50.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            AppLine(a)
            Text(a.title.ifEmpty { t("مكالمة", "Call") }, style = ts(17f, FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                if (incoming) t("مكالمة واردة", "Incoming call") else chronoText(a, now).ifEmpty { t("مكالمة جارية", "On call") },
                style = ts(13.5f, FontWeight.Medium, if (incoming) Gray else Color(Accents.GREEN)),
            )
        }
        val ctl = a.controls
        if (P.callControls.v && ctl != null) {
            if (incoming) {
                ctl.decline?.let { RoundBtn(Icons.Rounded.CallEnd, Color(Accents.RED), it) }
                Spacer(Modifier.width(12.dp))
                ctl.answer?.let { RoundBtn(Icons.Rounded.Call, Color(Accents.GREEN), it) }
            } else {
                ctl.hangUp?.let { RoundBtn(Icons.Rounded.CallEnd, Color(Accents.RED), it) }
            }
        }
    }
}

@Composable
private fun TimerFull(a: Act) {
    val c = tint(a)
    val now = rememberNow(a.chrono > 0)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(46.dp).clip(CircleShape).background(c.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
            if (a.kind == Kind.RECORD) RecDot(30.dp) else Icon(Icons.Rounded.Timer, null, tint = c, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            AppLine(a)
            Text(a.title.ifEmpty { t("المؤقت", "Timer") }, style = ts(14f, FontWeight.Medium, Gray), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(chronoText(a, now), style = ts(32f, FontWeight.Bold, c), maxLines = 1)
    }
}

@Composable
private fun GenericFull(a: Act) {
    val c = tint(a)
    Row(verticalAlignment = Alignment.CenterVertically) {
        val icon = a.icon
        if (icon != null && a.kind != Kind.CALL_IN) {
            Image(icon.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.size(44.dp).clip(CircleShape))
        } else {
            Box(Modifier.size(44.dp).clip(CircleShape).background(c.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                Icon(glyph(a), null, tint = c, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            AppLine(a)
            if (a.title.isNotEmpty()) Text(a.title, style = ts(15.5f, FontWeight.Bold), maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (a.text.isNotEmpty()) Text(a.text, style = ts(13.5f, color = Color(0xFFD4D4D8)), maxLines = 3, overflow = TextOverflow.Ellipsis)
        }
        if (a.kind == Kind.PROGRESS && a.progress >= 0f && !a.indeterminate) {
            Spacer(Modifier.width(8.dp))
            Text("${(a.progress * 100).toInt()}%", style = ts(15f, FontWeight.Bold, c))
        }
    }
    val bar = when {
        a.kind == Kind.PROGRESS -> if (a.indeterminate || a.progress < 0f) -1f else a.progress
        a.kind == Kind.VOLUME || a.kind == Kind.CHARGE || a.kind == Kind.UNPLUG || a.kind == Kind.BATTERY_LOW ->
            if (a.level >= 0) a.level / 100f else null
        else -> null
    }
    if (bar != null) {
        Spacer(Modifier.height(12.dp))
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            if (a.segments.isNotEmpty() && bar >= 0f) SegmentBar(a, bar, c)
            else if (bar < 0f) Pulse(c) else LevelBar(bar, c, Modifier.fillMaxWidth().height(6.dp))
        }
    }
}

@Composable
private fun Pulse(c: Color) {
    var on by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { while (true) { on = !on; delay(700) } }
    val a by animateFloatAsState(if (on) 0.9f else 0.35f, tween(700), label = "pulse")
    Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)).background(c.copy(alpha = a)))
}

/** نقطة التسجيل الحمرا: تنبض (وتثبت وقت توفير البطارية) */
@Composable
private fun RecDot(size: Dp) {
    val still = LocalSaver.current
    val pulse = rememberInfiniteTransition(label = "rec")
    val a by pulse.animateFloat(1f, 0.3f, infiniteRepeatable(tween(750), RepeatMode.Reverse), label = "recA")
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        Box(Modifier.size(size * 0.6f).graphicsLayer { alpha = if (still) 1f else a }.clip(CircleShape).background(Color(Accents.RED)))
    }
}

/** لوحة السطوع والصوت */
@Composable
private fun QuickFull(st: IslandState) {
    val ctx = LocalContext.current
    val c = Color(Accents.current)
    val can = remember { Quick.canWrite(ctx) }
    var bright by remember { mutableFloatStateOf(Quick.brightness(ctx)) }
    var auto by remember { mutableStateOf(Quick.autoBrightness(ctx)) }
    var vol by remember { mutableFloatStateOf(Quick.volume(ctx)) }
    fun used() { st.touchTick++; Quick.bump() }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(t("التحكم السريع", "Quick controls"), style = ts(15.5f, FontWeight.Bold), modifier = Modifier.weight(1f))
        if (can) {
            Box(
                Modifier.clip(RoundedCornerShape(50))
                    .background(if (auto) c.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.1f))
                    .clickable { auto = !auto; Quick.setAuto(ctx, auto); used() }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) { Text(t("سطوع تلقائي", "Auto brightness"), style = ts(12.5f, FontWeight.Medium, if (auto) Color.White else Gray)) }
        }
    }
    Spacer(Modifier.height(10.dp))
    LevelSlider(Icons.Rounded.LightMode, bright, c, enabled = can) {
        bright = it; auto = false; Quick.setBrightness(ctx, it); used()
    }
    if (!can) {
        Spacer(Modifier.height(4.dp))
        Box(
            Modifier.fillMaxWidth().height(36.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.13f))
                .clickable { Quick.askWrite(ctx) },
            contentAlignment = Alignment.Center,
        ) { Text(t("اسمح بتغيير السطوع", "Allow brightness control"), style = ts(13f, FontWeight.Medium)) }
    }
    Spacer(Modifier.height(8.dp))
    LevelSlider(Icons.AutoMirrored.Rounded.VolumeUp, vol, c) {
        vol = it; Quick.setVolume(ctx, it); used()
    }
}

@Composable
private fun LevelSlider(icon: ImageVector, value: Float, c: Color, enabled: Boolean = true, onChange: (Float) -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = if (enabled) Color.White else Gray, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Slider(
                value = value, onValueChange = onChange, enabled = enabled,
                colors = SliderDefaults.colors(
                    thumbColor = Color.White, activeTrackColor = c, inactiveTrackColor = Color.White.copy(alpha = 0.2f),
                    disabledThumbColor = Gray, disabledActiveTrackColor = Gray.copy(alpha = 0.5f),
                    disabledInactiveTrackColor = Color.White.copy(alpha = 0.1f),
                ),
                modifier = Modifier.weight(1f).height(28.dp),
            )
        }
    }
}

// ───────────── v12 ─────────────

/** الحيوان الصغير: نشاط وهمي يطلع بس لما الجزيرة فاضية */
private val PET_ACT = Act("pet", Kind.PET, Pri.PET)

object Pet {
    /** آخر مرة صار فيه شي (إشعار، ضغطة): يصحى */
    var poked by mutableLongStateOf(0L)
    /** سحبه لفوق: يختفي لين هالوقت (uptime) */
    var hideUntil by mutableLongStateOf(0L)
    fun poke() { poked = System.currentTimeMillis() }
}

/** عيون ترمش وتلتفت، تنام لو ما صار شي دقيقة ونص (أو بالليل)، وتنفتح بقوة لما يصير شي */
@Composable
private fun PetFace(g: Geo) {
    val H = g.compactH()
    val side = (g.compactW() - g.gap()) / 2f
    val now = rememberNow(true, 5000L)
    val poked = Pet.poked
    val fresh = System.currentTimeMillis() - poked < 2500
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    val asleep = !fresh && (now - poked > 90_000L || hour < 6)
    val still = LocalSaver.current
    var blink by remember { mutableStateOf(false) }
    var look by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(asleep, still) {
        look = 0f
        if (asleep || still) return@LaunchedEffect
        while (true) {
            delay((2200L..5200L).random())
            blink = true; delay(130); blink = false
            if (Math.random() < 0.45) look = listOf(-1f, 0f, 1f).random()
        }
    }
    // يرجع من "متفاجئ" لعادي بعد شوي
    var surprise by remember { mutableStateOf(false) }
    LaunchedEffect(poked) { if (fresh) { surprise = true; delay(1600); surprise = false } }
    val open by animateFloatAsState(
        when { asleep || blink -> 0.14f; surprise -> 1.25f; else -> 1f }, spring(0.55f, 500f), label = "eye",
    )
    val lx by animateFloatAsState(look, tween(380), label = "look")
    Row(Modifier.size(g.compactW().dp, H.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(side.dp), contentAlignment = Alignment.CenterEnd) {
            Eye(open, lx, (H * 0.62f).dp, Modifier.padding(end = (H * 0.25f).dp))
        }
        Spacer(Modifier.width(g.gap().dp))
        Box(Modifier.width(side.dp), contentAlignment = Alignment.CenterStart) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Eye(open, lx, (H * 0.62f).dp, Modifier.padding(start = (H * 0.25f).dp))
                if (asleep) Text("z", style = ts(H * 0.32f, FontWeight.Bold, Gray), modifier = Modifier.padding(start = 4.dp))
            }
        }
    }
}

@Composable
private fun Eye(open: Float, look: Float, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val ew = this.size.width * 0.42f
        val eh = (this.size.height * 0.78f * open).coerceAtLeast(2f)
        val x = (this.size.width - ew) / 2f + look * this.size.width * 0.16f
        val y = (this.size.height - eh) / 2f
        drawRoundRect(Color.White, Offset(x, y), Size(ew, eh), CornerRadius(ew / 2f, ew / 2f))
    }
}

/** بطارية تنبض بالأحمر، وتعبيتها على قد النسبة */
@Composable
private fun BatteryAnim(level: Int, size: Dp, wide: Float = 1f) {
    val still = LocalSaver.current
    val pulse = rememberInfiniteTransition(label = "bat")
    val a by pulse.animateFloat(1f, 0.35f, infiniteRepeatable(tween(650), RepeatMode.Reverse), label = "batA")
    val red = Color(Accents.RED)
    Canvas(Modifier.size(size * wide, size)) {
        val w = this.size.width; val h = this.size.height
        val bw = w * 0.86f; val bh = h * 0.52f
        val top = (h - bh) / 2f
        val sw = (h * 0.07f).coerceAtLeast(1.5f)
        val r = bh * 0.28f
        drawRoundRect(Color.White.copy(alpha = 0.85f), Offset(sw / 2f, top), Size(bw, bh), CornerRadius(r, r), style = Stroke(sw))
        drawRoundRect(Color.White.copy(alpha = 0.85f), Offset(bw + sw, top + bh * 0.3f), Size(w * 0.07f, bh * 0.4f), CornerRadius(r / 2f, r / 2f))
        val pad = sw * 1.6f
        val fill = ((bw - pad * 2) * (level.coerceIn(3, 100) / 100f))
        drawRoundRect(red.copy(alpha = if (still) 1f else a), Offset(sw / 2f + pad, top + pad), Size(fill, bh - pad * 2), CornerRadius(r / 2f, r / 2f))
    }
}

@Composable
private fun BatteryFull(a: Act) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        BatteryAnim(a.level, 34.dp, wide = 1.8f)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(a.title, style = ts(16f, FontWeight.Bold))
            Text(a.text, style = ts(13.5f, color = Color(0xFFD4D4D8)))
        }
        Text("${a.level.coerceAtLeast(0)}%", style = ts(22f, FontWeight.Bold, Color(Accents.RED)))
    }
}

/** نقطة خضرا للكاميرا، وبرتقالية للمايك */
@Composable
private fun PrivacyDots(level: Int, size: Dp) {
    Row(Modifier.height(size), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(size * 0.18f)) {
        if (level and 1 != 0) Box(Modifier.size(size * 0.42f).clip(CircleShape).background(Color(Accents.GREEN)))
        if (level and 2 != 0) Box(Modifier.size(size * 0.42f).clip(CircleShape).background(Color(Accents.ORANGE)))
    }
}

/** شريط التحديثات الحية: كل مرحلة بلونها، والنقاط عليه، ودائرة بيضا وين وصلت */
@Composable
private fun SegmentBar(a: Act, progress: Float, c: Color) {
    Canvas(Modifier.fillMaxWidth().height(14.dp)) {
        val w = size.width; val h = 6.dp.toPx(); val y = (size.height - h) / 2f
        val gap = 2.dp.toPx()
        var x = 0f
        a.segments.forEach { (len, col) ->
            val sw = (w * len - gap).coerceAtLeast(1f)
            val color = if (col != 0) Color(col) else c
            drawRoundRect(color.copy(alpha = 0.3f), Offset(x, y), Size(sw, h), CornerRadius(h / 2f, h / 2f))
            val filled = ((progress * w) - x).coerceIn(0f, sw)
            if (filled > 0f) drawRoundRect(color, Offset(x, y), Size(filled, h), CornerRadius(h / 2f, h / 2f))
            x += w * len
        }
        a.points.forEach { (pos, col) ->
            drawCircle(if (col != 0) Color(col) else c, 4.dp.toPx(), Offset(pos * w, size.height / 2f))
            drawCircle(Color.Black, 1.8.dp.toPx(), Offset(pos * w, size.height / 2f))
        }
        drawCircle(Color.White, 5.dp.toPx(), Offset((progress * w).coerceIn(5.dp.toPx(), w - 5.dp.toPx()), size.height / 2f))
    }
}

/** شكل الجزيرة الحالي (عشان نرسم حوله) */
private fun islandRect(w: Float, h: Float, top: Float, cx: Float, grow: Float) =
    RoundRect(cx - w / 2f - grow, top - grow, cx + w / 2f + grow, top + h + grow, CornerRadius(minOf(w, h) / 2f + grow, minOf(w, h) / 2f + grow))

/** حلقة حول الكبسولة تنقص مع المؤقت (تبدأ من فوق بالنص وتمشي مع عقارب الساعة) */
@Composable
private fun TimerRing(
    a: Act, aw: Animatable<Float, AnimationVector1D>, ah: Animatable<Float, AnimationVector1D>,
    aTop: Animatable<Float, AnimationVector1D>, aCorner: Animatable<Float, AnimationVector1D>, cx: Float,
) {
    val now = rememberNow(true)
    // المدة الكاملة = اللي باقي أول ما شفنا المؤقت (لو زادت، نحدثها)
    val totals = remember { HashMap<String, Long>() }
    val left = (a.chrono - now).coerceAtLeast(0L)
    val total = maxOf(totals[a.key] ?: 0L, left, 1L).also { totals[a.key] = it }
    val frac by animateFloatAsState((left.toFloat() / total).coerceIn(0f, 1f), tween(1000, easing = LinearEasing), label = "ring")
    val c = tint(a)
    Canvas(Modifier.fillMaxSize()) {
        val sw = 2.4.dp.toPx()
        val w = aw.value; val h = ah.value
        if (w <= 0f || h <= 0f) return@Canvas
        val path = Path().apply { addRoundRect(islandRect(w, h, aTop.value, cx, sw / 2f + 1.dp.toPx())) }
        val pm = PathMeasure().apply { setPath(path, false) }
        val len = pm.length
        if (len <= 0f) return@Canvas
        drawPath(path, c.copy(alpha = 0.16f), style = Stroke(sw))
        // البداية من نص الحافة اللي فوق
        val start = (w / 2f - minOf(w, h) / 2f).coerceAtLeast(0f)
        val end = start + len * frac
        val seg = Path()
        pm.getSegment(start, minOf(end, len), seg, true)
        if (end > len) pm.getSegment(0f, end - len, seg, true)
        drawPath(seg, c, style = Stroke(sw, cap = StrokeCap.Round))
    }
}

/** توهج ملون يدور حول الجزيرة وقت المساعد الصوتي يسمع */
@Composable
private fun AssistHalo(
    aw: Animatable<Float, AnimationVector1D>, ah: Animatable<Float, AnimationVector1D>,
    aTop: Animatable<Float, AnimationVector1D>, aCorner: Animatable<Float, AnimationVector1D>, cx: Float, still: Boolean,
    thin: Boolean = false,
) {
    val spin = rememberInfiniteTransition(label = "halo")
    val ang by spin.animateFloat(0f, 360f, infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "ang")
    val pulse by spin.animateFloat(0.55f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "pulse")
    val colors = intArrayOf(0xFF5AC8FA.toInt(), 0xFFBF5AF2.toInt(), 0xFFFF6482.toInt(), 0xFFFF9F0A.toInt(), 0xFF5AC8FA.toInt())
    Canvas(Modifier.fillMaxSize()) {
        val w = aw.value; val h = ah.value
        if (w <= 0f || h <= 0f) return@Canvas
        val cy = aTop.value + h / 2f
        val brush = object : ShaderBrush() {
            override fun createShader(size: Size): Shader = android.graphics.SweepGradient(cx, cy, colors, null).apply {
                setLocalMatrix(android.graphics.Matrix().apply { setRotate(if (still) 0f else ang, cx, cy) })
            }
        }
        val p = if (still) 1f else pulse
        // طبقات شفافة للتوهج، وبعدين الحد نفسه
        // iOS 27: توهج رفيع بس حول الحافة، والكرة داخل الجزيرة
        for (i in (if (thin) 1 else 3) downTo 1) {
            val g = i * 2.5.dp.toPx()
            val path = Path().apply { addRoundRect(islandRect(w, h, aTop.value, cx, g)) }
            drawPath(path, brush, alpha = 0.16f * p / i, style = Stroke(g * 1.4f))
        }
        val path = Path().apply { addRoundRect(islandRect(w, h, aTop.value, cx, 1.dp.toPx())) }
        drawPath(path, brush, alpha = 0.95f, style = Stroke(2.2.dp.toPx()))
    }
}

// ───────────── v13 ─────────────

/** كرة المساعد (مثل سيري في iOS 27): ألوان تدور وتتداخل داخل دائرة */
@Composable
private fun Orb(size: Dp) {
    val still = LocalSaver.current
    val spin = rememberInfiniteTransition(label = "orb")
    val ang by spin.animateFloat(0f, 360f, infiniteRepeatable(tween(3200, easing = LinearEasing)), label = "orbA")
    val breathe by spin.animateFloat(0.85f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "orbB")
    val cols = listOf(Color(0xFF5AC8FA), Color(0xFFBF5AF2), Color(0xFFFF6482), Color(0xFFFF9F0A))
    Canvas(Modifier.size(size)) {
        val r = this.size.minDimension / 2f * (if (still) 1f else breathe)
        val c = center
        clipPath(Path().apply { addOval(androidx.compose.ui.geometry.Rect(c, r)) }) {
            drawCircle(Color(0xFF15122A), r, c)
            cols.forEachIndexed { i, col ->
                val a = Math.toRadians((ang + i * 90f).toDouble() * (if (i % 2 == 0) 1 else -1))
                val o = Offset(c.x + (r * 0.42f * cos(a)).toFloat(), c.y + (r * 0.42f * sin(a)).toFloat())
                drawCircle(Brush.radialGradient(listOf(col.copy(alpha = 0.95f), col.copy(alpha = 0f)), o, r * 0.85f), r * 0.85f, o)
            }
            drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.55f), Color.Transparent), Offset(c.x - r * 0.3f, c.y - r * 0.35f), r * 0.5f), r * 0.5f, Offset(c.x - r * 0.3f, c.y - r * 0.35f))
        }
    }
}

@Composable
private fun AssistFull(a: Act) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Orb(52.dp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(a.title, style = ts(16f, FontWeight.Bold))
            Text(a.text, style = ts(13.5f, color = Color(0xFFD4D4D8)))
        }
    }
}

/** بطارية فيها سائل أخضر يتموج ويرتفع لين النسبة */
@Composable
private fun LiquidBattery(level: Int, size: Dp, wide: Float = 1f, big: Boolean = false) {
    val still = LocalSaver.current
    val fill = remember { Animatable(0f) }
    LaunchedEffect(level) { fill.animateTo(level.coerceIn(3, 100) / 100f, tween(if (big) 1400 else 900, easing = LinearEasing)) }
    val wave = rememberInfiniteTransition(label = "liq")
    val ph by wave.animateFloat(0f, (2 * Math.PI).toFloat(), infiniteRepeatable(tween(1300, easing = LinearEasing)), label = "liqP")
    val green = Color(Accents.GREEN)
    Canvas(Modifier.size(size * wide, size)) {
        val w = this.size.width; val h = this.size.height
        val bw = w * 0.88f; val bh = if (big) h else h * 0.56f
        val top = (h - bh) / 2f
        val r = bh * (if (big) 0.32f else 0.3f)
        val sw = (h * 0.06f).coerceAtLeast(1.5f)
        val body = Path().apply { addRoundRect(RoundRect(0f, top, bw, top + bh, CornerRadius(r, r))) }
        drawPath(body, Color.White.copy(alpha = 0.1f))
        clipPath(body) {
            val x = bw * fill.value
            val amp = if (still) 0f else bh * 0.06f
            val p = Path().apply {
                moveTo(0f, top); lineTo(0f, top + bh); lineTo(x, top + bh)
                var yy = top + bh
                while (yy > top) {
                    val dx = amp * sin(yy / bh * 6f + ph)
                    lineTo(x + dx, yy); yy -= bh / 24f
                }
                lineTo(x, top); close()
            }
            drawPath(p, Brush.horizontalGradient(listOf(Color(0xFF1E9E48), green, Color(0xFF7CF0A0)), endX = bw))
        }
        drawPath(body, Color.White.copy(alpha = 0.8f), style = Stroke(sw))
        drawRoundRect(Color.White.copy(alpha = 0.8f), Offset(bw + sw * 1.4f, top + bh * 0.32f), Size(w * 0.06f, bh * 0.36f), CornerRadius(r / 2f, r / 2f))
    }
}

@Composable
private fun ChargeFull(a: Act) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(contentAlignment = Alignment.Center) {
            LiquidBattery(a.level, 44.dp, wide = 2.3f, big = true)
            Icon(Icons.Rounded.Bolt, null, tint = Color.White, modifier = Modifier.size(24.dp).padding(end = 6.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(a.title, style = ts(16f, FontWeight.Bold))
            if (a.chip.isNotEmpty()) Text(a.chip, style = ts(13f, color = Color(0xFFD4D4D8)))
        }
        Text("${a.level.coerceAtLeast(0)}%", style = ts(24f, FontWeight.Bold, Color(Accents.GREEN)))
    }
}

/** رمز التحقق: كبير وبمسافات، وزر نسخ عريض */
@Composable
private fun OtpFull(a: Act, st: IslandState) {
    val done = a.level == 1
    Row(verticalAlignment = Alignment.CenterVertically) {
        val icon = a.icon
        if (icon != null && !done) Image(icon.asImageBitmap(), null, Modifier.size(22.dp).clip(RoundedCornerShape(6.dp)))
        else Icon(if (done) Icons.Rounded.Check else Icons.Rounded.Key, null, tint = Color(if (done) Accents.GREEN else Accents.BLUE), modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(8.dp))
        Text(if (done) a.title else t("رمز التحقق · ${a.title}", "Code · ${a.title}"), style = ts(13.5f, FontWeight.Medium, Color(0xFFD4D4D8)),
            maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    Spacer(Modifier.height(10.dp))
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(
            if (a.text.isEmpty()) t("افتح القفل عشان تشوف الرمز", "Unlock to see the code") else a.text.chunked(if (a.text.length == 6) 3 else 4).joinToString("  "),
            style = ts(if (a.text.isEmpty()) 15f else 34f, FontWeight.Bold, if (done) Color(Accents.GREEN) else Color.White).copy(letterSpacing = 3.sp),
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
        )
    }
    val copy = a.controls?.actions?.firstOrNull()
    if (copy != null && !done) {
        Spacer(Modifier.height(12.dp))
        Box(
            Modifier.fillMaxWidth().height(44.dp).clip(RoundedCornerShape(50)).background(Color(Accents.BLUE))
                .clickable { st.touchTick++; copy.second() },
            contentAlignment = Alignment.Center,
        ) { Text(copy.first, style = ts(15f, FontWeight.Bold)) }
    }
}

/** أوقات اليوم، والجاية بلون مميز */
@Composable
private fun PrayerFull(a: Act) {
    val c = tint(a)
    val now = rememberNow(true, 30_000L)
    val cal = remember(now / 3_600_000L) { java.util.Calendar.getInstance() }
    val ts = remember(cal.get(java.util.Calendar.DAY_OF_YEAR), P.prayerCity.v) { Prayer.times(cal) }
    val friday = cal.get(java.util.Calendar.DAY_OF_WEEK) == java.util.Calendar.FRIDAY
    val nextI = Prayer.next(now).first
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.Mosque, null, tint = c, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(if (a.countDown) t("صلاة ${a.title}", "${a.title}") else a.title, style = ts(16f, FontWeight.Bold))
            Text(a.text, style = ts(12.5f, color = Gray))
        }
        if (a.countDown) {
            val m = ((a.chrono - now) / 60_000L + 1).coerceAtLeast(1)
            Text(t("بعد $m د", "in ${m}m"), style = ts(16f, FontWeight.Bold, c))
        }
    }
    Spacer(Modifier.height(12.dp))
    val fmt = remember { java.text.SimpleDateFormat("h:mm", java.util.Locale.US) }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        intArrayOf(0, 2, 3, 4, 5).forEach { i ->
            val on = i == nextI
            Column(
                Modifier.clip(RoundedCornerShape(12.dp)).background(if (on) c.copy(alpha = 0.22f) else Color.Transparent)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(Prayer.name(i, friday), style = ts(11.5f, FontWeight.Medium, if (on) c else Gray))
                Text(fmt.format(java.util.Date(ts[i])), style = ts(13.5f, FontWeight.Bold, if (on) Color.White else Color(0xFFD4D4D8)))
            }
        }
    }
}

/** بيانات حية بأرقام: كل رقم في عمود */
@Composable
private fun MetricFull(a: Act) {
    val c = tint(a)
    Row(verticalAlignment = Alignment.CenterVertically) {
        val icon = a.icon
        if (icon != null) Image(icon.asImageBitmap(), null, Modifier.size(26.dp).clip(RoundedCornerShape(7.dp)))
        Spacer(Modifier.width(10.dp))
        Text(a.title, style = ts(15f, FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    Spacer(Modifier.height(12.dp))
    Row(Modifier.fillMaxWidth()) {
        a.metrics.forEach { (label, value) ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(value, style = ts(20f, FontWeight.Bold, c), maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (label.isNotEmpty()) Text(label, style = ts(12f, color = Gray), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
