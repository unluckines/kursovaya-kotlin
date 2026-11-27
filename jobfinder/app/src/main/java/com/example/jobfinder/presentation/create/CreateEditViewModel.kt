package com.example.jobfinder.presentation.create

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

// логика формы создания и редактирования: публикация и черновик
class CreateEditViewModel(private val repository: JobRepository) : ViewModel() {

    // статус записи в режиме редактирования
    var loadedStatus: String = "PUBLISHED"

    private val _saveState = MutableLiveData<Resource<Unit>?>(null)
    val saveState: LiveData<Resource<Unit>?> = _saveState

    private val _vacancyLoaded = MutableLiveData<Resource<VacancyDto>?>(null)
    val vacancyLoaded: LiveData<Resource<VacancyDto>?> = _vacancyLoaded

    private val _resumeLoaded = MutableLiveData<Resource<ResumeDto>?>(null)
    val resumeLoaded: LiveData<Resource<ResumeDto>?> = _resumeLoaded

    // загрузка записи при редактировании

    fun loadVacancy(id: Int) {
        _vacancyLoaded.value = Resource.Loading
        viewModelScope.launch {
            repository.vacancy(id).fold(
                onSuccess = {
                    loadedStatus = it.status
                    _vacancyLoaded.value = Resource.Success(it)
                },
                onFailure = { error -> _vacancyLoaded.value = Resource.Error(error.userMessage()) }
            )
        }
    }

    fun loadResume(id: Int) {
        _resumeLoaded.value = Resource.Loading
        viewModelScope.launch {
            repository.resume(id).fold(
                onSuccess = {
                    loadedStatus = it.status
                    _resumeLoaded.value = Resource.Success(it)
                },
                onFailure = { error -> _resumeLoaded.value = Resource.Error(error.userMessage()) }
            )
        }
    }

    // сохранение: публикация или черновик

    fun createVacancy(request: VacancyRequestDto) {
        if (_saveState.value is Resource.Loading) return
        _saveState.value = Resource.Loading
        viewModelScope.launch {
            repository.createVacancy(request).fold(
                onSuccess = { _saveState.value = Resource.Success(Unit) },
                onFailure = { error -> _saveState.value = Resource.Error(error.userMessage()) }
            )
        }
    }

    fun updateVacancy(id: Int, request: VacancyRequestDto) {
        if (_saveState.value is Resource.Loading) return
        _saveState.value = Resource.Loading
        viewModelScope.launch {
            repository.updateVacancy(id, request).fold(
                onSuccess = { _saveState.value = Resource.Success(Unit) },
                onFailure = { error -> _saveState.value = Resource.Error(error.userMessage()) }
            )
        }
    }

    fun createResume(request: ResumeRequestDto) {
        if (_saveState.value is Resource.Loading) return
        _saveState.value = Resource.Loading
        viewModelScope.launch {
            repository.createResume(request).fold(
                onSuccess = { _saveState.value = Resource.Success(Unit) },
                onFailure = { error -> _saveState.value = Resource.Error(error.userMessage()) }
            )
        }
    }

    fun updateResume(id: Int, request: ResumeRequestDto) {
        if (_saveState.value is Resource.Loading) return
        _saveState.value = Resource.Loading
        viewModelScope.launch {
            repository.updateResume(id, request).fold(
                onSuccess = { _saveState.value = Resource.Success(Unit) },
                onFailure = { error -> _saveState.value = Resource.Error(error.userMessage()) }
            )
        }
    }

    // сбрасываем показанную ошибку перед повторной попыткой
    fun consumeSaveState() {
        if (_saveState.value is Resource.Error) _saveState.value = null
    }

    fun consumeLoaded() {
        _vacancyLoaded.value = null
        _resumeLoaded.value = null
    }
}
