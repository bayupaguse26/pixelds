package me.magnum.melonds.ui.emulator.input

import android.view.MotionEvent
import me.magnum.melonds.MelonEmulator
import me.magnum.melonds.domain.model.Input
import me.magnum.melonds.domain.model.Point
import kotlin.math.abs

/**
 * PixelDs: analog kanan gamepad dipakai sebagai kamera.
 *
 * Cara kerja: gerakan analog kanan (AXIS_RX / AXIS_RY) diubah menjadi sentuhan drag
 * di layar sentuh DS. Game yang menggerakkan kamera dengan cara drag layar sentuh
 * akan merespons analog kanan seperti jari yang menyeret layar.
 *
 * - Ada deadzone kecil supaya drift analog tidak menggerakkan kamera sendiri.
 * - Sentuhan dimulai (ACTION_DOWN) saat analog pertama kali digerakkan, lalu
 *   titik sentuh digeser selama analog ditahan.
 * - Saat analog kembali ke tengah, sentuhan dilepas (ACTION_UP).
 * - Titik sentuh dipertahankan antar drag, jadi gerakannya relatif seperti mouse.
 *
 * Hanya berfungsi di game yang kameranya digerakkan lewat drag layar sentuh.
 * Game yang kameranya memakai tombol atau D-pad tidak terpengaruh.
 */
class RightStickCameraHandler(
    private val inputListener: IInputListener,
    private val isEnabled: () -> Boolean,
) {
    companion object {
        // Di bawah nilai ini analog dianggap di tengah (mengabaikan drift stick)
        private const val DEADZONE = 0.25f

        // Kecepatan geser: piksel layar DS per motion event pada defleksi penuh.
        // Motion event datang puluhan kali per detik, jadi 5 px/event terasa halus.
        private const val DRAG_SPEED_PX_PER_EVENT = 5f

        // Ukuran layar sentuh DS dalam piksel
        private const val DS_TOUCH_WIDTH = 256
        private const val DS_TOUCH_HEIGHT = 192
    }

    private var isDragging = false

    // Titik sentuh virtual, mulai dari tengah layar
    private val touchPoint = Point(DS_TOUCH_WIDTH / 2, DS_TOUCH_HEIGHT / 2)

    /**
     * Proses motion event dari gamepad. Kembalikan true jika event dipakai
     * (analog aktif atau sebuah drag baru saja dilepas).
     */
    fun onMotionEvent(event: MotionEvent): Boolean {
        if (!isEnabled()) {
            return releaseIfDragging()
        }

        val rx = event.getAxisValue(MotionEvent.AXIS_RX)
        val ry = event.getAxisValue(MotionEvent.AXIS_RY)
        val stickActive = abs(rx) >= DEADZONE || abs(ry) >= DEADZONE

        if (!stickActive) {
            return releaseIfDragging()
        }

        if (!isDragging) {
            // Mulai sentuhan, sama seperti jari menyentuh layar
            isDragging = true
            inputListener.onKeyPress(Input.TOUCHSCREEN)
        }

        val deltaX = if (abs(rx) >= DEADZONE) rx * DRAG_SPEED_PX_PER_EVENT else 0f
        val deltaY = if (abs(ry) >= DEADZONE) ry * DRAG_SPEED_PX_PER_EVENT else 0f
        touchPoint.x = (touchPoint.x + deltaX).toInt().coerceIn(0, DS_TOUCH_WIDTH - 1)
        touchPoint.y = (touchPoint.y + deltaY).toInt().coerceIn(0, DS_TOUCH_HEIGHT - 1)
        inputListener.onTouch(touchPoint)
        return true
    }

    /**
     * Lepas sentuhan jika sedang drag. Kembalikan true jika ada drag yang dilepas.
     */
    private fun releaseIfDragging(): Boolean {
        if (!isDragging) {
            return false
        }
        isDragging = false
        inputListener.onKeyReleased(Input.TOUCHSCREEN)
        MelonEmulator.onScreenRelease()
        return true
    }
}
