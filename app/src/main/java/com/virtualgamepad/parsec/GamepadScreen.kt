package com.virtualgamepad.parsec

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------------------------------------------------------------- palette

private val BgTop = Color(0xFF15171D)
private val BgBottom = Color(0xFF08090C)
private val Accent = Color(0xFF00BCF2)
private val PanelDark = Color(0xFF1B1E24)
private val PanelMid = Color(0xFF2A2E36)
private val StrokeColor = Color(0xFF3A4049)
private val LabelColor = Color(0xFFE8EAED)

private val ColorA = Color(0xFF3BA55D)
private val ColorB = Color(0xFFD93025)
private val ColorX = Color(0xFF3B82F6)
private val ColorY = Color(0xFFF2C200)

// ---------------------------------------------------------------- screen

@Composable
fun GamepadScreen(state: GamepadState, onOpenSettings: () -> Unit) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgTop, BgBottom)))
    ) {
        val w = maxWidth
        val h = maxHeight
        val margin = 14.dp
        val stick = minOf(h * 0.44f, 178.dp).coerceAtLeast(92.dp)
        val cluster = stick * 1.10f
        val dpadSize = stick * 0.86f
        val shoulderWidth = 58.dp
        val shoulderHeight = 32.dp
        val bottomY = h - stick - margin

        // ---- top row: triggers/shoulders, system buttons, settings
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ShoulderButton(
                    label = "LT",
                    modifier = Modifier.width(shoulderWidth).height(shoulderHeight),
                    onChange = { state.leftTrigger = if (it) 1f else 0f }
                )
                ShoulderButton(
                    label = "LB",
                    modifier = Modifier.width(shoulderWidth).height(shoulderHeight),
                    onChange = { state.setButton(GamepadButton.LB, it) }
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShoulderButton(
                    label = "BACK",
                    modifier = Modifier.width(54.dp).height(26.dp),
                    fontSize = 10.sp,
                    onChange = { state.setButton(GamepadButton.BACK, it) }
                )
                ShoulderButton(
                    label = "GUIDE",
                    modifier = Modifier.width(58.dp).height(26.dp),
                    fontSize = 10.sp,
                    onChange = { state.setButton(GamepadButton.GUIDE, it) }
                )
                ShoulderButton(
                    label = "START",
                    modifier = Modifier.width(58.dp).height(26.dp),
                    fontSize = 10.sp,
                    onChange = { state.setButton(GamepadButton.START, it) }
                )
                ShoulderButton(
                    label = "\u2699",
                    modifier = Modifier.width(34.dp).height(26.dp),
                    fontSize = 14.sp,
                    onChange = { pressed -> if (pressed) onOpenSettings() }
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ShoulderButton(
                    label = "RT",
                    modifier = Modifier.width(shoulderWidth).height(shoulderHeight),
                    onChange = { state.rightTrigger = if (it) 1f else 0f }
                )
                ShoulderButton(
                    label = "RB",
                    modifier = Modifier.width(shoulderWidth).height(shoulderHeight),
                    onChange = { state.setButton(GamepadButton.RB, it) }
                )
            }
        }

        // ---- left analog stick
        AnalogStick(
            modifier = Modifier
                .size(stick)
                .offset(x = margin, y = bottomY),
            onMove = { x, y ->
                state.leftX = x
                state.leftY = -y
            },
            onRelease = {
                state.leftX = 0f
                state.leftY = 0f
            }
        )

        // ---- right analog stick
        AnalogStick(
            modifier = Modifier
                .size(stick)
                .offset(x = w - stick - margin, y = bottomY),
            onMove = { x, y ->
                state.rightX = x
                state.rightY = -y
            },
            onRelease = {
                state.rightX = 0f
                state.rightY = 0f
            }
        )

        // ---- L3 / R3
        PadButton(
            label = "L3",
            modifier = Modifier
                .size(34.dp)
                .offset(x = margin + 4.dp, y = bottomY - 42.dp),
            fontSize = 10.sp,
            onChange = { state.setButton(GamepadButton.L3, it) }
        )
        PadButton(
            label = "R3",
            modifier = Modifier
                .size(34.dp)
                .offset(x = w - margin - 38.dp, y = bottomY - 42.dp),
            fontSize = 10.sp,
            onChange = { state.setButton(GamepadButton.R3, it) }
        )

        // ---- D-Pad
        DPad(
            modifier = Modifier
                .size(dpadSize)
                .offset(x = margin + stick + 26.dp, y = h - dpadSize - margin - 6.dp),
            onChange = { up, down, left, right ->
                state.setButton(GamepadButton.DPAD_UP, up)
                state.setButton(GamepadButton.DPAD_DOWN, down)
                state.setButton(GamepadButton.DPAD_LEFT, left)
                state.setButton(GamepadButton.DPAD_RIGHT, right)
            }
        )

        // ---- A B X Y cluster
        AbxyCluster(
            state = state,
            modifier = Modifier
                .size(cluster)
                .offset(x = w - stick - margin - cluster - 18.dp, y = h - cluster - margin - 4.dp)
        )
    }
}

