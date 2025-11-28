package com.mendoza.bookrate.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat.Type
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.mendoza.bookrate.databinding.ActivityBookBinding
import com.mendoza.bookrate.model.BookModel
import com.mendoza.bookrate.viewmodel.BookViewModel
import com.mendoza.bookrate.viewmodel.BookViewModelFactory
import com.mendoza.bookrate.utils.Result
import com.mendoza.bookrate.view.adapter.BooksAdapter

class BookActivity : ComponentActivity() {
    private lateinit var bookViewModel: BookViewModel
    private lateinit var binding: ActivityBookBinding
    private lateinit var adapter: BooksAdapter
    private val database = FirebaseDatabase.getInstance().getReference("books")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        binding = ActivityBookBinding.inflate(layoutInflater)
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
        setupRecyclerView()
        initializeObserver()
        initComponents()
        database.addValueEventListener(postListener)
    }

    private val postListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            bookViewModel.getAllBooks()
        }

        override fun onCancelled(error: DatabaseError) {
            Toast.makeText(this@BookActivity, error.message, Toast.LENGTH_LONG).show()
        }
    }

    fun initializeObserver() {
        bookViewModel.bookList.observe(this) { result ->
            when (result) {
                is Result.Success -> {
                    val books = result.data as List<BookModel>
                    if (books != null) {
                        adapter.updateView(books)
                    }else {
                        Toast.makeText(this, "Failed", Toast.LENGTH_LONG).show()
                    }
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
        adapter = BooksAdapter(emptyList()) { book ->
            val intent = Intent(this, BookReviewActivity::class.java)
            intent.putExtra("bookId", book.id)
            startActivity(intent)
        }
        binding.rvBooks.adapter = adapter
        binding.rvBooks.layoutManager = GridLayoutManager(this, 2)
    }

    fun initComponents() {
        bookViewModel.getAllBooks()
        binding.btnAddBook.setOnClickListener {
            startActivity(Intent(this, BookRegisterActivity::class.java))
        }

        binding.bookrateToolbar.ivLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()

            // 2. Ir al LoginActivity
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)

            // 3. Opcional: cerrar la Activity actual
            finish()
        }
    }
}
