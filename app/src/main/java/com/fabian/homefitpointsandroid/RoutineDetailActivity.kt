package com.fabian.homefitpointsandroid
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.swiperefreshlayout.widget.CircularProgressDrawable
import com.bumptech.glide.Glide
import com.fabian.homefitpointsandroid.models.Routine
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class RoutineDetailActivity : AppCompatActivity() {


    companion object {
        const val EXTRA_ROUTINE = "extra_routine"
    }

    private var currentRoutine: Routine? = null
    private lateinit var tvTitle: TextView
    private lateinit var tvDesc: TextView
    private lateinit var tvExercisesList: TextView
    private lateinit var btnStart: AppCompatButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_routine_detail)

        setupUI()
        setupData()
    }

    private fun setupUI() {
        tvTitle = findViewById(R.id.tvDetailTitle)
        tvDesc = findViewById(R.id.tvDetailDesc)
        tvExercisesList = findViewById(R.id.tvExercisesList)
        btnStart = findViewById(R.id.btnStartRoutine)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = ""

        btnStart.setOnClickListener {

            if (!com.fabian.homefitpointsandroid.network.NetworkUtils.isConnected(this)) {
                val intent = android.content.Intent(this, NoConnectionActivity::class.java)
                startActivity(intent)
                return@setOnClickListener
            }

            if (com.fabian.homefitpointsandroid.network.NetworkUtils.isCellular(this)) {
                    MaterialAlertDialogBuilder(this)
                    .setTitle(getString(R.string.error_title))
                    .setMessage(getString(R.string.warning_images_download))
                    .setPositiveButton(getString(R.string.continue_button)) { _, _ ->
                        launchExecutionScreen()
                    }
                    .setNegativeButton(getString(R.string.cancel)) { dialog, _ ->
                        dialog.dismiss()
                    }
                    .show()
            } else {
                launchExecutionScreen()
            }
        }
    }

    private fun setupData() {
        val routine = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(EXTRA_ROUTINE, Routine::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(EXTRA_ROUTINE)
        }

        if (routine != null) {
            this.currentRoutine = routine

            if (routine.titleRes != 0) tvTitle.text = getString(routine.titleRes)
            if (routine.descRes != 0) tvDesc.text = getString(routine.descRes)

            if (routine.exercises.isNotEmpty()) {
                val listText = routine.exercises.joinToString(separator = "\n") { exercise ->
                    val name = if (exercise.nameRes != 0) getString(exercise.nameRes) else "Ejercicio"
                    "• $name"
                }
                tvExercisesList.text = listText
            } else {
                tvExercisesList.text = getString(R.string.status_connecting)
            }

            val firstExerciseImage = routine.exercises.firstOrNull()?.imageUrl

            if (!firstExerciseImage.isNullOrEmpty()) {

                val circularProgressDrawable = CircularProgressDrawable(this)
                circularProgressDrawable.strokeWidth = 5f
                circularProgressDrawable.centerRadius = 30f
                circularProgressDrawable.setColorSchemeColors(getColor(R.color.primary_orange))
                circularProgressDrawable.start()

                val ivHeader = findViewById<android.widget.ImageView>(R.id.ivDetailImage)

                Glide.with(this)
                    .load(firstExerciseImage)
                    .placeholder(circularProgressDrawable)
                    .error(android.R.color.darker_gray)
                    .centerCrop()
                    .into(ivHeader)
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    private fun launchExecutionScreen() {
        currentRoutine?.let { routine ->
            if (routine.exercises.isNotEmpty()) {
                val intent = android.content.Intent(this, ExerciseExecutionActivity::class.java)
                intent.putParcelableArrayListExtra(ExerciseExecutionActivity.EXTRA_EXERCISES, ArrayList(routine.exercises))
                intent.putExtra(ExerciseExecutionActivity.EXTRA_ROUTINE_NAME, getString(routine.titleRes))
                startActivity(intent)
            } else {
                android.widget.Toast.makeText(this, getString(R.string.msg_no_exercises), android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }
}