// ---------------------------------------------------------------- stick

@Composable
private fun AnalogStick(
    modifier: Modifier = Modifier,
    onMove: (Float, Float) -> Unit,
    onRelease: () -> Unit
) {
    var knob by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier.pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val radius = minOf(size.width, size.height) / 2f * 0.60f
                val center = Offset(size.width / 2f, size.height / 2f)

                fun report(position: Offset) {
                    var v = position - center
                    val length = v.getDistance()
                    if (length > radius && length > 0f) {
                        v = v * (radius / length)
                    }
                    knob = v
                    onMove(v.x / radius, v.y / radius)
                }

                report(down.position)
                down.consume()

                var active = true
                while (active) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id }
                    if (change == null || !change.pressed) {
                        active = false
                    } else {
                        report(change.position)
                        change.consume()
                    }
                }

                knob = Offset.Zero
                onRelease()
            }
        }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            val c = Offset(size.width / 2f, size.height / 2f)
            drawCircle(PanelDark, radius = r, center = c)
            drawCircle(PanelMid, radius = r * 0.94f, center = c)
            drawCircle(StrokeColor, radius = r * 0.94f, center = c, style = Stroke(2.dp.toPx()))
            drawCircle(Color(0xFF0D0F13), radius = r * 0.40f, center = c + knob)
            drawCircle(
                Accent.copy(alpha = 0.9f),
                radius = r * 0.40f,
                center = c + knob,
                style = Stroke(2.dp.toPx())
            )
        }
    }
}

// ---------------------------------------------------------------- d-pad

@Composable
private fun DPad(
    modifier: Modifier = Modifier,
    onChange: (up: Boolean, down: Boolean, left: Boolean, right: Boolean) -> Unit
) {
    var up by remember { mutableStateOf(false) }
    var down by remember { mutableStateOf(false) }
    var left by remember { mutableStateOf(false) }
    var right by remember { mutableStateOf(false) }

    fun apply(u: Boolean, d: Boolean, l: Boolean, r: Boolean) {
        if (u == up && d == down && l == left && r == right) return
        up = u
        down = d
        left = l
        right = r
        onChange(u, d, l, r)
    }

    Box(
        modifier = modifier.pointerInput(Unit) {
            awaitEachGesture {
                val downEvent = awaitFirstDown(requireUnconsumed = false)
                val dead = minOf(size.width, size.height) * 0.10f

                fun evaluate(position: Offset) {
                    val dx = position.x - size.width / 2f
                    val dy = position.y - size.height / 2f
                    apply(dy < -dead, dy > dead, dx < -dead, dx > dead)
                }

                evaluate(downEvent.position)
                downEvent.consume()

                var active = true
                while (active) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == downEvent.id }
                    if (change == null || !change.pressed) {
                        active = false
                    } else {
                        evaluate(change.position)
                        change.consume()
                    }
                }
                apply(false, false, false, false)
            }
        }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val s = size.minDimension
            val arm = s * 0.33f
            val gap = s * 0.015f
            val radius = CornerRadius(7.dp.toPx())

            fun draw(color: Color, x: Float, y: Float, w: Float, h: Float) {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(x, y),
                    size = Size(w, h),
                    cornerRadius = radius
                )
            }

            draw(if (up) Accent else PanelMid, (s - arm) / 2f, 0f, arm, s / 2f - gap)
            draw(if (down) Accent else PanelMid, (s - arm) / 2f, s / 2f + gap, arm, s / 2f - gap)
            draw(if (left) Accent else PanelMid, 0f, (s - arm) / 2f, s / 2f - gap, arm)
            draw(if (right) Accent else PanelMid, s / 2f + gap, (s - arm) / 2f, s / 2f - gap, arm)
            drawCircle(PanelDark, radius = arm * 0.28f, center = Offset(s / 2f, s / 2f))
        }
    }
}

