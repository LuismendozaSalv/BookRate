package com.mendoza.bookrate.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.mendoza.bookrate.data.UserDataSource
import com.mendoza.bookrate.data.UserRepository

@Suppress("UNCHECKED_CAST")
class UserViewModelFactory: ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return  UserViewModel(userRepository = UserRepository(
            dataSource = UserDataSource()
        )
        ) as T
    }
}