package cn.edu.sicnu.cs.stu.zhuoyilin.sixth.network.model

/** 注册请求体：手机号 + 密码（与 A 组约定的字段保持一致）。 */
data class RegisterRequest(
    val phone: String,
    val password: String
)

/** 找回密码请求体：手机号 + 新密码。 */
data class ResetPasswordRequest(
    val phone: String,
    val password: String
)
