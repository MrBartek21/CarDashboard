package pl.pacynait.cardash

import android.content.Intent
import android.hardware.usb.UsbManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*
import org.json.JSONObject
import pl.pacynait.cardash.data.DataLogger
import pl.pacynait.cardash.ui.components.*
import pl.pacynait.cardash.ui.screens.*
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
    private lateinit var dataLogger: DataLogger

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
    private val carModel = mutableStateOf("Mazda MX-5 NC 5-Speed (ECU Linked)")
    private val ecuProtocol = mutableStateOf("ISO 15765-4 (CAN 11/500)")
    private val ecuHwVersion = mutableStateOf("ECU HW 2.4")
    private val ecuSwVersion = mutableStateOf("CAL-9821-OEM")
    private val calibrationId = mutableStateOf("MX5-NC-5SP-EU")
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
        dataLogger = DataLogger(this)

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
        handleUsbIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleUsbIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        if (::usb.isInitialized) {
            usb.start()
        }
    }

    private fun handleUsbIntent(intent: Intent?) {
        if (intent?.action == UsbManager.ACTION_USB_DEVICE_ATTACHED) {
            if (::usb.isInitialized) {
                usb.start()
            }
        }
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

                    val r = data.optInt("rpm", rpm.intValue)
                    val s = data.optInt("speed", speed.intValue)
                    val c = data.optString("coolant_temp", coolant.value)
                    val ot = data.optString("oil_temp", oilTemp.value)
                    val op = data.optString("oil_pressure", oilPressure.value)
                    val v = data.optString("voltage", voltage.value)
                    val th = data.optString("throttle", throttle.value)
                    val ld = data.optString("engine_load", load.value)
                    val it = data.optString("iat", iat.value)
                    val mf = data.optString("maf", maf.value)
                    val bs = data.optString("boost", boost.value)
                    val fp = data.optString("fuel_pressure", fuelPressure.value)
                    val af = data.optString("afr", afr.value)
                    val tt = data.optString("trans_temp", transTemp.value)

                    runOnUiThread {
                        rpm.intValue = r
                        speed.intValue = s
                        coolant.value = c
                        oilTemp.value = ot
                        oilPressure.value = op
                        voltage.value = v
                        throttle.value = th
                        load.value = ld
                        iat.value = it
                        maf.value = mf
                        boost.value = bs
                        fuelPressure.value = fp
                        afr.value = af
                        transTemp.value = tt
                    }

                    dataLogger.logTelemetry(
                        type = type,
                        rpm = r,
                        speed = s,
                        coolant = c,
                        oilTemp = ot,
                        oilPress = op,
                        voltage = v,
                        throttle = th,
                        load = ld,
                        iat = it,
                        maf = mf,
                        boost = bs,
                        fuelPress = fp,
                        afr = af,
                        transTemp = tt
                    )
                }

                "GATEWAY_INFO", "SYSTEM_INFO", "CAR_INFO", "ECU_INFO" -> {
                    val ct = data.optString("cpu_temp", cpuTemp.value)
                    val gv = data.optString("gateway_voltage", gatewayVoltage.value)
                    val sc = data.optString("sensor_current", sensorCurrent.value)
                    val up = data.optString("uptime", uptime.value)
                    val fw = data.optString("firmware_version", firmwareVersion.value)
                    val vin = data.optString("vin", vinNumber.value)
                    val cs = data.optString("can_speed", canBusSpeed.value)
                    val cm = data.optString("car_model", carModel.value)
                    val ep = data.optString("ecu_protocol", ecuProtocol.value)
                    val eh = data.optString("ecu_hw", ecuHwVersion.value)
                    val es = data.optString("ecu_sw", ecuSwVersion.value)
                    val cid = data.optString("calibration_id", calibrationId.value)
                    val dtc = data.optString("dtc_count", dtcCount.value)

                    runOnUiThread {
                        cpuTemp.value = ct
                        gatewayVoltage.value = gv
                        sensorCurrent.value = sc
                        uptime.value = up
                        firmwareVersion.value = fw
                        vinNumber.value = vin
                        canBusSpeed.value = cs
                        carModel.value = cm
                        ecuProtocol.value = ep
                        ecuHwVersion.value = eh
                        ecuSwVersion.value = es
                        calibrationId.value = cid
                        dtcCount.value = dtc
                    }

                    dataLogger.logInfo(
                        cpuTemp = ct,
                        gatewayVoltage = gv,
                        sensorCurrent = sc,
                        uptime = up,
                        firmware = fw,
                        vin = vin,
                        carModel = cm,
                        canSpeed = cs,
                        ecuProtocol = ep,
                        ecuHw = eh,
                        ecuSw = es,
                        calibrationId = cid,
                        dtcCount = dtc
                    )
                }

                "CAN_FRAME" -> {

                    val frameId = data.optString("id")
                    val dlc = data.optInt("dlc")
                    val frameData = data.optString("data")
                    val timestamp = data.optLong("timestamp")

                    val frame = CanFrame(
                        id = frameId,
                        dlc = dlc,
                        data = frameData,
                        timestamp = timestamp
                    )

                    runOnUiThread {

                        frames.add(0, frame)

                        if (frames.size > 500) {
                            frames.removeAt(frames.lastIndex)
                        }
                    }

                    dataLogger.logTelemetry(
                        type = "CAN_FRAME",
                        canId = frameId,
                        canDlc = dlc,
                        canData = frameData
                    )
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
        if (::dataLogger.isInitialized) dataLogger.close()
        super.onDestroy()
    }
}
