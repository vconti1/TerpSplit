package com.example.terpsplit

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
//test comment for push
class MainActivity : AppCompatActivity() {

    private lateinit var usernameInput: EditText
    private lateinit var listKeyInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        usernameInput = findViewById(R.id.usernameInput)
        listKeyInput = findViewById(R.id.listKeyInput)

        if (savedInstanceState == null) {
            val preferences = UserPreferences(this)
            usernameInput.setText(preferences.getUsername())
            listKeyInput.setText(preferences.getListKey())
        }

        findViewById<Button>(R.id.createListButton).setOnClickListener {
            openScreen(CreateBillActivity::class.java)
        }

        findViewById<Button>(R.id.viewListButton).setOnClickListener {
            openScreen(ViewBillActivity::class.java)
        }
    }

    private fun openScreen(destination: Class<out AppCompatActivity>) {
        val username = usernameInput.text.toString().trim()
        val listKey = listKeyInput.text.toString().trim()

        if (username.isEmpty()) {
            usernameInput.error = "Enter your name"
        }

        if (listKey.isEmpty()) {
            listKeyInput.error = "Enter a list key"
        }

        if (username.isEmpty() || listKey.isEmpty()) {
            return
        }

        val intent = Intent(this, destination)
        intent.putExtra("username", username)
        intent.putExtra("listKey", listKey)
        startActivity(intent)
    }
}