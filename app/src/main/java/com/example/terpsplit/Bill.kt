package com.example.terpsplit

data class Bill(
    val listKey: String = "",
    val creatorName: String = "",
    val description: String = "",
    val totalCents: Long = 0L,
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
    val amountOwedCents: Long = 0L,
    val hasPaid: Boolean = false
)