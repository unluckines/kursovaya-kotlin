package com.example.jobfinder.presentation.board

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

// состояние главного экрана: режим, поиск и фильтры (фильтрует сервер)
class MainViewModel(private val repository: JobRepository) : ViewModel() {

    // текущий режим доски
    enum class Mode { VACANCIES, RESUMES }

    private val _mode = MutableLiveData(Mode.VACANCIES)
    val mode: LiveData<Mode> = _mode

    private val _vacancyState = MutableLiveData<Resource<List<VacancyDto>>>(Resource.Loading)
    val vacancyState: LiveData<Resource<List<VacancyDto>>> = _vacancyState

    private val _resumeState = MutableLiveData<Resource<List<ResumeDto>>>(Resource.Loading)
    val resumeState: LiveData<Resource<List<ResumeDto>>> = _resumeState

    init {
        load()
    }

    // текущие условия поиска и фильтров
    var query: String? = null
        private set
    var experienceFilter: String? = null
        private set
    var scheduleFilter: String? = null
        private set
    var salaryFrom: Int? = null
        private set

    // переключение вкладки доски
    fun setMode(newMode: Mode) {
        if (_mode.value == newMode) return
        _mode.value = newMode
        load()
    }

    // применяем поисковый запрос (вместе с фильтрами)
    fun applySearch(newQuery: String?) {
        query = newQuery?.trim()?.takeIf { it.isNotEmpty() }
        load()
    }

    // применяем фильтры: опыт, график, зарплата
    fun applyFilters(experienceName: String?, scheduleName: String?, minSalary: Int?) {
        experienceFilter = experienceName
        scheduleFilter = scheduleName
        salaryFrom = minSalary
        load()
    }

    // сброс поиска и фильтров
    fun reset() {
        query = null
        experienceFilter = null
        scheduleFilter = null
        salaryFrom = null
        load()
    }

    // загрузка доски для текущего режима
    fun load() {
        when (_mode.value) {
            Mode.RESUMES -> loadResumes()
            else -> loadVacancies()
        }
    }

    private fun loadVacancies() {
        viewModelScope.launch {
            _vacancyState.value = Resource.Loading
            repository.vacancies(query, experienceFilter, scheduleFilter, salaryFrom).fold(
                onSuccess = { list -> _vacancyState.value = Resource.Success(list) },
                onFailure = { error -> _vacancyState.value = Resource.Error(error.userMessage()) }
            )
        }
    }

    private fun loadResumes() {
        viewModelScope.launch {
            _resumeState.value = Resource.Loading
            repository.resumes(query).fold(
                onSuccess = { list -> _resumeState.value = Resource.Success(list) },
                onFailure = { error -> _resumeState.value = Resource.Error(error.userMessage()) }
            )
        }
    }
}
