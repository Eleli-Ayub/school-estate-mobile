package com.schoolestate.mobile.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Branding(
    @SerialName("logo_url") val logoUrl: String = "",
    val catchphrase: String = "Whole-Estate School Management",
    val tagline: String = "Teachers, Students & Parents Mobile Portal",
    @SerialName("primary_color") val primaryColor: String = "#1d4ed8",
    @SerialName("secondary_color") val secondaryColor: String = "#0f172a",
    @SerialName("accent_color") val accentColor: String = "#10b981",
)

@Serializable
data class Organization(
    val id: String = "",
    val name: String = "",
    val code: String = "",
    val subdomain: String = "",
    val branding: Branding? = null,
)

@Serializable
data class UserProfile(
    val id: String = "",
    @SerialName("tenant_user_id") val tenantUserId: String = "",
    @SerialName("full_name") val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "",
    @SerialName("organization_id") val organizationId: String = "",
)

@Serializable
data class RoleChoice(
    @SerialName("identity_id") val identityId: String,
    val role: String,
    @SerialName("organization_id") val organizationId: String,
    @SerialName("organization_name") val organizationName: String,
    val subdomain: String,
    val label: String,
)

@Serializable
data class LoginRequest(
    val identifier: String,
    val password: String,
    @SerialName("client_type") val clientType: String = "mobile",
    @SerialName("selection_identity_id") val selectionIdentityId: String? = null,
)

@Serializable
data class LoginResponse(
    @SerialName("requires_role_selection") val requiresRoleSelection: Boolean = false,
    val message: String? = null,
    val choices: List<RoleChoice> = emptyList(),
    @SerialName("access_token") val accessToken: String = "",
    @SerialName("refresh_token") val refreshToken: String = "",
    @SerialName("expires_at") val expiresAt: String = "",
    @SerialName("refresh_expires_at") val refreshExpiresAt: String? = null,
    val user: UserProfile? = null,
    val organization: Organization? = null,
    val branding: Branding? = null,
    @SerialName("alternate_choices") val alternateChoices: List<RoleChoice> = emptyList(),
)

@Serializable
data class RefreshRequest(
    @SerialName("refresh_token") val refreshToken: String,
)

@Serializable
data class RefreshResponse(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    @SerialName("expires_at") val expiresAt: String,
    @SerialName("refresh_expires_at") val refreshExpiresAt: String? = null,
)

@Serializable
data class SwitchRoleRequest(
    @SerialName("target_identity_id") val targetIdentityId: String,
)

@Serializable
data class ClassRoom(
    val id: String = "",
    val name: String = "",
    @SerialName("grade_level") val gradeLevel: String = "",
    val stream: String = "",
    @SerialName("room_number") val roomNumber: String = "",
)

@Serializable
data class UnitSubject(
    val id: String = "",
    val code: String = "",
    val name: String = "",
    @SerialName("schedule_info") val scheduleInfo: String = "",
    @SerialName("class_room") val classRoom: ClassRoom? = null,
)

@Serializable
data class StudentItem(
    val id: String = "",
    @SerialName("admission_no") val admissionNo: String = "",
    @SerialName("full_name") val fullName: String = "",
    val email: String = "",
    @SerialName("boarding_status") val boardingStatus: String = "DAY",
    @SerialName("class_room") val classRoom: ClassRoom? = null,
)

@Serializable
data class ExamPaper(
    val id: String = "",
    val title: String = "",
    @SerialName("scheduled_at") val scheduledAt: String = "",
    @SerialName("duration_mins") val durationMins: Int = 120,
    val venue: String = "",
    @SerialName("max_score") val maxScore: Double = 100.0,
    val unit: UnitSubject? = null,
    @SerialName("class_room") val classRoom: ClassRoom? = null,
)

@Serializable
data class ExamResult(
    val id: String = "",
    val score: Double = 0.0,
    @SerialName("max_score") val maxScore: Double = 100.0,
    val percentage: Double = 0.0,
    val grade: String = "",
    val remarks: String = "",
    val unit: UnitSubject? = null,
    val student: StudentItem? = null,
)

@Serializable
data class AssignmentItem(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    @SerialName("due_date") val dueDate: String = "",
    @SerialName("max_score") val maxScore: Double = 100.0,
    val status: String = "OPEN",
    val unit: UnitSubject? = null,
    @SerialName("class_room") val classRoom: ClassRoom? = null,
)

@Serializable
data class FeeInvoice(
    val id: String = "",
    @SerialName("invoice_no") val invoiceNo: String = "",
    @SerialName("term_name") val termName: String = "",
    val description: String = "",
    @SerialName("total_amount") val totalAmount: Double = 0.0,
    @SerialName("paid_amount") val paidAmount: Double = 0.0,
    val balance: Double = 0.0,
    val status: String = "UNPAID",
    val student: StudentItem? = null,
)

@Serializable
data class FeeSummary(
    @SerialName("total_billed") val totalBilled: Double = 0.0,
    @SerialName("total_paid") val totalPaid: Double = 0.0,
    val balance: Double = 0.0,
)

@Serializable
data class InvoicesEnvelope(
    val invoices: List<FeeInvoice> = emptyList(),
    val summary: FeeSummary = FeeSummary(),
)

@Serializable
data class SavingsAccount(
    val id: String = "",
    val balance: Double = 0.0,
    val currency: String = "USD",
    val student: StudentItem? = null,
)

@Serializable data class ClassesEnvelope(val classes: List<ClassRoom> = emptyList())
@Serializable data class UnitsEnvelope(val units: List<UnitSubject> = emptyList())
@Serializable data class StudentsEnvelope(val students: List<StudentItem> = emptyList())
@Serializable data class PapersEnvelope(@SerialName("exam_papers") val examPapers: List<ExamPaper> = emptyList())
@Serializable data class ResultsEnvelope(val results: List<ExamResult> = emptyList())
@Serializable data class AssignmentsEnvelope(val assignments: List<AssignmentItem> = emptyList())
@Serializable data class SavingsEnvelope(val accounts: List<SavingsAccount> = emptyList())

@Serializable
data class SubmitAssignmentRequest(
    @SerialName("content_text") val contentText: String,
    @SerialName("attachment_url") val attachmentUrl: String = "",
)

@Serializable
data class EnterScoreRequest(
    @SerialName("exam_paper_id") val examPaperId: String,
    @SerialName("student_id") val studentId: String,
    val score: Double,
    val remarks: String = "",
)

@Serializable
data class CreateAssignmentRequest(
    @SerialName("class_id") val classId: String,
    @SerialName("unit_id") val unitId: String,
    val title: String,
    val description: String,
    @SerialName("due_date") val dueDate: String,
    @SerialName("max_score") val maxScore: Double = 50.0,
)
