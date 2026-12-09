package com.example.terpsplit

import android.os.Bundle
import android.graphics.BitmapFactory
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
import com.bumptech.glide.Glide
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

    private lateinit var participantTable: TableLayout
    private lateinit var imageView: ImageView

    private lateinit var receiptImage : ImageView

    private lateinit var receiptPlaceholder : TextView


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
        imageView =  findViewById(R.id.receiptImage)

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




                     unpaidTotal = 0.0

                    for (people in bill.participants) {

                        var row = TableRow(this)

                        var name = TextView(this)

                        name.text = people.name

                        var status = Button(this)


                        if(people.hasPaid){
                            status.text = "Paid"


                            if(username == creatorName){
                                status.setOnClickListener {
                                    status.isEnabled = true
                                    updateAdd(people, status, bill)
                                }
                            }
                            else {
                                status.isEnabled = false
                            }
                        }

                        else {
                            status.text= "Unpaid"

                            if(username == creatorName) {
                                status.isEnabled = true


                                status.setOnClickListener {
                                    updateSubtract(people, status, bill)
                                }
                            }
                            else{
                                status.isEnabled = false
                            }

                            unpaidTotal += people.amountOwedCents /100.00
                        }

                        var amount = TextView(this)
                        amount.text = "$" + (people.amountOwedCents /100.00)

                        row.addView(name)
                        row.addView(status)
                        row.addView(amount)

                        participantTable.addView(row)
                    }


                    totalUnpaid.text = "Total Unpaid: $" + unpaidTotal

                    //added ti retrieve image and display
                    Glide.with(this)
                        .load(bill.receiptReference)
                        .into(imageView)



                }


            }
        }


    }



    private fun updateSubtract(people: Participant, status: Button, bill:Bill) {

        people.hasPaid = true


        billDocument.update("participants", bill.participants)
            .addOnSuccessListener {


                unpaidTotal -= people.amountOwedCents /100.00

                totalUnpaid.text = "Total Unpaid: $" + unpaidTotal
                status.text ="Paid"

            }.addOnFailureListener {

                people.hasPaid = false
            }

    }


    private fun updateAdd(people: Participant, status: Button, bill:Bill) {

        people.hasPaid = false


        billDocument.update("participants", bill.participants)
            .addOnSuccessListener {


                unpaidTotal += people.amountOwedCents /100.00

                totalUnpaid.text = "Total Unpaid: $" + unpaidTotal
                status.text ="Paid"

            }.addOnFailureListener {

                people.hasPaid = false
            }

    }
}