package com.mendoza.bookrate.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mendoza.bookrate.model.UserModel
import com.mendoza.bookrate.data.UserRepository
import kotlinx.coroutines.launch
import com.mendoza.bookrate.utils.Result

class UserViewModel(private val userRepository: UserRepository): ViewModel() {
    private val _loginResult = MutableLiveData<Result<UserModel>>()
    val loginResult: LiveData<Result<UserModel>> = _loginResult

    fun login(email: String, passoword: String) {
        viewModelScope.launch {
            val result = userRepository.login(email, passoword)
            _loginResult.postValue(result)
        }
    }

    fun register(email: String, passoword: String, name: String) {
        viewModelScope.launch {
            val result = userRepository.register(email, passoword, name)
            _loginResult.postValue(result)
        }
    }
}