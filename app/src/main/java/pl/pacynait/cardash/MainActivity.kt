package pl.pacynait.cardash

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import org.json.JSONObject
import pl.pacynait.cardash.ui.theme.*

data class CanFrame(
    val id: String,
    val dlc: Int,
    val data: String,
    val timestamp: Long
)

data class LedZone(
    val name: String,
    val title: String,
    val color: Color = Color.Red,
    val enabled: Boolean = false,
    val brightness: Float = 100f
)

class MainActivity : ComponentActivity(), UsbSerialManager.Listener {

    private lateinit var usb: UsbSerialManager

    private val usbStatus = mutableStateOf("WAITING FOR USB")

    private val rpm = mutableIntStateOf(0)
    private val speed = mutableIntStateOf(0)

    private val coolant = mutableStateOf("--")
    private val oilTemp = mutableStateOf("--")
    private val oilPressure = mutableStateOf("--")
    private val voltage = mutableStateOf("--")
    private val throttle = mutableStateOf("--")
    private val load = mutableStateOf("--")

    // Additional sensor states
    private val iat = mutableStateOf("--")
    private val maf = mutableStateOf("--")
    private val boost = mutableStateOf("--")
    private val fuelPressure = mutableStateOf("--")
    private val afr = mutableStateOf("--")
    private val transTemp = mutableStateOf("--")

    // Gateway & System Info states
    private val cpuTemp = mutableStateOf("--")
    private val gatewayVoltage = mutableStateOf("--")
    private val sensorCurrent = mutableStateOf("--")
    private val uptime = mutableStateOf("--")
    private val firmwareVersion = mutableStateOf("v1.0.0")

    // ECU & Static Car Info states (supplied by ECU over CAN / Gateway)
    private val vinNumber = mutableStateOf("Not Read from ECU")
    private val canBusSpeed = mutableStateOf("500 kbps (CAN-Bus)")
    private val carModel = mutableStateOf("Mazda MX-5 NC (ECU Linked)")
    private val ecuProtocol = mutableStateOf("ISO 15765-4 (CAN 11/500)")
    private val ecuHwVersion = mutableStateOf("ECU HW 2.4")
    private val ecuSwVersion = mutableStateOf("CAL-9821-OEM")
    private val calibrationId = mutableStateOf("MX5-NC-2008-EU")
    private val dtcCount = mutableStateOf("0 (No Fault Codes)")

    private val frames = mutableStateListOf<CanFrame>()

    private val zones = mutableStateListOf(
        LedZone("UNDERBODY", "Pod autem"),
        LedZone("DRIVER", "Kierowca"),
        LedZone("PASSENGER", "Pasażer")
    )

