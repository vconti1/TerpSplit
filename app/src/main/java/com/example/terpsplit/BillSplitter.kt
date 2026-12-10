package com.example.terpsplit

class BillSplitter {
    fun parseTotalCents(text: String): Long? {
        val dollars = text.trim().toBigDecimalOrNull()
        if (dollars == null) {
            return null
        }
        if (dollars.signum() <= 0) {
            return null
        }

        try {
            val cents = dollars.movePointRight(2)
            return cents.longValueExact()
        } catch (error: ArithmeticException) {
            return null
        }
    }

    fun validateShares(shares: List<ParticipantShare>): String? {
        if (shares.isEmpty()) {
            return "Add at least one participant"
        }

        var totalPercentage = 0L
        for (share in shares) {
            if (share.name.isBlank()) {
                return "Enter a name for each participant"
            }
            if (share.percentage < 1 || share.percentage > 100) {
                return "Each percentage must be between 1 and 100"
            }
            totalPercentage += share.percentage
        }

        if (totalPercentage != 100L) {
            return "Percentages must add up to 100%"
        }
        return null
    }

    fun splitBill(totalCents: Long, shares: List<ParticipantShare>): List<Participant> {
        if (totalCents <= 0) {
            throw IllegalArgumentException("Bill total must be positive")
        }
        val error = validateShares(shares)
        if (error != null) {
            throw IllegalArgumentException(error)
        }

        val amounts = LongArray(shares.size)
        val remainders = LongArray(shares.size)
        var centsLeft = totalCents

        val wholeDollars = totalCents / 100
        val extraCents = totalCents % 100
        for (i in shares.indices) {
            val percentage = shares[i].percentage
            val extraCentsTimesPercent = extraCents * percentage
            amounts[i] = wholeDollars * percentage + extraCentsTimesPercent / 100
            remainders[i] = extraCentsTimesPercent % 100
            centsLeft -= amounts[i]
        }

        while (centsLeft > 0) {
            var largestIndex = 0
            for (i in shares.indices) {
                if (remainders[i] > remainders[largestIndex]) {
                    largestIndex = i
                }
            }
            amounts[largestIndex]++
            remainders[largestIndex] = -1
            centsLeft--
        }

        val participants = ArrayList<Participant>()
        for (i in shares.indices) {
            val share = shares[i]
            val participant = Participant(share.name.trim(), share.percentage, amounts[i])
            participants.add(participant)
        }
        return participants
    }


    fun centToDollars(amountCents: Long): Double {
        return amountCents/100.0
    }
}
