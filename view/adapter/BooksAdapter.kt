package com.mendoza.bookrate.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.mendoza.bookrate.databinding.ItemBookBinding
import com.mendoza.bookrate.model.BookModel

class BooksAdapter(
    private var books: List<BookModel>,
    private val onItemClick: (BookModel) -> Unit
) : RecyclerView.Adapter<BooksAdapter.BookViewHolder>() {

    inner class BookViewHolder(val binding: ItemBookBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(book: BookModel) {

            Glide.with(binding.root.context)
                .load(book.urlBookCover)
                .transform(RoundedCorners(32))
                .into(binding.ivBook)

            binding.tvBookName.text = book.title ?: "Sin título"
            binding.tvBookAutor.text = book.author ?: "Sin autor"
            val reviewList = book.reviews?.values?.toList() ?: emptyList()
            if (reviewList.isNotEmpty()) {
                var rates = 0.0F;
                reviewList.map { review -> rates += review.rate }
                rates /= reviewList.size;
                binding.tvBookRate.text = rates.toString()
            }else {
                binding.tvBookRate.text = "0.0"
            }
            binding.root.setOnClickListener {
                onItemClick(book)
            }
        }
    }

    fun updateView(bookList: List<BookModel>) {
        this.books = bookList
        this.notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val binding = ItemBookBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BookViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        holder.bind(books[position])
    }

    override fun getItemCount() = books.size

}