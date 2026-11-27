package com.example.jobfinder.presentation.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jobfinder.data.JobRepository
import com.example.jobfinder.data.SessionStore
import com.example.jobfinder.data.remote.userMessage
import com.example.jobfinder.util.Resource
import kotlinx.coroutines.launch

// логика экрана регистрации: создание аккаунта и сразу вход
class RegisterViewModel(
    private val repository: JobRepository,
    private val session: SessionStore
) : ViewModel() {

    private val _state = MutableLiveData<Resource<Unit>?>(null)
    val state: LiveData<Resource<Unit>?> = _state

    fun register(username: String, password: String) {
        if (_state.value is Resource.Loading) return
        _state.value = Resource.Loading
        viewModelScope.launch {
            repository.register(username.trim(), password).fold(
                onSuccess = {
                    session.save(username.trim(), password)
                    repository.login().fold(
                        onSuccess = { _state.value = Resource.Success(Unit) },
                        onFailure = { error ->
                            session.clear()
                            _state.value = Resource.Error(error.userMessage())
                        }
                    )
                },
                onFailure = { error -> _state.value = Resource.Error(error.userMessage()) }
            )
        }
    }

    fun consumeState() {
        if (_state.value is Resource.Error) _state.value = null
    }
}
