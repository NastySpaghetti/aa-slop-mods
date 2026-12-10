package uk.noammm.aamods

import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.net.Socket
import java.security.cert.CertificateException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import javax.net.ssl.SSLEngine
import javax.net.ssl.X509TrustManager

class PhoneScreenTrustTest {
    private val pinned = File("src/main/assets/headunit/cert.pem").inputStream().use {
        CertificateFactory.getInstance("X.509").generateCertificate(it) as X509Certificate
    }
    private val unrelated = javaClass.getResourceAsStream("/unrelated-client.pem")!!.use {
        CertificateFactory.getInstance("X.509").generateCertificate(it) as X509Certificate
    }
    private class RejectingTrust : X509TrustManager {
        var clients = 0
        var servers = 0
        override fun checkClientTrusted(chain: Array<X509Certificate>?, authType: String?) {
            clients++
            throw CertificateException("untrusted client")
        }
        override fun checkServerTrusted(chain: Array<X509Certificate>?, authType: String?) {
            servers++
            throw CertificateException("untrusted server")
        }
        override fun getAcceptedIssuers() = emptyArray<X509Certificate>()
    }

    @Test fun exactPinAllowsClientAcrossAllTlsEntryPoints() {
        val original = RejectingTrust()
        val trust = PhoneScreenTrust(original, pinned)
        trust.checkClientTrusted(arrayOf(pinned), "RSA")
        trust.checkClientTrusted(arrayOf(pinned), "RSA", null as Socket?)
        trust.checkClientTrusted(arrayOf(pinned), "RSA", null as SSLEngine?)
        assertEquals(0, original.clients)
    }

    @Test fun unrelatedAndEmptyClientChainsRemainRejected() {
        assertFalse(pinned.encoded.contentEquals(unrelated.encoded))
        val original = RejectingTrust()
        val trust = PhoneScreenTrust(original, pinned)
        for (chain in listOf(arrayOf(unrelated), emptyArray(), null)) {
            rejected { trust.checkClientTrusted(chain, "RSA") }
            rejected { trust.checkClientTrusted(chain, "RSA", null as Socket?) }
            rejected { trust.checkClientTrusted(chain, "RSA", null as SSLEngine?) }
        }
        assertEquals(9, original.clients)
    }

    @Test fun clientPinNeverBypassesServerCertificateValidation() {
        val original = RejectingTrust()
        val trust = PhoneScreenTrust(original, pinned)
        rejected { trust.checkServerTrusted(arrayOf(pinned), "RSA") }
        rejected { trust.checkServerTrusted(arrayOf(pinned), "RSA", null as Socket?) }
        rejected { trust.checkServerTrusted(arrayOf(pinned), "RSA", null as SSLEngine?) }
        assertEquals(3, original.servers)
        assertArrayEquals(arrayOf(pinned), trust.acceptedIssuers)
    }

    private fun rejected(check: () -> Unit) {
        try {
            check()
            fail("Expected the original trust manager's rejection")
        } catch (_: CertificateException) {
            // The additional client pin must not turn unrelated peers into trusted peers.
        }
    }
}
