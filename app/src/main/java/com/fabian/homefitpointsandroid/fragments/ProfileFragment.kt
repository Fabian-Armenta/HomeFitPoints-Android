package com.fabian.homefitpointsandroid.fragments

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import com.fabian.homefitpointsandroid.AuthManager
import com.fabian.homefitpointsandroid.LoginActivity
import com.fabian.homefitpointsandroid.PointsManager
import com.fabian.homefitpointsandroid.ProfileManager
import com.fabian.homefitpointsandroid.R
import com.google.android.material.button.MaterialButtonToggleGroup

class ProfileFragment : Fragment() {

    private lateinit var tvName: TextView
    private lateinit var tvAge: TextView
    private lateinit var tvWeight: TextView
    private lateinit var tvHeight: TextView
    private lateinit var tvLevelBadge: TextView
    private lateinit var toggleGoal: MaterialButtonToggleGroup
    private lateinit var btnEdit: View
    private lateinit var btnAccount: AppCompatButton

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Vincular Vistas
        tvName = view.findViewById(R.id.tvName)
        tvAge = view.findViewById(R.id.tvAge)
        tvWeight = view.findViewById(R.id.tvWeight)
        tvHeight = view.findViewById(R.id.tvHeight)
        tvLevelBadge = view.findViewById(R.id.tvLevelBadge)
        toggleGoal = view.findViewById(R.id.toggleGoal)
        btnEdit = view.findViewById(R.id.btnEditData)
        btnAccount = view.findViewById(R.id.btnAccount)

        loadData()
        updateLevelDisplay()
        updateAuthButton()

        btnEdit.setOnClickListener { showEditDialog() }

        toggleGoal.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                val index = when (checkedId) {
                    R.id.btnGoalWeight -> 0
                    R.id.btnGoalMuscle -> 1
                    R.id.btnGoalEndurance -> 2
                    else -> 0
                }
                ProfileManager.updateGoal(index)
            }
        }

        btnAccount.setOnClickListener {
            handleAuthAction()
        }
    }

    override fun onResume() {
        super.onResume()
        loadData()
        updateLevelDisplay()
        updateAuthButton()
    }

    private fun loadData() {
        val profile = ProfileManager.getProfile()

        if (AuthManager.isUserLoggedIn && AuthManager.currentUserEmail != null) {
            tvName.text = AuthManager.currentUserEmail
        } else {
            tvName.text = profile.name
        }

        tvAge.text = "${getString(R.string.profile_age)}: ${profile.age}"
        tvWeight.text = "${getString(R.string.profile_weight)}: ${profile.weight} kg"
        tvHeight.text = "${getString(R.string.profile_height)}: ${profile.height} cm"

        val btnId = when(profile.goalIndex) {
            0 -> R.id.btnGoalWeight
            1 -> R.id.btnGoalMuscle
            2 -> R.id.btnGoalEndurance
            else -> R.id.btnGoalWeight
        }
        if (toggleGoal.checkedButtonId != btnId) {
            toggleGoal.check(btnId)
        }
    }

    private fun updateLevelDisplay() {
        val points = PointsManager.getTotalPoints()
        var levelName = getString(R.string.level_beginner)

        if (points >= 250) levelName = getString(R.string.level_advanced)
        else if (points >= 100) levelName = getString(R.string.level_intermediate)

        tvLevelBadge.text = "  $levelName  "
    }

    private fun updateAuthButton() {
        if (AuthManager.isUserLoggedIn) {
            btnAccount.text = getString(R.string.logout_btn)
            btnAccount.setBackgroundResource(R.drawable.bg_button_black)
            btnAccount.background.setTint(Color.RED)
        } else {
            btnAccount.text = getString(R.string.profile_login)
            btnAccount.setBackgroundResource(R.drawable.bg_button_black)
            btnAccount.background.setTint(Color.BLACK)
        }
    }

    private fun handleAuthAction() {
        if (AuthManager.isUserLoggedIn) {
            AuthManager.logout()
            updateAuthButton()
            loadData()
        } else {
            val intent = Intent(requireContext(), LoginActivity::class.java)
            startActivity(intent)
        }
    }

    private fun showEditDialog() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle(getString(R.string.profile_edit_title))

        val layout = LinearLayout(requireContext())
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 40, 50, 10)

        val profile = ProfileManager.getProfile()

        val inputName = EditText(requireContext())
        inputName.hint = getString(R.string.profile_name_ph)
        inputName.setText(profile.name)
        layout.addView(inputName)

        val inputAge = EditText(requireContext())
        inputAge.hint = getString(R.string.profile_age)
        inputAge.inputType = android.text.InputType.TYPE_CLASS_NUMBER
        inputAge.setText(if(profile.age == "--") "" else profile.age)
        layout.addView(inputAge)

        val inputWeight = EditText(requireContext())
        inputWeight.hint = getString(R.string.profile_ph_weight)
        inputWeight.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        inputWeight.setText(if(profile.weight == "--") "" else profile.weight)
        layout.addView(inputWeight)

        val inputHeight = EditText(requireContext())
        inputHeight.hint = getString(R.string.profile_ph_height)
        inputHeight.inputType = android.text.InputType.TYPE_CLASS_NUMBER
        inputHeight.setText(if(profile.height == "--") "" else profile.height)
        layout.addView(inputHeight)

        builder.setView(layout)

        builder.setPositiveButton(getString(R.string.save)) { _, _ ->
            val newName = inputName.text.toString().ifEmpty { "Invitado" }
            val newAge = inputAge.text.toString().ifEmpty { "--" }
            val newWeight = inputWeight.text.toString().ifEmpty { "--" }
            val newHeight = inputHeight.text.toString().ifEmpty { "--" }

            ProfileManager.updateData(newName, newAge, newWeight, newHeight)
            loadData()
        }
        builder.setNegativeButton(getString(R.string.cancel)) { d, _ -> d.dismiss() }
        builder.show()
    }
}