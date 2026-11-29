package cn.edu.sicnu.cs.stu.zhuoyilin.sixth.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.base.BaseViewModel
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.network.RetrofitClient
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.network.exception.ErrorCode
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.network.model.RegisterRequest
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.network.model.ResetPasswordRequest
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.network.response.ApiResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Response
import java.io.IOException

/**
 * 注册 / 找回密码共用：后端接口未开放时给出可读提示。
 */
class AuthActionViewModel : BaseViewModel() {

    // 这两个动作都发生在未登录状态，不能触发“跳转登录页”
    override val autoHandleTokenExpired: Boolean = false

    private val _uiState = MutableLiveData<AuthActionState>(AuthActionState.Idle)
    val uiState: LiveData<AuthActionState> = _uiState

    fun register(phone: String, password: String) {
        submit { RetrofitClient.apiService.register(RegisterRequest(phone, password)) }
    }

    fun resetPassword(phone: String, password: String) {
        submit { RetrofitClient.apiService.resetPassword(ResetPasswordRequest(phone, password)) }
    }

    private fun submit(block: suspend () -> Response<ApiResponse<Any>>) {
        if (_uiState.value == AuthActionState.Loading) return
        viewModelScope.launch {
            _uiState.value = AuthActionState.Loading
            _uiState.value = try {
                val response = withContext(Dispatchers.IO) { block() }
                val body = response.body()
                when {
                    response.code() == 404 || response.code() == 405 ->
                        AuthActionState.Error("后端暂未开放该接口（${response.code()}），请联系管理员")
                    !response.isSuccessful ->
                        AuthActionState.Error(body?.msg?.takeIf { it.isNotBlank() } ?: "操作失败(${response.code()})")
                    body == null -> AuthActionState.Error("响应体为空")
                    body.code != ErrorCode.SUCCESS ->
                        AuthActionState.Error(body.msg.ifBlank { "操作失败" })
                    else -> AuthActionState.Success
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                AuthActionState.Error("网络异常，请检查网络后重试")
            } catch (e: Exception) {
                AuthActionState.Error(e.message ?: "操作失败")
            }
        }
    }
}

sealed interface AuthActionState {
    data object Idle : AuthActionState
    data object Loading : AuthActionState
    data object Success : AuthActionState
    data class Error(val message: String) : AuthActionState
}
