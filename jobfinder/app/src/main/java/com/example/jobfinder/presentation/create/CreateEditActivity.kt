package com.example.jobfinder.presentation.create

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.jobfinder.R
import com.example.jobfinder.data.Graph
import com.example.jobfinder.data.remote.dto.ResumeRequestDto
import com.example.jobfinder.data.remote.dto.VacancyRequestDto
import com.example.jobfinder.databinding.ActivityCreateEditBinding
import com.example.jobfinder.util.Labels
import com.example.jobfinder.util.Resource
import com.example.jobfinder.util.hideKeyboard

// экран создания и редактирования вакансии или резюме
class CreateEditActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateEditBinding

    private val viewModel: CreateEditViewModel by viewModels {
        viewModelFactory { initializer { CreateEditViewModel(Graph.repository) } }
    }

    private lateinit var mode: String
    private var editId: Int = -1
    private var isEdit: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateEditBinding.inflate(layoutInflater)
        setContentView(binding.root)

        mode = intent.getStringExtra(EXTRA_MODE) ?: MODE_VACANCY
        editId = intent.getIntExtra(EXTRA_ID, -1)
        isEdit = editId != -1
        val isVacancy = mode == MODE_VACANCY

        // заголовок и состав формы зависят от режима
        binding.formTitle.setText(
            when {
                isEdit && isVacancy -> R.string.edit_vacancy_title
                isEdit -> R.string.edit_resume_title
                isVacancy -> R.string.create_vacancy_title
                else -> R.string.create_resume_title
            }
        )
        binding.vacancyForm.isVisible = isVacancy
        binding.resumeForm.isVisible = !isVacancy
        binding.btnSaveDraft.isVisible = !isEdit
        binding.btnPublish.isVisible = !isEdit
        binding.btnSave.isVisible = isEdit
        binding.btnToggleStatus.isVisible = isEdit

        setupDropdowns()

        binding.btnSaveDraft.setOnClickListener {
            save(status = "DRAFT", draftMessage = true)
        }
        binding.btnPublish.setOnClickListener {
            save(status = "PUBLISHED", draftMessage = false)
        }
        binding.btnSave.setOnClickListener {
            save(status = viewModel.loadedStatus, draftMessage = false)
        }
        binding.btnToggleStatus.setOnClickListener {
            val newStatus = if (viewModel.loadedStatus == "PUBLISHED") "DRAFT" else "PUBLISHED"
            save(status = newStatus, draftMessage = newStatus == "DRAFT")
        }

        if (isEdit) {
            if (isVacancy) viewModel.loadVacancy(editId) else viewModel.loadResume(editId)
            observeEditLoading(isVacancy)
        }
        observeSaveState()

        updateToggleButtonText()
    }

    private fun setupDropdowns() {
        binding.actExperience.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_list_item_1,
                Labels.EXPERIENCE.map { it.second })
        )
        binding.actSchedule.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_list_item_1,
                Labels.SCHEDULE.map { it.second })
        )
        binding.actExperience.setText(Labels.EXPERIENCE.first().second, false)
        binding.actSchedule.setText(Labels.SCHEDULE.first().second, false)
    }

    private fun observeEditLoading(isVacancy: Boolean) {
        val observer = { resource: Resource<*>? ->
            binding.progressBar.isVisible = resource is Resource.Loading
            when (resource) {
                is Resource.Error -> {
                    binding.errorText.isVisible = true
                    binding.errorText.text = resource.message
                    viewModel.consumeLoaded()
                }
                is Resource.Success -> {
                    binding.errorText.isVisible = false
                    if (isVacancy) {
                        val v = resource.data as com.example.jobfinder.data.remote.dto.VacancyDto
                        binding.inJobTitle.setText(v.title)
                        binding.inCompany.setText(v.company)
                        binding.inVacCity.setText(v.city)
                        binding.inSalaryMin.setText(v.salaryMin?.toString().orEmpty())
                        binding.inSalaryMax.setText(v.salaryMax?.toString().orEmpty())
                        binding.actExperience.setText(Labels.experienceLabel(v.experience), false)
                        binding.actSchedule.setText(Labels.scheduleLabel(v.schedule), false)
                        binding.inDescription.setText(v.description)
                    } else {
                        val r = resource.data as com.example.jobfinder.data.remote.dto.ResumeDto
                        binding.inResumeTitle.setText(r.title)
                        binding.inFullName.setText(r.fullName)
                        binding.inResCity.setText(r.city)
                        binding.inSalaryDesired.setText(r.salaryDesired?.toString().orEmpty())
                        binding.inExperienceYears.setText(r.experienceYears.toString())
                        binding.inSkills.setText(r.skills)
                        binding.inAbout.setText(r.about)
                        binding.inResumeDescription.setText(r.description)
                    }
                    viewModel.consumeLoaded()
                    updateToggleButtonText()
                }
                else -> Unit
            }
        }
        if (isVacancy) {
            viewModel.vacancyLoaded.observe(this, observer)
        } else {
            viewModel.resumeLoaded.observe(this, observer)
        }
    }

    private fun observeSaveState() {
        viewModel.saveState.observe(this) { state ->
            binding.progressBar.isVisible = state is Resource.Loading
            binding.btnPublish.isEnabled = state !is Resource.Loading
            binding.btnSaveDraft.isEnabled = state !is Resource.Loading
            binding.btnSave.isEnabled = state !is Resource.Loading
            binding.btnToggleStatus.isEnabled = state !is Resource.Loading
            when (state) {
                is Resource.Error -> {
                    binding.errorText.isVisible = true
                    binding.errorText.text = state.message
                    viewModel.consumeSaveState()
                }
                is Resource.Success -> {
                    Toast.makeText(this, R.string.changes_saved, Toast.LENGTH_SHORT).show()
                    finish()
                }
                else -> Unit
            }
        }
    }

    private fun updateToggleButtonText() {
        if (!isEdit) return
        binding.btnToggleStatus.setText(
            if (viewModel.loadedStatus == "PUBLISHED") R.string.to_draft else R.string.publish
        )
    }

    private fun save(status: String, draftMessage: Boolean) {
        binding.errorText.isVisible = false
        hideKeyboard(this, binding.root)
        if (!validate()) return
        if (mode == MODE_VACANCY) {
            val request = VacancyRequestDto(
                title = binding.inJobTitle.text?.toString()?.trim().orEmpty(),
                company = binding.inCompany.text?.toString()?.trim().orEmpty(),
                city = binding.inVacCity.text?.toString()?.trim().orEmpty(),
                salaryMin = parseSalary(binding.inSalaryMin, binding.tilSalaryMin),
                salaryMax = parseSalary(binding.inSalaryMax, binding.tilSalaryMax),
                experience = Labels.experienceName(binding.actExperience.text?.toString().orEmpty())
                    ?: Labels.EXPERIENCE.first().first,
                schedule = Labels.scheduleName(binding.actSchedule.text?.toString().orEmpty())
                    ?: Labels.SCHEDULE.first().first,
                description = binding.inDescription.text?.toString()?.trim().orEmpty(),
                status = status
            )
            if (isEdit) viewModel.updateVacancy(editId, request)
            else viewModel.createVacancy(request)
        } else {
            val request = ResumeRequestDto(
                title = binding.inResumeTitle.text?.toString()?.trim().orEmpty(),
                fullName = binding.inFullName.text?.toString()?.trim().orEmpty(),
                city = binding.inResCity.text?.toString()?.trim().orEmpty(),
                salaryDesired = parseSalary(binding.inSalaryDesired, binding.tilSalaryDesired),
                experienceYears = binding.inExperienceYears.text?.toString()?.trim()
                    ?.takeIf { it.isNotEmpty() }?.toIntOrNull() ?: 0,
                skills = binding.inSkills.text?.toString()?.trim().orEmpty(),
                about = binding.inAbout.text?.toString()?.trim().orEmpty(),
                description = binding.inResumeDescription.text?.toString()?.trim().orEmpty(),
                status = status
            )
            if (isEdit) viewModel.updateResume(editId, request)
            else viewModel.createResume(request)
        }
        if (isEdit && status != viewModel.loadedStatus) {
            viewModel.loadedStatus = status
        }
        if (isEdit) updateToggleButtonText()
        if (!isEdit) {
            Toast.makeText(
                this,
                if (draftMessage) R.string.draft_saved else R.string.publish_done,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // проверка обязательных полей перед отправкой
    private fun validate(): Boolean {
        var valid = true
        if (mode == MODE_VACANCY) {
            valid = checkRequired(binding.inJobTitle, binding.tilJobTitle) && valid
            valid = checkRequired(binding.inCompany, binding.tilCompany) && valid
            val min = binding.inSalaryMin.text?.toString()?.trim().orEmpty()
            val max = binding.inSalaryMax.text?.toString()?.trim().orEmpty()
            if (min.isNotEmpty() && max.isNotEmpty() &&
                (min.toIntOrNull() ?: 0) > (max.toIntOrNull() ?: 0)
            ) {
                binding.tilSalaryMax.error = getString(R.string.salary_range_error)
                valid = false
            } else {
                binding.tilSalaryMax.error = null
            }
        } else {
            valid = checkRequired(binding.inResumeTitle, binding.tilResumeTitle) && valid
            valid = checkRequired(binding.inFullName, binding.tilFullName) && valid
        }
        return valid
    }

    private fun checkRequired(
        input: com.google.android.material.textfield.TextInputEditText,
        layout: com.google.android.material.textfield.TextInputLayout
    ): Boolean {
        val text = input.text?.toString()?.trim().orEmpty()
        if (text.isEmpty()) {
            layout.error = getString(R.string.required_field)
            return false
        }
        layout.error = null
        return true
    }

    private fun parseSalary(
        input: com.google.android.material.textfield.TextInputEditText,
        layout: com.google.android.material.textfield.TextInputLayout
    ): Int? {
        val text = input.text?.toString()?.trim().orEmpty()
        if (text.isEmpty()) {
            layout.error = null
            return null
        }
        val value = text.toIntOrNull()
        if (value == null || value < 0 || value > 1_000_000) {
            layout.error = getString(R.string.salary_invalid)
            return null
        }
        layout.error = null
        return value
    }

    companion object {
        const val EXTRA_MODE = "extra_mode"
        const val EXTRA_ID = "extra_id"
        const val MODE_VACANCY = "vacancy"
        const val MODE_RESUME = "resume"
    }
}
