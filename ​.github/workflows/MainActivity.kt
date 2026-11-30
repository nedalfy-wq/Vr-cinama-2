package com.nedal.vrcinema

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.*
import android.opengl.GLSurfaceView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : AppCompatActivity() {
    private lateinit var gl: GLSurfaceView
    private lateinit var renderer: VRRenderer
    private lateinit var controller: VRPlayerController
    private lateinit var settingsManager: VRSettingsManager
    private lateinit var settings: VRSettings
    private lateinit var subtitleText: TextView
    private lateinit var controls: LinearLayout
    private val handler = Handler(Looper.getMainLooper())
    private var input: VRInputController? = null

    private val videoPicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let(controller::setVideo) }
    private val subtitlePicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { selected -> Thread {
            val cues = SubtitleParser().parse(this, selected)
            runOnUiThread { controller.setSubtitles(cues, settings.subtitleOffsetMs); Toast.makeText(this, "تم تحميل ${cues.size} مقطع ترجمة", Toast.LENGTH_SHORT).show() }
        }.start() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        settingsManager = VRSettingsManager(this)
        settings = settingsManager.load()
        renderer = VRRenderer(settings)
        gl = GLSurfaceView(this).apply {
            setEGLContextClientVersion(2)
            setRenderer(renderer)
            renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        }
        controller = VRPlayerController(this, { updateSubtitle() }, {})
        controller.setSurface(renderer.videoSurface())
        input = VRInputController({ controller.seek(it) }, { controller.toggle() }, { adjustVolume(it) })
        buildUi()
        hideSystemBars()
    }

    private fun buildUi() {
        val root = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        root.addView(gl, FrameLayout.LayoutParams(-1, -1))
        subtitleText = TextView(this).apply {
            setTextColor(Color.WHITE); textSize = 22f; gravity = 17; setShadowLayer(8f, 2f, 2f, Color.BLACK)
            setBackgroundColor(0x99000000.toInt()); visibility = View.GONE
        }
        root.addView(subtitleText, FrameLayout.LayoutParams(-1, -2).apply { gravity = android.view.Gravity.BOTTOM; bottomMargin = 60 })
        controls = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(18, 12, 18, 12); setBackgroundColor(0xD91A1A24.toInt()) }
        val row = LinearLayout(this)
        addButton(row, "اختيار فيديو") { videoPicker.launch(arrayOf("video/*")) }
        addButton(row, "ترجمة SRT") { subtitlePicker.launch(arrayOf("text/*", "application/*")) }
        addButton(row, "تشغيل/إيقاف") { controller.toggle() }
        addButton(row, "SBS") { renderer.setMode(1) }
        addButton(row, "OU") { renderer.setMode(2) }
        addButton(row, "ابدأ بعد 10 ثوانٍ") { countdown() }
        controls.addView(row)
        val tuning = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        addSeek(tuning, "K1", -0.45f, 0.2f, settings.distortionK1) { settings.distortionK1 = it; settingsManager.save(settings) }
        addSeek(tuning, "الحجم", 0.4f, 1.3f, settings.screenScale) { settings.screenScale = it; settingsManager.save(settings) }
        addSeek(tuning, "IPD", -0.25f, 0.25f, settings.horizontalShift) { settings.horizontalShift = it; settingsManager.save(settings) }
        controls.addView(tuning)
        root.addView(controls, FrameLayout.LayoutParams(-1, -2).apply { gravity = android.view.Gravity.TOP })
        setContentView(root)
        gl.setOnKeyListener { _, _, event -> input?.key(event) == true }
        gl.isFocusableInTouchMode = true
        gl.requestFocus()
    }

    private fun addButton(parent: LinearLayout, title: String, action: () -> Unit) {
        parent.addView(Button(this).apply { text = title; setOnClickListener { action() } })
    }

    private fun addSeek(parent: LinearLayout, label: String, min: Float, max: Float, value: Float, onChanged: (Float) -> Unit) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        box.addView(TextView(this).apply { text = label; setTextColor(Color.WHITE) })
        val seek = SeekBar(this).apply {
            this.max = 100; progress = ((value - min) / (max - min) * 100).toInt()
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) = onChanged(min + (max - min) * p / 100f)
                override fun onStartTrackingTouch(s: SeekBar?) = Unit
                override fun onStopTrackingTouch(s: SeekBar?) = Unit
            })
        }
        box.addView(seek); parent.addView(box, LinearLayout.LayoutParams(0, -2, 1f))
    }

    private fun updateSubtitle() { val text = controller.currentSubtitle(); subtitleText.text = text; subtitleText.visibility = if (text.isEmpty()) View.GONE else View.VISIBLE; renderer.setSubtitle(text) }

    private fun countdown() {
        controls.visibility = View.GONE
        val container = gl.parent as FrameLayout
        val overlay = TextView(this).apply { setTextColor(Color.WHITE); textSize = 56f; gravity = 17; setBackgroundColor(Color.BLACK) }
        container.addView(overlay, FrameLayout.LayoutParams(-1, -1))
        var remaining = 10
        overlay.text = remaining.toString()
        val tick = object : Runnable {
            override fun run() { remaining--; if (remaining <= 0) { container.removeView(overlay); hideSystemBars() } else { overlay.text = remaining.toString(); handler.postDelayed(this, 1000) } }
        }
        handler.postDelayed(tick, 1000)
    }

    private fun adjustVolume(delta: Int) { val audio = getSystemService(AUDIO_SERVICE) as android.media.AudioManager; audio.adjustVolume(if (delta > 0) android.media.AudioManager.ADJUST_RAISE else android.media.AudioManager.ADJUST_LOWER, 0) }
    private fun hideSystemBars() { WindowCompat.setDecorFitsSystemWindows(window, false); WindowInsetsControllerCompat(window, window.decorView).let { it.hide(WindowInsetsCompat.Type.systemBars()); it.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE } }
    override fun onKeyDown(keyCode: Int, event: KeyEvent) = input?.key(event) ?: super.onKeyDown(keyCode, event)
    override fun dispatchGenericMotionEvent(event: MotionEvent) = if (input?.motion(event) == true) true else super.dispatchGenericMotionEvent(event)
    override fun onDestroy() { controller.release(); renderer.release(); super.onDestroy() }
}
