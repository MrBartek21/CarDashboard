package pl.pacynait.cardash.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import pl.pacynait.cardash.LedZone
import pl.pacynait.cardash.ui.theme.*

@Composable
fun LedScreen(
    zones: List<LedZone>,
    onUpdate: (Int, LedZone) -> Unit,
    onAllOff: () -> Unit
) {

    val colors = listOf(
        Color.Red,
        Color(0xFFFF8000),
        Color.Yellow,
        Color.Green,
        Color.Cyan,
        Color.Blue,
        Color(0xFF8000FF),
        Color.Magenta,
        Color.White
    )

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {

        Row(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                "LED LIGHTING CONTROL",
                color = WHITE,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.weight(1f))

            Button(
                onClick = onAllOff,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ACCENT
                )
            ) {
                Text("ALL OFF")
            }
        }

        zones.forEachIndexed { index, zone ->

            Card(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = CARD
                )
            ) {

                Column(Modifier.padding(15.dp)) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            zone.title,
                            color = WHITE,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.weight(1f))

                        Switch(
                            checked = zone.enabled,
                            onCheckedChange = {
                                onUpdate(
                                    index,
                                    zone.copy(enabled = it)
                                )
                            }
                        )
                    }

                    Text(
                        "COLOR",
                        color = MUTED,
                        fontSize = 11.sp
                    )

                    Spacer(Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        colors.forEach { color ->

                            Box(
                                Modifier
                                    .size(30.dp)
                                    .background(
                                        color,
                                        RoundedCornerShape(50)
                                    )
                                    .border(
                                        1.dp,
                                        WHITE,
                                        RoundedCornerShape(50)
                                    )
                                    .clickable {
                                        onUpdate(
                                            index,
                                            zone.copy(color = color)
                                        )
                                    }
                            )
                        }
                    }

                    Spacer(Modifier.height(15.dp))

                    Text(
                        "BRIGHTNESS: ${zone.brightness.toInt()}%",
                        color = WHITE,
                        fontSize = 12.sp
                    )

                    Slider(
                        value = zone.brightness,
                        onValueChange = {
                            onUpdate(index, zone.copy(brightness = it))
                        },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = ACCENT,
                            activeTrackColor = ACCENT
                        )
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Box(
                            Modifier
                                .size(22.dp)
                                .background(
                                    zone.color,
                                    RoundedCornerShape(5.dp)
                                )
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(
                            "RGB: ${
                                (zone.color.red * 255).toInt()
                            }, ${
                                (zone.color.green * 255).toInt()
                            }, ${
                                (zone.color.blue * 255).toInt()
                            }",
                            color = MUTED,
                            fontSize = 11.sp
                        )
                    }

                    if (zone.name == "UNDERBODY") {

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "POWER RELAY: ${
                                if (zone.enabled) "ON" else "OFF"
                            }",
                            color = if (zone.enabled) GREEN else ACCENT,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
