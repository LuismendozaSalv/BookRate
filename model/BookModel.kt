package com.mendoza.bookrate.model

class BookModel (
    var id: String? = null,
    var title: String? = null,
    var description: String? = null,
    var author: String? = null,
    var urlBookCover: String? = null,
    val reviews: Map<String, ReviewModel>? = emptyMap(),
    var createdAt: Long = System.currentTimeMillis()
)