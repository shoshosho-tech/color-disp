package com.example.colordisp

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                ColorDispScreen()
            }
        }
    }
}

@Composable
fun ColorDispScreen() {
    val view = LocalView.current
    val activity = view.context as? Activity

    var red by remember { mutableIntStateOf(255) }
    var green by remember { mutableIntStateOf(255) }
    var blue by remember { mutableIntStateOf(255) }

    var showControls by remember { mutableStateOf(true) }
    var keepScreenOn by remember { mutableStateOf(true) }
    // -1f means follow system brightness; 0.05f..1.0f overrides window brightness
    var brightness by remember { mutableFloatStateOf(-1f) }
    var showHexDialog by remember { mutableStateOf(false) }

    val currentColor = Color(red, green, blue)
    val hexString = remember(red, green, blue) {
        String.format("#%02X%02X%02X", red, green, blue)
    }
    val matchedPreset = remember(currentColor) {
        DefaultColorPresets.firstOrNull { it.color.toArgb() == currentColor.toArgb() }
    }

    // Apply keepScreenOn and brightness to the window
    DisposableEffect(keepScreenOn, brightness, activity) {
        val window = activity?.window
        if (window != null) {
            if (keepScreenOn) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
            window.attributes = window.attributes.apply {
                screenBrightness = brightness
            }
        }
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Toggle system bars together with control panel visibility
    LaunchedEffect(showControls, activity) {
        val window = activity?.window ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (showControls) {
            controller.show(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    var dragAccumulator by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(currentColor)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { showControls = !showControls }
                )
            }
            .pointerInput(currentColor) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAccumulator = 0f },
                    onHorizontalDrag = { _, dragAmount ->
                        dragAccumulator += dragAmount
                    },
                    onDragEnd = {
                        val threshold = 100f
                        if (dragAccumulator > threshold || dragAccumulator < -threshold) {
                            val currentIdx = DefaultColorPresets.indexOfFirst {
                                it.color.toArgb() == currentColor.toArgb()
                            }
                            val nextIdx = if (dragAccumulator < 0) {
                                if (currentIdx < 0) 0 else (currentIdx + 1) % DefaultColorPresets.size
                            } else {
                                if (currentIdx <= 0) DefaultColorPresets.lastIndex else currentIdx - 1
                            }
                            val nextColor = DefaultColorPresets[nextIdx].color
                            red = (nextColor.red * 255).roundToInt()
                            green = (nextColor.green * 255).roundToInt()
                            blue = (nextColor.blue * 255).roundToInt()
                        }
                    }
                )
            }
    ) {
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .safeDrawingPadding()
                .padding(16.dp)
        ) {
            ControlPanel(
                hexString = hexString,
                presetName = matchedPreset?.name,
                currentColor = currentColor,
                red = red,
                green = green,
                blue = blue,
                brightness = brightness,
                keepScreenOn = keepScreenOn,
                onSelectPreset = { presetColor ->
                    red = (presetColor.red * 255).roundToInt()
                    green = (presetColor.green * 255).roundToInt()
                    blue = (presetColor.blue * 255).roundToInt()
                },
                onRgbChange = { r, g, b ->
                    red = r
                    green = g
                    blue = b
                },
                onBrightnessChange = { brightness = it },
                onKeepScreenOnChange = { keepScreenOn = it },
                onEditHexClick = { showHexDialog = true },
                onHideControls = { showControls = false }
            )
        }
    }

    if (showHexDialog) {
        HexInputDialog(
            initialHex = hexString,
            onDismiss = { showHexDialog = false },
            onConfirm = { r, g, b ->
                red = r
                green = g
                blue = b
                showHexDialog = false
            }
        )
    }
}

