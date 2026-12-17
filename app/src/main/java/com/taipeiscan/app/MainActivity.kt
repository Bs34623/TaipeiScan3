package com.taipeiscan.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {
    private val bg = Color.rgb(15, 22, 35)
    private val panel = Color.rgb(27, 39, 57)
    private val muted = Color.rgb(155, 171, 193)
    private val pink = Color.rgb(244, 91, 125)
    private var running = false
    private var scans = 0
    private var bought = 0
    private lateinit var status: TextView
    private lateinit var scanCount: TextView
    private lateinit var buyCount: TextView
    private lateinit var toggle: TextView
    private lateinit var log: TextView
    private var interval = "238"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        showHome()
    }

    private fun shape(color: Int, radius: Float = 16f, stroke: Int? = null): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = radius * resources.displayMetrics.density; stroke?.let { setStroke(1, it) } }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun text(value: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false): TextView =
        TextView(this).apply { text = value; textSize = size; setTextColor(color); if (bold) setTypeface(null, Typeface.BOLD) }

    private fun base(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(12), dp(14), dp(12)); setBackgroundColor(bg)
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setPadding(dp(12), dp(10), dp(12), dp(10)); background = shape(panel, 14f)
    }

    private fun add(parent: LinearLayout, child: View, height: Int = -2, weight: Float = 0f) {
        parent.addView(child, LinearLayout.LayoutParams(-1, if (weight > 0) 0 else if (height == -2) -2 else dp(height), weight))
    }

    private fun gap(root: LinearLayout, h: Int = 8) { add(root, View(this), h) }
    private fun button(label: String, color: Int, action: () -> Unit): TextView = text(label, 14f, Color.WHITE, true).apply {
        gravity = Gravity.CENTER; background = shape(color, 12f); setPadding(dp(10), dp(11), dp(10), dp(11)); setOnClickListener { action() }
    }

    private fun showHome() {
        val root = base()
        val header = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; orientation = LinearLayout.HORIZONTAL }
        val title = text("台北扫拍 3.0", 21f, pink, true)
        header.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(text("●  本地界面", 11f, muted))
        add(root, header); gap(root, 10)

        val stateCard = card()
        status = text(if (running) "● 运行中" else "● 已停止", 13f, if (running) Color.rgb(61, 218, 160) else muted, true)
        add(stateCard, status)
        gap(stateCard, 8)
        val stats = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val left = statBlock("总扫到", scans.toString()); val right = statBlock("总买到", bought.toString())
        stats.addView(left, LinearLayout.LayoutParams(0, -2, 1f)); stats.addView(right, LinearLayout.LayoutParams(0, -2, 1f))
        add(stateCard, stats)
        gap(root, 8); add(root, stateCard)

        val metrics = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("刷新" to "0", "发单" to "0", "在途" to "0", "失败" to "0").forEach { (a,b) ->
            val v = LinearLayout(this@MainActivity).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(2, dp(7), 2, dp(7)) }
            add(v, text(b, 17f, pink, true)); add(v, text(a, 10f, muted))
            metrics.addView(v, LinearLayout.LayoutParams(0, -2, 1f))
        }
        val metricCard = card(); add(metricCard, metrics); gap(root, 8); add(root, metricCard)

        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        toggle = button(if (running) "停止运行" else "启动运行", if (running) Color.rgb(116, 55, 82) else Color.rgb(68, 61, 151)) {
            running = !running
            Toast.makeText(this@MainActivity, if (running) "界面演示：已启动" else "已停止", Toast.LENGTH_SHORT).show()
            showHome()
        }
        actions.addView(toggle, LinearLayout.LayoutParams(0, -2, 1.2f).apply { marginEnd = dp(8) })
        actions.addView(button("设置", Color.rgb(75, 65, 145)) { showSettings() }, LinearLayout.LayoutParams(0, -2, 1f))
        gap(root, 8); add(root, actions)
        gap(root, 8); add(root, button("停止并关闭悬浮窗", pink) { running = false; showHome() })
        gap(root, 12)
        val note = card(); add(note, text("运行日志", 13f, Color.WHITE, true)); gap(note, 5)
        log = text("等待操作…\n此版本为界面原型，尚未连接游戏识别与自动操作。", 11f, muted)
        add(note, log); add(root, note)
        setContentView(root)
    }

    private fun statBlock(label: String, value: String): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        addView(text(label, 11f, muted)); addView(text(value, 23f, pink, true))
    }

    private fun showSettings() {
        val root = base()
        add(root, text("设置", 21f, pink, true)); gap(root, 10)
        val statusCard = card(); add(statusCard, text(if (running) "● 运行中" else "● 已停止", 12f, muted, true)); gap(root, 8); add(root, statusCard)
        val settings = card(); add(settings, text("抢拍设置", 14f, Color.WHITE, true)); gap(settings, 10)
        add(settings, text("刷新间隔（毫秒）", 12f, muted)); gap(settings, 5)
        val input = EditText(this).apply {
            setText(interval); textSize = 15f; setTextColor(Color.WHITE); setHintTextColor(muted); hint = "输入刷新间隔"
            inputType = 2; setPadding(dp(10), dp(8), dp(10), dp(8)); background = shape(Color.rgb(19, 29, 44), 10f, Color.rgb(61, 78, 102))
        }
        add(settings, input); gap(root, 8); add(root, settings)
        val mode = card(); add(mode, text("运行模式", 14f, Color.WHITE, true)); gap(mode, 7)
        val choice = RadioGroup(this).apply { orientation = RadioGroup.VERTICAL }
        val auto = RadioButton(this).apply { text = "全自动"; textSize = 13f; setTextColor(Color.WHITE); isChecked = true; buttonTintList = android.content.res.ColorStateList.valueOf(pink) }
        choice.addView(auto); add(mode, choice); gap(root, 8); add(root, mode)
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(button("返回", Color.rgb(49, 63, 84)) { showHome() }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = dp(8) })
        row.addView(button("保存设置", Color.rgb(40, 105, 87)) {
            val v = input.text.toString().trim()
            if (v.isEmpty() || v.toLongOrNull() == null || v.toLong() <= 0) Toast.makeText(this@MainActivity, "请输入大于 0 的毫秒数", Toast.LENGTH_SHORT).show()
            else { interval = v; Toast.makeText(this@MainActivity, "已保存刷新间隔：$interval ms", Toast.LENGTH_SHORT).show(); showHome() }
        }, LinearLayout.LayoutParams(0, -2, 1.3f))
        gap(root, 10); add(root, row); gap(root, 8)
        add(root, button("停止并关闭悬浮窗", pink) { running = false; showHome() })
        setContentView(root)
    }
}
