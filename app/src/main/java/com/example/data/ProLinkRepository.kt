package com.example.data

import com.example.data.catalogs.CountriesCatalog
import com.example.data.local.DirectoryProfessionalEntity
import com.example.data.local.InvoiceLineItem
import com.example.data.local.PortfolioPhotoEntity
import com.example.data.local.ProLinkDao
import com.example.data.local.ProfileChangeRequestEntity
import com.example.data.local.ReviewRecordEntity
import com.example.data.local.SessionStore
import com.example.data.local.SupportMessageEntity
import com.example.data.local.SupportTicketEntity
import com.example.data.local.UserAccountEntity
import com.example.data.local.WorkInvoiceEntity
import com.example.data.local.WorkMessageEntity
import com.example.data.local.WorkRequestEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.UUID

data class AdminHierarchyLevel(
    val level: Int,
    val name: String,
    val areas: List<String>
)

class ProLinkRepository(
    private val dao: ProLinkDao,
    private val sessionStore: SessionStore
) {
    private val json = Json { ignoreUnknownKeys = true }

    val activeUserIdFlow: Flow<String?> = sessionStore.activeUserIdFlow
    val onboardingDraftFlow: Flow<String?> = sessionStore.onboardingDraftFlow

    suspend fun ensureSeeded() {
        if (dao.countDirectoryProfessionals() == 0) {
            dao.upsertProfessionals(SeedDirectory.initialProfessionals())
        }
    }

    fun observeAccount(userId: String): Flow<UserAccountEntity?> = dao.observeAccount(userId)

    fun observeDirectory(countryCode: String): Flow<List<DirectoryProfessionalEntity>> =
        dao.observeDirectoryByCountry(countryCode)

    fun observeSavedProfessionals(countryCode: String): Flow<List<DirectoryProfessionalEntity>> =
        dao.observeSavedProfessionals(countryCode)

    fun observePortfolio(ownerId: String): Flow<List<PortfolioPhotoEntity>> =
        dao.observePortfolioPhotos(ownerId)

    fun observeReviewRecords(userId: String): Flow<List<ReviewRecordEntity>> =
        dao.observeReviewRecords(userId)

    fun observeAllPendingReviews(): Flow<List<ReviewRecordEntity>> =
        dao.observeAllPendingReviews()

    fun observeProfileChangeRequests(userId: String): Flow<List<ProfileChangeRequestEntity>> =
        dao.observeProfileChangeRequests(userId)

    fun observeWorkRequests(userId: String): Flow<List<WorkRequestEntity>> =
        dao.observeWorkRequestsForUser(userId)

    fun observeWorkRequest(requestId: String): Flow<WorkRequestEntity?> =
        dao.observeWorkRequest(requestId)

    fun observeUnreadWorkRequestCount(userId: String): Flow<Int> =
        dao.observeUnreadWorkRequestCount(userId)

    fun observeWorkMessages(workRequestId: String): Flow<List<WorkMessageEntity>> =
        dao.observeWorkMessages(workRequestId)

    fun observeWorkInvoices(workRequestId: String): Flow<List<WorkInvoiceEntity>> =
        dao.observeWorkInvoices(workRequestId)

    fun observeSupportMessages(userId: String): Flow<List<SupportMessageEntity>> =
        dao.observeSupportMessages(userId)

    fun observeUnreadSupportCount(userId: String): Flow<Int> =
        dao.observeUnreadSupportCount(userId)

    fun observeSupportTicket(userId: String): Flow<SupportTicketEntity?> =
        dao.observeSupportTicket(userId)

    suspend fun saveOnboardingDraft(draftJson: String) = sessionStore.saveOnboardingDraft(draftJson)
    suspend fun clearOnboardingDraft() = sessionStore.clearOnboardingDraft()

    suspend fun signUpWithEmail(
        email: String,
        password: String,
        countryCode: String
    ): Result<UserAccountEntity> {
        val cleanEmail = email.trim().lowercase()
        val country = CountriesCatalog.BY_CODE[countryCode]
            ?: return Result.failure(IllegalArgumentException("Select your home country before creating your account."))
        if (dao.getAccountByEmail(cleanEmail) != null) {
            return Result.failure(IllegalStateException("An account with this email already exists. Please sign in."))
        }
        val account = UserAccountEntity(
            userId = UUID.randomUUID().toString(),
            email = cleanEmail,
            passwordHash = sha256(password),
            authProvider = "email",
            homeCountryCode = country.code,
            homeCountryIso3 = country.iso3,
            homeCountryName = country.name,
            preferredLanguage = country.language
        )
        dao.upsertAccount(account)
        seedWelcomeSupport(account.userId)
        sessionStore.setActiveUserId(account.userId)
        return Result.success(account)
    }

    suspend fun signInWithEmail(email: String, password: String): Result<UserAccountEntity> {
        val cleanEmail = email.trim().lowercase()
        val existing = dao.getAccountByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("No account found for $cleanEmail. Create an account to continue."))
        if (existing.authProvider == "google" && existing.passwordHash.isBlank()) {
            return Result.failure(IllegalStateException("This account uses Google Sign-In. Continue with Google or create a password in Password & Security."))
        }
        if (existing.passwordHash != sha256(password)) {
            return Result.failure(IllegalArgumentException("Incorrect email or password."))
        }
        sessionStore.setActiveUserId(existing.userId)
        return Result.success(existing)
    }

    suspend fun signInWithGoogle(email: String, displayName: String, countryCode: String?): Result<UserAccountEntity> {
        val cleanEmail = email.trim().lowercase()
        val existing = dao.getAccountByEmail(cleanEmail)
        if (existing != null) {
            sessionStore.setActiveUserId(existing.userId)
            return Result.success(existing)
        }
        val country = countryCode?.let { CountriesCatalog.BY_CODE[it] }
        val account = UserAccountEntity(
            userId = UUID.randomUUID().toString(),
            email = cleanEmail,
            passwordHash = "",
            authProvider = "google",
            fullName = displayName,
            homeCountryCode = country?.code.orEmpty(),
            homeCountryIso3 = country?.iso3.orEmpty(),
            homeCountryName = country?.name.orEmpty(),
            preferredLanguage = country?.language ?: "en"
        )
        dao.upsertAccount(account)
        seedWelcomeSupport(account.userId)
        sessionStore.setActiveUserId(account.userId)
        return Result.success(account)
    }

    suspend fun signOut() {
        sessionStore.setActiveUserId(null)
    }

    suspend fun setHomeCountry(userId: String, countryCode: String): Result<UserAccountEntity> {
        val account = dao.getAccountById(userId)
            ?: return Result.failure(IllegalStateException("Account not found."))
        if (account.homeCountryCode.isNotBlank()) {
            return Result.success(account)
        }
        val country = CountriesCatalog.BY_CODE[countryCode]
            ?: return Result.failure(IllegalArgumentException("Select a valid country."))
        val updated = account.copy(
            homeCountryCode = country.code,
            homeCountryIso3 = country.iso3,
            homeCountryName = country.name,
            preferredLanguage = country.language
        )
        dao.upsertAccount(updated)
        return Result.success(updated)
    }

    suspend fun createPasswordForGoogleAccount(userId: String, newPassword: String): Result<Unit> {
        val account = dao.getAccountById(userId) ?: return Result.failure(IllegalStateException("Account not found."))
        dao.upsertAccount(account.copy(passwordHash = sha256(newPassword)))
        return Result.success(Unit)
    }

    suspend fun changePassword(userId: String, currentPassword: String, newPassword: String): Result<String> {
        val account = dao.getAccountById(userId) ?: return Result.failure(IllegalStateException("Account not found."))
        if (account.passwordHash.isNotBlank() && account.passwordHash != sha256(currentPassword)) {
            return Result.failure(IllegalArgumentException("Your current password is incorrect."))
        }
        if (currentPassword == newPassword) {
            return Result.failure(IllegalArgumentException("Your new password must be different from your current password."))
        }
        dao.upsertAccount(account.copy(passwordHash = sha256(newPassword)))
        return Result.success("Password updated successfully for ${account.email}.")
    }

    suspend fun updatePersonalOrProfessionalProfile(
        userId: String,
        updater: (UserAccountEntity) -> UserAccountEntity
    ): Result<String> {
        val current = dao.getAccountById(userId) ?: return Result.failure(IllegalStateException("Account not found."))
        val updated = updater(current)
        return if (current.approvedAtMillis != null) {
            val summary = "Proposed profile update: ${updated.businessName.ifBlank { updated.fullName }} (${updated.subcategory.ifBlank { updated.category }})"
            dao.insertProfileChangeRequest(
                ProfileChangeRequestEntity(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    summary = summary,
                    status = "pending"
                )
            )
            Result.success("Changes to an approved profile have been submitted for Admin review.")
        } else {
            dao.upsertAccount(updated)
            Result.success("Profile saved.")
        }
    }

    suspend fun updatePortrait(userId: String, uri: String) {
        val account = dao.getAccountById(userId) ?: return
        dao.upsertAccount(account.copy(portraitUri = uri))
        val existingDir = dao.getProfessionalById(userId)
        if (existingDir != null) {
            dao.upsertProfessional(existingDir.copy(portraitUri = uri))
        }
    }

    suspend fun submitOnboardingStep1Legal(
        userId: String,
        title: String,
        fullName: String,
        phone: String,
        whatsapp: String,
        dob: String,
        region: String,
        district: String,
        city: String,
        localArea: String,
        postalCode: String,
        address: String,
        workingIdDocName: String
    ): Result<Unit> {
        val current = dao.getAccountById(userId) ?: return Result.failure(IllegalStateException("Account not found."))
        val updated = current.copy(
            title = title,
            fullName = fullName,
            phone = phone,
            whatsapp = whatsapp,
            dateOfBirth = dob,
            region = region,
            district = district,
            city = city,
            localArea = localArea,
            postalCode = postalCode,
            address = address,
            legalReviewStatus = "pending"
        )
        dao.upsertAccount(updated)
        dao.insertReviewRecord(
            ReviewRecordEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                section = "legal_identity",
                status = "pending",
                summary = "$title $fullName · $city, $region · Working ID: $workingIdDocName",
                documentUrisCsv = workingIdDocName
            )
        )
        return Result.success(Unit)
    }

    suspend fun submitOnboardingStep2Business(
        userId: String,
        businessName: String,
        category: String,
        subcategory: String,
        experience: String,
        skills: String,
        about: String,
        businessPhone: String,
        businessEmail: String,
        website: String,
        businessAddress: String,
        portraitUri: String?,
        docSummaries: List<String>
    ): Result<Unit> {
        val current = dao.getAccountById(userId) ?: return Result.failure(IllegalStateException("Account not found."))
        val updated = current.copy(
            businessName = businessName,
            category = category,
            subcategory = subcategory,
            experience = experience,
            skillsCsv = skills,
            about = about,
            businessPhone = businessPhone.ifBlank { current.phone },
            businessEmail = businessEmail,
            website = website,
            businessAddress = businessAddress,
            portraitUri = portraitUri ?: current.portraitUri,
            onboardingStatus = "submitted_for_review",
            businessReviewStatus = "pending"
        )
        dao.upsertAccount(updated)
        dao.insertReviewRecord(
            ReviewRecordEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                section = "professional_profile",
                status = "pending",
                summary = "$businessName · $subcategory ($category) · Docs: ${docSummaries.joinToString(", ")}",
                documentUrisCsv = docSummaries.joinToString(",")
            )
        )
        clearOnboardingDraft()
        return Result.success(Unit)
    }

    suspend fun approvePendingApplication(userId: String): Result<Unit> {
        val account = dao.getAccountById(userId) ?: return Result.failure(IllegalStateException("Applicant not found."))
        val now = System.currentTimeMillis()
        val lockUntil = now + 30L * 24 * 60 * 60 * 1000
        dao.upsertAccount(
            account.copy(
                onboardingStatus = "approved",
                legalReviewStatus = "approved",
                businessReviewStatus = "approved",
                approvedAtMillis = now,
                lockUntilMillis = lockUntil
            )
        )
        dao.updateReviewStatusForUser(userId, "approved")
        dao.upsertProfessional(
            DirectoryProfessionalEntity(
                id = account.userId,
                fullName = account.fullName.ifBlank { "ProLink Professional" },
                professionalName = account.businessName.ifBlank { account.fullName },
                category = account.category.ifBlank { "Other Specialist Services" },
                subcategory = account.subcategory.ifBlank { account.category },
                experience = account.experience.ifBlank { "1–2 years" },
                skillsCsv = account.skillsCsv,
                about = account.about.ifBlank { "Verified ProLink professional ready to discuss your project." },
                countryCode = account.homeCountryCode,
                countryName = account.homeCountryName,
                region = account.region,
                district = account.district,
                city = account.city,
                localArea = account.localArea,
                businessPhone = account.businessPhone.ifBlank { account.phone },
                whatsapp = account.whatsapp,
                portraitUri = account.portraitUri,
                isPublished = true,
                approvedAtMillis = now
            )
        )
        return Result.success(Unit)
    }

    suspend fun rejectPendingApplication(userId: String): Result<Unit> {
        val account = dao.getAccountById(userId) ?: return Result.failure(IllegalStateException("Applicant not found."))
        dao.upsertAccount(
            account.copy(
                onboardingStatus = "rejected",
                legalReviewStatus = "rejected",
                businessReviewStatus = "rejected"
            )
        )
        dao.updateReviewStatusForUser(userId, "rejected")
        return Result.success(Unit)
    }

    suspend fun toggleSavedProfessional(id: String, currentlySaved: Boolean) {
        dao.setProfessionalSaved(id, !currentlySaved)
    }

    suspend fun addPortfolioPhotos(userId: String, urisAndNames: List<Pair<String, String>>, caption: String) {
        val existingCount = dao.observePortfolioPhotos(userId).first().size
        val remainingSlots = (15 - existingCount).coerceAtLeast(0)
        val batch = urisAndNames.take(remainingSlots).map { (uri, _) ->
            PortfolioPhotoEntity(
                id = UUID.randomUUID().toString(),
                ownerUserId = userId,
                imageUri = uri,
                caption = caption.trim().take(140)
            )
        }
        if (batch.isNotEmpty()) {
            dao.insertPortfolioPhotos(batch)
        }
    }

    suspend fun removePortfolioPhoto(photoId: String) {
        dao.deletePortfolioPhoto(photoId)
    }

    suspend fun sendWorkRequest(
        requester: UserAccountEntity,
        professional: DirectoryProfessionalEntity,
        description: String,
        preferredDate: String,
        location: String
    ): WorkRequestEntity {
        val request = WorkRequestEntity(
            id = UUID.randomUUID().toString(),
            requesterUserId = requester.userId,
            requesterName = requester.fullName.ifBlank { requester.email },
            professionalUserId = professional.id,
            professionalName = professional.professionalName.ifBlank { professional.fullName },
            jobDescription = description.trim(),
            preferredDate = preferredDate.trim(),
            jobLocation = location.trim(),
            status = "pending"
        )
        dao.upsertWorkRequest(request)
        return request
    }

    suspend fun updateWorkRequestStatus(requestId: String, status: String) {
        dao.updateWorkRequestStatus(requestId, status)
    }

    suspend fun markWorkRequestsRead(userId: String) {
        dao.markIncomingRequestsRead(userId, System.currentTimeMillis())
    }

    suspend fun sendWorkMessage(
        workRequestId: String,
        senderUserId: String,
        senderName: String,
        body: String,
        attachmentUri: String? = null,
        attachmentName: String? = null,
        attachmentMimeType: String? = null,
        attachmentSizeBytes: Long = 0L
    ) {
        dao.insertWorkMessage(
            WorkMessageEntity(
                id = UUID.randomUUID().toString(),
                workRequestId = workRequestId,
                senderUserId = senderUserId,
                senderName = senderName,
                body = body.trim(),
                attachmentUri = attachmentUri,
                attachmentName = attachmentName,
                attachmentMimeType = attachmentMimeType,
                attachmentSizeBytes = attachmentSizeBytes
            )
        )
    }

    suspend fun createWorkInvoice(
        workRequestId: String,
        senderUserId: String,
        invoiceDate: String,
        dueDate: String,
        currency: String,
        fromName: String,
        fromAddress: String,
        fromContact: String,
        billToName: String,
        billToAddress: String,
        lineItems: List<InvoiceLineItem>,
        discountAmount: Double,
        taxPercent: Double,
        notes: String
    ) {
        val subtotal = lineItems.sumOf { it.lineTotal }
        val discount = discountAmount.coerceIn(0.0, subtotal)
        val tax = kotlin.math.round((subtotal - discount) * taxPercent.coerceAtLeast(0.0)) / 100.0
        val total = (subtotal - discount + tax).coerceAtLeast(0.0)
        val invNum = "INV-${(System.currentTimeMillis() % 1_000_000L).toString().padStart(6, '0')}"

        dao.upsertWorkInvoice(
            WorkInvoiceEntity(
                id = UUID.randomUUID().toString(),
                workRequestId = workRequestId,
                invoiceNumber = invNum,
                senderUserId = senderUserId,
                invoiceDate = invoiceDate,
                dueDate = dueDate,
                currency = currency.uppercase(),
                fromName = fromName.ifBlank { "Professional" },
                fromAddress = fromAddress,
                fromContact = fromContact,
                billToName = billToName.ifBlank { "Customer" },
                billToAddress = billToAddress,
                lineItemsJson = json.encodeToString(lineItems),
                subtotal = subtotal,
                discountAmount = discount,
                taxPercent = taxPercent,
                taxAmount = tax,
                totalAmount = total,
                notes = notes.trim(),
                status = "sent"
            )
        )
    }

    suspend fun respondToInvoice(invoiceId: String, status: String) {
        dao.updateWorkInvoiceStatus(invoiceId, status)
    }

    fun decodeInvoiceItems(lineItemsJson: String): List<InvoiceLineItem> =
        runCatching { json.decodeFromString<List<InvoiceLineItem>>(lineItemsJson) }.getOrDefault(emptyList())

    // Support Chat
    private suspend fun seedWelcomeSupport(userId: String) {
        dao.upsertSupportTicket(SupportTicketEntity(userId = userId, status = "ai_active"))
        dao.insertSupportMessage(
            SupportMessageEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                senderRole = "ai",
                content = "Welcome to ProLink Support! Ask anything about professional registration, verification documents, work requests, itemized invoices, or annual membership (US$5.00/year).",
                isReadByUser = true
            )
        )
    }

    suspend fun sendSupportMessage(userId: String, message: String, account: UserAccountEntity?) {
        dao.insertSupportMessage(
            SupportMessageEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                senderRole = "user",
                content = message.trim(),
                isReadByUser = true,
                isReadByAdmin = true
            )
        )
        val ticket = dao.observeSupportTicket(userId).first() ?: SupportTicketEntity(userId = userId)
        if (ticket.status != "admin_attending") {
            val reply = buildContextualSupportReply(message, account)
            dao.insertSupportMessage(
                SupportMessageEntity(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    senderRole = "ai",
                    content = reply,
                    isReadByUser = true
                )
            )
        }
    }

    suspend fun sendSupportAttachment(userId: String, fileName: String, mimeType: String, sizeBytes: Long) {
        dao.insertSupportMessage(
            SupportMessageEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                senderRole = "user",
                content = "",
                attachmentName = fileName,
                attachmentMimeType = mimeType,
                attachmentSizeBytes = sizeBytes,
                isReadByUser = true,
                isReadByAdmin = true
            )
        )
    }

    suspend fun requestHumanAdmin(userId: String) {
        dao.upsertSupportTicket(SupportTicketEntity(userId = userId, status = "admin_requested"))
        dao.insertSupportMessage(
            SupportMessageEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                senderRole = "system",
                content = "Your request has been placed in the ProLink Admin queue. A human Admin will review your conversation. Support@bidxpro.online is also available for urgent enquiries.",
                isReadByUser = true
            )
        )
    }

    suspend fun markSupportRead(userId: String) {
        dao.markSupportMessagesReadByUser(userId)
    }

    suspend fun deleteAccount(userId: String) {
        dao.deleteAccount(userId)
        sessionStore.setActiveUserId(null)
    }

    suspend fun fetchCountryAdminLevel1(iso3: String): List<String> = withContext(Dispatchers.IO) {
        val local = CountriesCatalog.regionSuggestionsForCountry(iso3)
        if (local.isNotEmpty()) return@withContext local
        runCatching {
            val metaUrl = URL("https://www.geoboundaries.org/api/current/gbOpen/${iso3.uppercase()}/ADM1/")
            val conn = (metaUrl.openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode != 200) return@runCatching emptyList()
            val metaJson = JSONObject(conn.inputStream.bufferedReader().readText())
            val gjUrl = metaJson.optString("simplifiedGeometryGeoJSON").ifBlank { metaJson.optString("gjDownloadURL") }
            if (gjUrl.isBlank()) return@runCatching emptyList()
            val gjConn = (URL(gjUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 7000
                readTimeout = 7000
            }
            if (gjConn.responseCode != 200) return@runCatching emptyList()
            val geo = JSONObject(gjConn.inputStream.bufferedReader().readText())
            val features = geo.optJSONArray("features") ?: return@runCatching emptyList()
            val names = mutableSetOf<String>()
            for (i in 0 until features.length()) {
                val props = features.optJSONObject(i)?.optJSONObject("properties") ?: continue
                val name = props.optString("shapeName").ifBlank { props.optString("NAME_1") }
                if (name.isNotBlank()) names.add(name.trim())
            }
            names.sorted()
        }.getOrDefault(emptyList())
    }

    private fun buildContextualSupportReply(query: String, account: UserAccountEntity?): String {
        val q = query.lowercase()
        return when {
            q.contains("register") || q.contains("onboard") || q.contains("document") || q.contains("verify") || q.contains("id") ->
                "To register as a ProLink professional, tap 'Register as a professional' on the Home screen, choose your exact trade from the searchable directory, complete Step 1 (Personal details & Working ID card), and Step 2 (Business details & qualification/competency documents for ${account?.homeCountryName?.ifBlank { "your country" } ?: "your country"}). National ID lookups are never required."
            q.contains("country") || q.contains("location") ->
                "Your registered home country (${account?.homeCountryName?.ifBlank { "selected at sign-up" } ?: "selected at sign-up"}) is locked to your account to keep directory searches local. If you need a genuine country transfer, tap 'Connect me to human Admin' or email Support@bidxpro.online."
            q.contains("plan") || q.contains("member") || q.contains("price") || q.contains("pay") || q.contains("subscription") ->
                "ProLink's Professional Annual Membership is a single global price of US$5.00 per year with no automatic recurring charges. Open the Membership tab to view your current status."
            q.contains("invoice") || q.contains("quote") || q.contains("request") ->
                "Customers can tap 'Request a service' on any verified professional's profile. Once accepted, both parties can message, share files/PDFs, and the professional can issue an itemized invoice with line items, tax, and discount."
            q.contains("password") || q.contains("delete") || q.contains("account") ->
                "You can manage your password under Account & Security -> Password & Security, or submit a permanent deletion request via Account & Security -> Delete My Account."
            else ->
                "Thanks for reaching out${account?.fullName?.takeIf { it.isNotBlank() }?.let { ", ${it.split(" ").first()}" } ?: ""}! I can help with professional registration, document requirements, work requests, itemized invoices, or membership status. Tap 'Connect me to human Admin' below if you'd like a team member to review your account directly."
        }
    }

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
