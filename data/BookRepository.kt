package com.mendoza.bookrate.data

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mendoza.bookrate.model.BookModel
import com.mendoza.bookrate.model.ReviewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.mendoza.bookrate.utils.Result

class BookRepository (val dataSource: BookDataSource) {
    private val _bookList = MutableLiveData<List<BookModel>>()
    val bookList : LiveData<List<BookModel>> = _bookList

    private val _registeredBook = MutableLiveData<BookModel?>()
    val registeredBook: LiveData<BookModel?> = _registeredBook

    suspend fun getAllBooks(): Result<List<BookModel>> {
        return withContext(Dispatchers.IO) {
            val result = dataSource.getAllBooks()
            if (result is Result.Success) {
                _bookList.postValue(result.data)
            }
            result
        }
    }

    suspend fun getBookById(id: String): Result<BookModel> {
        return withContext(Dispatchers.IO) {
            val result = dataSource.getBookById(id)
            if (result is Result.Success) {
                _registeredBook.postValue(result.data)
            }
            result
        }
    }

    suspend fun saveBook(title: String, description: String, author: String, urlBookCover: String): Result<BookModel> {
        return withContext(Dispatchers.IO) {
            val result = dataSource.saveBook(title, description, author, urlBookCover)
            if (result is Result.Success) {
                _registeredBook.postValue(result.data)
            }
            result
        }
    }

    suspend fun addReview(bookId: String, rate: Float, comment: String, userId: String): Result<BookModel>  {
        return withContext(Dispatchers.IO) {
            val result = dataSource.addReview(bookId, rate, comment, userId)
            if (result is Result.Success) {
                _registeredBook.postValue(result.data)
            }
            result
        }
    }

    suspend fun deleteBook(bookId: String) {
        return withContext(Dispatchers.IO) {
            val result = dataSource.deleteBook(bookId)
            result
        }
    }

    suspend fun updateBook(
        id: String,
        title: String,
        description: String,
        author: String,
        urlBookCover: String
    ): Result<BookModel> {
        return withContext(Dispatchers.IO) {
            val result = dataSource.updateBook(
                id = id,
                title = title,
                description = description,
                author = author,
                urlBookCover = urlBookCover
            )

            if (result is Result.Success) {
                _registeredBook.postValue(result.data)  // Igual que saveBook
            }

            result
        }
    }

    suspend fun deleteReview(bookId: String, reviewId: String): Result<Boolean> {
        return withContext(Dispatchers.IO) {
            val result = dataSource.deleteReview(bookId, reviewId)

            if (result is Result.Success) {
                // Opcional: recargar libro actualizado
                val updatedBook = dataSource.getBookById(bookId)
                if (updatedBook is Result.Success) {
                    _registeredBook.postValue(updatedBook.data)
                }
            }

            result
        }
    }
}