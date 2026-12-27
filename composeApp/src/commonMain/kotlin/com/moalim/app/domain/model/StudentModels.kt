package com.moalim.app.domain.model

enum class PaymentStatus(val arabicLabel: String) {
    PAID("مدفوع"),
    PENDING("معلق"),
    OVERDUE("متأخر"),
}

data class StudentRecord(
    val id: String,
    val fullName: String,
    val phone: String,
    val parentPhone: String,
    val grade: SecondaryGrade,
    val groupId: String,
    val qrCode: String,
    val monthlyFeeEgp: Int,
    val paymentStatus: PaymentStatus,
    val paymentMonthLabel: String = "ديسمبر 2026",
    val lastReceiptLabel: String? = null,
)
