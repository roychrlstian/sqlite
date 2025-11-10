package com.example.sqlite

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar

class DataActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var accountsRecyclerView: RecyclerView
    private lateinit var userAdapter: UserAdapter
    private lateinit var emptyView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Set the content view to our data_layout.xml file
        setContentView(R.layout.data_layout)

        // Initialize DatabaseHelper to interact with the database
        dbHelper = DatabaseHelper(this)

        // Find all the necessary views from our layout
        accountsRecyclerView = findViewById(R.id.accountsRecyclerView)
        emptyView = findViewById(R.id.emptyView)
        val toolbar: MaterialToolbar = findViewById(R.id.toolbar)

        // Set up the toolbar to have a title and a back button
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        // Set up the RecyclerView
        setupRecyclerView()

        // Load the user data from the database and display it
        loadUserData()
    }

    private fun setupRecyclerView() {
        // Initialize the adapter with an empty list to start
        userAdapter = UserAdapter(emptyList())
        accountsRecyclerView.adapter = userAdapter
        accountsRecyclerView.layoutManager = LinearLayoutManager(this)
    }

    private fun loadUserData() {
        // Fetch the list of all users from the database
        val userList = dbHelper.getAllUsers()

        if (userList.isEmpty()) {
            // If there are no users, hide the list and show the "empty" message
            accountsRecyclerView.visibility = View.GONE
            emptyView.visibility = View.VISIBLE
        } else {
            // If there are users, show the list and hide the "empty" message
            accountsRecyclerView.visibility = View.VISIBLE
            emptyView.visibility = View.GONE
            // Update the adapter with the data
            userAdapter.updateData(userList)
        }
    }

    // This function handles the click on the toolbar's back arrow
    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed() // Navigates back to the previous screen
        return true
    }
}
