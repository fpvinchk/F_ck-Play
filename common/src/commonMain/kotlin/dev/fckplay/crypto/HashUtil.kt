package dev.fckplay.crypto

import io.ktor.utils.io.core.toByteArray
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.security.MessageDigest

/**
 * Утилиты для SHA-256.
 * - Для файлов используем потоковую проверку (не грузим всё в память).
 * - Для строк/байтов — простые перегрузки.
 */
object HashUtil {

    private const val HEX = "0123456789abcdef"

    fun sha256Hex(data: ByteArray): String = digestHex(data)

    fun sha256Hex(text: String): String = digestHex(text.toByteArray(Charsets.UTF_8))

    suspend fun sha256HexFromStream(stream: InputStream): String = withContext(Dispatchers.IO) {
        val md = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var read: Int
        while (true) {
            read = stream.read(buffer)
            if (read == -1) break
            if (read > 0) {
                md.update(buffer, 0, read)
            }
        }
        bytesToHex(md.digest())
    }

    private fun digestHex(data: ByteArray): String {
        val md = MessageDigest.getInstance("SHA-256")
        return bytesToHex(md.digest(data))
    }

    private fun bytesToHex(bytes: ByteArray): String {
        val sb = StringBuilder(bytes.size * 2)
        for (b in bytes) {
            val v = b.toInt() and 0xFF
            sb.append(HEX[v shr 4])
            sb.append(HEX[v and 0xF])
        }
        return sb.toString()
    }
}