package com.example.terpsplit
import com.google.firebase.firestore.FirebaseFirestore
class FireBaseHelper {


        private val db = FirebaseFirestore.getInstance()

        fun createBill(
            bill: Bill

        ) {
            db.collection("Bills")
                .add(bill)

        }

    }
