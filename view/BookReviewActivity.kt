package com.mendoza.bookrate.view

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat.Type
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.google.firebase.auth.FirebaseAuth
import com.mendoza.bookrate.R
import com.mendoza.bookrate.databinding.ActivityBookReviewBinding
import com.mendoza.bookrate.model.BookModel
import com.mendoza.bookrate.model.ReviewModel
import com.mendoza.bookrate.utils.Result
import com.mendoza.bookrate.viewmodel.BookViewModel
import com.mendoza.bookrate.viewmodel.BookViewModelFactory
import androidx.core.view.isVisible
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.mendoza.bookrate.view.adapter.BooksAdapter
import com.mendoza.bookrate.view.adapter.CommentAdapter

class BookReviewActivity : AppCompatActivity() {
    private lateinit var bookViewModel: BookViewModel
    private lateinit var binding: ActivityBookReviewBinding
    var bookId: String? = null
    var selectedBook: BookModel? = null
    private val database = FirebaseDatabase.getInstance().getReference("books")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        binding = ActivityBookReviewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        bookViewModel = ViewModelProvider(this, BookViewModelFactory())[BookViewModel::class.java]
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val systemBars = insets.getInsets(Type.systemBars())
            // Por ejemplo, quieres que el card esté separado del top por el inset + 16dp extra:
            val extraDp = (16 * resources.displayMetrics.density).toInt() + 16
            binding.root.setPadding(
                binding.root.paddingLeft,
                systemBars.top + extraDp,
                binding.root.paddingRight,
                binding.root.paddingBottom + extraDp
            )
            insets
        }
        bookId = intent.getStringExtra("bookId")
        initComponents()
        initializeObserver()
        database.addValueEventListener(postListener)
    }

    private val postListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            initComponents()
        }

        override fun onCancelled(error: DatabaseError) {
            Toast.makeText(this@BookReviewActivity, error.message, Toast.LENGTH_LONG).show()
        }
    }

    private fun initComponents() {
        binding.toolbar.tvTitle.setText("Rate Book")
        binding.toolbar.ivLogo.setBackgroundResource(R.drawable.ic_back)
        binding.toolbar.ivLogo.setOnClickListener {
            finish()
        }
        bookViewModel.getBookById(bookId!!)
        binding.btnReviewBook.setOnClickListener {
            val comment = binding.etBookComment.text.toString()
            val rating = binding.ratingBar.rating
            val user = FirebaseAuth.getInstance().currentUser
            if (comment.isEmpty() || rating == 0.0F) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_LONG).show()
            }else {
                bookViewModel.addReview(bookId!!, rating, comment, user!!.uid)
                binding.constComment.visibility = View.GONE
            }
        }
        binding.btnRateBook.setOnClickListener {
            binding.constComment.visibility =
                if (binding.constComment.isVisible) View.GONE
                else View.VISIBLE
        }
    }

    fun initializeObserver() {
        bookViewModel.book.observe(this) { result ->
            when (result) {
                is Result.Success -> {
                    selectedBook = result.data as BookModel
                    binding.tvBookName.text = selectedBook!!.title
                    binding.tvBookAutor.text = selectedBook!!.author
                    binding.tvBookDescription.text = selectedBook!!.description
                    Glide.with(binding.root.context)
                        .load(selectedBook!!.urlBookCover)
                        .transform(RoundedCorners(32))
                        .into(binding.ivBook)
                    val reviewList = selectedBook?.reviews?.values?.toList() ?: emptyList()
                    if (reviewList.isNotEmpty()) {
                        var rates = 0.0F;
                        reviewList.map { review -> rates += review.rate }
                        rates /= reviewList.size;
                        binding.tvBookRate.text = rates.toString()
                    }
                    var adapter = CommentAdapter(reviewList) { review ->
                        bookViewModel.deleteReiew(selectedBook!!.id!!, review.id!!)
                    }
                    binding.rvComments.adapter = adapter
                    binding.rvComments.layoutManager = LinearLayoutManager(this)
                }

                is Result.Error -> {
                    // Handle login error
                    val errorMessage = result.exception.message ?: "Unknown error"
                    Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                }

                else -> {}
            }
        }
    }

    fun setupRecyclerView() {

    }
}