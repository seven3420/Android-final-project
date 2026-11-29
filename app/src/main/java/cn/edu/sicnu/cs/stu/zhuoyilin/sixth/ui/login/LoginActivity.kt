package cn.edu.sicnu.cs.stu.zhuoyilin.sixth.ui.login

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.MainActivity
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.base.BaseActivity
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.common.auth.AuthManager
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.databinding.ActivityLoginBinding
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.util.ToastUtil
import com.edu.sicnu.cs.stu.niuwenya.studentc.user.UserSession

class LoginActivity : BaseActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()

    /** 注册/找回密码成功后带回手机号，方便直接登录 */
    private val authResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val phone = result.data?.getStringExtra(RegisterActivity.EXTRA_PHONE)
                ?: result.data?.getStringExtra(ResetPasswordActivity.EXTRA_PHONE)
            if (!phone.isNullOrBlank()) {
                binding.etUsername.setText(phone)
                binding.etPassword.setText("")
                binding.etPassword.requestFocus()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener { doLogin() }
        binding.btnDemoAccount.setOnClickListener {
            binding.etUsername.setText(DEMO_PHONE)
            binding.etPassword.setText(DEMO_PASSWORD)
            binding.tilUsername.error = null
            binding.tilPassword.error = null
        }
        binding.tvRegister.setOnClickListener {
            authResultLauncher.launch(Intent(this, RegisterActivity::class.java))
        }
        binding.tvForgotPassword.setOnClickListener {
            val phone = binding.etUsername.text?.toString()?.trim().orEmpty()
            authResultLauncher.launch(
                Intent(this, ResetPasswordActivity::class.java)
                    .putExtra(ResetPasswordActivity.EXTRA_PHONE, phone)
            )
        }
        binding.etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                doLogin()
                true
            } else {
                false
            }
        }

        viewModel.uiState.observe(this) { state ->
            when (state) {
                LoginUiState.Idle -> Unit
                LoginUiState.Loading -> {
                    showLoading()
                    binding.btnLogin.isEnabled = false
                }
                is LoginUiState.Success -> {
                    dismissLoading()
                    AuthManager.saveToken(state.token)
                    UserSession.login(this, binding.etUsername.text?.toString()?.trim().orEmpty())
                    startActivity(Intent(this, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    })
                    finish()
                }
                is LoginUiState.Error -> {
                    dismissLoading()
                    binding.btnLogin.isEnabled = true
                    ToastUtil.showShort(this, state.message)
                }
            }
        }
    }

    private fun doLogin() {
        val username = binding.etUsername.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()

        if (username.isEmpty()) {
            binding.tilUsername.error = "请输入账号"
            return
        }
        binding.tilUsername.error = null
        if (password.isEmpty()) {
            binding.tilPassword.error = "请输入密码"
            return
        }
        binding.tilPassword.error = null

        viewModel.login(username, password)
    }

    companion object {
        private const val DEMO_PHONE = "13800000001"
        private const val DEMO_PASSWORD = "123456"
    }
}