// ---------------------------------------------------------------- A/B/X/Y

@Composable
private fun AbxyCluster(state: GamepadState, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier) {
        val s = maxWidth
        val b = s * 0.40f
        val mid = (s - b) / 2f

        PadButton(
            label = "Y",
            modifier = Modifier.size(b).offset(x = mid, y = 0.dp),
            color = ColorY,
            onChange = { state.setButton(GamepadButton.Y, it) }
        )
        PadButton(
            label = "X",
            modifier = Modifier.size(b).offset(x = 0.dp, y = mid),
            color = ColorX,
            onChange = { state.setButton(GamepadButton.X, it) }
        )
        PadButton(
            label = "B",
            modifier = Modifier.size(b).offset(x = s - b, y = mid),
            color = ColorB,
            onChange = { state.setButton(GamepadButton.B, it) }
        )
        PadButton(
            label = "A",
            modifier = Modifier.size(b).offset(x = mid, y = s - b),
            color = ColorA,
            onChange = { state.setButton(GamepadButton.A, it) }
        )
    }
}

// ---------------------------------------------------------------- buttons

@Composable
private fun PadButton(
    label: String,
    modifier: Modifier = Modifier,
    color: Color = Accent,
    fontSize: TextUnit = 16.sp,
    onChange: (Boolean) -> Unit
) {
    Pressable(onChange = onChange, modifier = modifier) { pressed ->
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            val c = Offset(size.width / 2f, size.height / 2f)
            drawCircle(color.copy(alpha = if (pressed) 0.90f else 0.35f), radius = r, center = c)
            drawCircle(color, radius = r - 1.dp.toPx(), center = c, style = Stroke(2.dp.toPx()))
        }
        Text(
            text = label,
            color = LabelColor,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ShoulderButton(
    label: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 13.sp,
    onChange: (Boolean) -> Unit
) {
    Pressable(onChange = onChange, modifier = modifier) { pressed ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(9.dp))
                .background(if (pressed) Accent.copy(alpha = 0.45f) else PanelDark)
                .border(
                    width = 1.5.dp,
                    color = if (pressed) Accent else StrokeColor,
                    shape = RoundedCornerShape(9.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = LabelColor,
                fontSize = fontSize,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * Reports a boolean press state while a finger is held on the composable.
 */
@Composable
private fun Pressable(
    modifier: Modifier = Modifier,
    onChange: (Boolean) -> Unit,
    content: @Composable BoxScope.(pressed: Boolean) -> Unit
) {
    var pressed by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                pressed = true
                onChange(true)
                down.consume()

                var active = true
                while (active) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id }
                    if (change == null || !change.pressed) {
                        active = false
                    } else {
                        change.consume()
                    }
                }

                pressed = false
                onChange(false)
            }
        },
        contentAlignment = Alignment.Center
    ) {
        content(pressed)
    }
}