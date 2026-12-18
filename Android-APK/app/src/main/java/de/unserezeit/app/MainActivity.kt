package de.unserezeit.app

import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.GestureDetector
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import java.text.NumberFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.abs

class MainActivity : Activity() {

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var bgView: ImageView
    private lateinit var content: LinearLayout
    private lateinit var topText: TextView
    private lateinit var bigText: TextView
    private lateinit var labelText: TextView
    private lateinit var detailText: TextView
    private lateinit var dots: LinearLayout
    private lateinit var panel: ScrollView
    private lateinit var dateBtn: Button
    private lateinit var timeBtn: Button

    private var page = 0
    private val pageCount = 8
    private val nf = NumberFormat.getInstance(Locale.GERMANY)
    private val dateFmt = DateTimeFormatter.ofPattern("dd.MM.yyyy")
    private val timeFmt = DateTimeFormatter.ofPattern("HH:mm")

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private val ticker = object : Runnable {
        override fun run() {
            render()
            handler.postDelayed(this, 250)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION

        val root = FrameLayout(this)
        root.setBackgroundColor(Color.BLACK)

        bgView = ImageView(this)
        bgView.scaleType = ImageView.ScaleType.CENTER_CROP
        root.addView(bgView, FrameLayout.LayoutParams(-1, -1))

        // Hauptanzeige (wischbar)
        content = LinearLayout(this)
        content.orientation = LinearLayout.VERTICAL
        content.gravity = Gravity.CENTER
        content.setPadding(dp(24), dp(80), dp(24), dp(80))

        topText = text(18f, false)
        topText.text = "♥ Wir sind zusammen seit"
        bigText = text(64f, true)
        labelText = text(26f, false)
        detailText = text(15f, false)
        detailText.alpha = 0.85f
        dots = LinearLayout(this)
        dots.gravity = Gravity.CENTER
        for (i in 0 until pageCount) {
            val d = View(this)
            val lp = LinearLayout.LayoutParams(dp(8), dp(8))
            lp.setMargins(dp(4), 0, dp(4), 0)
            dots.addView(d, lp)
        }

        content.addView(topText)
        content.addView(bigText)
        content.addView(labelText)
        content.addView(space(dp(18)))
        content.addView(detailText)
        content.addView(space(dp(28)))
        content.addView(dots)
        root.addView(content, FrameLayout.LayoutParams(-1, -1))

        // Zahnrad-Button
        val gear = TextView(this)
        gear.text = "⚙"
        gear.textSize = 26f
        gear.setTextColor(Color.WHITE)
        gear.gravity = Gravity.CENTER
        gear.background = rounded(Color.argb(110, 0, 0, 0), 100f)
        val glp = FrameLayout.LayoutParams(dp(48), dp(48), Gravity.TOP or Gravity.END)
        glp.setMargins(0, dp(44), dp(16), 0)
        gear.setOnClickListener {
            panel.visibility = if (panel.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }
        root.addView(gear, glp)

        buildPanel(root)

        val gd = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent): Boolean = true
            override fun onFling(e1: MotionEvent?, e2: MotionEvent, vx: Float, vy: Float): Boolean {
                if (abs(vx) > abs(vy) && abs(vx) > 400) {
                    go(if (vx < 0) 1 else -1)
                    return true
                }
                return false
            }
            override fun onSingleTapUp(e: MotionEvent): Boolean {
                panel.visibility = View.GONE
                return true
            }
        })
        root.setOnTouchListener { _, e -> gd.onTouchEvent(e) }

        setContentView(root)

