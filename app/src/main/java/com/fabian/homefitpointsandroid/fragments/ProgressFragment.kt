package com.fabian.homefitpointsandroid.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.fabian.homefitpointsandroid.PointsManager
import com.fabian.homefitpointsandroid.R
import com.fabian.homefitpointsandroid.adapters.StatsAdapter

class ProgressFragment : Fragment() {

    private lateinit var scrollView: View
    private lateinit var totalLabel: TextView
    private lateinit var levelLabel: TextView
    private lateinit var nextLevelLabel: TextView
    private lateinit var levelProgress: ProgressBar
    private lateinit var rvStats: RecyclerView

    private lateinit var emptyView: View
    private lateinit var btnGoTrain: View

    private val barIds = listOf(R.id.bar1, R.id.bar2, R.id.bar3, R.id.bar4, R.id.bar5, R.id.bar6, R.id.bar7)

    private lateinit var days: Array<String>

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_progress, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        scrollView = view.findViewById(R.id.scrollView)
        emptyView = view.findViewById(R.id.emptyView)

        totalLabel = view.findViewById(R.id.tvTotalPoints)
        levelLabel = view.findViewById(R.id.tvLevelLabel)
        nextLevelLabel = view.findViewById(R.id.tvNextLevel)
        levelProgress = view.findViewById(R.id.levelProgress)
        rvStats = view.findViewById(R.id.rvStats)
        btnGoTrain = view.findViewById(R.id.btnGoTrain)
        days = resources.getStringArray(R.array.days_of_week)

        rvStats.layoutManager = LinearLayoutManager(context)

        btnGoTrain.setOnClickListener {
            val bottomNav = requireActivity().findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_navigation)
            bottomNav.selectedItemId = R.id.navigation_home
        }

        reload()
    }

    override fun onResume() {
        super.onResume()
        reload()
    }

    private fun reload() {
        val history = PointsManager.getHistory()

        if (history.isEmpty()) {
            scrollView.visibility = View.GONE
            emptyView.visibility = View.VISIBLE
        } else {
            scrollView.visibility = View.VISIBLE
            emptyView.visibility = View.GONE

            val total = PointsManager.getTotalPoints()
            totalLabel.text = "${getString(R.string.points_total)}: $total"

            val levelKey = if (PointsManager.isLevelUnlocked(100)) "level_intermediate" else "level_beginner"
            val levelName = getString(resources.getIdentifier(levelKey, "string", requireContext().packageName))

            val pointsNeeded = if (total >= 100) 250 - total else 100 - total
            val progress = if (total >= 250) 100 else (total * 100) / 250

            if (total >= 250) {
                levelLabel.text = "${getString(R.string.level_current)}: ${getString(R.string.level_advanced)}"
                nextLevelLabel.text = getString(R.string.level_max)
                levelProgress.progress = 100
            } else {
                levelLabel.text = "${getString(R.string.level_current)}: $levelName"
                nextLevelLabel.text = getString(R.string.points_missing, pointsNeeded)
                levelProgress.progress = progress
            }

            setupChart(PointsManager.getLast7DaysPoints())
            val stats = PointsManager.getRoutineCounts()
            rvStats.adapter = StatsAdapter(stats)
        }
    }

    private fun setupChart(weeklyData: List<Float>) {
        for (i in barIds.indices) {
            val barContainer = view?.findViewById<View>(barIds[i]) ?: continue
            val viewSpacer = barContainer.findViewById<View>(R.id.viewSpacer)
            val viewBar = barContainer.findViewById<View>(R.id.viewBar)
            val tvDay = barContainer.findViewById<TextView>(R.id.tvDay)

            tvDay.text = days[i]

            val percentage = weeklyData[i] / 100f

            val barParams = viewBar.layoutParams as LinearLayout.LayoutParams
            barParams.weight = percentage
            viewBar.layoutParams = barParams

            val spacerParams = viewSpacer.layoutParams as LinearLayout.LayoutParams
            spacerParams.weight = 1f - percentage
            viewSpacer.layoutParams = spacerParams
        }
    }
}