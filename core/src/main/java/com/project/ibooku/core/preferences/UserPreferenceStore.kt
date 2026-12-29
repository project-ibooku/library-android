package com.project.ibooku.core.preferences

import android.content.Context
import android.content.SharedPreferences
import com.project.ibooku.core.util.EncryptionUtil

/** 기기에 저장된 사용자 정보. [password]는 자동 로그인을 선택한 경우에만 값이 있다. */
data class SavedUser(
    val email: String = "",
    val password: String = "",
    val nickname: String = "",
    val birth: String = "",
    val gender: String = "",
    val isAutoLogin: Boolean = false,
) {
    // 로그에 개인정보가 남지 않도록 값을 노출하지 않는다.
    override fun toString(): String = "SavedUser(isAutoLogin=$isAutoLogin)"
}

/** 로그인한 사용자 정보를 암호화해 저장하고 읽는다. */
class UserPreferenceStore(
    private val preferences: SharedPreferences,
    private val encryption: EncryptionUtil = EncryptionUtil.keystore,
) {
    constructor(context: Context) : this(
        context.getSharedPreferences(PreferenceName.USER_PREFERENCE, Context.MODE_PRIVATE)
    )

    /**
     * 저장된 사용자 정보를 읽는다.
     * 이전 버전 형식의 값이 있으면 새 형식으로 다시 저장하고,
     * 복호화할 수 없는 값이면 지운 뒤 빈 정보를 돌려줘 다시 로그인하게 한다.
     */
    fun load(): SavedUser {
        val user = try {
            SavedUser(
                email = read(UserPreferenceKeys.EMAIL),
                password = read(UserPreferenceKeys.PASSWORD),
                nickname = read(UserPreferenceKeys.NICKNAME),
                birth = read(UserPreferenceKeys.BIRTH),
                gender = read(UserPreferenceKeys.GENDER),
                isAutoLogin = preferences.getBoolean(UserPreferenceKeys.AUTO_LOGIN, false),
            )
        } catch (e: Exception) {
            clear()
            return SavedUser()
        }

        val storedValues = ENCRYPTED_KEYS.mapNotNull { preferences.getString(it, null) }
        val hasUnusedPassword = !user.isAutoLogin && user.password.isNotEmpty()
        if (hasUnusedPassword || storedValues.any(encryption::isLegacy)) {
            save(user)
        }
        return if (user.isAutoLogin) user else user.copy(password = "")
    }

    /** 사용자 정보를 저장한다. 비밀번호는 자동 로그인에만 쓰이므로 선택하지 않았으면 저장하지 않는다. */
    fun save(user: SavedUser) {
        val values = try {
            mapOf(
                UserPreferenceKeys.EMAIL to user.email,
                UserPreferenceKeys.NICKNAME to user.nickname,
                UserPreferenceKeys.BIRTH to user.birth,
                UserPreferenceKeys.GENDER to user.gender,
                UserPreferenceKeys.PASSWORD to if (user.isAutoLogin) user.password else "",
            ).filterValues { it.isNotEmpty() }.mapValues { encryption.encrypt(it.value) }
        } catch (e: Exception) {
            // Keystore를 쓸 수 없는 기기에서는 평문으로 남기는 대신 저장하지 않는다.
            clear()
            return
        }

        preferences.edit().apply {
            ENCRYPTED_KEYS.forEach { key ->
                values[key]?.let { putString(key, it) } ?: remove(key)
            }
            putBoolean(UserPreferenceKeys.AUTO_LOGIN, user.isAutoLogin)
        }.apply()
    }

    /** 사용자 정보만 지운다. 최근 검색어는 남긴다. */
    private fun clear() {
        preferences.edit().apply {
            ENCRYPTED_KEYS.forEach(::remove)
            remove(UserPreferenceKeys.AUTO_LOGIN)
        }.apply()
    }

    private fun read(key: String): String =
        preferences.getString(key, null)?.let(encryption::decrypt).orEmpty()

    private companion object {
        val ENCRYPTED_KEYS = listOf(
            UserPreferenceKeys.EMAIL,
            UserPreferenceKeys.PASSWORD,
            UserPreferenceKeys.NICKNAME,
            UserPreferenceKeys.BIRTH,
            UserPreferenceKeys.GENDER,
        )
    }
}
