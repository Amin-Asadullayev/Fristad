package dev.patrickgold.florisboard.pgp

import org.bouncycastle.openpgp.PGPPublicKeyRing
import org.bouncycastle.openpgp.PGPSecretKeyRing
import org.pgpainless.PGPainless
import org.pgpainless.decryption_verification.ConsumerOptions
import org.pgpainless.encryption_signing.EncryptionOptions
import org.pgpainless.encryption_signing.ProducerOptions
import org.pgpainless.key.protection.SecretKeyRingProtector
import org.pgpainless.util.Passphrase
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

object PgpManager {

    private var secretKey: PGPSecretKeyRing? = null
    private var passphrase: String? = null
    val contacts = mutableMapOf<String, PGPPublicKeyRing>()

    fun generateKeyPair(name: String, email: String, pass: String): PGPSecretKeyRing {
        val key = PGPainless.generateKeyRing()
            .modernKeyRing("$name <$email>")
        secretKey = key
        passphrase = pass
        return key
    }

    fun unlock(secretKeyArmored: String, pass: String): Boolean {
        return try {
            secretKey = PGPainless.readKeyRing().secretKeyRing(secretKeyArmored)
            passphrase = pass
            true
        } catch (e: Exception) {
            false
        }
    }

    fun encryptToSelf(plaintext: String): String? {
        val key = secretKey ?: return null
        return try {
            val cert = PGPainless.extractCertificate(key)
            val out = ByteArrayOutputStream()
            val stream = PGPainless.encryptAndOrSign()
                .onOutputStream(out)
                .withOptions(
                    ProducerOptions.encrypt(
                        EncryptionOptions.encryptCommunications()
                            .addRecipient(cert)
                    )
                )
            stream.write(plaintext.toByteArray())
            stream.close()
            out.toString().replace("\n", " ").trim()
        } catch (e: Exception) {
            null
        }
    }

    fun encrypt(plaintext: String, recipientEmail: String): String? {
        val recipient = contacts[recipientEmail] ?: return null
        return try {
            val out = ByteArrayOutputStream()
            val stream = PGPainless.encryptAndOrSign()
                .onOutputStream(out)
                .withOptions(
                    ProducerOptions.encrypt(
                        EncryptionOptions.encryptCommunications()
                            .addRecipient(recipient)
                    )
                )
            stream.write(plaintext.toByteArray())
            stream.close()
            out.toString()
        } catch (e: Exception) {
            null
        }
    }

    fun decrypt(ciphertext: String): String? {
        val key = secretKey ?: return null
        val pass = passphrase ?: return null
        return try {
            val out = ByteArrayOutputStream()
            val stream = PGPainless.decryptAndOrVerify()
                .onInputStream(ByteArrayInputStream(ciphertext.toByteArray()))
                .withOptions(
                    ConsumerOptions.get()
                        .addDecryptionKey(
                            key,
                            SecretKeyRingProtector.unlockAnyKeyWith(
                                Passphrase.fromPassword(pass)
                            )
                        )
                )
            stream.copyTo(out)
            stream.close()
            out.toString()
        } catch (e: Exception) {
            null
        }
    }

    fun exportPublicKey(): String? {
        val key = secretKey ?: return null
        return try {
            PGPainless.asciiArmor(PGPainless.extractCertificate(key))
        } catch (e: Exception) {
            null
        }
    }

    fun importContactKey(armored: String, email: String): Boolean {
        return try {
            val ring = PGPainless.readKeyRing().publicKeyRing(armored)
            if (ring != null) {
                contacts[email] = ring
                true
            } else false
        } catch (e: Exception) {
            false
        }
    }

    fun isUnlocked() = secretKey != null
    fun lock() { secretKey = null; passphrase = null }
}
