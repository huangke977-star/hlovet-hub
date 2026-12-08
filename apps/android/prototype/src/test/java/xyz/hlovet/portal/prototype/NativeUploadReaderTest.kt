package xyz.hlovet.portal.prototype

import java.io.ByteArrayInputStream
import java.io.InputStream
import java.io.OutputStream
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/** 验证上传流在文件边界、短读和超限输入下的字节完整性与内存使用方式。 */
class NativeUploadReaderTest {
    /** 读取恰好达到上限的输入时必须保留全部字节。 */
    @Test
    fun acceptsTheExactLimitWithoutTruncating() {
        val bytes = ByteArray(20_000) { (it % 127).toByte() }
        assertArrayEquals(bytes, readNativeUploadBytes(ByteArrayInputStream(bytes), bytes.size.toLong()))
    }

    /** 空文档由上层校验，读取器本身返回空字节数组。 */
    @Test
    fun returnsEmptyBytesForAnEmptyDocument() {
        assertArrayEquals(byteArrayOf(), readNativeUploadBytes(ByteArrayInputStream(byteArrayOf()), 1L))
    }

    /** 未知长度流越过限制后只额外读取一个字节便停止。 */
    @Test
    fun stopsUnknownLengthStreamsAtTheLimitPlusOneByte() {
        var readCount = 0
        val input = object : InputStream() {
            override fun read(): Int { readCount++; return 42 }
        }
        assertThrows(NativeUploadLimitExceededException::class.java) { readNativeUploadBytes(input, 20_000L) }
        assertEquals(20_001, readCount)
    }

    /** 输入流短读时仍须完整复制剩余内容。 */
    @Test
    fun supportsShortStreamReadsWithoutLosingData() {
        val bytes = byteArrayOf(1, 2, 3, 4, 5)
        val input = object : ByteArrayInputStream(bytes) {
            override fun read(buffer: ByteArray, offset: Int, length: Int): Int =
                super.read(buffer, offset, minOf(length, 2))
        }
        assertArrayEquals(bytes, readNativeUploadBytes(input, bytes.size.toLong()))
    }

    /** 大文件可以直接复制到输出流，不要求先构造完整字节数组。 */
    @Test
    fun copiesLargeStreamsWithoutBuildingAByteArray() {
        val expected = 4L * 1024L * 1024L
        val input = object : InputStream() {
            var remaining = expected

            /** 此夹具只通过带缓冲区的读取接口生成大文件内容。 */
            override fun read(): Int = -1

            /** 按调用方缓冲区长度产生数据，模拟连续的大文件输入。 */
            override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
                if (remaining == 0L) return -1
                val count = minOf(remaining, length.toLong()).toInt()
                remaining -= count
                return count
            }
        }
        var copied = 0L
        val output = object : OutputStream() {
            /** 统计单字节写入，用于验证边界分支。 */
            override fun write(value: Int) {
                copied++
            }

            /** 按实际缓冲区长度累计写入量，不保存测试数据副本。 */
            override fun write(buffer: ByteArray, offset: Int, length: Int) {
                copied += length
            }
        }

        assertEquals(expected, copyNativeUploadBytes(input, output, expected))
        assertEquals(expected, copied)
    }

    /** 非法大小上限必须在读取输入之前被拒绝。 */
    @Test
    fun rejectsInvalidLimitsBeforeReading() {
        listOf(0L, -1L, Int.MAX_VALUE.toLong() + 1L).forEach { limit ->
            assertThrows(IllegalArgumentException::class.java) {
                readNativeUploadBytes(ByteArrayInputStream(byteArrayOf(1)), limit)
            }
        }
    }
}
