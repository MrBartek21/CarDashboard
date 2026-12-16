package pl.pacynait.cardash.data

import android.content.Context
import java.io.File
import java.io.FileWriter
import java.io.PrintWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DataLogger(context: Context) {

    private var telemetryWriter: PrintWriter? = null
    private var infoWriter: PrintWriter? = null

    init {
        try {
            val timestampStr = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            
            // 1. Telemetry Log File
            val telemetryFile = File(context.filesDir, "cardash_telemetry_$timestampStr.csv")
            telemetryWriter = PrintWriter(FileWriter(telemetryFile, true))
            // Legend / Header for telemetry
            telemetryWriter?.println("timestamp,type,rpm,speed,coolant,oil_temp,oil_press,voltage,throttle,load,iat,maf,boost,fuel_press,afr,trans_temp,can_id,can_dlc,can_data")
            telemetryWriter?.flush()

            // 2. Info / ECU Log File
            val infoFile = File(context.filesDir, "cardash_info_$timestampStr.csv")
            infoWriter = PrintWriter(FileWriter(infoFile, true))
            // Legend / Header for info
            infoWriter?.println("timestamp,cpu_temp,gateway_voltage,sensor_current,uptime,firmware,vin,car_model,can_speed,ecu_protocol,ecu_hw,ecu_sw,calibration_id,dtc_count")
            infoWriter?.flush()

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @Synchronized
    fun logTelemetry(
        type: String,
        rpm: Int = 0,
        speed: Int = 0,
        coolant: String = "",
        oilTemp: String = "",
        oilPress: String = "",
        voltage: String = "",
        throttle: String = "",
        load: String = "",
        iat: String = "",
        maf: String = "",
        boost: String = "",
        fuelPress: String = "",
        afr: String = "",
        transTemp: String = "",
        canId: String = "",
        canDlc: Int = 0,
        canData: String = ""
    ) {
        try {
            val time = System.currentTimeMillis()
            val sanitizedCanData = canData.replace(",", ";") // prevent CSV breaking
            telemetryWriter?.println("$time,$type,$rpm,$speed,$coolant,$oilTemp,$oilPress,$voltage,$throttle,$load,$iat,$maf,$boost,$fuelPress,$afr,$transTemp,$canId,$canDlc,\"$sanitizedCanData\"")
            telemetryWriter?.flush()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @Synchronized
    fun logInfo(
        cpuTemp: String,
        gatewayVoltage: String,
        sensorCurrent: String,
        uptime: String,
        firmware: String,
        vin: String,
        carModel: String,
        canSpeed: String,
        ecuProtocol: String,
        ecuHw: String,
        ecuSw: String,
        calibrationId: String,
        dtcCount: String
    ) {
        try {
            val time = System.currentTimeMillis()
            infoWriter?.println("$time,$cpuTemp,$gatewayVoltage,$sensorCurrent,$uptime,$firmware,\"$vin\",\"$carModel\",$canSpeed,\"$ecuProtocol\",\"$ecuHw\",\"$ecuSw\",\"$calibrationId\",\"$dtcCount\"")
            infoWriter?.flush()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun close() {
        try {
            telemetryWriter?.close()
            infoWriter?.close()
        } catch (_: Exception) {}
    }
}
