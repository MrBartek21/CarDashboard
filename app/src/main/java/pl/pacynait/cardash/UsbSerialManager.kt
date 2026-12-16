package pl.pacynait.cardash

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbManager
import android.os.Build

import com.hoho.android.usbserial.driver.UsbSerialPort
import com.hoho.android.usbserial.driver.UsbSerialProber
import com.hoho.android.usbserial.util.SerialInputOutputManager

class UsbSerialManager(
    private val context: Context,
    private val listener: Listener
) {

    interface Listener {
        fun onStatus(status: String)
        fun onData(data: String)
        fun onError(error: String)
    }

    private val usbManager =
        context.getSystemService(Context.USB_SERVICE) as UsbManager

    private var port: UsbSerialPort? = null
    private var ioManager: SerialInputOutputManager? = null

    private var baudRate = 115200
    private var registered = false

    private val permissionAction =
        "pl.pacynait.cardash.USB_PERMISSION"

    private val receiver = object : BroadcastReceiver() {

        override fun onReceive(context: Context, intent: Intent) {

            when (intent.action) {

                permissionAction -> {
                    if (intent.getBooleanExtra(
                            UsbManager.EXTRA_PERMISSION_GRANTED, false
                        )
                    ) {
                        scan()
                    } else {
                        listener.onStatus("USB PERMISSION DENIED")
                    }
                }

                UsbManager.ACTION_USB_DEVICE_ATTACHED -> scan()

                UsbManager.ACTION_USB_DEVICE_DETACHED -> {
                    disconnect()
                    listener.onStatus("USB DISCONNECTED")
                }
            }
        }
    }

    fun start() {

        if (!registered) {

            val filter = IntentFilter().apply {
                addAction(permissionAction)
                addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
                addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
            }

            if (Build.VERSION.SDK_INT >= 33) {
                context.registerReceiver(
                    receiver, filter, Context.RECEIVER_NOT_EXPORTED
                )
            } else {
                context.registerReceiver(receiver, filter)
            }

            registered = true
        }

        scan()
    }

    fun setBaudRate(rate: Int) {

        if (rate == baudRate) return

        baudRate = rate

        if (port != null) {
            disconnect()
            scan()
        }
    }

    fun getBaudRate() = baudRate

    private fun scan() {

        if (port != null) return

        val deviceList = usbManager.deviceList.values
        if (deviceList.isEmpty()) {
            listener.onStatus("WAITING FOR USB")
            return
        }

        val device = deviceList.first()

        if (!usbManager.hasPermission(device)) {

            listener.onStatus("USB PERMISSION REQUIRED")

            val intent = Intent(permissionAction).apply {
                setPackage(context.packageName)
            }

            var flags = PendingIntent.FLAG_UPDATE_CURRENT

            if (Build.VERSION.SDK_INT >= 31) {
                flags = flags or PendingIntent.FLAG_MUTABLE
            }

            val pending = PendingIntent.getBroadcast(
                context, 0, intent, flags
            )

            usbManager.requestPermission(device, pending)
            return
        }

        connect()
    }

    private fun connect() {

        disconnect()

        try {
            val device = usbManager.deviceList.values.firstOrNull() ?: run {
                listener.onStatus("WAITING FOR USB")
                return
            }

            val driver = UsbSerialProber.getDefaultProber().probeDevice(device)
                ?: run {
                    listener.onStatus("USB DRIVER NOT FOUND")
                    return
                }

            val connection = usbManager.openDevice(driver.device)
                ?: throw Exception("Cannot open USB device")

            val serial = driver.ports.first()

            serial.open(connection)

            serial.setParameters(
                baudRate,
                8,
                UsbSerialPort.STOPBITS_1,
                UsbSerialPort.PARITY_NONE
            )

            port = serial

            val manager = SerialInputOutputManager(
                serial,
                object : SerialInputOutputManager.Listener {

                    override fun onNewData(data: ByteArray) {
                        listener.onData(
                            String(data, Charsets.UTF_8)
                        )
                    }

                    override fun onRunError(e: Exception) {
                        listener.onError(
                            e.message ?: "USB ERROR"
                        )
                        disconnect()
                    }
                }
            )

            ioManager = manager
            manager.start()

            listener.onStatus("CONNECTED - $baudRate BAUD")

        } catch (e: Exception) {

            listener.onError(e.message ?: "CONNECTION ERROR")
            disconnect()
        }
    }

    @Synchronized
    fun send(message: String): Boolean {

        return try {

            val currentPort = port ?: return false

            currentPort.write(
                (message.trim() + "\n").toByteArray(Charsets.UTF_8),
                1000
            )

            true

        } catch (e: Exception) {

            listener.onError(
                e.message ?: "USB WRITE ERROR"
            )

            false
        }
    }

    fun disconnect() {

        try {
            ioManager?.stop()
        } catch (_: Exception) {}

        ioManager = null

        try {
            port?.close()
        } catch (_: Exception) {}

        port = null
    }

    fun stop() {

        disconnect()

        if (registered) {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: Exception) {}

            registered = false
        }
    }
}
