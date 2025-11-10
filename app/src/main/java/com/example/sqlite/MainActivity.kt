package com.example.sqlite

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var usernameEditText: TextInputEditText
    private lateinit var passwordEditText: TextInputEditText
    private lateinit var loginButton: Button
    private lateinit var registerLinkTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Set the content view to your XML layout file
        setContentView(R.layout.activity_main)

        // Initialize the DatabaseHelper
        dbHelper = DatabaseHelper(this)

        // Find views by their IDs from the XML layout
        usernameEditText = findViewById(R.id.usernameEditText)
        passwordEditText = findViewById(R.id.passwordEditText)
        loginButton = findViewById(R.id.loginButton)
        // This ID should now exist after your last XML update
        registerLinkTextView = findViewById(R.id.registerLinkTextView)

        // Set the click listener for the login button
        loginButton.setOnClickListener {
            handleLogin()
        }

        // Set the click listener for the "Register" link
        registerLinkTextView.setOnClickListener {
            // Create an Intent to start RegisterActivity
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }

    private fun handleLogin() {
        val username = usernameEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()

        // Basic validation
        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, getString(R.string.toast_empty_credentials), Toast.LENGTH_SHORT).show()
            return
        }

        // Check user credentials against the database
        val user = dbHelper.getUser(username, password)

        if (user != null) {
            // Login successful
            // Use a formatted string resource for better practice
            val welcomeMessage = getString(R.string.toast_login_success, user.username)
            Toast.makeText(this, welcomeMessage, Toast.LENGTH_SHORT).show()

            // Navigate to the data display activity (DataActivity)
            val intent = Intent(this, DataActivity::class.java)
            startActivity(intent)
            // Optional: finish the login activity so the user can't go back to it
            // finish()
        } else {
            // Login failed
            Toast.makeText(this, getString(R.string.toast_invalid_credentials), Toast.LENGTH_SHORT).show()
        }
    }
}
