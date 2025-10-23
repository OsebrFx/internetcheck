package com.example.internetcheck

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var statusIcon: ImageView
    private lateinit var statusText: TextView
    private lateinit var connectionType: TextView
    private lateinit var lastUpdate: TextView
    private lateinit var connectivityManager: ConnectivityManager

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            runOnUiThread {
                updateConnectionStatus()
            }
        }

        override fun onLost(network: Network) {
            runOnUiThread {
                updateConnectionStatus()
            }
        }

        override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
            runOnUiThread {
                updateConnectionStatus()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialiser les vues
        statusIcon = findViewById(R.id.statusIcon)
        statusText = findViewById(R.id.statusText)
        connectionType = findViewById(R.id.connectionType)
        lastUpdate = findViewById(R.id.lastUpdate)

        // Initialiser ConnectivityManager
        connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        // Enregistrer le callback pour les changements de réseau automatiques
        val networkRequest = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        connectivityManager.registerNetworkCallback(networkRequest, networkCallback)

        // Vérifier l'état initial automatiquement
        updateConnectionStatus()
    }

    private fun updateConnectionStatus() {
        val isConnected = isInternetAvailable()
        val currentTime = getCurrentTime()

        if (isConnected) {
            // Connecté à Internet
            statusIcon.setImageResource(android.R.drawable.presence_online)
            statusIcon.setColorFilter(ContextCompat.getColor(this, android.R.color.holo_green_dark))
            statusText.text = "✓ Connecté à Internet"
            statusText.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark))

            // Type de connexion
            val type = getConnectionType()
            connectionType.text = "Type de connexion: $type"
            connectionType.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray))

            // Vitesse/Qualité
            val quality = getConnectionQuality()
            lastUpdate.text = "Dernière mise à jour: $currentTime\nQualité: $quality"

        } else {
            // Pas de connexion
            statusIcon.setImageResource(android.R.drawable.presence_offline)
            statusIcon.setColorFilter(ContextCompat.getColor(this, android.R.color.holo_red_dark))
            statusText.text = "✗ Pas de connexion Internet"
            statusText.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark))
            connectionType.text = "Aucune connexion réseau disponible"
            connectionType.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark))
            lastUpdate.text = "Dernière mise à jour: $currentTime"
        }
    }

    private fun isInternetAvailable(): Boolean {
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false

        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    private fun getConnectionType(): String {
        val network = connectivityManager.activeNetwork ?: return "Inconnue"
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return "Inconnue"

        return when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "WiFi 📶"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> {
                // Détecter 4G/5G
                if (capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)) {
                    "Données mobiles (4G/5G) 📱"
                } else {
                    "Données mobiles 📱"
                }
            }
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet 🔌"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH) -> "Bluetooth"
            else -> "Autre connexion"
        }
    }

    private fun getConnectionQuality(): String {
        val network = connectivityManager.activeNetwork ?: return "N/A"
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return "N/A"

        val downSpeed = capabilities.linkDownstreamBandwidthKbps

        return when {
            downSpeed > 10000 -> "Excellente 🟢"
            downSpeed > 5000 -> "Bonne 🟡"
            downSpeed > 1000 -> "Moyenne 🟠"
            else -> "Faible 🔴"
        }
    }

    private fun getCurrentTime(): String {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        return sdf.format(Date())
    }

    override fun onDestroy() {
        super.onDestroy()
        // Désenregistrer le callback
        connectivityManager.unregisterNetworkCallback(networkCallback)
    }
}