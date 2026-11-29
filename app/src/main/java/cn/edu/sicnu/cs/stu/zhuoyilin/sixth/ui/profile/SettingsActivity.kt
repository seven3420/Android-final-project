package cn.edu.sicnu.cs.stu.zhuoyilin.sixth.ui.profile

import android.content.Intent
import android.os.Bundle
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.BuildConfig
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.MainActivity
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.base.BaseActivity
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.databinding.ActivitySettingsBinding
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.util.ToastUtil
import com.bumptech.glide.Glide

/**
 * 设置页：开场提醒开关、清除缓存、版本与服务端地址。
 */
class SettingsActivity : BaseActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private val prefs by lazy { getSharedPreferences(PREFS_NAME, MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvBack.setOnClickListener { finish() }
        binding.btnHome.setOnClickListener {
            startActivity(
                Intent(this, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            )
        }
        binding.tvVersion.text = "v${BuildConfig.VERSION_NAME}"
        binding.tvApiOrigin.text = BuildConfig.API_ORIGIN

        binding.switchReminder.isChecked = prefs.getBoolean(KEY_REMINDER, true)
        binding.switchReminder.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean(KEY_REMINDER, checked).apply()
        }

        binding.rowClearCache.setOnClickListener {
            Glide.get(this).clearMemory()
            Thread { Glide.get(applicationContext).clearDiskCache() }.start()
            ToastUtil.showShort(this, "图片缓存已清除")
        }
    }

    companion object {
        private const val PREFS_NAME = "app_settings"
        private const val KEY_REMINDER = "show_reminder"
    }
}
