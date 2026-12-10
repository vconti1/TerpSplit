package com.example.terpsplit

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.util.Base64
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.io.ByteArrayOutputStream
import java.math.BigDecimal
import java.math.RoundingMode

class CreateBillActivity : AppCompatActivity() {

    private lateinit var fireBaseHelper: FireBaseHelper
    private lateinit var bill : Bill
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
        val percentageInput: EditText,
        val seekBar: SeekBar
    )


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_bill)
        fireBaseHelper = FireBaseHelper()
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
    private fun getReceipt(): String? {

        var bitmap = receiptBitmap

        if (receiptUri != null) {
            val input = contentResolver.openInputStream(receiptUri!!)
            bitmap = BitmapFactory.decodeStream(input)
            input?.close()
        }

        if (bitmap == null) {
            return null
        }

        val output = ByteArrayOutputStream()

        if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 50, output)) {
            return null
        }

        val image = Base64.encodeToString(
            output.toByteArray(),
            Base64.NO_WRAP
        )

        return image
    }
    private fun setupSeekBar(
        percentageInput: EditText,
        seekBar: SeekBar
    ) {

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

        allocationStatusText.text = "Total allocated: " + total + "%"
    }

    private fun addParticipantRow() {

        val participantLayout = LinearLayout(this)
        participantLayout.orientation = LinearLayout.VERTICAL

        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL

        val usernameInput = EditText(this)
        usernameInput.hint = "Username"
        usernameInput.inputType = InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_VARIATION_PERSON_NAME

        val percentageInput = EditText(this)
        percentageInput.hint = "Percent (%)"
        percentageInput.isFocusable = false
        percentageInput.isClickable = false

        val seekBar = SeekBar(this)
        seekBar.max = 100
        seekBar.progress = 0

        val usernameParams = LinearLayout.LayoutParams(
            0,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            2f
        )

        val percentageParams = LinearLayout.LayoutParams(
            0,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            1f
        )

        percentageParams.marginStart = dp(10)

        row.addView(usernameInput, usernameParams)
        row.addView(percentageInput, percentageParams)

        participantLayout.addView(row)
        participantLayout.addView(seekBar)

        participantContainer.addView(participantLayout)

        participantFields.add(
            ParticipantInput(
                usernameInput,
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

        val participants = mutableListOf<Participant>()

        var percentageTotal = 0

        for (participant in participantFields) {

            val name = participant.usernameInput.text.toString().trim()

            if (name.isEmpty()) {
                participant.usernameInput.error = "Enter a username"
                return
            }

            val percentage = participant.seekBar.progress

            if (percentage <= 0) {
                Toast.makeText(
                    this,
                    "Each person must have a percentage above 0",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            percentageTotal += percentage

            val amountOwedCents = total
                .multiply(BigDecimal(percentage))
                .setScale(0, RoundingMode.HALF_UP)
                .toLong()

            participants.add(
                Participant(
                    name,
                    percentage,
                    amountOwedCents,
                    false
                )
            )

            // participants.add(person)
        }

        if (percentageTotal != 100) {
            Toast.makeText(
                this,
                "Percentages must add up to 100%",
                Toast.LENGTH_LONG
            ).show()
            return
        }


        bill = Bill(
            listKey,
            username,
            description,
            total.toDouble(),
            participants,
            getReceipt()
        )
        fireBaseHelper.createBill(bill)


        for (person in participants) {
            Log.w(
                "CreateBillActivity",
                person.name + ": " + person.percentage + "% = $" + (person.amountOwedCents / 100.0)
            )
        }

        Log.w("CreateBillActivity", "Receipt URI: " + receiptUri)
        Log.w("CreateBillActivity", "Receipt bitmap: " + (receiptBitmap != null))

        Toast.makeText(
            this,
            "Bill validated! Firebase Updated.",
            Toast.LENGTH_LONG
        ).show()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}