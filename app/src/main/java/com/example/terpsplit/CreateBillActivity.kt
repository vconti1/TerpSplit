
package com.example.terpsplit

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.util.Patterns
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.widget.ProgressBar
import android.widget.SeekBar
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.math.BigDecimal
import java.math.RoundingMode

class CreateBillActivity : AppCompatActivity() {

    private var username = ""
    private var listKey = ""

    private lateinit var billDescriptionInput: EditText
    private lateinit var billTotalInput: EditText

    private lateinit var participantContainer: LinearLayout
    private lateinit var addParticipantButton: Button

    private lateinit var percentageProgressBar: ProgressBar
    private lateinit var allocationStatusText: TextView

    private lateinit var receiptImage: ImageView
    private lateinit var receiptPlaceholder: TextView
    private lateinit var addReceiptButton: Button

    private lateinit var saveBillButton: Button

    private val participantFields = mutableListOf<ParticipantInput>()

    private var receiptUri: Uri? = null
    private var receiptBitmap: Bitmap? = null

    private lateinit var galleryLauncher: ActivityResultLauncher<String>
    private lateinit var cameraLauncher: ActivityResultLauncher<Void?>

    private class ParticipantInput(
        val usernameInput: EditText,
        val emailInput: EditText,
        val percentageInput: EditText,
        val seekBar: SeekBar
    )

    private data class ParticipantDraft(
        val username: String,
        val email: String,
        val percentage: BigDecimal,
        val amountOwed: BigDecimal
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_bill)

        username = intent.getStringExtra("username") ?: ""
        listKey = intent.getStringExtra("listKey") ?: ""

        if (username.isBlank() || listKey.isBlank()) {
            Toast.makeText(this, "Missing information", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        billDescriptionInput = findViewById(R.id.billDescriptionInput)
        billTotalInput = findViewById(R.id.billTotalInput)

        participantContainer = findViewById(R.id.participantContainer)
        addParticipantButton = findViewById(R.id.addParticipantButton)

        percentageProgressBar = findViewById(R.id.percentageProgressBar)
        allocationStatusText = findViewById(R.id.allocationStatusText)

        receiptImage = findViewById(R.id.receiptImage)
        receiptPlaceholder = findViewById(R.id.receiptPlaceholder)
        addReceiptButton = findViewById(R.id.addReceiptButton)

        saveBillButton = findViewById(R.id.saveBillButton)

        val firstUsername = findViewById<EditText>(
            R.id.participantUsernameInput
        )

        val firstEmail = findViewById<EditText>(
            R.id.participantEmailInput
        )

        val firstPercentage = findViewById<EditText>(
            R.id.participantPercentageInput
        )

        val firstSeekBar = findViewById<SeekBar>(
            R.id.participantPercentageSeekBar
        )

        firstPercentage.isFocusable = false
        firstPercentage.isClickable = false

        participantFields.add(
            ParticipantInput(
                firstUsername,
                firstEmail,
                firstPercentage,
                firstSeekBar
            )
        )

        setupSeekBar(firstPercentage, firstSeekBar)
        updatePercentageTotal()

        galleryLauncher = registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->
            if (uri != null) {
                receiptUri = uri
                receiptBitmap = null

                receiptImage.setImageURI(uri)
                showReceipt()
            }
        }

        cameraLauncher = registerForActivityResult(
            ActivityResultContracts.TakePicturePreview()
        ) { bitmap ->
            if (bitmap != null) {
                receiptBitmap = bitmap
                receiptUri = null

                receiptImage.setImageBitmap(bitmap)
                showReceipt()
            }
        }

        addParticipantButton.setOnClickListener {
            addParticipantRow()
        }

        addReceiptButton.setOnClickListener {
            showReceiptOptions()
        }

        saveBillButton.setOnClickListener {
            saveBill()
        }
    }

