package com.example.jobfinder.presentation.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jobfinder.data.JobRepository
import com.example.jobfinder.data.remote.dto.ResumeDto
import com.example.jobfinder.data.remote.dto.ResumeRequestDto
import com.example.jobfinder.data.remote.dto.VacancyDto
import com.example.jobfinder.data.remote.dto.VacancyRequestDto
import com.example.jobfinder.data.remote.userMessage
import com.example.jobfinder.util.Resource
import kotlinx.coroutines.launch

// состояние личного кабинета: списки, удаление, смена статуса
class ProfileViewModel(private val repository: JobRepository) : ViewModel() {

    private val _resumeState = MutableLiveData<Resource<List<ResumeDto>>>(Resource.Loading)
    val resumeState: LiveData<Resource<List<ResumeDto>>> = _resumeState

    private val _vacancyState = MutableLiveData<Resource<List<VacancyDto>>>(Resource.Loading)
    val vacancyState: LiveData<Resource<List<VacancyDto>>> = _vacancyState

    // результат действия над записью (для сообщения на экране)
    private val _actionState = MutableLiveData<Resource<Unit>?>(null)
    val actionState: LiveData<Resource<Unit>?> = _actionState

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _vacancyState.value = Resource.Loading
            repository.myVacancies().fold(
                onSuccess = { list -> _vacancyState.value = Resource.Success(list) },
                onFailure = { error -> _vacancyState.value = Resource.Error(error.userMessage()) }
            )
        }
        viewModelScope.launch {
            _resumeState.value = Resource.Loading
            repository.myResumes().fold(
                onSuccess = { list -> _resumeState.value = Resource.Success(list) },
                onFailure = { error -> _resumeState.value = Resource.Error(error.userMessage()) }
            )
        }
    }

    fun deleteVacancy(id: Int) {
        if (_actionState.value is Resource.Loading) return
        _actionState.value = Resource.Loading
        viewModelScope.launch {
            repository.deleteVacancy(id).fold(
                onSuccess = {
                    _actionState.value = Resource.Success(Unit)
                    load()
                },
                onFailure = { error -> _actionState.value = Resource.Error(error.userMessage()) }
            )
        }
    }

    fun deleteResume(id: Int) {
        if (_actionState.value is Resource.Loading) return
        _actionState.value = Resource.Loading
        viewModelScope.launch {
            repository.deleteResume(id).fold(
                onSuccess = {
                    _actionState.value = Resource.Success(Unit)
                    load()
                },
                onFailure = { error -> _actionState.value = Resource.Error(error.userMessage()) }
            )
        }
    }

    // смена статуса вакансии: опубликовать или в черновик
    fun toggleVacancy(vacancy: VacancyDto) {
        if (_actionState.value is Resource.Loading) return
        val newStatus = if (vacancy.status == "PUBLISHED") "DRAFT" else "PUBLISHED"
        _actionState.value = Resource.Loading
        viewModelScope.launch {
            repository.updateVacancy(vacancy.id, vacancy.toRequest(newStatus)).fold(
                onSuccess = {
                    _actionState.value = Resource.Success(Unit)
                    load()
                },
                onFailure = { error -> _actionState.value = Resource.Error(error.userMessage()) }
            )
        }
    }

    // смена статуса резюме
    fun toggleResume(resume: ResumeDto) {
        if (_actionState.value is Resource.Loading) return
        val newStatus = if (resume.status == "PUBLISHED") "DRAFT" else "PUBLISHED"
        _actionState.value = Resource.Loading
        viewModelScope.launch {
            repository.updateResume(resume.id, resume.toRequest(newStatus)).fold(
                onSuccess = {
                    _actionState.value = Resource.Success(Unit)
                    load()
                },
                onFailure = { error -> _actionState.value = Resource.Error(error.userMessage()) }
            )
        }
    }

    fun consumeActionState() {
        if (_actionState.value is Resource.Error) _actionState.value = null
    }
}

// вакансия -> запрос на обновление с новым статусом
private fun VacancyDto.toRequest(status: String) = VacancyRequestDto(
    title = title,
    company = company,
    city = city,
    salaryMin = salaryMin,
    salaryMax = salaryMax,
    experience = experience,
    schedule = schedule,
    description = description,
    status = status
)

// резюме -> запрос на обновление с новым статусом
private fun ResumeDto.toRequest(status: String) = ResumeRequestDto(
    title = title,
    fullName = fullName,
    city = city,
    salaryDesired = salaryDesired,
    experienceYears = experienceYears,
    skills = skills,
    about = about,
    status = status
)
