package uk.noammm.aamods

import java.net.Socket
import java.security.Principal
import java.security.PrivateKey
import java.security.MessageDigest
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import javax.net.ssl.KeyManager
import javax.net.ssl.X509KeyManager
import org.junit.Assert.*
import org.junit.Test

class PhoneScreenTlsContextTest {
    private fun certificate(name: String) = javaClass.getResourceAsStream("/$name")!!.use {
        CertificateFactory.getInstance("X.509").generateCertificate(it) as X509Certificate
    }
    private val root = certificate("gal-test-root.pem")
    private val reissuedRoot = certificate("gal-test-root-reissued.pem")
    private val renamedRoot = certificate("gal-test-root-renamed.pem")
    private val server = certificate("gal-test-server.pem")
    private val unrelated = certificate("unrelated-client.pem")
    private val fingerprint = MessageDigest.getInstance("SHA-256").digest(root.publicKey.encoded)
        .joinToString("") { "%02x".format(it.toInt() and 0xff) }
    private val recognizer = PhoneScreenTlsContext(fingerprint)

    // Deliberately has no Google/AA class name or fixed alias. Uses only public
    // interface behavior; no private key is loaded or queried by recognition.
    private class ArbitraryManager(
        private val chain: Array<X509Certificate>?, private val alias: String? = "renamed-alias",
    ) : X509KeyManager {
        override fun chooseServerAlias(type: String?, issuers: Array<out Principal>?, socket: Socket?) = alias
        override fun getCertificateChain(alias: String?) = chain
        override fun getPrivateKey(alias: String?): PrivateKey = error("Recognition must not read private keys")
        override fun getServerAliases(type: String?, issuers: Array<out Principal>?): Array<String> = error("Not needed")
        override fun chooseClientAlias(types: Array<out String>?, issuers: Array<out Principal>?, socket: Socket?): String = error("Not a client lookup")
        override fun getClientAliases(type: String?, issuers: Array<out Principal>?): Array<String> = error("Not a client lookup")
    }

    @Test fun signedServerIdentitySurvivesClassAndAliasNames() {
        assertTrue(recognizer.matches(arrayOf(ArbitraryManager(arrayOf(server, root)))))
        assertTrue(recognizer.matches(arrayOf(ArbitraryManager(arrayOf(server, root), "another-alias"))))
    }

    @Test fun productionAnchorCannotBeSubstitutedBySyntheticOrUnrelatedRoots() {
        assertFalse(PhoneScreenTlsContext().matches(arrayOf(ArbitraryManager(arrayOf(server, root)))))
        assertFalse(recognizer.matches(arrayOf(ArbitraryManager(arrayOf(server, unrelated)))))
    }

    @Test fun authorityCertificateReissuancePreservesKeyIdentityButRequiresConsistentChain() {
        assertFalse(root.encoded.contentEquals(reissuedRoot.encoded))
        assertTrue(root.publicKey.encoded.contentEquals(reissuedRoot.publicKey.encoded))
        assertTrue(recognizer.matches(arrayOf(ArbitraryManager(arrayOf(server, reissuedRoot)))))
        assertTrue(root.publicKey.encoded.contentEquals(renamedRoot.publicKey.encoded))
        assertFalse(recognizer.matches(arrayOf(ArbitraryManager(arrayOf(server, renamedRoot)))))
    }

    @Test fun appendingMatchingRootToAnUnsignedChainDoesNotQualify() {
        assertFalse(recognizer.matches(arrayOf(ArbitraryManager(arrayOf(unrelated, root)))))
        assertFalse(recognizer.matches(arrayOf(ArbitraryManager(arrayOf(root, root)))))
    }

    @Test fun missingOrUnsupportedServerIdentityDoesNotQualify() {
        assertFalse(recognizer.matches(null))
        assertFalse(recognizer.matches(emptyArray<Any>()))
        assertFalse(recognizer.matches(arrayOf(ArbitraryManager(null))))
        assertFalse(recognizer.matches(arrayOf(ArbitraryManager(emptyArray()))))
        assertFalse(recognizer.matches(arrayOf(ArbitraryManager(arrayOf(server)))))
        assertFalse(recognizer.matches(arrayOf(ArbitraryManager(arrayOf(server, root), null))))
    }

    @Test fun firstEffectiveX509ManagerControlsRecognition() {
        val automotive = ArbitraryManager(arrayOf(server, root))
        val ordinary = ArbitraryManager(arrayOf(unrelated))
        assertFalse(recognizer.matches(arrayOf(ordinary, automotive)))
        assertTrue(recognizer.matches(arrayOf(object : KeyManager {}, automotive)))
        assertTrue(recognizer.matches(arrayOf(automotive, ordinary)))
    }

    @Test fun unsupportedProviderAndOversizedChainRemainUnmodified() {
        val automotive = ArbitraryManager(arrayOf(server, root))
        val unsupported = object : X509KeyManager by automotive {
            override fun chooseServerAlias(type: String?, issuers: Array<out Principal>?, socket: Socket?): String =
                throw UnsupportedOperationException("No server identity")
        }
        assertFalse(recognizer.matches(arrayOf(unsupported)))
        assertFalse(recognizer.matches(arrayOf(ArbitraryManager(arrayOf(server, root, root, root, root)))))
    }
}
