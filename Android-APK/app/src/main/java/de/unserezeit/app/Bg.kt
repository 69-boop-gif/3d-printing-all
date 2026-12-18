package de.unserezeit.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Shader
import android.media.ExifInterface
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

object Bg {
    fun original(ctx: Context) = File(ctx.filesDir, "bg_original.jpg")
    fun processed(ctx: Context) = File(ctx.filesDir, "bg.jpg")

    private fun gradient(): Bitmap {
        val w = 720
        val h = 1280
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint()
        p.shader = LinearGradient(
            0f, 0f, w.toFloat(), h.toFloat(),
            intArrayOf(Color.parseColor("#FF5E7E"), Color.parseColor("#B23AC9"), Color.parseColor("#4B3DE8")),
            null, Shader.TileMode.CLAMP
        )
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
        return bmp
    }

    private fun scaleDown(b: Bitmap, maxSide: Int): Bitmap {
        val m = max(b.width, b.height)
        if (m <= maxSide) return b
        val f = maxSide.toFloat() / m
        return Bitmap.createScaledBitmap(
            b, max(1, (b.width * f).toInt()), max(1, (b.height * f).toInt()), true
        )
    }

    private fun loadBase(ctx: Context, maxSide: Int): Bitmap {
        val f = original(ctx)
        if (!f.exists()) return scaleDown(gradient(), maxSide)
        return try {
            val o = BitmapFactory.Options()
            o.inJustDecodeBounds = true
            BitmapFactory.decodeFile(f.absolutePath, o)
            var sample = 1
            while (max(o.outWidth, o.outHeight) / (sample * 2) >= maxSide) sample *= 2
            val o2 = BitmapFactory.Options()
            o2.inSampleSize = sample
            var bmp = BitmapFactory.decodeFile(f.absolutePath, o2) ?: return scaleDown(gradient(), maxSide)
            val orient = ExifInterface(f.absolutePath)
                .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            val deg = when (orient) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            if (deg != 0f) {
                val m = Matrix()
                m.postRotate(deg)
                bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
            }
            scaleDown(bmp, maxSide)
        } catch (e: Exception) {
            scaleDown(gradient(), maxSide)
        }
    }

    /** Wendet Weichzeichnen, Sättigung und Abdunkeln an. */
    fun render(ctx: Context, maxSide: Int): Bitmap {
        val src = loadBase(ctx, maxSide)
        val blur = Store.blur(ctx)
        val dim = Store.dim(ctx)
        val sat = Store.sat(ctx)

        var b = src
        if (blur > 0) {
            val f = 1f + blur * 0.3f
            repeat(2) {
                val w = max(8, (b.width / f).toInt())
                val h = max(8, (b.height / f).toInt())
                val small = Bitmap.createScaledBitmap(b, w, h, true)
                b = Bitmap.createScaledBitmap(small, src.width, src.height, true)
            }
        }

        val out = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = Paint(Paint.FILTER_BITMAP_FLAG)
        val cm = ColorMatrix()
        cm.setSaturation(sat / 100f)
        paint.colorFilter = ColorMatrixColorFilter(cm)
        canvas.drawBitmap(b, 0f, 0f, paint)
        if (dim > 0) canvas.drawColor(Color.argb(dim * 255 / 100, 0, 0, 0))
        return out
    }

    fun save(ctx: Context, bmp: Bitmap) {
        FileOutputStream(processed(ctx)).use { bmp.compress(Bitmap.CompressFormat.JPEG, 88, it) }
    }

    /** Fertiges Hintergrundbild für das Widget (klein, damit RemoteViews nicht überläuft). */
    fun forWidget(ctx: Context): Bitmap {
        val f = processed(ctx)
        val bmp = if (f.exists()) BitmapFactory.decodeFile(f.absolutePath) else null
        return scaleDown(bmp ?: render(ctx, 700), 700)
    }
}
