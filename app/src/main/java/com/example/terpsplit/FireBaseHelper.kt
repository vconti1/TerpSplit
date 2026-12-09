package com.example.terpsplit
import com.google.firebase.firestore.FirebaseFirestore
class FireBaseHelper {


        private val db = FirebaseFirestore.getInstance()

        fun createBill(bill: Bill) {
//            db.collection("Bills")
//                .add(bill)
            var document = db.collection("Bills").document(bill.listKey)
            document.set(bill)

        }

        fun getBill(documentId: String, onSuccess: (Bill?) -> Unit) {

            db.collection("Bills")
                .document(documentId)
                .get()
                .addOnSuccessListener { document ->

                    val bill = document.toObject(Bill::class.java)

                    onSuccess(bill)
                }
        }

    fun updateBill(bill: Bill) {

        db.collection("Bills")
            .document(bill.listKey)
            .set(bill)
    }
    fun checkBillKey(listKey: String) =
        db.collection("Bills")
            .document(listKey)
            .get(com.google.firebase.firestore.Source.SERVER)

    }
