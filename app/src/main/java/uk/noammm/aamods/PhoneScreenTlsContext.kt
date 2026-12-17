package uk.noammm.aamods

import java.security.MessageDigest
import javax.net.ssl.X509KeyManager

// Identify GAL server contexts through the standard key-manager contract and
// certificate identity, not obfuscated class names. This is context recognition,
// not a replacement PKIX validator: peer validation remains with PhoneScreenTrust.
internal class PhoneScreenTlsContext(private val rootKeySha256: String = GAL_ROOT_SPKI_SHA256) {
    fun matches(keyManagers: Array<*>?): Boolean {
        // JSSE uses the first manager implementing this interface. A later GAL
        // manager must not make an unrelated effective manager qualify.
        val manager = keyManagers?.firstOrNull { it is X509KeyManager } as? X509KeyManager ?: return false
        return try {
            val alias = manager.chooseServerAlias("RSA", null, null) ?: return false
            val chain = manager.getCertificateChain(alias) ?: return false
            if (chain.size !in 2..4 || chain.first().basicConstraints >= 0 || chain.last().basicConstraints < 0) return false
            if (chain.first().publicKey.algorithm != "RSA") return false
            val fingerprint = MessageDigest.getInstance("SHA-256").digest(chain.last().publicKey.encoded)
                .joinToString("") { "%02x".format(it.toInt() and 0xff) }
            if (fingerprint != rootKeySha256) return false
            for (index in 0 until chain.lastIndex) {
                if (chain[index].issuerX500Principal != chain[index + 1].subjectX500Principal) return false
                chain[index].verify(chain[index + 1].publicKey)
            }
            true
        } catch (_: Exception) {
            // Unsupported aliases, broken providers and malformed chains retain
            // their original context. Never guess from names or certificate DNs.
            false
        }
    }

    private companion object {
        // Same authority public key independently observed in every maintained
        // APK, including both 18.3 implementations. SPKI identity also survives
        // certificate reissuance with the same authority key. No private key is read.
        const val GAL_ROOT_SPKI_SHA256 = "1fe3b1332b634aaeaa2eac59289a38dfd43475183b58bb88e6e48bab71f4ab56"
    }
}
