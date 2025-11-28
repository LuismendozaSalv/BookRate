package com.mendoza.bookrate.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.mendoza.bookrate.databinding.ItemBookBinding
import com.mendoza.bookrate.databinding.ItemCommentBinding
import com.mendoza.bookrate.model.BookModel
import com.mendoza.bookrate.model.ReviewModel
import com.mendoza.bookrate.utils.DateConverter

class CommentAdapter (private var reviews: List<ReviewModel>,
                      private val onItemClick: (ReviewModel) -> Unit) :
    RecyclerView.Adapter<CommentAdapter.CommentViewHolder>() {

    inner class CommentViewHolder(val binding: ItemCommentBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(review: ReviewModel) {
            binding.tvCommentDescription.text = review.comment ?: "Sin comentario"
            binding.ratingComment.rating = review.rate ?: 0.0F
            binding.tvCommentDate.text = DateConverter.convertTimestampToDate(review.createdAt, "dd/MM/yyyy HH:mm:ss")
            binding.btnDelete.setOnClickListener {
                onItemClick(review)
            }
        }
    }

    fun updateView(reviewList: List<ReviewModel>) {
        this.reviews = reviewList
        this.notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val binding = ItemCommentBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CommentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        holder.bind(reviews[position])
    }

    override fun getItemCount() = reviews.size

}