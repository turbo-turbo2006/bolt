package com.example.domain

import com.example.data.MoneyLoanEntity
import java.util.Calendar
import kotlin.math.max
import kotlin.math.pow

data class LoanCalculationResult(
    val principal: Double,
    val accruedInterestToDate: Double,
    val maturityInterest: Double,
    val totalMaturityAmount: Double,
    val totalDueToDate: Double,
    val paidAmount: Double,
    val remainingToDate: Double,
    val remainingAtMaturity: Double,
    val daysElapsed: Long,
    val totalDays: Long,
    val isOverdue: Boolean
)

object InterestCalculator {

    fun computeDueDateIso(startDateIso: String, periodValue: Int, periodUnit: String): String {
        val cal = Formatters.isoToCalendar(startDateIso)
        val v = max(1, periodValue)
        when (periodUnit.uppercase()) {
            "DAYS" -> cal.add(Calendar.DAY_OF_YEAR, v)
            "YEARS" -> cal.add(Calendar.YEAR, v)
            else -> cal.add(Calendar.MONTH, v)
        }
        return Formatters.dateToIso(cal)
    }

    fun calculateInterest(
        principal: Double,
        annualRatePercent: Double,
        interestType: String,
        compoundingFreq: String,
        years: Double
    ): Double {
        if (principal <= 0.0 || annualRatePercent <= 0.0 || years <= 0.0) return 0.0
        val r = annualRatePercent / 100.0
        return when (interestType.uppercase()) {
            "SIMPLE" -> principal * r * years
            "COMPOUND" -> {
                val n = when (compoundingFreq.uppercase()) {
                    "MONTHLY" -> 12.0
                    "QUARTERLY" -> 4.0
                    "HALF_YEARLY" -> 2.0
                    else -> 1.0
                }
                principal * (1.0 + r / n).pow(n * years) - principal
            }
            else -> 0.0
        }
    }

    fun evaluate(loan: MoneyLoanEntity, paidAmount: Double, todayIso: String = Formatters.todayIso()): LoanCalculationResult {
        val totalDays = max(1L, Formatters.daysBetween(loan.startDateIso, loan.dueDateIso))
        val rawElapsed = Formatters.daysBetween(loan.startDateIso, todayIso)
        val elapsedDays = max(0L, rawElapsed)
        val cappedElapsed = minOf(elapsedDays, totalDays)

        val maturityYears = totalDays / 365.0
        val elapsedYears = cappedElapsed / 365.0

        val maturityInterest = calculateInterest(
            principal = loan.principalAmount,
            annualRatePercent = loan.interestRatePercent,
            interestType = loan.interestType,
            compoundingFreq = loan.compoundingFreq,
            years = maturityYears
        )
        val accruedToDate = calculateInterest(
            principal = loan.principalAmount,
            annualRatePercent = loan.interestRatePercent,
            interestType = loan.interestType,
            compoundingFreq = loan.compoundingFreq,
            years = elapsedYears
        )

        val totalMaturity = loan.principalAmount + maturityInterest
        val totalDueToDate = loan.principalAmount + accruedToDate
        val remainingToDate = max(0.0, totalDueToDate - paidAmount)
        val remainingMaturity = max(0.0, totalMaturity - paidAmount)
        val overdue = !loan.settled && rawElapsed > totalDays && remainingMaturity > 0.01

        return LoanCalculationResult(
            principal = loan.principalAmount,
            accruedInterestToDate = accruedToDate,
            maturityInterest = maturityInterest,
            totalMaturityAmount = totalMaturity,
            totalDueToDate = totalDueToDate,
            paidAmount = paidAmount,
            remainingToDate = remainingToDate,
            remainingAtMaturity = remainingMaturity,
            daysElapsed = elapsedDays,
            totalDays = totalDays,
            isOverdue = overdue
        )
    }
}
