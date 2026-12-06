package sk.nas.shareuploader

import org.junit.Assert.assertEquals
import org.junit.Test

class TransferFormattingTest {
    @Test
    fun formatsBytesInBinaryUnits() {
        assertEquals("0 B", TransferFormatting.bytes(0L))
        assertEquals("1.0 KB", TransferFormatting.bytes(1024L))
        assertEquals("1.5 MB", TransferFormatting.bytes(1572864L))
    }

    @Test
    fun formatsDurationFromSeconds() {
        assertEquals("59s", TransferFormatting.duration(59L))
        assertEquals("2m 5s", TransferFormatting.duration(125L))
        assertEquals("1h 1m", TransferFormatting.duration(3660L))
    }
}
