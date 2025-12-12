package com.fabian.homefitpointsandroid

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.widget.TextView
import android.widget.VideoView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class WorkoutCompletedActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_POINTS = "extra_points"
        const val EXTRA_ROUTINE_NAME = "extra_routine_name"
    }
    private lateinit var videoBackground: VideoView
    private lateinit var tvPoints: TextView
    private lateinit var btnGoHome: AppCompatButton
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_workout_completed)
        videoBackground = findViewById(R.id.videoBackground)
        tvPoints = findViewById(R.id.tvPoints)
        btnGoHome = findViewById(R.id.btnGoHome)

        val points = intent.getIntExtra(EXTRA_POINTS, 0)
        val routineName = intent.getStringExtra(EXTRA_ROUTINE_NAME) ?: "Entrenamiento"

        tvPoints.text = getString(R.string.points_earned, points)

        PointsManager.addSession(routineName, points)
        setupVideo()
        playSound()

        btnGoHome.setOnClickListener {
            goHome()
        }
    }

    private fun setupVideo() {
        try {
            val videoPath = "android.resource://" + packageName + "/" + R.raw.confeti
            val uri = Uri.parse(videoPath)
            videoBackground.setVideoURI(uri)

            videoBackground.setOnPreparedListener { mp ->
                mp.isLooping = true
                mp.setVolume(0f, 0f)

                val videoRatio = mp.videoWidth / mp.videoHeight.toFloat()
                val screenRatio = videoBackground.width / videoBackground.height.toFloat()
                val scale = videoRatio / screenRatio
                if (scale >= 1f) {
                    videoBackground.scaleX = scale
                } else {
                    videoBackground.scaleY = 1f / scale
                }
                videoBackground.start()
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun playSound() {
        try {
            mediaPlayer = MediaPlayer.create(this, R.raw.victory)
            mediaPlayer?.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun goHome() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}