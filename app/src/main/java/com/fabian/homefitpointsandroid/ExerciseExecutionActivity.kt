package com.fabian.homefitpointsandroid

import android.os.Build
import android.os.Bundle
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.bumptech.glide.Glide
import com.fabian.homefitpointsandroid.models.Exercise

class ExerciseExecutionActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_EXERCISES = "extra_exercises"
        const val EXTRA_ROUTINE_NAME = "extra_routine_name"
    }

    private lateinit var progressBar: ProgressBar
    private lateinit var ivExercise: ImageView
    private lateinit var tvName: TextView
    private lateinit var tvDesc: TextView
    private lateinit var tvReps: TextView
    private lateinit var btnNext: AppCompatButton

    private var exercises: List<Exercise> = emptyList()
    private var currentIndex = 0
    private var routineName: String = ""

    private var totalPoints = 0

    private val startRestLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            currentIndex++
            loadExercise()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_exercise_execution)

        routineName = intent.getStringExtra(EXTRA_ROUTINE_NAME) ?: ""

        exercises = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableArrayListExtra(EXTRA_EXERCISES, Exercise::class.java) ?: emptyList()
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableArrayListExtra(EXTRA_EXERCISES) ?: emptyList()
        }

        setupUI()
        loadExercise()
    }

    private fun setupUI() {
        progressBar = findViewById(R.id.progressBar)
        ivExercise = findViewById(R.id.ivExercise)
        tvName = findViewById(R.id.tvExerciseName)
        tvDesc = findViewById(R.id.tvExerciseDesc)
        tvReps = findViewById(R.id.tvReps)
        btnNext = findViewById(R.id.btnNext)

        btnNext.setOnClickListener {
            nextTapped()
        }
    }

    private fun loadExercise() {
        if (currentIndex < 0 || currentIndex >= exercises.size) return

        val exercise = exercises[currentIndex]

        if (exercise.nameRes != 0) {
            tvName.text = getString(exercise.nameRes)
        } else {
            tvName.text = getString(R.string.unknown_exercise)
        }

        if (exercise.descRes != 0) {
            tvDesc.text = getString(exercise.descRes)
        } else {
            tvDesc.text = getString(R.string.no_description)
        }

        tvReps.text = exercise.durationOrReps

        if (!exercise.imageUrl.isNullOrEmpty()) {

            val circularProgressDrawable = androidx.swiperefreshlayout.widget.CircularProgressDrawable(this)
            circularProgressDrawable.strokeWidth = 5f
            circularProgressDrawable.centerRadius = 30f
            circularProgressDrawable.setColorSchemeColors(getColor(R.color.primary_orange))
            circularProgressDrawable.start()

            Glide.with(this)
                .load(exercise.imageUrl)
                .fitCenter()
                .placeholder(circularProgressDrawable)
                .error(R.drawable.ic_launcher_background)
                .into(ivExercise)
        } else {
            ivExercise.setImageResource(R.drawable.ic_launcher_background)
        }

        val progress = (((currentIndex + 1).toFloat() / exercises.size.toFloat()) * 100).toInt()
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            progressBar.setProgress(progress, true)
        } else {
            progressBar.progress = progress
        }
    }

    private fun nextTapped() {
        if (currentIndex < exercises.size) {
            totalPoints += exercises[currentIndex].points
        }

        if (currentIndex < exercises.size - 1) {
            val intent = android.content.Intent(this, RestScreenActivity::class.java)
            startRestLauncher.launch(intent)

        } else {
            val intent = android.content.Intent(this, WorkoutCompletedActivity::class.java)

            intent.putExtra(WorkoutCompletedActivity.EXTRA_POINTS, totalPoints)

            intent.putExtra(WorkoutCompletedActivity.EXTRA_ROUTINE_NAME, routineName)

            startActivity(intent)
            finish()
        }
    }
}