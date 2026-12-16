package pl.pacynait.cardash.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import pl.pacynait.cardash.ui.components.InfoRow
import pl.pacynait.cardash.ui.theme.*

@Composable
fun InfoScreen(
    cpuTemp: String,
    gatewayVoltage: String,
    sensorCurrent: String,
    uptime: String,
    firmwareVersion: String,
    vinNumber: String,
    canBusSpeed: String,
    carModel: String,
    ecuProtocol: String,
    ecuHwVersion: String,
    ecuSwVersion: String,
    calibrationId: String,
    dtcCount: String
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            "SYSTEM & ECU CAN-BUS TELEMETRY",
            color = WHITE,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CARD)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ECU CAN-BUS VEHICLE DATA", color = ACCENT, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                InfoRow("Vehicle Model (ECU):", carModel)
                InfoRow("VIN (Vehicle ID Number):", vinNumber)
                InfoRow("ECU Hardware Version:", ecuHwVersion)
                InfoRow("ECU Software Version:", ecuSwVersion)
                InfoRow("Calibration ID:", calibrationId)
                InfoRow("CAN Bus Protocol:", ecuProtocol)
                InfoRow("CAN Bus Baudrate:", canBusSpeed)
                InfoRow("Diagnostic Trouble Codes (DTC):", dtcCount)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CARD)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("GATEWAY / UNO HARDWARE STATUS", color = ACCENT, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                InfoRow("CPU Temperature (Uno):", "$cpuTemp °C")
                InfoRow("Power Supply Voltage:", "$gatewayVoltage V")
                InfoRow("Sensor Current Draw:", "$sensorCurrent A")
                InfoRow("System Uptime:", uptime)
                InfoRow("Gateway Firmware:", firmwareVersion)
            }
        }
    }
}
