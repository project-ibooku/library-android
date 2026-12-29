package com.project.ibooku.core.util

import com.project.ibooku.core.preferences.SavedUser

object UserSetting {
    var email: String = ""
    var nickname: String = ""
    var birth: String = ""
    var gender: String = ""
    var isAutoLogin: Boolean = false

    /** 현재 실행 중인 앱이 사용할 사용자 정보를 바꾼다. */
    fun update(user: SavedUser) {
        email = user.email
        nickname = user.nickname
        birth = user.birth
        gender = user.gender
        isAutoLogin = user.isAutoLogin
    }
}