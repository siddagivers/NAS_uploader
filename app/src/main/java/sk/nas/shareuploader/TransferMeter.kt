package sk.nas.shareuploader

/** Estimates transfer speed from monotonic elapsed-time samples. */
class TransferMeter(private val nowNanos: () -> Long = { System.nanoTime() }) {
    var bytesPerSecond: Double = 0.0
        private set

    private var startedAt = 0L
    private var lastSampleAt = 0L
    private var lastSampleBytes = 0L

    init {
        reset()
    }

    fun reset() {
        val now = nowNanos()
        startedAt = now
        lastSampleAt = now
        lastSampleBytes = 0L
        bytesPerSecond = 0.0
    }

    fun record(bytes: Long): Double {
        val currentBytes = bytes.coerceAtLeast(0L)
        val now = nowNanos()
        val interval = now - lastSampleAt

        if (interval >= 50_000_000L && currentBytes >= lastSampleBytes) {
            val instant = (currentBytes - lastSampleBytes) * 1_000_000_000.0 / interval
            bytesPerSecond =
                if (bytesPerSecond <= 0.0) instant
                else bytesPerSecond * 0.75 + instant * 0.25
            lastSampleAt = now
            lastSampleBytes = currentBytes
        } else if (bytesPerSecond <= 0.0 && currentBytes > 0L && now > startedAt) {
            val average = currentBytes * 1_000_000_000.0 / (now - startedAt)
            if (average > 0.0) bytesPerSecond = average
        }

        return bytesPerSecond
    }

    fun remainingSeconds(written: Long, expected: Long?): Long? {
        val target = expected ?: return null
        val remaining = (target - written).coerceAtLeast(0L)
        if (remaining == 0L) return 0L
        if (bytesPerSecond <= 0.0) return null
        return (remaining / bytesPerSecond).toLong().coerceAtLeast(1L)
    }
}
