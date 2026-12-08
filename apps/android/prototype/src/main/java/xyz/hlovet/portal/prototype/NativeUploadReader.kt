package xyz.hlovet.portal.prototype

import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.OutputStream

/** 说明上传文件超过业务上限，供文档读取和流式复制共同使用。 */
internal class NativeUploadLimitExceededException(maxBytes: Long) :
    IllegalStateException("File exceeds the $maxBytes byte limit.")

/**
 * 将文档流复制到内存数组，严格限制总字节数。
 * @param input 输入文档流。
 * @param maxBytes 允许读取的最大字节数。
 * @return 文档的完整字节内容。
 */
internal fun readNativeUploadBytes(input: InputStream, maxBytes: Long): ByteArray {
    val output = ByteArrayOutputStream()
    copyNativeUploadBytes(input, output, maxBytes)
    return output.toByteArray()
}

/**
 * 将文档流按固定缓冲区复制到目标流，避免大文件因扩容形成瞬时大数组。
 * @param input 输入文档流。
 * @param output 输出流，调用方负责关闭。
 * @param maxBytes 允许复制的最大字节数。
 * @return 实际复制的字节数。
 */
internal fun copyNativeUploadBytes(input: InputStream, output: OutputStream, maxBytes: Long): Long {
    require(maxBytes in 1L..Int.MAX_VALUE.toLong())
    val buffer = ByteArray(64 * 1024)
    var total = 0L
    while (true) {
        // 多读取一个字节即可识别未知长度文档越过限制，避免无界读取。
        val count = input.read(buffer, 0, minOf(buffer.size.toLong(), maxBytes - total + 1L).toInt())
        if (count < 0) break
        if (count == 0) {
            val next = input.read()
            if (next < 0) break
            if (total >= maxBytes) throw NativeUploadLimitExceededException(maxBytes)
            output.write(next)
            total++
        } else {
            if (count.toLong() > maxBytes - total) throw NativeUploadLimitExceededException(maxBytes)
            output.write(buffer, 0, count)
            total += count
        }
    }
    return total
}