    private fun setupSeekBar(percentageInput: EditText, seekBar: SeekBar) {

        percentageInput.setText(seekBar.progress.toString())

        seekBar.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    if (fromUser) {
                        percentageInput.setText(progress.toString())
                        updatePercentageTotal()
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {}

                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            }
        )
    }

    private fun updatePercentageTotal() {

        var total = 0

        for (participant in participantFields) {
            total += participant.seekBar.progress
        }

        if (total > 100) {
            percentageProgressBar.progress = 100
        } else {
            percentageProgressBar.progress = total
        }

        allocationStatusText.text = "Total allocated: $total%"
    }


    private fun addParticipantRow() {

        val participantLayout = LinearLayout(this)
        participantLayout.orientation = LinearLayout.VERTICAL

        val usernameInput = EditText(this)
        usernameInput.hint = "Username"
        usernameInput.inputType = InputType.TYPE_CLASS_TEXT

        val emailInput = EditText(this)
        emailInput.hint = "Email address"
        emailInput.inputType = InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS

        val percentageInput = EditText(this)
        percentageInput.hint = "Percent (%)"
        percentageInput.isFocusable = false
        percentageInput.isClickable = false

        val seekBar = SeekBar(this)
        seekBar.max = 100
        seekBar.progress = 0

        participantLayout.addView(usernameInput)
        participantLayout.addView(emailInput)
        participantLayout.addView(percentageInput)
        participantLayout.addView(seekBar)

        participantContainer.addView(participantLayout)

        participantFields.add(
            ParticipantInput(
                usernameInput,
                emailInput,
                percentageInput,
                seekBar
            )
        )

        setupSeekBar(percentageInput, seekBar)
        updatePercentageTotal()
    }


    private fun showReceiptOptions() {

        val dialog = AlertDialog.Builder(this)

        dialog.setTitle("Add Receipt")

        dialog.setPositiveButton("Take a Photo") { _, _ ->
            cameraLauncher.launch(null)
        }

        dialog.setNegativeButton("Choose from Gallery") { _, _ ->
            galleryLauncher.launch("image/*")
        }

        dialog.show()
    }

    private fun showReceipt() {
        receiptImage.visibility = View.VISIBLE
        receiptPlaceholder.visibility = View.GONE
    }

    private fun saveBill() {

        val description = billDescriptionInput.text.toString().trim()
        val totalText = billTotalInput.text.toString().trim()

        if (description.isEmpty()) {
            billDescriptionInput.error = "Enter a bill description"
            return
        }

        val total = totalText.toBigDecimalOrNull()

        if (total == null || total <= BigDecimal.ZERO) {
            billTotalInput.error = "Enter a valid bill amount"
            return
        }

        val participants = mutableListOf<ParticipantDraft>()

        var percentageTotal = BigDecimal.ZERO

        for (participant in participantFields) {

            val name = participant.usernameInput.text.toString().trim()
            val email = participant.emailInput.text.toString().trim()

            if (name.isEmpty()) {
                participant.usernameInput.error = "Enter a username"
                return
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                participant.emailInput.error = "Enter a valid email"
                return
            }

            val percentage = BigDecimal(
                participant.seekBar.progress.toString()
            )

            if (percentage <= BigDecimal.ZERO) {
                Toast.makeText(
                    this,
                    "Each person must have a percentage above 0",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            percentageTotal = percentageTotal.add(percentage)

            val amountOwed = total
                .multiply(percentage)
                .divide(BigDecimal("100"), 2, RoundingMode.HALF_UP)

            participants.add(
                ParticipantDraft(
                    name,
                    email,
                    percentage,
                    amountOwed
                )
            )
        }

        if (percentageTotal.compareTo(BigDecimal("100")) != 0) {
            Toast.makeText(
                this,
                "Percentages must add up to 100%",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        Log.d("CreateBillActivity", "Creator: $username")
        Log.d("CreateBillActivity", "List key: $listKey")
        Log.d("CreateBillActivity", "Description: $description")
        Log.d("CreateBillActivity", "Total: $total")

        for (person in participants) {
            Log.d(
                "CreateBillActivity",
                "${person.username}: ${person.percentage}% = $${person.amountOwed}"
            )
        }

        Log.d("CreateBillActivity", "Receipt URI: $receiptUri")
        Log.d("CreateBillActivity", "Receipt bitmap: ${receiptBitmap != null}")

        sendInvitations(participants, description)
    }

    private fun sendInvitations(
        participants: List<ParticipantDraft>,
        description: String
    ) {

        val emails = participants.map { it.email }.toTypedArray()

        val message = "Hi!\n\n" +
                "$username invited you to view a bill on TerpSplit.\n\n" +
                "Bill: $description\n" +
                "List key: $listKey\n\n" +
                "Open TerpSplit and enter the list key to view the bill."

        val intent = Intent(Intent.ACTION_SENDTO)

        intent.data = Uri.parse("mailto:")

        intent.putExtra(Intent.EXTRA_BCC, emails)
        intent.putExtra(
            Intent.EXTRA_SUBJECT,
            "TerpSplit Bill Invitation"
        )
        intent.putExtra(Intent.EXTRA_TEXT, message)

        try {
            startActivity(Intent.createChooser(intent, "Send invitations"))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(
                this,
                "No email application found",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
