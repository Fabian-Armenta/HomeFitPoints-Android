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

class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: AppCompatButton
    private lateinit var tvGoToSignup: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvGoToSignup = findViewById(R.id.tvGoToSignup)

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val pass = etPassword.text.toString().trim()

            if (email.isEmpty()) {
                etEmail.error = getString(R.string.validate_write_email)
                etEmail.requestFocus()
                return@setOnClickListener
            }

            if (pass.isEmpty()) {
                etPassword.error = getString(R.string.validate_write_pass)
                etPassword.requestFocus()
                return@setOnClickListener
            }

            if (!isValidEmail(email)) {
                etEmail.error = getString(R.string.validate_invalid_email)
                etEmail.requestFocus()
                return@setOnClickListener
            }

            Toast.makeText(this,getString(R.string.status_connecting), Toast.LENGTH_SHORT).show()

            lifecycleScope.launch {
                val result = AuthManager.login(email, pass)

                if (result.isSuccess) {
                    finish()
                } else {
                    val exception = result.exceptionOrNull()
                    val errorMsg = AuthManager.getAuthErrorMessage(this@LoginActivity, exception)
                    Toast.makeText(this@LoginActivity, errorMsg, Toast.LENGTH_LONG).show()
                }
            }
        }

        tvGoToSignup.setOnClickListener {
            val intent = Intent(this, SignupActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}