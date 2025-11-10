package com.example.sqlite

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText

class RegisterActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var usernameEditText: TextInputEditText
    private lateinit var emailEditText: TextInputEditText
    private lateinit var passwordEditText: TextInputEditText
    private lateinit var confirmPasswordEditText: TextInputEditText
    private lateinit var registerButton: Button
    private lateinit var loginLink: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Link the activity to its XML layout file
        setContentView(R.layout.register_layout)

        // Initialize the DatabaseHelper
        dbHelper = DatabaseHelper(this)

        // Find all the views by their IDs from the XML layout
        usernameEditText = findViewById(R.id.usernameRegisterEditText)
        emailEditText = findViewById(R.id.emailRegisterEditText)
        passwordEditText = findViewById(R.id.passwordRegisterEditText)
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText)
        registerButton = findViewById(R.id.registerButton)
        loginLink = findViewById(R.id.loginLinkTextView)

        // Set the click listener for the "Register" button
        registerButton.setOnClickListener {
            handleRegistration()
        }

        // Set the click listener for the "Login" link to go back
        loginLink.setOnClickListener {
            // Finish the current activity and go back to the previous one (MainActivity)
            finish()
        }
    }

    private fun handleRegistration() {
        val username = usernameEditText.text.toString().trim()
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()
        val confirmPassword = confirmPasswordEditText.text.toString().trim()

        // --- Input Validation ---

        // 1. Check if any fields are empty
        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        // 2. Check if passwords match
        if (password != confirmPassword) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            return
        }

        // --- Add User to Database ---
        try {
            val result = dbHelper.addUser(username, email, password)

            if (result > -1) {
                // Registration was successful
                Toast.makeText(this, "Registration Successful!", Toast.LENGTH_SHORT).show()
                // Clear the input fields
                usernameEditText.text?.clear()
                emailEditText.text?.clear()
                passwordEditText.text?.clear()
                confirmPasswordEditText.text?.clear()

                // Optionally, navigate back to the login screen automatically
                finish()
            } else {
                // This can happen if the username or email is not unique
                Toast.makeText(this, "Registration Failed. Username or Email may already exist.", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            // Catch any other potential database errors
            Toast.makeText(this, "An error occurred: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
