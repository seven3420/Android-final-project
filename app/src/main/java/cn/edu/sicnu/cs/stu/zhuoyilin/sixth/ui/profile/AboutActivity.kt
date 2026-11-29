package cn.edu.sicnu.cs.stu.zhuoyilin.sixth.ui.profile

import android.content.Intent
import android.os.Bundle
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.BuildConfig
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.MainActivity
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.base.BaseActivity
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.databinding.ActivityAboutBinding

/**
 * 关于我们：应用简介、主要功能与项目信息。
 */
class AboutActivity : BaseActivity() {

    private lateinit var binding: ActivityAboutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvVersion.text = "v${BuildConfig.VERSION_NAME}"
        binding.tvBack.setOnClickListener { finish() }
        binding.btnHome.setOnClickListener {
            startActivity(
                Intent(this, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            )
        }
    }
}
