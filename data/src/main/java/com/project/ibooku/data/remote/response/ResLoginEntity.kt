package com.project.ibooku.data.remote.response

import com.google.gson.annotations.SerializedName

data class ResLoginEntity(
    @SerializedName("email") val email: String?,
    @SerializedName("gender") val gender: String?,
    @SerializedName("birth") val birth: String?,
    @SerializedName("nickname") val nickname: String?,
    @SerializedName("result") val isSuccess: Boolean,
    @SerializedName("accessToken") val accessToken: String?,
    @SerializedName("expiresIn") val expiresIn: Long?,
) {
    // 로그에 토큰과 개인정보가 남지 않도록 값을 노출하지 않는다.
    override fun toString(): String = "ResLoginEntity(isSuccess=$isSuccess)"
}