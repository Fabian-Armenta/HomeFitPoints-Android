package com.fabian.homefitpointsandroid

import android.os.Bundle
import android.os.CountDownTimer
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class RestScreenActivity : AppCompatActivity() {

    private lateinit var tvTimer: TextView
    private lateinit var btnSkip: AppCompatButton
    private var timer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rest_screen)

        tvTimer = findViewById(R.id.tvTimer)
        btnSkip = findViewById(R.id.btnSkip)

        btnSkip.setOnClickListener {
            skipTapped()
        }

        startTimer()
    }

    private fun startTimer() {
        timer = object : CountDownTimer(30000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val secondsLeft = millisUntilFinished / 1000
                tvTimer.text = String.format("00:%02d", secondsLeft)
            }

            override fun onFinish() {
                skipTapped()
            }
        }.start()
    }

    private fun skipTapped() {
        timer?.cancel()
        setResult(RESULT_OK)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }
}