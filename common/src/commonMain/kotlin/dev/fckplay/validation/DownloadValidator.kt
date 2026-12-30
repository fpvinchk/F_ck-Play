package dev.fckplay.validation

import dev.fckplay.crypto.HashUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream

/**
 * Проверка целостности загрузки по размеру и SHA-256.
 * Ожидается, что вызывающий код уже скачал файл во временный поток/файл.
 */
object DownloadValidator {

    /**
     * Проверяет поток по ожидаемому размеру и хешу.
     * Возвращает InputStream, который можно повторно использовать через BufferedInputStream вызывающим.
     */
    suspend fun validate(
        stream: InputStream,
        expectedSize: Long,
        expectedSha256: String
    ): Boolean = withContext(Dispatchers.IO) {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var total = 0L
        var read: Int
        while (true) {
            read = stream.read(buffer)
            if (read == -1) break
            if (read > 0) {
                digest.update(buffer, 0, read)
                total += read
            }
        }
        val sizeOk = total == expectedSize
        val hashOk = HashUtil.bytesToHex(digest.digest()) == expectedSha256.lowercase()
        sizeOk && hashOk
    }
}