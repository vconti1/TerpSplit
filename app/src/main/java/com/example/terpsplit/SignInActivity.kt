package com.example.terpsplit

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

import com.google.firebase.auth.FirebaseAuth

class SignInActivity : AppCompatActivity() {


    private lateinit var firebaseAuth : FirebaseAuth
    private lateinit var textView: TextView
    private lateinit var button: Button
    private lateinit var emailEt: EditText
    private lateinit var passET: EditText
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        firebaseAuth = FirebaseAuth.getInstance()
        setContentView(R.layout.activity_signin)
        textView = findViewById(R.id.textView)
        button = findViewById(R.id.button)
        emailEt = findViewById(R.id.emailEt)
        passET = findViewById(R.id.passET)



        textView.setOnClickListener {
            val intent  = Intent(this, SignUpActivity::class.java)
            startActivity(intent)
        }
        button.setOnClickListener {
            val email = emailEt.text.toString()
            val pass = passET.text.toString()

            if (email.isNotEmpty() && pass.isNotEmpty()) {

                firebaseAuth.signInWithEmailAndPassword(email, pass).addOnCompleteListener {
                    if (it.isSuccessful) {
                        val intent = Intent(this, MainActivity::class.java)
                        startActivity(intent)
                    } else {
                        Toast.makeText(this, it.exception.toString(), Toast.LENGTH_SHORT).show()

                    }
                }
            } else {
                Toast.makeText(this, "Empty Fields Are not Allowed !!", Toast.LENGTH_SHORT).show()

            }
        }
    }

        override fun onStart() {
            super.onStart()

//            if(firebaseAuth.currentUser != null){
//                val intent = Intent(this, MainActivity::class.java)
//                startActivity(intent)
//            }
        }
}
