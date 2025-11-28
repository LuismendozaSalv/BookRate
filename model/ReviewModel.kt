package com.mendoza.bookrate.model

class ReviewModel(
    var id: String? = null,
    var rate: Float = 0.0F,
    var comment: String? = null,
    var userId: String? = null,
    var createdAt: Long = System.currentTimeMillis()
)