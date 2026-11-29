package cn.edu.sicnu.cs.stu.zhuoyilin.sixth.ui.login

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.activity.viewModels
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.base.BaseActivity
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.databinding.ActivityRegisterBinding
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.util.ToastUtil

/**
 * 注册页：手机号 + 密码 + 确认密码，调用后端 /api/register。
 */
class RegisterActivity : BaseActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: AuthActionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvBack.setOnClickListener { finish() }
        binding.tvToLogin.setOnClickListener { finish() }
        binding.btnRegister.setOnClickListener { doRegister() }
        binding.etConfirm.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                doRegister()
                true
            } else {
                false
            }
        }

        viewModel.uiState.observe(this) { state ->
            when (state) {
                AuthActionState.Idle -> Unit
                AuthActionState.Loading -> {
                    showLoading()
                    binding.btnRegister.isEnabled = false
                }
                AuthActionState.Success -> {
                    dismissLoading()
                    ToastUtil.showShort(this, "注册成功，请使用新账号登录")
                    setResult(
                        Activity.RESULT_OK,
                        Intent().putExtra(EXTRA_PHONE, phoneText())
                    )
                    finish()
                }
                is AuthActionState.Error -> {
                    dismissLoading()
                    binding.btnRegister.isEnabled = true
                    ToastUtil.showShort(this, state.message)
                }
            }
        }
    }

    private fun doRegister() {
        val phone = phoneText()
        val password = binding.etPassword.text?.toString().orEmpty()
        val confirm = binding.etConfirm.text?.toString().orEmpty()

        binding.tilPhone.error = null
        binding.tilPassword.error = null
        binding.tilConfirm.error = null

        if (phone.length != 11) {
            binding.tilPhone.error = "请输入 11 位手机号"
            return
        }
        if (password.length < 6) {
            binding.tilPassword.error = "密码至少 6 位"
            return
        }
        if (password != confirm) {
            binding.tilConfirm.error = "两次输入的密码不一致"
            return
        }
        viewModel.register(phone, password)
    }

    private fun phoneText(): String = binding.etPhone.text?.toString()?.trim().orEmpty()

    companion object {
        const val EXTRA_PHONE = "extra_phone"
    }
}
