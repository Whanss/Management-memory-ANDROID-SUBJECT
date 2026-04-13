package com.ikhwan.belajarapi

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.ikhwan.belajarapi.resourcemanagement.MainActivity
import com.ikhwan.belajarapi.model.User
import com.ikhwan.belajarapi.servicebuilder.auth.LoginViewModel
import com.ikhwan.belajarapi.servicebuilder.auth.SessionManager

class LoginActivity : AppCompatActivity() {

    private lateinit var viewModel: LoginViewModel
    private lateinit var sessionManager: SessionManager
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var loader: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(this)

        if (sessionManager.isLoggedIn()) {
            navigateToMain()
        }

        setContentView(R.layout.activity_login)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        loader = findViewById(R.id.loader)

        viewModel = ViewModelProvider(this)[LoginViewModel::class.java]

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val pass = etPassword.text.toString().trim()

            when {
                email.isEmpty() || pass.isEmpty() -> {
                    Toast.makeText(this, "Harap isi semua kolom", Toast.LENGTH_SHORT).show()
                }
                !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                    Toast.makeText(this, "Format email tidak valid", Toast.LENGTH_SHORT).show()
                }
                else -> {
                    viewModel.performLogin(email, pass)
                }
            }
        }

        observeData()
    }

    private fun observeData() {
        viewModel.loginResponse.observe(this) { res ->
            res?.let {
                if (it.status == "success" && it.data != null) {
                    val user = User(
                        id = it.data.user.id,
                        name = it.data.user.name,
                        email = it.data.user.email
                    )
                    sessionManager.saveSession(user, it.data.token)
                    Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
                    navigateToMain()
                } else {
                    Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        viewModel.error.observe(this) { errMsg ->
            if (!errMsg.isNullOrEmpty()) {
                Toast.makeText(this, errMsg, Toast.LENGTH_LONG).show()
            }
        }

        viewModel.isLoading.observe(this) { show ->
            loader.visibility = if (show) View.VISIBLE else View.GONE
            btnLogin.isEnabled = !show
        }
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}
