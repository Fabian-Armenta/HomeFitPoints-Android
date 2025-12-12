package com.fabian.homefitpointsandroid.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.fabian.homefitpointsandroid.NoConnectionActivity
import com.fabian.homefitpointsandroid.PointsManager
import com.fabian.homefitpointsandroid.R
import com.fabian.homefitpointsandroid.RoutineDetailActivity
import com.fabian.homefitpointsandroid.adapters.RoutineAdapter
import com.fabian.homefitpointsandroid.getResourceId
import com.fabian.homefitpointsandroid.models.Exercise
import com.fabian.homefitpointsandroid.models.FitnessResponse
import com.fabian.homefitpointsandroid.models.HomeItem
import com.fabian.homefitpointsandroid.models.Routine
import com.fabian.homefitpointsandroid.network.NetworkUtils
import com.fabian.homefitpointsandroid.network.RetrofitClient
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private lateinit var rvRoutines: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvRoutines = view.findViewById(R.id.rvRoutines)
        rvRoutines.layoutManager = LinearLayoutManager(context)

        fetchFitnessData()
    }

    override fun onResume() {
        super.onResume()
        fetchFitnessData()
    }

    private fun fetchFitnessData() {
        val context = requireContext()

        if (!NetworkUtils.isConnected(context)) {
            val intent = android.content.Intent(context, NoConnectionActivity::class.java)
            startActivity(intent)
            return
        } else {
            performNetworkRequest()
        }
    }

    private fun performNetworkRequest() {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getFitnessData()
                val items = mapResponseToUI(response)
                rvRoutines.adapter = RoutineAdapter(items) { routine ->
                    handleRoutineClick(routine)
                }
            } catch (e: Exception) {
                Log.e("API", "Error", e)
            }
        }
    }

    private fun mapResponseToUI(response: FitnessResponse): List<HomeItem> {
        val uiItems = mutableListOf<HomeItem>()
        val context = requireContext()

        for (levelDto in response.levels) {

            val headerResId = context.getResourceId(levelDto.levelNameKey)
            if (headerResId != 0) {
                uiItems.add(HomeItem.Header(headerResId))
            }

            val requiredPts = getRequiredPointsForLevel(levelDto.levelNameKey)
            val isLevelLocked = !PointsManager.isLevelUnlocked(requiredPts)

            for (routineDto in levelDto.routines) {

                val routineExercises = routineDto.exerciseIds.mapNotNull { id ->
                    response.exercises.find { it.id == id }?.let { dto ->
                        Exercise(
                            id = dto.id,
                            nameRes = context.getResourceId(dto.nameKey),
                            descRes = context.getResourceId(dto.descriptionKey),
                            durationOrReps = "${dto.value} ${dto.unit}",
                            imageUrl = dto.imageUrl,
                            points = dto.points

                        )
                    }
                }

                val routine = Routine(
                    id = routineDto.id.hashCode(),
                    titleRes = context.getResourceId(routineDto.nameKey),
                    descRes = context.getResourceId(routineDto.descriptionKey),
                    durationMinutes = routineDto.durationMinutes,
                    isLocked = isLevelLocked,
                    requiredPts = requiredPts,
                    exercises = routineExercises
                )

                uiItems.add(HomeItem.RoutineItem(routine))
            }
        }
        return uiItems
    }

    private fun handleRoutineClick(routine: Routine) {
        if (routine.isLocked) {
            showLockedAlert(routine.requiredPts)
        } else {
            val intent = android.content.Intent(requireContext(), RoutineDetailActivity::class.java)
            intent.putExtra(RoutineDetailActivity.EXTRA_ROUTINE, routine)
            startActivity(intent)
        }
    }

    private fun showLockedAlert(requiredPoints: Int) {
        val message = getString(R.string.status_locked, requiredPoints)
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.error_title))
            .setMessage("Esta rutina está bloqueada.\n$message")
            .setPositiveButton(getString(R.string.ok)) { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun getRequiredPointsForLevel(levelKey: String): Int {
        return when (levelKey) {
            "level_beginner" -> 0
            "level_intermediate" -> 100
            "level_advanced" -> 250
            else -> 0
        }
    }
}