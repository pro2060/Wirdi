package com.proart.wirdi

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import kotlin.math.abs

class ReaderActivity : AppCompatActivity() {
    private var session = -1
    private var first = 1
    private var idx = 0
    private var freeMode = false
    private var freePage = 1
    private var token = 0

    private lateinit var titleTv: TextView
    private lateinit var msgTv: TextView
    private lateinit var pageImage: ImageView
    private lateinit var pageScroll: PageScrollView
    private lateinit var prevBtn: MaterialButton
    private lateinit var nextBtn: MaterialButton
    private lateinit var doneBtn: MaterialButton
    private lateinit var settingsBtn: MaterialButton
    private lateinit var jumpBtn: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        session = intent.getIntExtra("session", -1)
        first = intent.getIntExtra("first", 1).coerceIn(1, TOTAL_PAGES)
        freeMode = intent.getBooleanExtra("free", false)
        idx = savedInstanceState?.getInt(STATE_IDX)?.coerceIn(0, 1) ?: 0
        freePage = (savedInstanceState?.getInt(STATE_FREE_PAGE)
            ?: Prefs.getFreeReaderPage(this)).coerceIn(1, TOTAL_PAGES)

        val main = LinearLayout(this)
        main.orientation = LinearLayout.VERTICAL
        main.setBackgroundColor(Ui.BG)

        titleTv = Ui.tv(this, "", 16f, true, Ui.GREEN, 4)
        titleTv.gravity = Gravity.CENTER
        titleTv.setPadding(0, Ui.dp(this, 12), 0, 0)
        main.addView(titleTv)

