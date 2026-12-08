package com.example.terpsplit

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import android.widget.LinearLayout

//test comment for push
class MainActivity : AppCompatActivity() {

    private lateinit var usernameInput: EditText
    private lateinit var listKeyInput: EditText

    private lateinit var adView : AdView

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

        adView = AdView(this)
        var adSize: AdSize = AdSize(AdSize.FULL_WIDTH, AdSize.AUTO_HEIGHT)
        adView.setAdSize(adSize)
        var adUnitId: String = "ca-app-pub-3940256099942544/6300978111"
        adView.adUnitId = adUnitId
        var builder : AdRequest.Builder = AdRequest.Builder()
        var request: AdRequest = builder.build()
        var adLayout: LinearLayout =
            findViewById<LinearLayout>(R.id.ad_view)
        adLayout.addView((adView))
        //load the ad
        adView.loadAd(request)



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
        if (destination == CreateBillActivity::class.java) {
            if (listKey.contains('/')) {
                listKeyInput.error = "A list key cannot contain /"
                return
            }

            val createButton = findViewById<Button>(R.id.createListButton)
            createButton.isEnabled = false

            FireBaseHelper().checkBillKey(listKey)
                .addOnCompleteListener(this) { task ->
                    createButton.isEnabled = true

                    if (!task.isSuccessful) {
                        listKeyInput.error = "Could not check this key. Try again."
                    } else if (task.result.exists()) {
                        listKeyInput.error = "That list key is already in use"
                    } else {
                        startActivity(intent)
                    }
                }
        } else {
            startActivity(intent)
        }
    }


    override fun onPause() {
        adView.pause()
        super.onPause()

    }


    override fun onResume() {
        super.onResume()
        adView.resume()

    }

    override fun onDestroy() {
        adView.destroy()
        super.onDestroy()
    }


}