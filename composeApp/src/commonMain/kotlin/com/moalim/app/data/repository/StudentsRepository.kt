package com.moalim.app.data.repository

import com.moalim.app.domain.model.PaymentStatus
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.model.StudentRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface StudentsRepository {
    val students: StateFlow<List<StudentRecord>>
    fun nextPreviewQrCode(): String
    fun addStudent(
        fullName: String,
        phone: String,
        parentPhone: String,
        grade: SecondaryGrade,
        groupId: String,
        monthlyFeeEgp: Int,
    ): StudentRecord

    fun markStudentPaid(
        studentId: String,
        receiptTimestampLabel: String,
    ): Boolean
}

class InMemoryStudentsRepository(
    seedData: Boolean = true,
) : StudentsRepository {
    private val _students = MutableStateFlow(if (seedData) seedStudents() else emptyList())
    override val students: StateFlow<List<StudentRecord>> = _students.asStateFlow()

    private var nextCodeNumber: Int = if (seedData) 201 else 101

    override fun nextPreviewQrCode(): String = "MOALLEM-STU-$nextCodeNumber"

    override fun addStudent(
        fullName: String,
        phone: String,
        parentPhone: String,
        grade: SecondaryGrade,
        groupId: String,
        monthlyFeeEgp: Int,
    ): StudentRecord {
        val codeNumber = nextCodeNumber++
        val student = StudentRecord(
            id = "stu-$codeNumber",
            fullName = fullName.trim(),
            phone = phone.trim(),
            parentPhone = parentPhone.trim(),
            grade = grade,
            groupId = groupId,
            qrCode = "MOALLEM-STU-$codeNumber",
            monthlyFeeEgp = monthlyFeeEgp,
            paymentStatus = PaymentStatus.PENDING,
            paymentMonthLabel = "ديسمبر 2026",
        )
        _students.update { listOf(student) + it }
        return student
    }

    override fun markStudentPaid(
        studentId: String,
        receiptTimestampLabel: String,
    ): Boolean {
        var found = false
        _students.update { list ->
            list.map { student ->
                if (student.id == studentId) {
                    found = true
                    student.copy(
                        paymentStatus = PaymentStatus.PAID,
                        lastReceiptLabel = receiptTimestampLabel,
                    )
                } else {
                    student
                }
            }
        }
        return found
    }

    private companion object {
        fun seedStudents(): List<StudentRecord> = listOf(
            StudentRecord(
                id = "stu-101",
                fullName = "يوسف أحمد علي",
                phone = "01012345601",
                parentPhone = "01098765401",
                grade = SecondaryGrade.GRADE_ONE,
                groupId = "grp-1a",
                qrCode = "MOALLEM-STU-101",
                monthlyFeeEgp = 350,
                paymentStatus = PaymentStatus.PAID,
                lastReceiptLabel = "إيصال #101 • 5 ديسمبر 2026",
            ),
            StudentRecord(
                id = "stu-102",
                fullName = "مريم خالد حسن",
                phone = "01012345602",
                parentPhone = "01098765402",
                grade = SecondaryGrade.GRADE_ONE,
                groupId = "grp-1a",
                qrCode = "MOALLEM-STU-102",
                monthlyFeeEgp = 350,
                paymentStatus = PaymentStatus.OVERDUE,
            ),
            StudentRecord(
                id = "stu-103",
                fullName = "عمر طارق محمود",
                phone = "01012345603",
                parentPhone = "01098765403",
                grade = SecondaryGrade.GRADE_ONE,
                groupId = "grp-1b",
                qrCode = "MOALLEM-STU-103",
                monthlyFeeEgp = 350,
                paymentStatus = PaymentStatus.PENDING,
            ),
            StudentRecord(
                id = "stu-104",
                fullName = "سلمى إبراهيم سعيد",
                phone = "01012345604",
                parentPhone = "01098765404",
                grade = SecondaryGrade.GRADE_TWO,
                groupId = "grp-2a",
                qrCode = "MOALLEM-STU-104",
                monthlyFeeEgp = 400,
                paymentStatus = PaymentStatus.PAID,
                lastReceiptLabel = "إيصال #104 • 3 ديسمبر 2026",
            ),
            StudentRecord(
                id = "stu-105",
                fullName = "كريم محمد عادل",
                phone = "01012345605",
                parentPhone = "01098765405",
                grade = SecondaryGrade.GRADE_TWO,
                groupId = "grp-2b",
                qrCode = "MOALLEM-STU-105",
                monthlyFeeEgp = 400,
                paymentStatus = PaymentStatus.OVERDUE,
            ),
            StudentRecord(
                id = "stu-106",
                fullName = "هنا أشرف فتحي",
                phone = "01012345606",
                parentPhone = "01098765406",
                grade = SecondaryGrade.GRADE_THREE,
                groupId = "grp-3a",
                qrCode = "MOALLEM-STU-106",
                monthlyFeeEgp = 500,
                paymentStatus = PaymentStatus.PAID,
                lastReceiptLabel = "إيصال #106 • 2 ديسمبر 2026",
            ),
            StudentRecord(
                id = "stu-107",
                fullName = "زياد حسام الدين",
                phone = "01012345607",
                parentPhone = "01098765407",
                grade = SecondaryGrade.GRADE_THREE,
                groupId = "grp-3a",
                qrCode = "MOALLEM-STU-107",
                monthlyFeeEgp = 500,
                paymentStatus = PaymentStatus.PENDING,
            ),
            StudentRecord(
                id = "stu-108",
                fullName = "نور الدين سامي",
                phone = "01012345608",
                parentPhone = "01098765408",
                grade = SecondaryGrade.GRADE_THREE,
                groupId = "grp-3b",
                qrCode = "MOALLEM-STU-108",
                monthlyFeeEgp = 500,
                paymentStatus = PaymentStatus.OVERDUE,
            ),
        )
    }
}
