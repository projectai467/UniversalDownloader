package com.universaldownloader.core.data.download

import okhttp3.Dns
import okhttp3.HttpUrl.Companion.toHttpUrl
import java.net.InetAddress
import java.io.IOException

class DownloadRejected(message: String) : IOException(message)

/** Fail closed. Hosts are exact matches, not suffixes or wildcards. */
class DownloadPolicy(
    private val hosts: Set<String>,
    val maxBytes: Long = 512L * 1024 * 1024,
) {
    fun validateUrl(value: String): HttpUrl {
        val url = try { value.toHttpUrl() } catch (_: IllegalArgumentException) {
            throw DownloadRejected("Invalid media URL")
        }
        if (!url.isHttps || url.port != 443 || url.username.isNotEmpty() || url.password.isNotEmpty() ||
            url.host !in hosts || url.fragment != null) {
            throw DownloadRejected("Media host or URL is not allowed")
        }
        return url
    }

    fun validateMime(value: String?): String {
        val mime = value?.substringBefore(';')?.trim()?.lowercase()
        if (mime !in setOf("video/mp4", "video/webm", "video/quicktime")) {
            throw DownloadRejected("Only MP4, WebM, or QuickTime video is allowed")
        }
        return requireNotNull(mime)
    }

    fun verifySize(actual: Long, expected: Long? = null) {
        if (actual <= 0 || actual > maxBytes || (expected != null && actual != expected)) {
            throw DownloadRejected("Media size is invalid, incomplete, or exceeds the 512 MiB limit")
        }
    }

    fun verifySignature(prefix: ByteArray, mime: String) {
        val valid = when (mime) {
            "video/mp4", "video/quicktime" -> prefix.size >= 12 && String(prefix, 4, 4, Charsets.US_ASCII) == "ftyp"
            "video/webm" -> prefix.size >= 4 && prefix.take(4).map { it.toInt() and 255 } == listOf(0x1a, 0x45, 0xdf, 0xa3)
            else -> false
        }
        if (!valid) throw DownloadRejected("File content does not match the allowed media type")
    }

    fun fileName(url: String, mime: String): String {
        val extension = when (validateMime(mime)) { "video/webm" -> "webm"; "video/quicktime" -> "mov"; else -> "mp4" }
        val base = validateUrl(url).pathSegments.lastOrNull().orEmpty().substringBeforeLast('.', "video")
            .replace(Regex("[^A-Za-z0-9_-]"), "_").take(64).trim('_').ifBlank { "video" }
        return "$base.$extension"
    }

    companion object {
        fun publicAddress(address: InetAddress): Boolean {
            if (address.isAnyLocalAddress || address.isLoopbackAddress || address.isLinkLocalAddress ||
                address.isSiteLocalAddress || address.isMulticastAddress) return false
            val bytes = address.address.map { it.toInt() and 255 }
            return if (bytes.size == 4) {
                val a = bytes[0]; val b = bytes[1]
                a !in setOf(0, 10, 127) && a < 224 && !(a == 100 && b in 64..127) &&
                    !(a == 169 && b == 254) && !(a == 172 && b in 16..31) &&
                    !(a == 192 && (b == 168 || b == 0 || b == 2)) &&
                    !(a == 198 && b in 18..19) && !(a == 198 && b == 51) && !(a == 203 && b == 0)
            } else {
                // Global unicast only; reject documentation and IPv4 transition ranges.
                bytes.size == 16 && bytes[0] in 0x20..0x3f &&
                    !(bytes[0] == 0x20 && bytes[1] == 0x01 && bytes[2] in setOf(0, 0x0d)) &&
                    !(bytes[0] == 0x20 && bytes[1] == 0x02)
            }
        }
    }
}

/** OkHttp connects to the very addresses checked here, avoiding a separate check/use DNS lookup. */
class PublicMediaDns(private val delegate: Dns = Dns.SYSTEM) : Dns {
    override fun lookup(hostname: String): List<InetAddress> = delegate.lookup(hostname).also { addresses ->
        if (addresses.isEmpty() || addresses.any { !DownloadPolicy.publicAddress(it) }) {
            throw DownloadRejected("Media host resolves to a non-public address")
        }
    }
}
