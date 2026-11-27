package com.example.jobfinder.presentation.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.jobfinder.data.Graph
import com.example.jobfinder.databinding.ActivityAuthBinding
import com.example.jobfinder.presentation.board.MainActivity
import com.example.jobfinder.util.Resource
import com.example.jobfinder.util.hideKeyboard

// экран входа: логин, пароль и переход на регистрацию
class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding

    private val viewModel: AuthViewModel by viewModels {
        viewModelFactory {
            initializer { AuthViewModel(Graph.repository, Graph.session) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.loginButton.setOnClickListener {
            val username = binding.usernameInput.text?.toString()?.trim().orEmpty()
            val password = binding.passwordInput.text?.toString().orEmpty()
            var valid = true
            if (username.isEmpty()) {
                binding.usernameLayout.error = getString(com.example.jobfinder.R.string.username_hint_error)
                valid = false
            } else {
                binding.usernameLayout.error = null
            }
            if (password.isEmpty()) {
                binding.passwordLayout.error = getString(com.example.jobfinder.R.string.password_hint_error)
                valid = false
            } else {
                binding.passwordLayout.error = null
            }
            if (valid) {
                hideKeyboard(this, binding.root)
                viewModel.login(username, password)
            }
        }
        binding.registerLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        viewModel.state.observe(this) { state ->
            binding.progressBar.isVisible = state is Resource.Loading
            binding.loginButton.isEnabled = state !is Resource.Loading
            binding.registerLink.isEnabled = state !is Resource.Loading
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
