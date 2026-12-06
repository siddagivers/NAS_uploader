package sk.nas.shareuploader

import java.util.Locale

/** Human-readable byte counts, transfer speeds and short time remaining strings. */
object TransferFormatting {
    fun bytes(value: Long): String {
        val safe = value.coerceAtLeast(0L)
        return when {
            safe < 1024L -> "$safe B"
            safe < 1048576L -> fixed(safe / 1024.0, 1) + " KB"
            safe < 1073741824L -> fixed(safe / 1048576.0, 1) + " MB"
            safe < 1099511627776L -> fixed(safe / 1073741824.0, 2) + " GB"
            else -> fixed(safe / 1099511627776.0, 2) + " TB"
        }
    }

    fun speed(bytesPerSecond: Double): String =
        if (bytesPerSecond.isNaN() || bytesPerSecond <= 0.0) "—"
        else bytes(bytesPerSecond.toLong()) + "/s"

    fun duration(seconds: Long?): String {
        if (seconds == null) return "—"
        val safe = seconds.coerceAtLeast(0L)
        return when {
            safe < 60L -> "${safe}s"
            safe < 3600L -> "${safe / 60L}m ${safe % 60L}s"
            safe < 86400L -> "${safe / 3600L}h ${(safe % 3600L) / 60L}m"
            else -> "${safe / 86400L}d ${(safe % 86400L) / 3600L}h"
        }
    }

    private fun fixed(value: Double, decimals: Int): String =
        String.format(Locale.ROOT, "%.${decimals}f", value)
}
