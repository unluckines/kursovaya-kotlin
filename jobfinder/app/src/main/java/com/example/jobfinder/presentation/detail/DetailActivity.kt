package com.example.jobfinder.presentation.detail

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.jobfinder.R
import com.example.jobfinder.data.Graph
import com.example.jobfinder.databinding.ActivityDetailBinding
import com.example.jobfinder.presentation.create.CreateEditActivity
import com.example.jobfinder.util.Labels
import com.example.jobfinder.util.Resource
import com.example.jobfinder.util.salaryRangeText

// детальный просмотр вакансии или резюме
class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding

    private val viewModel: DetailViewModel by viewModels {
        viewModelFactory { initializer { DetailViewModel(Graph.repository) } }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val mode = intent.getStringExtra(EXTRA_MODE) ?: CreateEditActivity.MODE_VACANCY
        val id = intent.getIntExtra(EXTRA_ID, -1)
        val isVacancy = mode == CreateEditActivity.MODE_VACANCY

        binding.vacancyBlock.isVisible = isVacancy
        binding.resumeBlock.isVisible = !isVacancy

        if (isVacancy) {
            viewModel.loadVacancy(id)
            viewModel.vacancyState.observe(this) { state ->
                binding.progressBar.isVisible = state is Resource.Loading
                when (state) {
                    is Resource.Error -> {
                        binding.errorText.isVisible = true
                        binding.errorText.text = state.message
                    }
                    is Resource.Success -> {
                        binding.errorText.isVisible = false
                        showVacancy(state.data)
                    }
                    else -> Unit
                }
            }
        } else {
            viewModel.loadResume(id)
            viewModel.resumeState.observe(this) { state ->
                binding.progressBar.isVisible = state is Resource.Loading
                when (state) {
                    is Resource.Error -> {
                        binding.errorText.isVisible = true
                        binding.errorText.text = state.message
                    }
                    is Resource.Success -> {
                        binding.errorText.isVisible = false
                        showResume(state.data)
                    }
                    else -> Unit
                }
            }
        }
    }

    private fun showVacancy(vacancy: com.example.jobfinder.data.remote.dto.VacancyDto) {
        val b = binding
        b.vacTitle.text = vacancy.title
        b.vacAuthor.text = getString(R.string.author_prefix, vacancy.authorName)
        b.vacSubtitle.text = buildString {
            append(vacancy.company)
            if (vacancy.city.isNotBlank()) append(" • ").append(vacancy.city)
        }
        b.vacSalary.text = salaryRangeText(vacancy.salaryMin, vacancy.salaryMax)
            .ifEmpty { getString(R.string.empty_salary) }
        b.vacChips.text = buildString {
            append(Labels.experienceLabel(vacancy.experience))
            append(" • ").append(Labels.scheduleLabel(vacancy.schedule))
        }
        b.vacDescription.text = vacancy.description.ifBlank {
            getString(R.string.not_specified)
        }
        showStatus(b.statusBadge, vacancy.status, vacancy.authorName == Graph.session.login)
    }

    private fun showResume(resume: com.example.jobfinder.data.remote.dto.ResumeDto) {
        val b = binding
        b.resTitle.text = resume.title
        b.resAuthor.text = getString(R.string.author_resume_prefix, resume.authorName)
        b.resName.text = resume.fullName
        b.resSubtitle.text = buildString {
            if (resume.city.isNotBlank()) append(resume.city).append(" • ")
            append("Опыт: ").append(resume.experienceYears).append(" лет")
        }
        b.resSalary.text = salaryRangeText(resume.salaryDesired, null)
            .ifEmpty { getString(R.string.empty_salary) }
        showIf(b.resSkillsBlock, resume.skills.isNotBlank())
        b.resSkills.text = resume.skills
        showIf(b.resAboutBlock, resume.about.isNotBlank())
        b.resAbout.text = resume.about
        showIf(b.resDescriptionBlock, resume.description.isNotBlank())
        b.resDescription.text = resume.description
        showStatus(b.statusBadge, resume.status, resume.authorName == Graph.session.login)
    }

    private fun showStatus(badge: View, status: String, visible: Boolean) {
        badge.isVisible = visible
        if (!visible) return
        val published = status == "PUBLISHED"
        val text = if (published) R.string.published else R.string.draft
        (badge as android.widget.TextView).setText(text)
        badge.setBackgroundResource(
            if (published) R.drawable.bg_badge_published else R.drawable.bg_badge_draft
        )
    }

    private fun showIf(view: View, visible: Boolean) {
        view.isVisible = visible
    }

    companion object {
        const val EXTRA_MODE = "extra_mode"
        const val EXTRA_ID = "extra_id"
    }
}
