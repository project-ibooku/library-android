package com.project.ibooku.presentation.ui.feature.splash

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.ibooku.core.preferences.SavedUser
import com.project.ibooku.core.preferences.UserPreferenceStore
import com.project.ibooku.core.util.Resources
import com.project.ibooku.core.util.UserSetting
import com.project.ibooku.domain.usecase.user.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val loginUseCase: LoginUseCase
) : ViewModel() {
    private val userPreferenceStore = UserPreferenceStore(context)

    private val _state = MutableStateFlow(SplashState())
    val state get() = _state.asStateFlow()


    init {
        val savedUser = userPreferenceStore.load()
        UserSetting.update(savedUser)

        requestSplashLogin(savedUser.password)
    }

    /**
     * 스플래시 화면 로그인 요청 함수
     */
    private fun requestSplashLogin(password: String) {
        viewModelScope.launch {
            if(UserSetting.isAutoLogin){
                if(password.isNotEmpty()){
                    loginUseCase(
                        email = UserSetting.email,
                        password = password
                    ).collect { result ->
                        when (result) {
                            is Resources.Loading -> {
                                _state.value = _state.value.copy(
                                    isLoading = result.isLoading
                                )
                            }

                            is Resources.Success -> {
                                result.data?.let {
                                    if(it.isSuccess){
                                        val user = SavedUser(
                                            email = it.email.orEmpty(),
                                            password = password,
                                            nickname = it.nickname.orEmpty(),
                                            birth = it.birth.orEmpty(),
                                            gender = it.gender.orEmpty(),
                                            isAutoLogin = true
                                        )
                                        userPreferenceStore.save(user)
                                        UserSetting.update(user)
                                    }
                                    _state.value = _state.value.copy(isLoginSuccess = it.isSuccess)
                                }
                            }

                            is Resources.Error -> {
                                // 서버에 연결할 수 없을 때 스플래시에 머물지 않고 로그인 화면으로 보낸다.
                                _state.value = _state.value.copy(isLoading = false, isLoginSuccess = false)
                            }
                        }
                    }
                }else{
                    _state.value = _state.value.copy(
                        isLoginSuccess = false
                    )
                }
            }else{
                _state.value = _state.value.copy(
                    isLoginSuccess = false
                )
            }
        }
    }
}