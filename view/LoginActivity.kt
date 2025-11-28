package com.mendoza.bookrate.view

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModelProvider
import com.mendoza.bookrate.R
import com.mendoza.bookrate.databinding.ActivityLoginBinding
import com.mendoza.bookrate.viewmodel.UserViewModel
import com.mendoza.bookrate.viewmodel.UserViewModelFactory
import com.mendoza.bookrate.utils.Result
import androidx.core.view.WindowInsetsCompat.Type
class LoginActivity : ComponentActivity() {
    private  lateinit var userViewModel: UserViewModel
    private lateinit var binding: ActivityLoginBinding
    private var isLogin = true
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val systemBars = insets.getInsets(Type.systemBars())
            // Por ejemplo, quieres que el card esté separado del top por el inset + 16dp extra:
            val extraDp = (16 * resources.displayMetrics.density).toInt() + 16
            binding.root.setPadding(
                binding.root.paddingLeft,
                systemBars.top + extraDp,
                binding.root.paddingRight,
                binding.root.paddingBottom
            )
            insets
        }
        userViewModel = ViewModelProvider(this, UserViewModelFactory())[UserViewModel::class.java]
        binding.btnLogin.setOnClickListener {
            var email = binding.etEmail.text.toString()
            var password = binding.etPassword.text.toString()
            val name = binding.etName.text.toString()
            if (email.isEmpty() ||
                password.isEmpty() ||
                (!isLogin && name.isEmpty())

            ) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_LONG).show()
            } else {
                if (isLogin) {
                    userViewModel.login(
                        binding.etEmail.text.toString(),
                        binding.etPassword.text.toString()
                    )
                }else {
                    userViewModel.register(
                        binding.etEmail.text.toString(),
                        binding.etPassword.text.toString(),
                        binding.etName.text.toString()
                    )
                }
            }
        }
        binding.rgLogin.setOnCheckedChangeListener { group, checkedId ->
            when (checkedId) {
                R.id.btnSignIn -> {
                    checkLogin(true)
                }
                R.id.btnSignUp -> {
                    checkLogin(false)
                }
            }
        }
        binding.btnSignIn.isChecked = true
        initializeObserver()
    }

    private fun checkLogin(isLogin: Boolean) {
        this.isLogin = isLogin
        binding.etName.visibility = if (isLogin) View.GONE else View.VISIBLE
        binding.btnLogin.text = if (isLogin) "Sign In" else "Sign Up"
    }

    fun initializeObserver() {
        userViewModel.loginResult.observe(this) { result ->
            when(result) {
                is Result.Success -> {
                        Toast.makeText(this, "Successfull", Toast.LENGTH_LONG).show()
                        if (isLogin) {
                            startActivity(Intent(this, BookActivity::class.java))
                        } else {
                            binding.btnSignIn.isChecked = true
                        }
                        clearFields()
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

    private fun clearFields() {
        binding.etName.text.clear()
        binding.etEmail.text.clear()
        binding.etPassword.text.clear()
    }

}

