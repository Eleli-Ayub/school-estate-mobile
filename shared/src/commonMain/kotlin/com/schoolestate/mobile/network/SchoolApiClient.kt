package com.schoolestate.mobile.network

import com.schoolestate.mobile.model.*
import com.schoolestate.mobile.security.DeviceContext
import com.schoolestate.mobile.storage.TokenStore
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

class SchoolApiClient(
    private val baseUrl: String = "https://school-api.eleliafrika.com/api/v1",
    val tokenStore: TokenStore = TokenStore(),
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(json)
        }
    }

    private fun HttpRequestBuilder.applyDeviceHeaders(includeAuth: Boolean = true) {
        header("X-Client-Type", "mobile")
        header("X-Device-Fingerprint", DeviceContext.deviceFingerprint())
        header("X-Device-Name", DeviceContext.deviceName())
        header("X-Client-Timezone", DeviceContext.timezone())
        header(HttpHeaders.UserAgent, "SchoolEstateMobile-KMM/1.0 (${DeviceContext.deviceName()})")
        if (includeAuth) {
            tokenStore.currentSession?.accessToken?.takeIf { it.isNotBlank() }?.let {
                header(HttpHeaders.Authorization, "Bearer $it")
            }
        }
    }

    /**
     * Automatically revalidates the 1-hour access token via the 24-hour rotating refresh token
     * before executing authenticated mobile requests.
     */
    private suspend fun ensureFreshToken() {
        val sess = tokenStore.currentSession ?: return
        if (tokenStore.isDailySessionExpired()) {
            tokenStore.clear()
            throw IllegalStateException("24-hour mobile session expired. Please sign in again.")
        }
        if (tokenStore.needsHourlyRevalidation() && sess.refreshToken.isNotBlank()) {
            val resp = client.post("$baseUrl/auth/refresh") {
                contentType(ContentType.Application.Json)
                applyDeviceHeaders(includeAuth = false)
                setBody(RefreshRequest(sess.refreshToken))
            }
            if (resp.status.isSuccess()) {
                val refreshed: RefreshResponse = resp.body()
                tokenStore.updateTokens(
                    refreshed.accessToken,
                    refreshed.refreshToken,
                    refreshed.expiresAt,
                    refreshed.refreshExpiresAt,
                )
            } else {
                tokenStore.clear()
                throw IllegalStateException("Session refresh failed. Please log in again.")
            }
        }
    }

    suspend fun login(identifier: String, password: String, selectionIdentityId: String? = null): LoginResponse {
        val resp = client.post("$baseUrl/auth/login") {
            contentType(ContentType.Application.Json)
            applyDeviceHeaders(includeAuth = false)
            setBody(LoginRequest(identifier = identifier, password = password, clientType = "mobile", selectionIdentityId = selectionIdentityId))
        }
        if (!resp.status.isSuccess()) {
            val errBody = resp.body<Map<String, String>>()
            throw IllegalStateException(errBody["error"] ?: "Login failed (${resp.status.value})")
        }
        val data: LoginResponse = resp.body()
        if (!data.requiresRoleSelection && data.accessToken.isNotBlank()) {
            tokenStore.save(data)
        }
        return data
    }

    suspend fun switchRole(targetIdentityId: String): LoginResponse {
        ensureFreshToken()
        val resp = client.post("$baseUrl/auth/switch-role") {
            contentType(ContentType.Application.Json)
            applyDeviceHeaders()
            setBody(SwitchRoleRequest(targetIdentityId))
        }
        val data: LoginResponse = resp.body()
        tokenStore.save(data)
        return data
    }

    suspend fun logout() {
        runCatching {
            client.post("$baseUrl/auth/logout") { applyDeviceHeaders() }
        }
        tokenStore.clear()
    }

    suspend fun getClasses(): List<ClassRoom> {
        ensureFreshToken()
        return client.get("$baseUrl/classes") { applyDeviceHeaders() }.body<ClassesEnvelope>().classes
    }

    suspend fun getUnits(): List<UnitSubject> {
        ensureFreshToken()
        return client.get("$baseUrl/units") { applyDeviceHeaders() }.body<UnitsEnvelope>().units
    }

    suspend fun getStudents(): List<StudentItem> {
        ensureFreshToken()
        return client.get("$baseUrl/students") { applyDeviceHeaders() }.body<StudentsEnvelope>().students
    }

    suspend fun getExamPapers(): List<ExamPaper> {
        ensureFreshToken()
        return client.get("$baseUrl/exams/papers") { applyDeviceHeaders() }.body<PapersEnvelope>().examPapers
    }

    suspend fun getExamResults(): List<ExamResult> {
        ensureFreshToken()
        return client.get("$baseUrl/exams/results") { applyDeviceHeaders() }.body<ResultsEnvelope>().results
    }

    suspend fun enterExamScore(req: EnterScoreRequest) {
        ensureFreshToken()
        val resp = client.post("$baseUrl/exams/results") {
            contentType(ContentType.Application.Json)
            applyDeviceHeaders()
            setBody(req)
        }
        if (!resp.status.isSuccess()) throw IllegalStateException("Failed to enter exam result")
    }

    suspend fun getAssignments(): List<AssignmentItem> {
        ensureFreshToken()
        return client.get("$baseUrl/assignments") { applyDeviceHeaders() }.body<AssignmentsEnvelope>().assignments
    }

    suspend fun createAssignment(req: CreateAssignmentRequest) {
        ensureFreshToken()
        val resp = client.post("$baseUrl/assignments") {
            contentType(ContentType.Application.Json)
            applyDeviceHeaders()
            setBody(req)
        }
        if (!resp.status.isSuccess()) throw IllegalStateException("Failed to create assignment")
    }

    suspend fun submitAssignment(assignmentId: String, answer: String) {
        ensureFreshToken()
        val resp = client.post("$baseUrl/assignments/$assignmentId/submit") {
            contentType(ContentType.Application.Json)
            applyDeviceHeaders()
            setBody(SubmitAssignmentRequest(contentText = answer))
        }
        if (!resp.status.isSuccess()) throw IllegalStateException("Failed to submit assignment")
    }

    suspend fun getInvoices(): InvoicesEnvelope {
        ensureFreshToken()
        return client.get("$baseUrl/finance/invoices") { applyDeviceHeaders() }.body()
    }

    suspend fun getSavings(): List<SavingsAccount> {
        ensureFreshToken()
        return client.get("$baseUrl/finance/savings") { applyDeviceHeaders() }.body<SavingsEnvelope>().accounts
    }
}
