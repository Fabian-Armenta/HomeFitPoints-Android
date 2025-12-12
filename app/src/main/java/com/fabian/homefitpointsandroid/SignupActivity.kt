package com.fabian.homefitpointsandroid

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class SignupActivity : AppCompatActivity() {
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnSignup: AppCompatButton
    private lateinit var tvGoToLogin: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        etEmail = findViewById(R.id.etSignupEmail)
        etPassword = findViewById(R.id.etSignupPassword)
        btnSignup = findViewById(R.id.btnSignup)
        tvGoToLogin = findViewById(R.id.tvGoToLogin)

        btnSignup.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val pass = etPassword.text.toString().trim()

            if (email.isEmpty()) {
                etEmail.error = getString(R.string.validate_required)
                etEmail.requestFocus()
                return@setOnClickListener
            }

            if (!isValidEmail(email)) {
                etEmail.error = getString(R.string.validate_invalid_email)
                etEmail.requestFocus()
                return@setOnClickListener
            }

            if (pass.isEmpty()) {
                etPassword.error = getString(R.string.validate_required)
                etPassword.requestFocus()
                return@setOnClickListener
            }

            if (pass.length < 6) {
                etPassword.error = getString(R.string.validate_pass_length)
                etPassword.requestFocus()
                return@setOnClickListener
            }

            Toast.makeText(this, getString(R.string.status_creating_account), Toast.LENGTH_SHORT).show()

            lifecycleScope.launch {
                val result = AuthManager.signup(email, pass)

                if (result.isSuccess) {
                    val intent = Intent(this@SignupActivity, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                    startActivity(intent)
                    finish()
                } else {
                    val exception = result.exceptionOrNull()
                    val errorMsg = AuthManager.getAuthErrorMessage(this@SignupActivity, exception)
                    Toast.makeText(this@SignupActivity, errorMsg, Toast.LENGTH_LONG).show()
                }
            }
        }

        tvGoToLogin.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}