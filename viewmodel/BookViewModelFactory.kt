package com.mendoza.bookrate.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.mendoza.bookrate.data.BookDataSource
import com.mendoza.bookrate.data.BookRepository

@Suppress("UNCHECKED_CAST")
class BookViewModelFactory: ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return  BookViewModel(bookRepository = BookRepository(
            dataSource = BookDataSource()
        )
        ) as T
    }
}