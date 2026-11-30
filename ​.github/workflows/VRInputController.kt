package com.nedal.vrcinema

import android.os.Handler
import android.os.Looper
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent

class VRInputController(private val onSeek: (Long) -> Unit, private val onToggle: () -> Unit, private val onVolume: (Int) -> Unit) {
    private val handler = Handler(Looper.getMainLooper()); private var lastVolume = 0L; private var longPress = false
    fun key(event: KeyEvent): Boolean { if (event.action != KeyEvent.ACTION_DOWN) return true; val now = System.currentTimeMillis(); val code = event.keyCode; if (code == KeyEvent.KEYCODE_VOLUME_UP || code == KeyEvent.KEYCODE_VOLUME_DOWN) { val delta = if (code == KeyEvent.KEYCODE_VOLUME_UP) 10_000L else -10_000L; if (now-lastVolume < 350) onToggle() else { lastVolume=now; handler.postDelayed({ if (System.currentTimeMillis()-lastVolume >= 500) { longPress=true; onVolume(if (code == KeyEvent.KEYCODE_VOLUME_UP) 1 else -1) } }, 520); onSeek(delta) }; return true }; if (code == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE || code == KeyEvent.KEYCODE_BUTTON_A || code == KeyEvent.KEYCODE_ENTER) { onToggle(); return true }; return false }
    fun motion(event: MotionEvent): Boolean { if (event.action == MotionEvent.ACTION_UP && event.buttonState and MotionEvent.BUTTON_PRIMARY != 0) onToggle(); if (event.action == MotionEvent.ACTION_SCROLL) { val dy=event.getAxisValue(MotionEvent.AXIS_VSCROLL); if (dy != 0f) onSeek(if (dy > 0) 10_000L else -10_000L) }; return false }
}
