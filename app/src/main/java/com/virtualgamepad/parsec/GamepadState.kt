package com.virtualgamepad.parsec

import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

/**
 * Bitmask order used by the UDP protocol. Keep in sync with pc_receiver/receiver.py.
 */
enum class GamepadButton(val bit: Int) {
    A(0),
    B(1),
    X(2),
    Y(3),
    LB(4),
    RB(5),
    BACK(6),
    START(7),
    L3(8),
    R3(9),
    DPAD_UP(10),
    DPAD_DOWN(11),
    DPAD_LEFT(12),
    DPAD_RIGHT(13),
    GUIDE(14);

    val mask: Int get() = 1 shl bit
}

/**
 * Live controller state. Written from gesture callbacks, read from the sender thread,
 * so every field is volatile and the button mask is an AtomicInteger.
 */
class GamepadState {

    @Volatile var leftX: Float = 0f
    @Volatile var leftY: Float = 0f
    @Volatile var rightX: Float = 0f
    @Volatile var rightY: Float = 0f
    @Volatile var leftTrigger: Float = 0f
    @Volatile var rightTrigger: Float = 0f

    private val buttons = AtomicInteger(0)

    fun setButton(button: GamepadButton, pressed: Boolean) {
        while (true) {
            val current = buttons.get()
            val next = if (pressed) current or button.mask else current and button.mask.inv()
            if (buttons.compareAndSet(current, next)) return
        }
    }

    fun isPressed(button: GamepadButton): Boolean = (buttons.get() and button.mask) != 0

    fun buttonMask(): Int = buttons.get()

    fun reset() {
        leftX = 0f
        leftY = 0f
        rightX = 0f
        rightY = 0f
        leftTrigger = 0f
        rightTrigger = 0f
        buttons.set(0)
    }

    /**
     * Wire format (newline terminated ASCII):
     * G|seq|LX|LY|RX|RY|LT|RT|mask
     * Analog values are -1..1, triggers 0..1, Y axis points up.
     */
    fun toPacket(sequence: Int): String {
        val mask = buttons.get()
        return String.format(
            Locale.US,
            "G|%d|%.3f|%.3f|%.3f|%.3f|%.3f|%.3f|%d\n",
            sequence, leftX, leftY, rightX, rightY, leftTrigger, rightTrigger, mask
        )
    }
}