@Composable
private fun ControlPanel(
    hexString: String,
    presetName: String?,
    currentColor: Color,
    red: Int,
    green: Int,
    blue: Int,
    brightness: Float,
    keepScreenOn: Boolean,
    onSelectPreset: (Color) -> Unit,
    onRgbChange: (Int, Int, Int) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onEditHexClick: () -> Unit,
    onHideControls: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color(0xDD18181B),
        tonalElevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                // Consume taps inside the panel so they don't hide the controls
                detectTapGestures { }
            }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header: color badge + HEX + hide button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(currentColor)
                        .border(1.5.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable(onClick = onEditHexClick)
                    ) {
                        Text(
                            text = hexString,
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit HEX",
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = presetName ?: "Custom (R:$red G:$green B:$blue)",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
                IconButton(onClick = onHideControls) {
                    Icon(
                        imageVector = Icons.Rounded.VisibilityOff,
                        contentDescription = "Full screen",
                        tint = Color.White
                    )
                }
            }

            // Presets row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DefaultColorPresets.forEach { preset ->
                    val isSelected = preset.color.toArgb() == currentColor.toArgb()
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(preset.color)
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) {
                                    if (preset.color.luminance() > 0.7f) Color.Black else Color.White
                                } else {
                                    Color.White.copy(alpha = 0.35f)
                                },
                                shape = CircleShape
                            )
                            .clickable { onSelectPreset(preset.color) }
                    )
                }
            }

            // RGB Sliders
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                RgbSliderRow("R", red, Color(0xFFFF5252)) { onRgbChange(it, green, blue) }
                RgbSliderRow("G", green, Color(0xFF4CAF50)) { onRgbChange(red, it, blue) }
                RgbSliderRow("B", blue, Color(0xFF448AFF)) { onRgbChange(red, green, it) }
            }

            // Brightness slider
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Brightness6,
                    contentDescription = "Brightness",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Slider(
                    value = if (brightness < 0f) 0f else brightness,
                    onValueChange = { value ->
                        onBrightnessChange(if (value < 0.05f) -1f else value)
                    },
                    valueRange = 0f..1f,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = Color.White,
                        inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (brightness < 0f) "Auto" else "${(brightness * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.width(42.dp)
                )
            }

            // Keep screen on toggle + tip
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Keep screen on",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = keepScreenOn,
                    onCheckedChange = onKeepScreenOnChange
                )
            }

            Text(
                text = "Tap screen to hide/show controls • Swipe left/right for presets",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.55f)
            )
        }
    }
}

@Composable
private fun RgbSliderRow(
    label: String,
    value: Int,
    accentColor: Color,
    onValueChange: (Int) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontFamily = FontFamily.Monospace,
            color = accentColor,
            modifier = Modifier.width(20.dp)
        )
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.roundToInt().coerceIn(0, 255)) },
            valueRange = 0f..255f,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor,
                inactiveTrackColor = Color.White.copy(alpha = 0.2f)
            )
        )
        Text(
            text = value.toString().padStart(3, ' '),
            style = MaterialTheme.typography.labelMedium,
            fontFamily = FontFamily.Monospace,
            color = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.width(34.dp)
        )
    }
}

@Composable
private fun HexInputDialog(
    initialHex: String,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int, Int) -> Unit,
) {
    var input by remember { mutableStateOf(initialHex.removePrefix("#")) }
    val cleaned = input.trim().removePrefix("#")
    val isValid = cleaned.length == 6 && cleaned.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Enter HEX Color") },
        text = {
            OutlinedTextField(
                value = input,
                onValueChange = { if (it.length <= 7) input = it },
                prefix = { Text("#") },
                singleLine = true,
                label = { Text("RRGGBB (e.g. FF5500)") },
                isError = input.isNotEmpty() && !isValid
            )
        },
        confirmButton = {
            Button(
                enabled = isValid,
                onClick = {
                    val r = cleaned.substring(0, 2).toInt(16)
                    val g = cleaned.substring(2, 4).toInt(16)
                    val b = cleaned.substring(4, 6).toInt(16)
                    onConfirm(r, g, b)
                }
            ) {
                Text("Apply")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
