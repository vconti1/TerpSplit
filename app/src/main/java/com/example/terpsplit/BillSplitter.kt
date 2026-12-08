package com.example.terpsplit

object BillSplitter {
    fun parseTotalCents(text: String): Long? {
        val dollars = text.trim().toBigDecimalOrNull() ?: return null
        if (dollars.signum() <= 0) return null

        return try {
            dollars.movePointRight(2).longValueExact()
        } catch (error: ArithmeticException) {
            null
        }
    }

    fun validateShares(shares: List<ParticipantShare>): String? {
        if (shares.isEmpty()) return "Add at least one participant"

        var totalPercentage = 0L
        for (share in shares) {
            if (share.name.isBlank()) return "Enter a name for each participant"
            if (share.percentage !in 1..100) return "Each percentage must be between 1 and 100"
            totalPercentage += share.percentage
        }

        if (totalPercentage != 100L) return "Percentages must add up to 100%"
        return null
    }

    fun splitBill(totalCents: Long, shares: List<ParticipantShare>): List<Participant> {
        require(totalCents > 0) { "Bill total must be positive" }
        val error = validateShares(shares)
        require(error == null) { error.orEmpty() }

        val amounts = LongArray(shares.size)
        val remainders = LongArray(shares.size)
        var centsLeft = totalCents

        for (i in shares.indices) {
            val percentage = shares[i].percentage
            val partial = (totalCents % 100) * percentage
            amounts[i] = (totalCents / 100) * percentage + partial / 100
            remainders[i] = partial % 100
            centsLeft -= amounts[i]
        }

        val order = shares.indices.sortedByDescending { remainders[it] }
        for (i in 0 until centsLeft.toInt()) {
            amounts[order[i]]++
        }

        return shares.mapIndexed { i, share ->
            Participant(share.name.trim(), share.percentage, amounts[i] / 100.0)
        }
    }
}