    private val serialBuffer = StringBuilder()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        usb = UsbSerialManager(this, this)

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = ACCENT,
                    background = BG,
                    surface = CARD
                )
            ) {
                DashboardApp()
            }
        }

        usb.start()
    }

    override fun onStatus(status: String) {
        runOnUiThread {
            usbStatus.value = status
        }
    }

    override fun onError(error: String) {
        runOnUiThread {
            usbStatus.value = "USB ERROR"
        }
    }

    override fun onData(data: String) {

        synchronized(serialBuffer) {

            serialBuffer.append(data)

            while (true) {

                val index = serialBuffer.indexOf("\n")

                if (index < 0) break

                val line = serialBuffer.substring(0, index).trim()

                serialBuffer.delete(0, index + 1)

                if (line.isNotEmpty()) processData(line)
            }

            if (serialBuffer.length > 16384) {
                serialBuffer.clear()
            }
        }
    }

    private fun processData(line: String) {

        try {

            val json = JSONObject(line)
            val type = json.optString("type")
            val data = json.optJSONObject("data") ?: json

            when (type) {

                "ENGINE_DATA", "ECU_DATA" -> {

                    runOnUiThread {

                        if (data.has("rpm"))
                            rpm.intValue = data.optInt("rpm")

                        if (data.has("speed"))
                            speed.intValue = data.optInt("speed")

                        if (data.has("coolant_temp"))
                            coolant.value = data.optString("coolant_temp")

                        if (data.has("oil_temp"))
                            oilTemp.value = data.optString("oil_temp")

                        if (data.has("oil_pressure"))
                            oilPressure.value = data.optString("oil_pressure")

                        if (data.has("voltage"))
                            voltage.value = data.optString("voltage")

                        if (data.has("throttle"))
                            throttle.value = data.optString("throttle")

                        if (data.has("engine_load"))
                            load.value = data.optString("engine_load")

                        if (data.has("iat"))
                            iat.value = data.optString("iat")

                        if (data.has("maf"))
                            maf.value = data.optString("maf")

                        if (data.has("boost"))
                            boost.value = data.optString("boost")

                        if (data.has("fuel_pressure"))
                            fuelPressure.value = data.optString("fuel_pressure")

                        if (data.has("afr"))
                            afr.value = data.optString("afr")

                        if (data.has("trans_temp"))
                            transTemp.value = data.optString("trans_temp")
                    }
                }

                "GATEWAY_INFO", "SYSTEM_INFO", "CAR_INFO", "ECU_INFO" -> {
                    runOnUiThread {
                        if (data.has("cpu_temp")) cpuTemp.value = data.optString("cpu_temp")
                        if (data.has("gateway_voltage")) gatewayVoltage.value = data.optString("gateway_voltage")
                        if (data.has("sensor_current")) sensorCurrent.value = data.optString("sensor_current")
                        if (data.has("uptime")) uptime.value = data.optString("uptime")
                        if (data.has("firmware_version")) firmwareVersion.value = data.optString("firmware_version")
                        if (data.has("vin")) vinNumber.value = data.optString("vin")
                        if (data.has("can_speed")) canBusSpeed.value = data.optString("can_speed")
                        if (data.has("car_model")) carModel.value = data.optString("car_model")
                        if (data.has("ecu_protocol")) ecuProtocol.value = data.optString("ecu_protocol")
                        if (data.has("ecu_hw")) ecuHwVersion.value = data.optString("ecu_hw")
                        if (data.has("ecu_sw")) ecuSwVersion.value = data.optString("ecu_sw")
                        if (data.has("calibration_id")) calibrationId.value = data.optString("calibration_id")
                        if (data.has("dtc_count")) dtcCount.value = data.optString("dtc_count")
                    }
                }

                "CAN_FRAME" -> {

                    val frame = CanFrame(
                        id = data.optString("id"),
                        dlc = data.optInt("dlc"),
                        data = data.optString("data"),
                        timestamp = data.optLong("timestamp")
                    )

                    runOnUiThread {

                        frames.add(0, frame)

                        if (frames.size > 500) {
                            frames.removeAt(frames.lastIndex)
                        }
                    }
                }
            }

        } catch (_: Exception) {}
    }

    // LED COMMANDS

    private fun sendLedCommand(zone: LedZone) {

        val rgb = zone.color

        val r = (rgb.red * 255).toInt()
        val g = (rgb.green * 255).toInt()
        val b = (rgb.blue * 255).toInt()

        val json = JSONObject().apply {

            put("type", "LED_CONTROL")

            put("data", JSONObject().apply {

                put("zone", zone.name)
                put("enabled", zone.enabled)
                put("r", r)
                put("g", g)
                put("b", b)
                put("brightness", zone.brightness.toInt())

                if (zone.name == "UNDERBODY") {
                    put("relay", zone.enabled)
                }
            })
        }

        usb.send(json.toString())
    }

    private fun updateZone(index: Int, zone: LedZone) {

        zones[index] = zone
        sendLedCommand(zone)
    }

    private fun sendAllOff() {

        zones.indices.forEach { index ->

            updateZone(
                index,
                zones[index].copy(enabled = false)
            )
        }
    }

    @Composable
    private fun DashboardApp() {

        var screen by remember { mutableStateOf("DASHBOARD") }

        Row(
            Modifier
                .fillMaxSize()
                .background(BG)
        ) {

            NavigationPanel(
                current = screen,
                onSelect = { screen = it }
            )

            Column(
                Modifier
                    .fillMaxSize()
                    .padding(14.dp)
            ) {

                TopBar(usbStatus.value)

                Spacer(Modifier.height(12.dp))

                when (screen) {

                    "DASHBOARD" -> DashboardScreen(
                        rpm.intValue,
                        speed.intValue,
                        coolant.value,
                        oilTemp.value,
                        oilPressure.value,
                        voltage.value,
                        throttle.value,
                        load.value,
                        iat.value,
                        maf.value,
                        boost.value,
                        fuelPressure.value,
                        afr.value,
                        transTemp.value
                    )

                    "CAN" -> CanScreen(frames)

                    "LED" -> LedScreen(
                        zones = zones,
                        onUpdate = ::updateZone,
                        onAllOff = ::sendAllOff
                    )

                    "INFO" -> InfoScreen(
                        cpuTemp = cpuTemp.value,
                        gatewayVoltage = gatewayVoltage.value,
                        sensorCurrent = sensorCurrent.value,
                        uptime = uptime.value,
                        firmwareVersion = firmwareVersion.value,
                        vinNumber = vinNumber.value,
                        canBusSpeed = canBusSpeed.value,
                        carModel = carModel.value,
                        ecuProtocol = ecuProtocol.value,
                        ecuHwVersion = ecuHwVersion.value,
                        ecuSwVersion = ecuSwVersion.value,
                        calibrationId = calibrationId.value,
                        dtcCount = dtcCount.value
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        if (::usb.isInitialized) usb.stop()
        super.onDestroy()
    }
}

// NAVIGATION

@Composable
fun NavigationPanel(
    current: String,
    onSelect: (String) -> Unit
) {

    Column(
        Modifier
            .width(115.dp)
            .fillMaxHeight()
            .background(Color(0xFF171C22))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(Modifier.height(15.dp))

        Text(
            "CARDASH",
            color = WHITE,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(35.dp))

        listOf(
            "DASHBOARD",
            "CAN",
            "LED",
            "INFO"
        ).forEach { item ->

            val selected = current == item

            Button(
                onClick = { onSelect(item) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor =
                        if (selected) ACCENT else CARD
                ),
                shape = RoundedCornerShape(6.dp)
            ) {

                Text(
                    when (item) {
                        "DASHBOARD" -> "HOME"
                        "CAN" -> "CAN"
                        "LED" -> "LED"
                        else -> "INFO"
                    },
                    fontSize = 11.sp
                )
            }
        }

        Spacer(Modifier.weight(1f))

        Text(
            "CARDASH",
            color = MUTED,
            fontSize = 9.sp
        )
    }
}

// TOP BAR

@Composable
fun TopBar(status: String) {

    Row(
        Modifier
            .fillMaxWidth()
            .height(42.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            "CARDASH MONITOR",
            color = WHITE,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.weight(1f))

        Text(
            "USB: $status",
            color = if (status.startsWith("CONNECTED"))
                GREEN else ACCENT,
            fontSize = 11.sp
        )
    }
}

// DASHBOARD (Larger cards, scrollable vertically with additional sensors)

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

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // Top primary section: Main Gauges + Primary Data Cards
        Row(
            Modifier
                .height(260.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Column(
                Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                MainGauge("ENGINE SPEED", rpm.toString(), "RPM", Modifier.weight(1f))
                MainGauge("VEHICLE SPEED", speed.toString(), "km/h", Modifier.weight(1f))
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

        // Extended sensors row 1
        Row(
            Modifier
                .height(115.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DataCard("INTAKE AIR TEMP", iat, "°C", Modifier.weight(1f))
            DataCard("MASS AIR FLOW", maf, "g/s", Modifier.weight(1f))
        }

        // Extended sensors row 2
        Row(
            Modifier
                .height(115.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DataCard("BOOST PRESSURE", boost, "bar", Modifier.weight(1f))
            DataCard("FUEL PRESSURE", fuelPressure, "bar", Modifier.weight(1f))
        }

        // Extended sensors row 3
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

// GAUGES

@Composable
fun MainGauge(
    title: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CARD),
        shape = RoundedCornerShape(10.dp)
    ) {

        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(title, color = MUTED, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)

            Spacer(Modifier.height(2.dp))

            Text(
                value,
                color = WHITE,
                fontSize = 52.sp,
                fontWeight = FontWeight.Light
            )

            Text(unit, color = ACCENT, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun DataCard(
    title: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier.fillMaxHeight(),
        colors = CardDefaults.cardColors(containerColor = CARD),
        shape = RoundedCornerShape(8.dp)
    ) {

        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(title, color = MUTED, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)

            Spacer(Modifier.height(1.dp))

            Text(
                value,
                color = WHITE,
                fontSize = 30.sp,
                fontWeight = FontWeight.SemiBold
            )

            Text(unit, color = ACCENT, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// CAN MONITOR

@Composable
fun CanScreen(frames: List<CanFrame>) {

    Column(Modifier.fillMaxSize()) {

        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                "CAN LIVE MONITOR",
                color = WHITE,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "${frames.size} FRAMES",
                color = GREEN
            )
        }

        Row(
            Modifier
                .fillMaxWidth()
                .background(ACCENT)
                .padding(10.dp)
        ) {

            Text("CAN ID", Modifier.weight(0.8f), color = WHITE)
            Text("DLC", Modifier.weight(0.4f), color = WHITE)
            Text("DATA", Modifier.weight(2f), color = WHITE)
            Text("TIME", Modifier.weight(0.7f), color = WHITE)
        }

        LazyColumn {

            items(frames) { frame ->

                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(CARD)
                        .padding(10.dp)
                ) {

                    Text(
                        frame.id,
                        Modifier.weight(0.8f),
                        color = Color(0xFF70C5FF),
                        fontSize = 12.sp
                    )

                    Text(
                        frame.dlc.toString(),
                        Modifier.weight(0.4f),
                        color = WHITE,
                        fontSize = 12.sp
                    )

                    Text(
                        frame.data,
                        Modifier.weight(2f),
                        color = WHITE,
                        fontSize = 11.sp
                    )

                    Text(
                        frame.timestamp.toString(),
                        Modifier.weight(0.7f),
                        color = MUTED,
                        fontSize = 10.sp
                    )
                }

                Spacer(Modifier.height(2.dp))
            }
        }
    }
}

// INFO SCREEN (Gateway / MCU stats & Live ECU CAN Bus vehicle data)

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

        // ECU CAN Bus Vehicle Data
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

        // Gateway / MCU Status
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

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MUTED, fontSize = 13.sp)
        Text(value, color = WHITE, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

// LED CONTROL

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
                            zonesBrightnessUpdate(index, zone, it, onUpdate)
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

private fun zonesBrightnessUpdate(
    index: Int,
    zone: LedZone,
    brightness: Float,
    onUpdate: (Int, LedZone) -> Unit
) {
    onUpdate(index, zone.copy(brightness = brightness))
}