        bgView.setImageBitmap(Bg.render(this, 900))
        refreshButtons()
    }

    private fun buildPanel(root: FrameLayout) {
        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        box.setPadding(dp(20), dp(20), dp(20), dp(28))

        val h = text(18f, true)
        h.text = "Einstellungen"
        h.gravity = Gravity.START
        box.addView(h)
        box.addView(space(dp(10)))

        dateBtn = button("")
        dateBtn.setOnClickListener {
            val s = Store.start(this)
            DatePickerDialog(this, { _, y, m, d ->
                val o = Store.start(this)
                Store.setStart(this, LocalDateTime.of(y, m + 1, d, o.hour, o.minute, 0))
                refreshButtons()
                LoveWidget.updateAll(this)
            }, s.year, s.monthValue - 1, s.dayOfMonth).show()
        }
        timeBtn = button("")
        timeBtn.setOnClickListener {
            val s = Store.start(this)
            TimePickerDialog(this, { _, hh, mm ->
                val o = Store.start(this)
                Store.setStart(this, o.withHour(hh).withMinute(mm).withSecond(0))
                refreshButtons()
                LoveWidget.updateAll(this)
            }, s.hour, s.minute, true).show()
        }
        val pick = button("🖼  Hintergrundbild wählen")
        pick.setOnClickListener {
            val i = Intent(Intent.ACTION_GET_CONTENT)
            i.type = "image/*"
            startActivityForResult(Intent.createChooser(i, "Bild wählen"), 1)
        }
        val reset = button("↺  Standard-Hintergrund")
        reset.setOnClickListener {
            Bg.original(this).delete()
            fullRefresh()
        }

        box.addView(dateBtn)
        box.addView(timeBtn)
        box.addView(pick)
        box.addView(reset)
        box.addView(space(dp(8)))

        box.addView(slider("Weichzeichnen", 100, Store.blur(this), { Store.setBlur(this, it); previewRefresh() }, { fullRefresh() }))
        box.addView(slider("Abdunkeln", 85, Store.dim(this), { Store.setDim(this, it); previewRefresh() }, { fullRefresh() }))
        box.addView(slider("Farbsättigung", 100, Store.sat(this), { Store.setSat(this, it); previewRefresh() }, { fullRefresh() }))

        val done = button("Fertig")
        done.setOnClickListener { panel.visibility = View.GONE }
        box.addView(done)

        panel = ScrollView(this)
        panel.addView(box)
        val bg = GradientDrawable()
        bg.setColor(Color.argb(225, 18, 18, 24))
        bg.cornerRadii = floatArrayOf(40f, 40f, 40f, 40f, 0f, 0f, 0f, 0f)
        panel.background = bg
        panel.visibility = View.GONE
        val lp = FrameLayout.LayoutParams(-1, (resources.displayMetrics.heightPixels * 0.6f).toInt(), Gravity.BOTTOM)
        root.addView(panel, lp)
    }

    private fun slider(label: String, max: Int, value: Int, onChange: (Int) -> Unit, onDone: () -> Unit): View {
        val l = LinearLayout(this)
        l.orientation = LinearLayout.VERTICAL
        val t = text(14f, false)
        t.gravity = Gravity.START
        t.text = "$label: $value"
        val sb = SeekBar(this)
        sb.max = max
        sb.progress = value
        sb.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar, p: Int, fromUser: Boolean) {
                t.text = "$label: $p"
                if (fromUser) onChange(p)
            }
            override fun onStartTrackingTouch(s: SeekBar) {}
            override fun onStopTrackingTouch(s: SeekBar) {
                onChange(s.progress)
                onDone()
            }
        })
        l.addView(t)
        l.addView(sb)
        l.setPadding(0, dp(6), 0, dp(6))
        return l
    }

    private fun previewRefresh() {
        bgView.setImageBitmap(Bg.render(this, 420))
    }

    private fun fullRefresh() {
        val bmp = Bg.render(this, 900)
        Bg.save(this, bmp)
        bgView.setImageBitmap(bmp)
        LoveWidget.updateAll(this)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1 && resultCode == RESULT_OK && data?.data != null) {
            try {
                contentResolver.openInputStream(data.data!!)?.use { input ->
                    Bg.original(this).outputStream().use { input.copyTo(it) }
                }
                fullRefresh()
            } catch (e: Exception) {
                Toast.makeText(this, "Bild konnte nicht geladen werden", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun refreshButtons() {
        val s = Store.start(this)
        dateBtn.text = "📅  Datum: ${s.format(dateFmt)}"
        timeBtn.text = "🕒  Uhrzeit: ${s.format(timeFmt)}"
    }

    private fun go(dir: Int) {
        val np = page + dir
        if (np < 0 || np >= pageCount) return
        val w = content.width.toFloat()
        content.animate().translationX(-dir * w * 0.4f).alpha(0f).setDuration(120).withEndAction {
            page = np
            render()
            content.translationX = dir * w * 0.4f
            content.animate().translationX(0f).alpha(1f).setDuration(160).start()
        }.start()
    }

    private fun render() {
        val s = Store.start(this)
        val now = Calc.clampNow(s)
        val secs = Calc.totalSeconds(s, now)
        fun f(v: Long) = nf.format(v)

        when (page) {
            0 -> {
                val p = Calc.parts(s, now)
                bigText.textSize = 34f
                bigText.text = Calc.allLines(p).joinToString("\n")
                labelText.text = ""
            }
            1 -> show(f(ChronoUnit.YEARS.between(s, now)), "Jahre")
            2 -> show(f(ChronoUnit.MONTHS.between(s, now)), "Monate")
            3 -> show(f(secs / 86400 / 7), "Wochen")
            4 -> show(f(secs / 86400), "Tage")
            5 -> show(f(secs / 3600), "Stunden")
            6 -> show(f(secs / 60), "Minuten")
            7 -> show(f(secs), "Sekunden")
        }
        detailText.text = "seit ${s.format(dateFmt)}, ${s.format(timeFmt)} Uhr"
        for (i in 0 until pageCount) {
            val d = dots.getChildAt(i)
            d.background = rounded(if (i == page) Color.WHITE else Color.argb(100, 255, 255, 255), 100f)
        }
    }

    private fun show(big: String, label: String) {
        bigText.textSize = if (big.length > 9) 44f else 64f
        bigText.text = big
        labelText.text = label
    }

    private fun text(size: Float, bold: Boolean): TextView {
        val t = TextView(this)
        t.setTextColor(Color.WHITE)
        t.textSize = size
        t.gravity = Gravity.CENTER
        t.setShadowLayer(8f, 0f, 2f, Color.argb(160, 0, 0, 0))
        if (bold) t.typeface = Typeface.DEFAULT_BOLD
        return t
    }

    private fun button(label: String): Button {
        val b = Button(this)
        b.text = label
        b.isAllCaps = false
        b.setTextColor(Color.WHITE)
        b.background = rounded(Color.argb(90, 255, 255, 255), 30f)
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(50))
        lp.setMargins(0, dp(4), 0, dp(4))
        b.layoutParams = lp
        return b
    }

    private fun rounded(color: Int, r: Float): GradientDrawable {
        val g = GradientDrawable()
        g.setColor(color)
        g.cornerRadius = r
        return g
    }

    private fun space(h: Int): View {
        val v = View(this)
        v.layoutParams = LinearLayout.LayoutParams(1, h)
        return v
    }

    override fun onResume() {
        super.onResume()
        handler.post(ticker)
        LoveWidget.updateAll(this)
        LoveWidget.schedule(this)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(ticker)
    }
}
