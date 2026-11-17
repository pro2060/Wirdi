package com.proart.wirdi

import android.graphics.Outline
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import androidx.appcompat.app.AppCompatActivity

class AboutActivity : AppCompatActivity() {

    private fun round(v: View, r: Int) {
        v.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setRoundRect(0, 0, view.width, view.height, r.toFloat())
            }
        }
        v.clipToOutline = true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scroll = ScrollView(this)
        scroll.setBackgroundColor(Ui.BG)
        scroll.isFillViewport = true
        scroll.clipToPadding = false

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.gravity = Gravity.CENTER_HORIZONTAL
        root.setPadding(Ui.dp(this, 20), Ui.dp(this, 24), Ui.dp(this, 20), Ui.dp(this, 24))
        scroll.addView(root)

        val orn = Ui.tv(this, "✦  ✦  ✦", 14f, false, Ui.GOLD, 4)
        orn.gravity = Gravity.CENTER
        root.addView(orn)

        val title = Ui.tv(this, "وِرْدي", 48f, true, Ui.GREEN, 0)
        title.gravity = Gravity.CENTER
        root.addView(title)

        val sub = Ui.tv(this, "ورد القرآن اليومي", 16f, false, Ui.GOLD, 16)
        sub.gravity = Gravity.CENTER
        root.addView(sub)

        // الصورة داخل إطار ذهبي بحواف دائرية
        val frame = LinearLayout(this)
        frame.orientation = LinearLayout.VERTICAL
        frame.setPadding(Ui.dp(this, 5), Ui.dp(this, 5), Ui.dp(this, 5), Ui.dp(this, 5))
        val bg = GradientDrawable()
        bg.cornerRadius = Ui.dp(this, 26).toFloat()
        bg.setColor(0xFFFFFFFF.toInt())
        bg.setStroke(Ui.dp(this, 2), 0xFFC9A227.toInt())
        frame.background = bg
        frame.elevation = Ui.dp(this, 4).toFloat()
        frame.layoutParams = LinearLayout.LayoutParams(Ui.MATCH, Ui.WRAP)

        val img = ImageView(this)
        img.setImageResource(R.drawable.featured_image)
        img.adjustViewBounds = true
        img.scaleType = ImageView.ScaleType.FIT_CENTER
        img.layoutParams = LinearLayout.LayoutParams(Ui.MATCH, Ui.WRAP)
        round(img, Ui.dp(this, 21))
        frame.addView(img)
        root.addView(frame)

        val cap = Ui.tv(this, "صفحتان صباحًا  •  صفحتان مساءً", 14f, false, Ui.MUTED, 0)
        cap.gravity = Gravity.CENTER
        cap.setPadding(0, Ui.dp(this, 14), 0, 0)
        root.addView(cap)

        // مسافة مرنة تدفع الشعار لأسفل الصفحة
        val spacer = View(this)
        spacer.layoutParams = LinearLayout.LayoutParams(Ui.MATCH, 0, 1f)
        root.addView(spacer)

        val line = View(this)
        line.setBackgroundColor(0xFFE3DDCF.toInt())
        val llp = LinearLayout.LayoutParams(Ui.MATCH, Ui.dp(this, 1))
        llp.topMargin = Ui.dp(this, 28)
        llp.bottomMargin = Ui.dp(this, 14)
        line.layoutParams = llp
        root.addView(line)

        val by = Ui.tv(this, "تصميم وتطوير", 12f, false, Ui.MUTED, 6)
        by.gravity = Gravity.CENTER
        root.addView(by)

        val logo = ImageView(this)
        logo.setImageResource(R.drawable.pro_art_logo)
        logo.adjustViewBounds = true
        logo.scaleType = ImageView.ScaleType.FIT_CENTER
        logo.layoutParams = LinearLayout.LayoutParams(Ui.dp(this, 200), ViewGroup.LayoutParams.WRAP_CONTENT)
        root.addView(logo)

        setContentView(scroll)
        scroll.layoutDirection = View.LAYOUT_DIRECTION_RTL
        Ui.applyInsets(scroll)
    }
}
