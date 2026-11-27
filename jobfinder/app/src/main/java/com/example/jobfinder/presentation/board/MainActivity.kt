package com.example.jobfinder.presentation.board

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.jobfinder.R
import com.example.jobfinder.data.Graph
import com.example.jobfinder.databinding.ActivityMainBinding
import com.example.jobfinder.presentation.auth.AuthActivity
import com.example.jobfinder.presentation.create.CreateEditActivity
import com.example.jobfinder.presentation.detail.DetailActivity
import com.example.jobfinder.presentation.profile.ProfileActivity
import com.example.jobfinder.util.Labels
import com.example.jobfinder.util.Resource
import com.example.jobfinder.util.hideKeyboard
import com.google.android.material.dialog.MaterialAlertDialogBuilder

// главный экран: доска вакансий и резюме с поиском и фильтрами
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val viewModel: MainViewModel by viewModels {
        viewModelFactory { initializer { MainViewModel(Graph.repository) } }
    }

    private var resumedOnce = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!Graph.session.isAuthorized()) {
            goAuth()
            return
        }
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.nicknameText.text = Graph.session.login

        val vacanciesAdapter = VacancyBoardAdapter { item ->
            openDetail(CreateEditActivity.MODE_VACANCY, item.id)
        }
        val resumesAdapter = ResumeBoardAdapter { item ->
            openDetail(CreateEditActivity.MODE_RESUME, item.id)
        }
        binding.boardList.layoutManager = LinearLayoutManager(this)
        binding.boardList.adapter = vacanciesAdapter

        // переключатель режимов в шапке
        binding.modeToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            viewModel.setMode(
                if (checkedId == R.id.btnModeResumes) MainViewModel.Mode.RESUMES
                else MainViewModel.Mode.VACANCIES
            )
        }

        // поиск по ключевым словам
        binding.btnSearch.setOnClickListener {
            hideKeyboard(this, binding.root)
            viewModel.applySearch(binding.editSearch.text?.toString())
        }

        // фильтры по опыту и графику
        val anyLabel = getString(R.string.any_value)
        binding.experienceFilter.setAdapter(
            ArrayAdapter(
                this, android.R.layout.simple_list_item_1,
                listOf(anyLabel) + Labels.EXPERIENCE.map { it.second }
            )
        )
        binding.scheduleFilter.setAdapter(
            ArrayAdapter(
                this, android.R.layout.simple_list_item_1,
                listOf(anyLabel) + Labels.SCHEDULE.map { it.second }
            )
        )
        binding.experienceFilter.setText(anyLabel, false)
        binding.scheduleFilter.setText(anyLabel, false)

        binding.experienceFilter.setOnItemClickListener { _, _, _, _ ->
            applyFiltersFromUi()
        }
        binding.scheduleFilter.setOnItemClickListener { _, _, _, _ ->
            applyFiltersFromUi()
        }
        binding.btnReset.setOnClickListener {
            binding.editSearch.setText("")
            binding.experienceFilter.setText(anyLabel, false)
            binding.scheduleFilter.setText(anyLabel, false)
            binding.salaryFilter.setText("")
            viewModel.reset()
        }

        // кнопка «+» открывает форму в режиме текущей вкладки
        binding.fabAdd.setOnClickListener {
            val mode = if (viewModel.mode.value == MainViewModel.Mode.RESUMES)
                CreateEditActivity.MODE_RESUME else CreateEditActivity.MODE_VACANCY
            binding.fabAdd.contentDescription = getString(
                if (mode == CreateEditActivity.MODE_RESUME) R.string.add_resume else R.string.add_vacancy
            )
            startActivity(
                Intent(this, CreateEditActivity::class.java)
                    .putExtra(CreateEditActivity.EXTRA_MODE, mode)
            )
        }

        // переход в личный кабинет
        binding.btnProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        // выход из аккаунта с подтверждением
        binding.btnLogout.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.logout))
                .setMessage(getString(R.string.logout_confirm))
                .setPositiveButton(getString(R.string.logout)) { _, _ ->
                    Graph.session.clear()
                    goAuth()
                }
                .setNegativeButton(getString(R.string.cancel), null)
                .show()
        }

        binding.swipeRefresh.setOnRefreshListener { viewModel.load() }

        // от режима зависят фильтры и список
        viewModel.mode.observe(this) { mode ->
            val vacancies = mode == MainViewModel.Mode.VACANCIES
            binding.filtersCard.isVisible = vacancies
            binding.boardList.adapter = if (vacancies) vacanciesAdapter else resumesAdapter
        }

        viewModel.vacancyState.observe(this) { state ->
            if (viewModel.mode.value != MainViewModel.Mode.VACANCIES) return@observe
            when (state) {
                is Resource.Loading -> showLoading()
                is Resource.Error -> showError(state.message, vacanciesAdapter)
                is Resource.Success -> showSuccess(state.data, vacanciesAdapter)
            }
        }
        viewModel.resumeState.observe(this) { state ->
            if (viewModel.mode.value != MainViewModel.Mode.RESUMES) return@observe
            when (state) {
                is Resource.Loading -> showLoading()
                is Resource.Error -> showError(state.message, resumesAdapter)
                is Resource.Success -> showSuccess(state.data, resumesAdapter)
            }
        }
    }

    // перезагружаем доску при возврате на экран
    override fun onResume() {
        super.onResume()
        if (resumedOnce) viewModel.load()
        resumedOnce = true
    }

    private fun showLoading() {
        binding.swipeRefresh.isRefreshing = false
        binding.progressBar.isVisible = true
        binding.emptyText.isVisible = false
    }

    private fun showError(message: String, adapter: BoardAdapter) {
        binding.swipeRefresh.isRefreshing = false
        binding.progressBar.isVisible = false
        binding.emptyText.isVisible = true
        binding.emptyText.text = message
        adapter.submitItems(emptyList<Any>())
    }

    private fun showSuccess(list: List<*>, adapter: BoardAdapter) {
        binding.swipeRefresh.isRefreshing = false
        binding.progressBar.isVisible = false
        binding.emptyText.isVisible = list.isEmpty()
        if (list.isEmpty()) {
            binding.emptyText.text = getString(R.string.no_results)
        }
        adapter.submitItems(list)
    }

    private fun applyFiltersFromUi() {
        val anyLabel = getString(R.string.any_value)
        val experience = binding.experienceFilter.text?.toString()
            ?.takeIf { it != anyLabel }?.let { Labels.experienceName(it) }
        val schedule = binding.scheduleFilter.text?.toString()
            ?.takeIf { it != anyLabel }?.let { Labels.scheduleName(it) }
        val salary = binding.salaryFilter.text?.toString()?.trim()
            ?.takeIf { it.isNotEmpty() }?.toIntOrNull()
        viewModel.applyFilters(experience, schedule, salary)
    }

    private fun openDetail(mode: String, id: Int) {
        startActivity(
            Intent(this, DetailActivity::class.java)
                .putExtra(DetailActivity.EXTRA_MODE, mode)
                .putExtra(DetailActivity.EXTRA_ID, id)
        )
    }

    private fun goAuth() {
        startActivity(
            Intent(this, AuthActivity::class.java)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }
}