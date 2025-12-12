package com.fabian.homefitpointsandroid

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.fabian.homefitpointsandroid.network.NetworkUtils

class NoConnectionActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_no_connection)

        findViewById<Button>(R.id.btnRetry).setOnClickListener {
            if (NetworkUtils.isConnected(this)) {
                finish()
            } else {
                Toast.makeText(this, getString(R.string.error_no_internet), Toast.LENGTH_SHORT).show()
            }
        }
    }

}