package com.example.terpsplit
import com.google.firebase.firestore.FirebaseFirestore
class FireBaseHelper {


        private val db = FirebaseFirestore.getInstance()

        fun createBill(
            bill: Bill,
            onSuccess: (String) -> Unit,
            onFailure: (Exception) -> Unit
        ) {
            db.collection("Bills")
                .add(bill)
                .addOnSuccessListener { document ->
                    onSuccess(document.id)
                }
                .addOnFailureListener { exception ->
                    onFailure(exception)
                }
        }

    }
