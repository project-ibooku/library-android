package com.project.ibooku.core.preferences

import android.content.SharedPreferences
import com.project.ibooku.core.util.EncryptionUtil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

class UserPreferenceStoreTest {
    private val preferences = FakePreferences()
    private val encryption = EncryptionUtil(newKey().let { key -> { key } })
    private val store = UserPreferenceStore(preferences, encryption)
    private val user = SavedUser(
        email = "reader@example.com",
        password = "Passw0rd!",
        nickname = "책벌레",
        birth = "19990101",
        gender = "F",
        isAutoLogin = true,
    )

    @Test
    fun `저장한 값을 그대로 읽고 평문은 남기지 않는다`() {
        store.save(user)

        assertEquals(user, store.load())
        val stored = preferences.values.values.joinToString()
        listOf(user.email, user.password, user.nickname, user.birth).forEach {
            assertFalse(stored.contains(it))
        }
    }

    @Test
    fun `같은 값도 매번 다르게 암호화한다`() {
        assertFalse(encryption.encrypt("a") == encryption.encrypt("a"))
    }

    @Test
    fun `자동 로그인을 선택하지 않으면 비밀번호를 저장하지 않는다`() {
        store.save(user.copy(isAutoLogin = false))

        assertFalse(preferences.contains(UserPreferenceKeys.PASSWORD))
        assertEquals(user.copy(password = "", isAutoLogin = false), store.load())
    }

    @Test
    fun `이전 버전에서 저장한 값을 읽고 새 형식으로 옮긴다`() {
        putLegacyUser(isAutoLogin = true)

        assertEquals(user, store.load())
        assertTrue(preferences.encryptedValues().none(encryption::isLegacy))
        assertEquals(user, store.load())
        assertEquals("[\"검색어\"]", preferences.getString(UserPreferenceKeys.SEARCH_KEYWORD_LIST, null))
    }

    @Test
    fun `이전 버전이 자동 로그인 없이 저장한 비밀번호는 지운다`() {
        putLegacyUser(isAutoLogin = false)

        assertEquals(user.copy(password = "", isAutoLogin = false), store.load())
        assertFalse(preferences.contains(UserPreferenceKeys.PASSWORD))
    }

    @Test
    fun `복호화할 수 없으면 사용자 정보만 지우고 다시 로그인하게 한다`() {
        store.save(user)
        preferences.values[UserPreferenceKeys.SEARCH_KEYWORD_LIST] = "[]"
        val otherKeyStore = UserPreferenceStore(preferences, EncryptionUtil(newKey().let { { it } }))

        assertEquals(SavedUser(), otherKeyStore.load())
        assertEquals(setOf(UserPreferenceKeys.SEARCH_KEYWORD_LIST), preferences.values.keys)
    }

    @Test
    fun `Keystore를 쓸 수 없으면 저장하지 않는다`() {
        val brokenStore = UserPreferenceStore(preferences, EncryptionUtil { error("keystore") })

        brokenStore.save(user)

        assertTrue(preferences.values.isEmpty())
    }

    @Test
    fun `문자열로 바꿔도 개인정보가 드러나지 않는다`() {
        assertEquals("SavedUser(isAutoLogin=true)", user.toString())
    }

    private fun putLegacyUser(isAutoLogin: Boolean) {
        preferences.values.putAll(
            mapOf(
                UserPreferenceKeys.EMAIL to legacyEncrypt(user.email),
                UserPreferenceKeys.PASSWORD to legacyEncrypt(user.password),
                UserPreferenceKeys.NICKNAME to legacyEncrypt(user.nickname),
                UserPreferenceKeys.BIRTH to legacyEncrypt(user.birth),
                UserPreferenceKeys.GENDER to legacyEncrypt(user.gender),
                UserPreferenceKeys.AUTO_LOGIN to isAutoLogin,
                UserPreferenceKeys.SEARCH_KEYWORD_LIST to "[\"검색어\"]",
            )
        )
    }

    /** 이전 버전의 암호화 방식. android.util.Base64.DEFAULT처럼 76자마다, 그리고 끝에 줄바꿈을 넣는다. */
    private fun legacyEncrypt(plainText: String): String {
        val iv = ByteArray(16) { it.toByte() }
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        val key = SecretKeySpec("REMOVED_FIXED_ENCRYPTION_KEY_32B".toByteArray(), "AES")
        cipher.init(Cipher.ENCRYPT_MODE, key, IvParameterSpec(iv))
        val encrypted = iv + cipher.doFinal(plainText.toByteArray())
        return Base64.getMimeEncoder(76, "\n".toByteArray()).encodeToString(encrypted) + "\n"
    }

    private fun newKey(): SecretKey = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()

    private class FakePreferences : SharedPreferences, SharedPreferences.Editor {
        val values = mutableMapOf<String, Any?>()

        fun encryptedValues() = values
            .filterKeys { it != UserPreferenceKeys.SEARCH_KEYWORD_LIST }
            .values.filterIsInstance<String>()

        override fun getAll(): MutableMap<String, *> = values
        override fun getString(key: String, defValue: String?) = values[key] as String? ?: defValue
        override fun getBoolean(key: String, defValue: Boolean) = values[key] as Boolean? ?: defValue
        override fun contains(key: String) = key in values
        override fun edit(): SharedPreferences.Editor = this
        override fun putString(key: String, value: String?) = apply { values[key] = value }
        override fun putBoolean(key: String, value: Boolean) = apply { values[key] = value }
        override fun remove(key: String) = apply { values.remove(key) }
        override fun apply() = Unit
        override fun commit() = true

        override fun getStringSet(key: String, defValues: MutableSet<String>?) = throw NotImplementedError()
        override fun getInt(key: String, defValue: Int) = throw NotImplementedError()
        override fun getLong(key: String, defValue: Long) = throw NotImplementedError()
        override fun getFloat(key: String, defValue: Float) = throw NotImplementedError()
        override fun putStringSet(key: String, values: MutableSet<String>?) = throw NotImplementedError()
        override fun putInt(key: String, value: Int) = throw NotImplementedError()
        override fun putLong(key: String, value: Long) = throw NotImplementedError()
        override fun putFloat(key: String, value: Float) = throw NotImplementedError()
        override fun clear() = throw NotImplementedError()
        override fun registerOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
        override fun unregisterOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
    }
}
