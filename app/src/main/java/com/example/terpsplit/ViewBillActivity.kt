package com.example.terpsplit

import android.os.Bundle
import android.graphics.BitmapFactory
import android.graphics.Color
import android.util.Base64
import android.widget.Button
import android.widget.ImageView
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore

class ViewBillActivity : AppCompatActivity() {


    private lateinit var username: String
    private lateinit var listKey: String

    private lateinit var firebase: FirebaseFirestore
    private lateinit var billDocument: DocumentReference

    private lateinit var billID: TextView
    private lateinit var billTotal: TextView
    private lateinit var totalUnpaid: TextView
    private lateinit var totalPaid: TextView

    private lateinit var participantTable: TableLayout
    private lateinit var imageView: ImageView

    private lateinit var receiptImage : ImageView

    private lateinit var receiptPlaceholder : TextView

    private val billSplitter = BillSplitter()

    private var unpaidTotal = 0.0



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_view_bill)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        username = intent.getStringExtra("username").toString()
        listKey = intent.getStringExtra("listKey").toString()


        billID = findViewById(R.id.billID)
        billTotal = findViewById(R.id.billTotal)
        totalUnpaid =findViewById(R.id.totalUnpaid)

        participantTable = findViewById(R.id.participantTable)
       // imageView =  findViewById(R.id.receiptImage)

        receiptImage = findViewById(R.id.receiptImage)

        receiptPlaceholder= findViewById(R.id.receiptPlaceholder)

        firebase = FirebaseFirestore.getInstance()

        billDocument = firebase.collection("Bills").document(listKey)

        billDocument.get().addOnSuccessListener { document ->
            if(document.exists()) {


                var bill= document.toObject(Bill::class.java)

                if(bill != null ){

                    var creatorName = bill.creatorName
                    var total = bill.total



                    billID.text = "Bill ID: " + listKey

                    billTotal.text = "Total Bill: $" + total


                    var receiptReference = bill.receiptReference

                    if(receiptReference != null) {
                        var imageByte =
                            Base64.decode(receiptReference, Base64.DEFAULT)

                        var bitmap = BitmapFactory.decodeByteArray(
                            imageByte, 0, imageByte.size
                        )

                        if (bitmap != null) {
                            receiptImage.setImageBitmap(bitmap)

                            receiptImage.visibility = android.view.View.VISIBLE
                            receiptPlaceholder.visibility = android.view.View.GONE
                        }
                    }




                     unpaidTotal = total

                    for (people in bill.participants) {

                        var row = TableRow(this)

                        var name = TextView(this)

                        name.text = people.name

                        var status = Button(this)


                        if(people.hasPaid) {
                            status.text = "Paid"
                            unpaidTotal -= billSplitter.centToDollars(people.amountOwedCents)
                        }
                        else {
                            status.text = "Unpaid"
                        }

                        if(username== creatorName) {
                            status.setOnClickListener {
                                if (people.hasPaid) {
                                    updateAdd(people, status, bill)
                                } else {
                                    updateSubtract(people, status, bill)
                                }
                            }
                        } else {
                            status.isEnabled = false
                        }

                        var amount = TextView(this)
                        amount.text = "$" + billSplitter.centToDollars(people.amountOwedCents)

                        name.setPadding(10, 15, 10, 15)
                        name.textSize = 14f
                        name.setTextColor(Color.BLACK)


                        status.setPadding(10, 15, 10, 15)
                        status.textSize = 14f
                        status.setTextColor(Color.BLACK)


                        amount.setPadding(10, 15, 10, 15)
                        amount.textSize = 14f
                        amount.setTextColor(Color.BLACK)

                        row.addView(name)
                        row.addView(status)
                        row.addView(amount)

                        participantTable.addView(row)
                    }


                    totalUnpaid.text = "Total Unpaid: $" + unpaidTotal


                }


            }
        }


    }



    private fun updateSubtract(people: Participant, status: Button, bill:Bill) {

        people.hasPaid = true
        status.isEnabled =false


        billDocument.update("participants", bill.participants)
            .addOnSuccessListener {


                unpaidTotal -= billSplitter.centToDollars(people.amountOwedCents)

                totalUnpaid.text = "Total Unpaid: $" + unpaidTotal
                status.text ="Paid"
                status.isEnabled = true

            }.addOnFailureListener {

                people.hasPaid = false
                status.isEnabled= true
            }

    }


    private fun updateAdd(people: Participant, status: Button, bill:Bill) {

        people.hasPaid = false
        status.isEnabled = false


        billDocument.update("participants", bill.participants)
            .addOnSuccessListener {


                unpaidTotal += billSplitter.centToDollars(people.amountOwedCents)

                totalUnpaid.text = "Total Unpaid: $" + unpaidTotal
                status.text ="Unpaid"
                status.isEnabled = true

            }.addOnFailureListener {

                people.hasPaid = true //was false
                status.isEnabled = true
            }

    }
}