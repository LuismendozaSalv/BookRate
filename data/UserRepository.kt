package com.mendoza.bookrate.data

import androidx.lifecycle.MutableLiveData
import com.mendoza.bookrate.model.UserModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.mendoza.bookrate.utils.Result

class UserRepository(val dataSource: UserDataSource) {
    private val _loggedInUser = MutableLiveData<UserModel>()


    suspend fun login(email: String, password: String): Result<UserModel> {
        return withContext(Dispatchers.IO) {
            val result = dataSource.login(email, password)
            if (result is Result.Success) {
                _loggedInUser.postValue(result.data)
            }
            result
        }
    }

    suspend fun register(email: String, password: String, name: String): Result<UserModel> {
        return withContext(Dispatchers.IO) {
            val result = dataSource.register (email, password, name)
            if (result is Result.Success) {
                _loggedInUser.postValue(result.data)
            }
            result
        }
    }
}