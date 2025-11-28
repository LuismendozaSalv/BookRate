package com.mendoza.bookrate.view

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat.Type
import androidx.lifecycle.ViewModelProvider
import com.mendoza.bookrate.R
import com.mendoza.bookrate.databinding.ActivityBookRegisterBinding
import com.mendoza.bookrate.model.BookModel
import com.mendoza.bookrate.utils.Result
import com.mendoza.bookrate.viewmodel.BookViewModel
import com.mendoza.bookrate.viewmodel.BookViewModelFactory

class BookRegisterActivity : AppCompatActivity() {
    private lateinit var bookViewModel: BookViewModel
    private lateinit var binding: ActivityBookRegisterBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        binding = ActivityBookRegisterBinding.inflate(layoutInflater)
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
        initComponents()
        initializeObserver()
    }

    private fun initComponents() {
        binding.toolbar.tvTitle.setText("Add New Book")
        binding.toolbar.ivLogo.setBackgroundResource(R.drawable.ic_back)
        binding.toolbar.ivLogo.setOnClickListener {
            finish()
        }
        binding.btnCreateBook.setOnClickListener {
            var title = binding.etBookTitle.text.toString()
            var author = binding.etBookAuthor.text.toString()
            var description = binding.etBookDescription.text.toString()
            if (title.isEmpty() || author.isEmpty() || description.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_LONG).show()
            }else {
                bookViewModel.saveBook(title, description, author, "")
            }
        }
    }

    fun initializeObserver() {
        bookViewModel.book.observe(this) {
                result ->
            when (result) {
                is Result.Success -> {
                    val task = result.data as BookModel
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
}