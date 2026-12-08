package com.example.terpsplit

data class Bill(
    val listKey: String = "",
    val creatorName: String = "",
    val description: String = "",
    val totalAmount: Double = 0.0,
    val participants: List<Participant> = emptyList(),
    val receiptReference: String? = null
)

data class ParticipantShare(
    val name: String,
    val percentage: Int
)

data class Participant(
    val name: String = "",
    val percentage: Int = 0,
    val amountOwed: Double = 0.0,
    val hasPaid: Boolean = false
)