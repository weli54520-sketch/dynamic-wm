package com.wm.dynamic.island

import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.graphics.Rect

/**
 * سحب قوي لتحت على الجزيرة = نفتح التطبيق في نافذة عائمة صغيرة (Pop-up view حق سامسونج).
 * تجريبي: نطلب من النظام نافذة بمقاس معين. لو الجوال ما يدعم النوافذ العائمة، يفتح التطبيق عادي.
 */
object Popup {
    /** وضع النافذة العائمة في أندرويد (WINDOWING_MODE_FREEFORM) */
    private const val FREEFORM = 5

    fun open(ctx: Context, pkg: String): Boolean {
        val launch = try { ctx.packageManager.getLaunchIntentForPackage(pkg) } catch (_: Exception) { null } ?: return false
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val dm = ctx.resources.displayMetrics
        val w = (dm.widthPixels * 0.82f).toInt()
        val h = (dm.heightPixels * 0.55f).toInt()
        val left = (dm.widthPixels - w) / 2
        val top = (dm.heightPixels * 0.16f).toInt()
        val opts = ActivityOptions.makeBasic().setLaunchBounds(Rect(left, top, left + w, top + h))
        // الدالة مخفية في أندرويد، نجربها، ولو رفضها النظام نكمل بالمقاس بس
        try {
            ActivityOptions::class.java.getMethod("setLaunchWindowingMode", Int::class.javaPrimitiveType).invoke(opts, FREEFORM)
        } catch (_: Throwable) {}
        return try {
            ctx.startActivity(launch, opts.toBundle()); true
        } catch (_: Exception) {
            try { ctx.startActivity(launch); true } catch (_: Exception) { false }
        }
    }
}
