package pl.pacynait.cardash.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import pl.pacynait.cardash.ui.components.*
import pl.pacynait.cardash.ui.theme.*

private fun calculateGear(rpm: Int, speed: Int): String {
    if (speed < 4 || rpm < 500) return "N"
    val ratio = rpm / speed.toFloat()
    return when {
        ratio > 70f -> "1"
        ratio > 42f -> "2"
        ratio > 28f -> "3"
        ratio > 20f -> "4"
        else -> "5"
    }
}

@Composable
fun DashboardScreen(
    rpm: Int,
    speed: Int,
    coolant: String,
    oilTemp: String,
    oilPressure: String,
    voltage: String,
    throttle: String,
    load: String,
    iat: String,
    maf: String,
    boost: String,
    fuelPressure: String,
    afr: String,
    transTemp: String
) {
    val currentGear = calculateGear(rpm, speed)
    val shiftUp = rpm > 4000
    val shiftDown = rpm < 1000 && speed > 10

    val infiniteTransition = rememberInfiniteTransition(label = "shiftStrobe")
    val strobeAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(150, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "strobe"
    )

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        if (shiftUp) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                colors = CardDefaults.cardColors(containerColor = ACCENT.copy(alpha = strobeAlpha)),
                shape = RoundedCornerShape(6.dp)
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "▲ SHIFT UP! ( > 4000 RPM ) ▲",
                        color = WHITE,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else if (shiftDown) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(35.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2B5278)),
                shape = RoundedCornerShape(6.dp)
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "▼ SHIFT DOWN ( < 1000 RPM ) ▼",
                        color = WHITE,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Row(
            Modifier
                .height(260.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Column(
                Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    Modifier.weight(1.8f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MainGauge("RPM", rpm.toString(), "RPM", Modifier.weight(1f))
                    MainGauge("SPEED", speed.toString(), "km/h", Modifier.weight(1f))
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = if (shiftUp) ACCENT.copy(alpha = 0.8f) else CARD),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        Modifier.fillMaxSize().padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("GEAR (5-SP)", color = MUTED, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(if (shiftUp) "SHIFT > 4K!" else "OPTIMAL", color = if (shiftUp) WHITE else GREEN, fontSize = 9.sp)
                        }
                        Text(
                            currentGear,
                            color = WHITE,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(
                Modifier.weight(1.35f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Row(
                    Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DataCard("COOLANT", coolant, "°C", Modifier.weight(1f))
                    DataCard("OIL TEMP", oilTemp, "°C", Modifier.weight(1f))
                }

                Row(
                    Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DataCard("OIL PRESSURE", oilPressure, "bar", Modifier.weight(1f))
                    DataCard("BATTERY", voltage, "V", Modifier.weight(1f))
                }

                Row(
                    Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DataCard("THROTTLE", throttle, "%", Modifier.weight(1f))
                    DataCard("ENGINE LOAD", load, "%", Modifier.weight(1f))
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        Text("EXTENDED SENSORS & TELEMETRY", color = WHITE, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(2.dp))

        Row(
            Modifier
                .height(115.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DataCard("INTAKE AIR TEMP", iat, "°C", Modifier.weight(1f))
            DataCard("MASS AIR FLOW", maf, "g/s", Modifier.weight(1f))
        }

        Row(
            Modifier
                .height(115.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DataCard("BOOST PRESSURE", boost, "bar", Modifier.weight(1f))
            DataCard("FUEL PRESSURE", fuelPressure, "bar", Modifier.weight(1f))
        }

        Row(
            Modifier
                .height(115.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DataCard("AIR-FUEL RATIO", afr, "AFR", Modifier.weight(1f))
            DataCard("TRANS TEMP", transTemp, "°C", Modifier.weight(1f))
        }

        Spacer(Modifier.height(15.dp))
    }
}
