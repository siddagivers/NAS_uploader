package sk.nas.shareuploader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TransferMeterTest {
    @Test
    fun estimatesEtaFromSampledBytes() {
        var nanos = 0L
        val meter = TransferMeter { nanos }
        meter.reset()

        nanos = 1_000_000_000L
        assertEquals(1_048_576.0, meter.record(1_048_576L), 1.0)
        assertEquals(2L, meter.remainingSeconds(1_048_576L, 3L * 1_048_576L))
        assertNull(meter.remainingSeconds(1_048_576L, null))
    }

    @Test
    fun reportsCompletedTransfersAsZeroRemaining() {
        val meter = TransferMeter { 0L }
        meter.reset()
        assertEquals(0L, meter.remainingSeconds(1234L, 1234L))
    }
}
