package com.project.ibooku.core.util

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * 기기에 저장하는 사용자 정보를 암호화한다.
 *
 * 저장 형식은 `v2:` + Base64(IV + AES-GCM 암호문)이다.
 * 접두어가 없는 값은 소스에 고정된 키로 암호화하던 이전 버전의 값이며, 읽기만 지원한다.
 */
class EncryptionUtil(private val keyProvider: () -> SecretKey) {

    fun encrypt(plainText: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        // Keystore 키는 IV를 직접 지정할 수 없으므로 Cipher가 만든 IV를 사용한다.
        cipher.init(Cipher.ENCRYPT_MODE, keyProvider())
        val encrypted = cipher.iv + cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        return PREFIX + Base64.getEncoder().encodeToString(encrypted)
    }

    fun decrypt(encryptedText: String): String {
        if (isLegacy(encryptedText)) return decryptLegacy(encryptedText)

        val decoded = Base64.getDecoder().decode(encryptedText.removePrefix(PREFIX))
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            keyProvider(),
            GCMParameterSpec(TAG_BITS, decoded, 0, IV_SIZE)
        )
        return String(cipher.doFinal(decoded, IV_SIZE, decoded.size - IV_SIZE), Charsets.UTF_8)
    }

    fun isLegacy(encryptedText: String): Boolean = !encryptedText.startsWith(PREFIX)

    private fun decryptLegacy(encryptedText: String): String {
        // android.util.Base64.DEFAULT가 넣은 줄바꿈을 허용하기 위해 MIME 디코더를 쓴다.
        val decoded = Base64.getMimeDecoder().decode(encryptedText)
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        cipher.init(
            Cipher.DECRYPT_MODE,
            SecretKeySpec(LEGACY_KEY.toByteArray(Charsets.UTF_8), "AES"),
            IvParameterSpec(decoded, 0, LEGACY_IV_SIZE)
        )
        return String(
            cipher.doFinal(decoded, LEGACY_IV_SIZE, decoded.size - LEGACY_IV_SIZE),
            Charsets.UTF_8
        )
    }

    companion object {
        private const val PREFIX = "v2:"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val IV_SIZE = 12
        private const val TAG_BITS = 128

        // 이전 버전이 저장한 값을 읽어 옮기는 데에만 쓴다. 새 값은 이 키로 암호화하지 않는다.
        private const val LEGACY_KEY = "REMOVED_FIXED_ENCRYPTION_KEY_32B"
        private const val LEGACY_IV_SIZE = 16

        private const val KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "ibooku_user_preference"

        /** 앱 밖으로 꺼낼 수 없는 Android Keystore 키를 사용하는 인스턴스 */
        val keystore: EncryptionUtil by lazy { EncryptionUtil(::getOrCreateKeystoreKey) }

        @Synchronized
        private fun getOrCreateKeystoreKey(): SecretKey {
            val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
            (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }

            return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE).apply {
                init(
                    KeyGenParameterSpec.Builder(
                        KEY_ALIAS,
                        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                    )
                        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                        .setKeySize(256)
                        .build()
                )
            }.generateKey()
        }
    }
}
