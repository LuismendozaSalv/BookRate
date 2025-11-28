package com.mendoza.bookrate.data

import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.mendoza.bookrate.model.BookModel
import com.mendoza.bookrate.model.ReviewModel
import kotlinx.coroutines.tasks.await
import com.mendoza.bookrate.utils.Result

class BookDataSource {
    private val db: FirebaseDatabase = FirebaseDatabase.getInstance()
    private val dbRef: DatabaseReference = db.getReference("books")

    suspend fun getAllBooks(): Result<List<BookModel>> {
        return try {
            val dataSnapshot = dbRef.get().await()
            val tasks = dataSnapshot.children.mapNotNull { it.getValue(BookModel::class.java) }
            Result.Success(tasks)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun getBookById(id: String): Result<BookModel> {
        return try {
            val snapshot = dbRef.child(id).get().await()

            if (snapshot.exists()) {
                val book = snapshot.getValue(BookModel::class.java)
                Result.Success(book!!)
            } else {
                Result.Error(Exception("Book not found"))
            }

        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun saveBook(title: String, description: String, author: String, urlBookCover: String): Result<BookModel> {
        return try {
            val newKey = dbRef.push().key
            if (newKey == null) {
                Result.Error(Exception("Error al registrar"))
            }
            val task = BookModel(newKey, title = title, description =  description, author = author, urlBookCover = urlBookCover)
            dbRef.child(newKey!!).setValue(task).await()
            Result.Success(task)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun addReview(bookId: String, rate: Float, comment: String, userId: String): Result<BookModel> {
        return try {
            val db = FirebaseDatabase.getInstance().reference

            // Crear un nuevo ID si el review no tiene
            val reviewId = db.push().key ?: return Result.Error(Exception("Error generating ID"))
            val review = ReviewModel (reviewId, rate, comment, userId)

            // Guardar el review dentro del libro
            db.child("books")
                .child(bookId)
                .child("reviews")
                .child(reviewId)
                .setValue(review)
                .await()

            // Obtener el libro actualizado
            val snapshot = db.child("books").child(bookId).get().await()
            val updatedBook = snapshot.getValue(BookModel::class.java)
            val reviewList = updatedBook?.reviews?.let {
                (it as? Map<String, ReviewModel>)?.values?.toList()
            } ?: emptyList()
            if (updatedBook != null) {
                Result.Success(updatedBook)
            } else {
                Result.Error(Exception("Book not found"))
            }

        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun deleteBook(id: String): Result<Boolean> {
        return try {
            dbRef.child(id).removeValue().await()
            Result.Success(true)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun deleteReview(bookId: String, reviewId: String): Result<Boolean> {
        return try {
            dbRef.child(bookId)
                .child("reviews")
                .child(reviewId)
                .removeValue()
                .await()

            Result.Success(true)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun updateBook(
        id: String,
        title: String,
        description: String,
        author: String,
        urlBookCover: String
    ): Result<BookModel> {
        return try {
            val updates = mapOf(
                "title" to title,
                "description" to description,
                "author" to author,
                "urlBookCover" to urlBookCover
            )

            dbRef.child(id).updateChildren(updates).await()

            // Obtener libro actualizado
            val snapshot = dbRef.child(id).get().await()
            val book = snapshot.getValue(BookModel::class.java)

            if (book != null) {
                Result.Success(book)
            } else {
                Result.Error(Exception("Book not found"))
            }

        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}