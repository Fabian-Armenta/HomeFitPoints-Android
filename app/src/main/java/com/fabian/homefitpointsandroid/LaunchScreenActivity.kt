package com.fabian.homefitpointsandroid

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class LaunchScreenActivity : AppCompatActivity(){
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_launch_screen)
        lifecycleScope.launch {
            delay(2000)
            val intent = Intent(this@LaunchScreenActivity, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}