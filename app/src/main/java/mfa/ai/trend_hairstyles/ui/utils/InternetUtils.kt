package mfa.ai.trend_hairstyles.ui.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.core.content.ContextCompat.getSystemService

object InternetUtils {
    fun isConnectedInternet(context: Context): Boolean{
        val connectivityManager = getSystemService(context,ConnectivityManager::class.java)
        val currentNetwork = connectivityManager?.activeNetwork
        val caps = connectivityManager?.getNetworkCapabilities(currentNetwork)

        return caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
    }
}