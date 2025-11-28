package com.mendoza.bookrate.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mendoza.bookrate.data.BookRepository
import com.mendoza.bookrate.model.BookModel
import com.mendoza.bookrate.model.ReviewModel
import kotlinx.coroutines.launch
import com.mendoza.bookrate.utils.Result

class BookViewModel(private val bookRepository: BookRepository): ViewModel() {
    private val _bookList = MutableLiveData<Result<List<BookModel>>>()
    val bookList: LiveData<Result<List<BookModel>>> = _bookList

    private val _book = MutableLiveData<Result<BookModel>>()
    val book: LiveData<Result<BookModel>> = _book

    fun getAllBooks() {
        viewModelScope.launch {
            val result = bookRepository.getAllBooks()
            _bookList.postValue(result)
        }
    }

    fun getBookById(id: String) {
        viewModelScope.launch {
            val result = bookRepository.getBookById(id)
            _book.postValue(result)
        }
    }

    fun saveBook(title: String, description: String, author: String, urlBookCover: String) {
        viewModelScope.launch {
            val result = bookRepository.saveBook(title, description, author, urlBookCover)
            _book.postValue(result)
        }
    }

    fun addReview(bookId: String, rate: Float, comment: String, userId: String) {
        viewModelScope.launch {
            val result = bookRepository.addReview(bookId, rate, comment, userId)
            _book.postValue(result)
        }
    }

    fun deleteBook(bookId: String) {
        viewModelScope.launch {
            bookRepository.deleteBook(bookId)
        }
    }

    fun deleteReiew(bookId: String, reviewId: String) {
        viewModelScope.launch {
            bookRepository.deleteReview(bookId, reviewId)
        }
    }

    fun updateBook(bookId: String, title: String, description: String, author: String, urlBookCover: String) {
        viewModelScope.launch {
            val result = bookRepository.updateBook(bookId, title, description, author, urlBookCover)
            _book.postValue(result)
        }
    }
}