package cn.edu.sicnu.cs.stu.zhuoyilin.sixth.ui.login

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.activity.viewModels
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.base.BaseActivity
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.databinding.ActivityResetPasswordBinding
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.util.ToastUtil

/**
 * 忘记密码页：手机号 + 新密码，调用后端 /api/resetPassword。
 */
class ResetPasswordActivity : BaseActivity() {

    private lateinit var binding: ActivityResetPasswordBinding
    private val viewModel: AuthActionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResetPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvBack.setOnClickListener { finish() }
        binding.tvToLogin.setOnClickListener { finish() }
        binding.btnSubmit.setOnClickListener { doReset() }
        binding.etConfirm.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                doReset()
                true
            } else {
                false
            }
        }
        binding.etPhone.setText(intent.getStringExtra(EXTRA_PHONE).orEmpty())

        viewModel.uiState.observe(this) { state ->
            when (state) {
                AuthActionState.Idle -> Unit
                AuthActionState.Loading -> {
                    showLoading()
                    binding.btnSubmit.isEnabled = false
                }
                AuthActionState.Success -> {
                    dismissLoading()
                    ToastUtil.showShort(this, "密码已重置，请用新密码登录")
                    setResult(
                        Activity.RESULT_OK,
                        Intent().putExtra(EXTRA_PHONE, phoneText())
                    )
                    finish()
                }
                is AuthActionState.Error -> {
                    dismissLoading()
                    binding.btnSubmit.isEnabled = true
                    ToastUtil.showShort(this, state.message)
                }
            }
        }
    }

    private fun doReset() {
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
        viewModel.resetPassword(phone, password)
    }

    private fun phoneText(): String = binding.etPhone.text?.toString()?.trim().orEmpty()

    companion object {
        const val EXTRA_PHONE = "extra_phone"
    }
}
