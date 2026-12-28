package com.jarvis.assistant.ui.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.jarvis.assistant.R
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jarvis.assistant.ui.orb.OrbState
import com.jarvis.assistant.ui.theme.JarvisTypography

/**
 * Minimalist monochrome Home screen: centered orb, single status line, top-right "settings",
 * and a hidden debug row toggled by long-pressing the status line.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    orbState: OrbState,
    audioLevel: Float,
    hasApiKey: Boolean,
    transientError: String?,
    onOrbTap: () -> Unit,
    onOpenSettings: () -> Unit
) {

    var debugVisible by remember { mutableStateOf(false) }
    var debugState by remember { mutableStateOf<OrbState?>(null) }
    var debugAudio by remember { mutableFloatStateOf(0.4f) }
    var pulseEnabled by remember { mutableStateOf(true) }

    val effectiveState = debugState ?: orbState
    val effectiveAudio = if (debugState != null) debugAudio else audioLevel

    val statusText = when {
        !transientError.isNullOrBlank() -> transientError
        debugState != null -> effectiveState.statusLabel()
        !hasApiKey -> "add your api key in settings"
        else -> effectiveState.statusLabel()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070A18))
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Text(
            text = "VX DEVEL ai",
            color = Color(0xFF7DD3FC),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.TopStart)
        )
        Text(
            text = "Settings",
            color = Color.White,
            fontSize = 14.sp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .border(1.dp, Color(0xFF2A3560), CircleShape)
                .clickable(onClick = onOpenSettings)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )

        // Logo grows with the voice level while listening or speaking.
        val active = effectiveState == OrbState.LISTENING || effectiveState == OrbState.SPEAKING
        val scale by animateFloatAsState(
            targetValue = if (active && pulseEnabled) 1f + effectiveAudio.coerceIn(0f, 1f) * 0.18f else 1f,
            label = "logo_pulse"
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.align(Alignment.Center)
        ) {
            Image(
                painter = painterResource(R.drawable.devel_logo),
                contentDescription = "Devel AI",
                modifier = Modifier
                    .size(260.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .border(2.dp, Color(0xFF38BDF8), CircleShape)
                    .clickable(onClick = onOrbTap)
            )

            Spacer(modifier = Modifier.height(36.dp))

            Text(
                text = statusText,
                style = JarvisTypography.statusMono,
                color = Color(0xFF22D3EE),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .combinedClickable(
                        onClick = {},
                        onLongClick = {
                            debugVisible = !debugVisible
                            if (!debugVisible) debugState = null
                        }
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }

        if (!debugVisible) {
            Text(
                text = if (orbState == OrbState.STANDBY) "Start talking" else "Stop talking",
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(Color(0xFF0369A1), Color(0xFF7E22CE))))
                    .clickable(onClick = onOrbTap)
                    .padding(vertical = 20.dp)
            )
        }

        if (debugVisible) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OrbState.entries.forEach { stateOption ->
                        val selected = effectiveState == stateOption
                        Text(
                            text = stateOption.statusLabel(),
                            style = JarvisTypography.statusMono,
                            color = if (selected) Color.White else Color(0xFF8B93B5),
                            modifier = Modifier
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    debugState = if (debugState == stateOption) null else stateOption
                                }
                                .padding(vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Slider(
                        value = debugAudio,
                        onValueChange = { debugAudio = it },
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = Color.White,
                            inactiveTrackColor = Color(0xFF2A3560)
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (pulseEnabled) "pulse:on" else "pulse:off",
                        style = JarvisTypography.statusMono,
                        color = Color.White,
                        modifier = Modifier
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                pulseEnabled = !pulseEnabled
                            }
                            .padding(start = 12.dp, top = 4.dp, bottom = 4.dp)
                    )
                }
            }
        }
    }
}
