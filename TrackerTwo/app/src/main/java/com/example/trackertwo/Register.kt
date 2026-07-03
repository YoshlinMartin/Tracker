package com.example.trackertwo

import Data.database.AppDatabase
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.trackertwo.Data.User
import kotlinx.coroutines.launch

class Register : AppCompatActivity() {

    // Global declarations
    private lateinit var edtUsername: EditText
    private lateinit var edtPassword: EditText
    private lateinit var edtConfirmPassword: EditText
    private lateinit var btnRegAccount: Button
    private lateinit var tvAccount: TextView
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)

        edtUsername = findViewById(R.id.editTextText)
        edtPassword = findViewById(R.id.editTextTextPassword)
        edtConfirmPassword = findViewById(R.id.editTextTextPassword2)
        btnRegAccount = findViewById(R.id.btnRegAccount)
        tvAccount = findViewById(R.id.tvAccount)

        db = AppDatabase.getDatabase(this)




        btnRegAccount.setOnClickListener {
            registerUser()
        }

        tvAccount.setOnClickListener {
            openLoginScreen()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }


    private fun registerUser() {
        val username = edtUsername.text.toString().trim()
        val password = edtPassword.text.toString().trim()
        val confirmPassword = edtConfirmPassword.text.toString().trim()

        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (password != confirmPassword) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val existingUser = db.userDao().getUserByUsername(username)

            if (existingUser != null) {
                runOnUiThread {
                    Toast.makeText(this@Register, "Username already exists", Toast.LENGTH_SHORT)
                        .show()
                }
            } else {
                val newUser = User(
                    username = username,
                    password = password
                )

                db.userDao().insertUser(newUser)

                runOnUiThread {
                    Toast.makeText(this@Register, "Registration successful", Toast.LENGTH_SHORT).show()

                    clearFields()
                    openLoginScreen()
                }
            }
        }
    }



    private fun clearFields() {
        edtUsername.text.clear()
        edtPassword.text.clear()
        edtConfirmPassword.text.clear()
    }

    private fun openLoginScreen() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}