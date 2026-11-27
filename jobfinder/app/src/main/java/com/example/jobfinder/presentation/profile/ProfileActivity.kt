package com.example.jobfinder.presentation.profile

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.jobfinder.R
import com.example.jobfinder.data.Graph
import com.example.jobfinder.databinding.ActivityProfileBinding
import com.example.jobfinder.presentation.auth.AuthActivity
import com.example.jobfinder.presentation.create.CreateEditActivity
import com.example.jobfinder.util.Resource
import com.google.android.material.dialog.MaterialAlertDialogBuilder

// личный кабинет: данные аккаунта и списки своих резюме и вакансий
class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding

    private val viewModel: ProfileViewModel by viewModels {
        viewModelFactory { initializer { ProfileViewModel(Graph.repository) } }
    }

    private lateinit var resumesAdapter: OwnedResumeAdapter
    private lateinit var vacanciesAdapter: OwnedVacancyAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.usernameText.text = Graph.session.login

        resumesAdapter = OwnedResumeAdapter(
            onEdit = { item -> openEditor(CreateEditActivity.MODE_RESUME, item.id) },
            onToggle = { item -> viewModel.toggleResume(item) },
            onDelete = { item -> confirmDelete(item.title) { viewModel.deleteResume(item.id) } }
        )
        vacanciesAdapter = OwnedVacancyAdapter(
            onEdit = { item -> openEditor(CreateEditActivity.MODE_VACANCY, item.id) },
            onToggle = { item -> viewModel.toggleVacancy(item) },
            onDelete = { item -> confirmDelete(item.title) { viewModel.deleteVacancy(item.id) } }
        )

        binding.rvResumes.layoutManager = LinearLayoutManager(this)
        binding.rvResumes.adapter = resumesAdapter
        binding.rvResumes.isNestedScrollingEnabled = false
        binding.rvVacancies.layoutManager = LinearLayoutManager(this)
        binding.rvVacancies.adapter = vacanciesAdapter
        binding.rvVacancies.isNestedScrollingEnabled = false

        binding.btnLogout.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.logout))
                .setMessage(getString(R.string.logout_confirm))
                .setPositiveButton(getString(R.string.logout)) { _, _ ->
                    Graph.session.clear()
                    startActivity(
                        Intent(this, AuthActivity::class.java)
                            .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    )
                    finish()
                }
                .setNegativeButton(getString(R.string.cancel), null)
                .show()
        }

        viewModel.resumeState.observe(this) { state ->
            when (state) {
                is Resource.Error -> {
                    binding.tvEmptyResumes.isVisible = true
                    binding.tvEmptyResumes.text = state.message
                    resumesAdapter.submit(emptyList())
                }
                is Resource.Success -> {
                    binding.tvEmptyResumes.isVisible = state.data.isEmpty()
                    if (state.data.isEmpty()) {
                        binding.tvEmptyResumes.text = getString(R.string.section_empty)
                    }
                    resumesAdapter.submit(state.data)
                }
                else -> Unit
            }
            refreshOverallLoading()
        }
        viewModel.vacancyState.observe(this) { state ->
            when (state) {
                is Resource.Error -> {
                    binding.tvEmptyVacancies.isVisible = true
                    binding.tvEmptyVacancies.text = state.message
                    vacanciesAdapter.submit(emptyList())
                }
                is Resource.Success -> {
                    binding.tvEmptyVacancies.isVisible = state.data.isEmpty()
                    if (state.data.isEmpty()) {
                        binding.tvEmptyVacancies.text = getString(R.string.section_empty)
                    }
                    vacanciesAdapter.submit(state.data)
                }
                else -> Unit
            }
            refreshOverallLoading()
        }
        viewModel.actionState.observe(this) { state ->
            when (state) {
                is Resource.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                    viewModel.consumeActionState()
                }
                else -> Unit
            }
        }
    }

    // обновляем списки при каждом возврате на экран
    override fun onResume() {
        super.onResume()
        viewModel.load()
    }

    private fun refreshOverallLoading() {
        val resumeLoading = viewModel.resumeState.value is Resource.Loading
        val vacancyLoading = viewModel.vacancyState.value is Resource.Loading
        binding.progressBar.isVisible = resumeLoading || vacancyLoading
    }

    private fun openEditor(mode: String, id: Int) {
        startActivity(
            Intent(this, CreateEditActivity::class.java)
                .putExtra(CreateEditActivity.EXTRA_MODE, mode)
                .putExtra(CreateEditActivity.EXTRA_ID, id)
        )
    }

    private fun confirmDelete(title: String, action: () -> Unit) {
        MaterialAlertDialogBuilder(this)
            .setMessage(getString(R.string.delete_confirm, title))
            .setPositiveButton(getString(R.string.delete)) { _, _ -> action() }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }
}
