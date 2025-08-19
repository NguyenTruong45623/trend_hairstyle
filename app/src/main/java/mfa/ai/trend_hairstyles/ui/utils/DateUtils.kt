package mfa.ai.trend_hairstyles.ui.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    fun convertStringToDate(value : String): Date? {
        val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return try {
            format.parse(value)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun convertDateCurrentToString(): String {
        val calendar = Calendar.getInstance()
        val date = calendar.getTime()// Current date
        val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return format.format(date)
    }

    fun checkNewDay(date: Date): Boolean {
        val calendar = convertStringToDate(convertDateCurrentToString())// Current date
        return calendar!!.after(date )
    }

}