package com.marinov.watch

import android.bluetooth.BluetoothDevice
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class OpenLinkActivity : AppCompatActivity(), BluetoothService.ServiceCallback {

    private var bluetoothService: BluetoothService? = null
    private var isBound = false
    private var urlToOpen: String? = null

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(className: ComponentName, service: IBinder) {
            val binder = service as BluetoothService.LocalBinder
            bluetoothService = binder.getService()
            bluetoothService?.callback = this@OpenLinkActivity
            isBound = true
        }

        override fun onServiceDisconnected(arg0: ComponentName) {
            isBound = false
            bluetoothService = null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_open_link)

        // Captura a URL da intent
        urlToOpen = intent.dataString

        // Botão Cancelar (X)
        val btnCancel = findViewById<ImageButton>(R.id.btnCancel)
        btnCancel.setOnClickListener {
            // Apenas fecha a atividade. Graças ao launchMode="singleInstance" no Manifest,
            // isso voltará para o app anterior, e não para o menu do nosso app.
            finish()
        }

        // Botão Confirmar (Check)
        val btnConfirm = findViewById<ImageButton>(R.id.btnConfirm)
        btnConfirm.setOnClickListener {
            sendUrlToPhone()
        }

        // Binda no serviço existente
        val serviceIntent = Intent(this, BluetoothService::class.java)
        bindService(serviceIntent, connection, Context.BIND_AUTO_CREATE)
    }

    private fun sendUrlToPhone() {
        if (urlToOpen == null) {
            finish()
            return
        }

        if (isBound && bluetoothService?.isConnected == true) {
            bluetoothService?.sendOpenUrlCommand(urlToOpen!!)
            Toast.makeText(this, "Enviado para o smartphone!", Toast.LENGTH_SHORT).show()
            // Fecha após enviar
            finish()
        } else {
            Toast.makeText(this, "Não conectado ao smartphone.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isBound) {
            bluetoothService?.callback = null
            unbindService(connection)
            isBound = false
        }
    }

    // Callbacks vazios do serviço
    override fun onStatusChanged(status: String) {}
    override fun onDeviceConnected(deviceName: String) {}
    override fun onDeviceDisconnected() {}
    override fun onError(message: String) {}
    override fun onScanResult(devices: List<BluetoothDevice>) {}
    override fun onAppListReceived(appsJson: String) {}
    override fun onUploadProgress(progress: Int) {}
}