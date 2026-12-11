package com.universaldownloader.core.data.download

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class DownloadPolicyTest {
    private val policy = DownloadPolicy(setOf("media.example.test"), maxBytes = 1_000)

    @Test fun acceptsOnlyExactHttpsHost() {
        assertTrue(policy.validateUrl("https://media.example.test/video.mp4?token=legal").startsWith("https://"))
        assertThrows(DownloadRejected::class.java) { policy.validateUrl("http://media.example.test/video.mp4") }
        assertThrows(DownloadRejected::class.java) { policy.validateUrl("https://evil-media.example.test/video.mp4") }
        assertThrows(DownloadRejected::class.java) { policy.validateUrl("https://media.example.test:8444/video.mp4") }
    }

    @Test fun validatesMimeAndSize() {
        assertEquals("video/mp4", policy.validateMime("video/mp4; charset=binary"))
        assertThrows(DownloadRejected::class.java) { policy.validateMime("application/octet-stream") }
        policy.verifySize(1_000)
        assertThrows(DownloadRejected::class.java) { policy.verifySize(1_001) }
    }

    @Test fun checksContainerSignaturesAndSafeNames() {
        val mp4 = ByteArray(12).also { "ftyp".toByteArray().copyInto(it, 4) }
        policy.verifySignature(mp4, "video/mp4")
        assertThrows(DownloadRejected::class.java) { policy.verifySignature(ByteArray(12), "video/mp4") }
        assertEquals("my_video.mp4", policy.fileName("https://media.example.test/my video.mp4", "video/mp4"))
    }

    @Test fun rejectsPrivateAddresses() {
        assertFalse(DownloadPolicy.publicAddress(java.net.InetAddress.getByName("127.0.0.1")))
        assertFalse(DownloadPolicy.publicAddress(java.net.InetAddress.getByName("192.168.1.10")))
        assertTrue(DownloadPolicy.publicAddress(java.net.InetAddress.getByName("8.8.8.8")))
    }
}
