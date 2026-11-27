package com.example.jobfinder.presentation.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.jobfinder.R
import com.example.jobfinder.data.Graph
import com.example.jobfinder.databinding.ActivityRegisterBinding
import com.example.jobfinder.presentation.board.MainActivity
import com.example.jobfinder.util.Resource
import com.example.jobfinder.util.hideKeyboard

// экран регистрации: логин и пароль, уникальность логина проверяет сервер
class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    private val viewModel: RegisterViewModel by viewModels {
        viewModelFactory {
            initializer { RegisterViewModel(Graph.repository, Graph.session) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.registerButton.setOnClickListener {
            val username = binding.usernameInput.text?.toString()?.trim().orEmpty()
            val password = binding.passwordInput.text?.toString().orEmpty()
            var valid = true
            if (username.length < 3) {
                binding.usernameLayout.error = getString(R.string.username_short_error)
                valid = false
            } else {
                binding.usernameLayout.error = null
            }
            if (password.length < 5) {
                binding.passwordLayout.error = getString(R.string.password_short_error)
                valid = false
            } else {
                binding.passwordLayout.error = null
            }
            if (valid) {
                hideKeyboard(this, binding.root)
                viewModel.register(username, password)
            }
        }
        binding.loginLink.setOnClickListener { finish() }

        viewModel.state.observe(this) { state ->
            binding.progressBar.isVisible = state is Resource.Loading
            binding.registerButton.isEnabled = state !is Resource.Loading
            binding.loginLink.isEnabled = state !is Resource.Loading
            binding.errorText.isVisible = state is Resource.Error
            when (state) {
                is Resource.Error -> binding.errorText.text = state.message
                is Resource.Success -> {
                    startActivity(
                        Intent(this, MainActivity::class.java)
                            .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    )
                    finish()
                }
                else -> Unit
            }
        }
    }
}
