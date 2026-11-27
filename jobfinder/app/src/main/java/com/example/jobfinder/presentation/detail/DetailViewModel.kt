package com.example.jobfinder.presentation.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jobfinder.data.JobRepository
import com.example.jobfinder.data.remote.dto.ResumeDto
import com.example.jobfinder.data.remote.dto.VacancyDto
import com.example.jobfinder.data.remote.userMessage
import com.example.jobfinder.util.Resource
import kotlinx.coroutines.launch

// состояние экрана просмотра объявления
class DetailViewModel(private val repository: JobRepository) : ViewModel() {

    private val _vacancyState = MutableLiveData<Resource<VacancyDto>>(Resource.Loading)
    val vacancyState: LiveData<Resource<VacancyDto>> = _vacancyState

    private val _resumeState = MutableLiveData<Resource<ResumeDto>>(Resource.Loading)
    val resumeState: LiveData<Resource<ResumeDto>> = _resumeState

    fun loadVacancy(id: Int) {
        _vacancyState.value = Resource.Loading
        viewModelScope.launch {
            repository.vacancy(id).fold(
                onSuccess = { _vacancyState.value = Resource.Success(it) },
                onFailure = { error -> _vacancyState.value = Resource.Error(error.userMessage()) }
            )
        }
    }

    fun loadResume(id: Int) {
        _resumeState.value = Resource.Loading
        viewModelScope.launch {
            repository.resume(id).fold(
                onSuccess = { _resumeState.value = Resource.Success(it) },
                onFailure = { error -> _resumeState.value = Resource.Error(error.userMessage()) }
            )
        }
    }
}
