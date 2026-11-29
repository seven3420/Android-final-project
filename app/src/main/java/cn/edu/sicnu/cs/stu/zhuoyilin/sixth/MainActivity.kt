package cn.edu.sicnu.cs.stu.zhuoyilin.sixth

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.common.auth.AuthManager
import cn.edu.sicnu.cs.stu.zhuoyilin.sixth.ui.movie.MovieListFragment
import com.edu.sicnu.cs.stu.niuwenya.studentc.order.OrderListActivity
import com.edu.sicnu.cs.stu.niuwenya.studentc.user.ProfileActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {
    private val homeFragment = MovieListFragment()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val bottomNV = findViewById<BottomNavigationView>(R.id.bottomNV)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.frameLayout, homeFragment)
                .commit()
        }

        bottomNV.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.home -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.frameLayout, homeFragment).commit()
                    true
                }
                R.id.orders -> {
                    startActivity(Intent(this, OrderListActivity::class.java))
                    false
                }
                R.id.profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    false
                }
                R.id.logout -> {
                    showLogoutDialog()
                    false
                }
                else -> false
            }
        }
    }

    private fun showLogoutDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle("退出登录")
            .setMessage("确定要退出当前账号吗？")
            .setNegativeButton("取消", null)
            .setPositiveButton("退出") { _, _ ->
                com.edu.sicnu.cs.stu.niuwenya.studentc.user.UserSession.logout(this)
                AuthManager.logout()
            }
            .show()
    }
}
