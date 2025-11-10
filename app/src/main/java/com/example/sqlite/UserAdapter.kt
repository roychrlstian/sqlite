package com.example.sqlite

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class UserAdapter(private var userList: List<User>) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    // This class holds the views for each item in the list (each row)
    class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val emailTextView: TextView = itemView.findViewById(R.id.emailTextView)
        val passwordTextView: TextView = itemView.findViewById(R.id.passwordTextView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        // Inflates the row layout file (item_account_row.xml)
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_account_row, parent, false)
        return UserViewHolder(view)
    }

    override fun getItemCount(): Int {
        return userList.size
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val currentUser = userList[position]

        // Binds the data from your User object to the TextViews in the row
        holder.emailTextView.text = currentUser.email
        // IMPORTANT: In a real app, you should NEVER display the password.
        // This is for demonstration purposes only.
        holder.passwordTextView.text = currentUser.password_hash
    }

    // A helper function to update the data in the adapter from the activity
    fun updateData(newUserList: List<User>) {
        userList = newUserList
        notifyDataSetChanged() // Refreshes the RecyclerView
    }
}