        val frame = FrameLayout(this)
        frame.layoutParams = LinearLayout.LayoutParams(Ui.MATCH, 0, 1f)
        pageScroll = PageScrollView(this)
        pageScroll.layoutParams = FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH)
        pageImage = ImageView(this).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            layoutParams = FrameLayout.LayoutParams(Ui.MATCH, Ui.WRAP)
        }
        pageScroll.addView(pageImage)
        pageScroll.onPageSwipe = { towardNext ->
            if (towardNext) goNext() else goPrevious()
        }
        msgTv = Ui.tv(this, "", 14f, false, Ui.MUTED, 0)
        msgTv.gravity = Gravity.CENTER
        msgTv.setPadding(Ui.dp(this, 24), 0, Ui.dp(this, 24), 0)
        val mlp = FrameLayout.LayoutParams(Ui.WRAP, Ui.WRAP)
        mlp.gravity = Gravity.CENTER
        msgTv.layoutParams = mlp
        frame.addView(pageScroll)
        frame.addView(msgTv)
        main.addView(frame)

        val bar = LinearLayout(this)
        bar.orientation = LinearLayout.VERTICAL
        bar.setPadding(Ui.dp(this, 12), Ui.dp(this, 4), Ui.dp(this, 12), Ui.dp(this, 4))
        val hint = Ui.tv(this, "اسحب يمينًا للتالية ويسارًا للسابقة", 12f, false, Ui.MUTED, 4)
        hint.gravity = Gravity.CENTER
        bar.addView(hint)
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        prevBtn = Ui.btn(this, "السابقة", false) { goPrevious() }
        nextBtn = Ui.btn(this, "التالية", false) { goNext() }
        val lp1 = LinearLayout.LayoutParams(0, Ui.WRAP, 1f)
        lp1.marginEnd = Ui.dp(this, 8)
        prevBtn.layoutParams = lp1
        nextBtn.layoutParams = LinearLayout.LayoutParams(0, Ui.WRAP, 1f)
        row.addView(prevBtn)
        row.addView(nextBtn)
        bar.addView(row)

        jumpBtn = Ui.btn(this, "انتقال إلى صفحة", false) { showPagePicker() }
        bar.addView(jumpBtn)
        doneBtn = Ui.btn(this, "تم ✓ — أتممت الجلسة") {
            Scheduler.confirm(this, session)
            finish()
        }
        bar.addView(doneBtn)
        settingsBtn = Ui.btn(this, "فتح الإعدادات لاختيار المصحف", true) {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        bar.addView(settingsBtn)
        main.addView(bar)

        setContentView(main)
        main.layoutDirection = View.LAYOUT_DIRECTION_RTL
        Ui.applyInsets(main)
        updateControls()
    }

    override fun onResume() {
        super.onResume()
        show()
    }

    override fun onPause() {
        if (freeMode) Prefs.setFreeReaderPage(this, freePage)
        super.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(STATE_IDX, idx)
        outState.putInt(STATE_FREE_PAGE, freePage)
        super.onSaveInstanceState(outState)
    }

    private fun currentPage(): Int = if (freeMode) freePage
        else if (idx == 0) first else Prefs.secondPage(first)

    private fun goNext() {
        if (freeMode) {
            if (freePage < TOTAL_PAGES) setFreePage(freePage + 1)
        } else if (idx == 0) {
            idx = 1
            show()
        }
    }

    private fun goPrevious() {
        if (freeMode) {
            if (freePage > 1) setFreePage(freePage - 1)
        } else if (idx == 1) {
            idx = 0
            show()
        }
    }

    private fun setFreePage(page: Int) {
        if (page !in 1..TOTAL_PAGES) return
        freePage = page
        Prefs.setFreeReaderPage(this, page)
        show()
    }

    private fun showPagePicker() {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            hint = "1–$TOTAL_PAGES"
            setText(currentPage().toString())
            setSelection(text.length)
        }
        AlertDialog.Builder(this)
            .setTitle("انتقال إلى صفحة")
            .setView(input)
            .setNegativeButton("إلغاء", null)
            .setPositiveButton("انتقال") { _, _ ->
                val page = input.text.toString().trim().toIntOrNull()
                if (page == null || page !in 1..TOTAL_PAGES) {
                    Toast.makeText(this, "أدخل رقمًا من 1 إلى $TOTAL_PAGES", Toast.LENGTH_SHORT).show()
                } else if (freeMode) {
                    setFreePage(page)
                } else {
                    first = page
                    idx = 0
                    show()
                }
            }
            .show()
    }

    private fun updateControls() {
        val page = currentPage()
        titleTv.text = if (freeMode) {
            "اقرأ القرآن — صفحة $page من $TOTAL_PAGES"
        } else {
            val prefix = if (session in 0..1) Prefs.sessionName(session) + " — " else ""
            prefix + "صفحة " + page + " (" + (idx + 1) + "/2)"
        }
        prevBtn.isEnabled = if (freeMode) freePage > 1 else idx > 0
        nextBtn.isEnabled = if (freeMode) freePage < TOTAL_PAGES else idx < 1
        doneBtn.visibility =
            if (!freeMode && idx == 1 && session in 0..1 && Prefs.isPending(this, session)) View.VISIBLE else View.GONE
        jumpBtn.visibility = if (freeMode) View.VISIBLE else View.GONE
    }

    private fun show() {
        val page = currentPage()
        updateControls()
        pageImage.setImageDrawable(null)
        pageScroll.scrollTo(0, 0)
        if (!Mushaf.isConfigured(this)) {
            msgTv.text = "لم تختر المصحف بعد. من الإعدادات اختر فولدر صور المصحف أو ملف PDF."
            settingsBtn.visibility = View.VISIBLE
            return
        }
        settingsBtn.visibility = View.GONE
        msgTv.text = "جارٍ التحميل…"
        token++
        val my = token
        val targetW = (resources.displayMetrics.widthPixels * 2).coerceAtMost(4800)
        Thread {
            val count = Mushaf.pageCount(this)
            val bitmap = Mushaf.load(this, page, targetW)
            runOnUiThread {
                if (isFinishing || isDestroyed || my != token) return@runOnUiThread
                if (bitmap != null) {
                    pageImage.setImageBitmap(bitmap)
                    msgTv.text = ""
                } else {
                    msgTv.text = if (count in 1 until TOTAL_PAGES && page > count) {
                        "مصدر المصحف يحتوي على $count صفحة فقط؛ الصفحة $page غير متاحة."
                    } else {
                        "تعذّر تحميل الصفحة $page. تحقّق من ملف المصحف أو أذونات الوصول وإزاحة الترقيم."
                    }
                    settingsBtn.visibility = View.VISIBLE
                }
            }
        }.start()
    }

    private class PageScrollView(context: android.content.Context) : ScrollView(context) {
        var onPageSwipe: ((towardNext: Boolean) -> Unit)? = null
        private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
        private var downX = 0f
        private var downY = 0f
        private var horizontalGesture = false

        override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.x
                    downY = event.y
                    horizontalGesture = false
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.x - downX
                    val dy = event.y - downY
                    if (abs(dx) > touchSlop && abs(dx) > abs(dy) * 1.35f) {
                        horizontalGesture = true
                        return true
                    }
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (horizontalGesture) return true
                }
            }
            return super.onInterceptTouchEvent(event)
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            if (!horizontalGesture) return super.onTouchEvent(event)
            if (event.actionMasked == MotionEvent.ACTION_UP) {
                val dx = event.x - downX
                if (abs(dx) >= maxOf(touchSlop * 2, width / 6)) {
                    onPageSwipe?.invoke(dx > 0f)
                }
                horizontalGesture = false
            } else if (event.actionMasked == MotionEvent.ACTION_CANCEL) {
                horizontalGesture = false
            }
            return true
        }
    }

    private companion object {
        const val STATE_IDX = "reader_idx"
        const val STATE_FREE_PAGE = "free_reader_page_state"
    }
}
