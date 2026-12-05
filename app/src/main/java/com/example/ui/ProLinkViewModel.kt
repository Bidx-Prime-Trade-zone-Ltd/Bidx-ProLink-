package com.example.ui

import android.app.Application
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ProLinkRepository
import com.example.data.catalogs.CountriesCatalog
import com.example.data.local.DirectoryProfessionalEntity
import com.example.data.local.InvoiceLineItem
import com.example.data.local.PortfolioPhotoEntity
import com.example.data.local.ProLinkDatabase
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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.Locale

enum class AppDestination(val title: String) {
    Explore("Explore"),
    Messages("Messages"),
    Requests("Requests"),
    Profile("Profile"),
    ProfessionalProfile("Professional Profile"),
    Portfolio("My Work Portfolio"),
    Plan("Membership"),
    Saved("Saved Professionals"),
    PasswordSecurity("Password & Security"),
    PrivacySettings("Privacy Settings"),
    DeleteAccount("Delete Account"),
    Help("Help Centre"),
    Contact("Contact & Support"),
    Terms("Terms and Conditions"),
    PlatformPolicy("ProLink Platform Policy"),
    PrivacyPolicy("Privacy Policy"),
    HowItWorks("How it works"),
    AdminReview("ProLink Admin Review")
}

@Serializable
data class OnboardingDraft(
    val title: String = "",
    val fullName: String = "",
    val phone: String = "",
    val whatsapp: String = "",
    val dobDay: String = "",
    val dobMonth: String = "",
    val dobYear: String = "",
    val region: String = "",
    val district: String = "",
    val city: String = "",
    val localArea: String = "",
    val postalCode: String = "",
    val address: String = "",
    val businessName: String = "",
    val category: String = "",
    val subcategory: String = "",
    val experience: String = "",
    val skills: String = "",
    val about: String = "",
    val businessPhone: String = "",
    val businessEmail: String = "",
    val website: String = "",
    val businessAddress: String = ""
)

data class PickedFileInfo(
    val uriString: String,
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long
)

data class DetectedLocationInfo(
    val displayName: String,
    val localArea: String = "",
    val city: String = "",
    val district: String = "",
    val region: String = "",
    val country: String = "",
    val countryCode: String = ""
)

@OptIn(ExperimentalCoroutinesApi::class)
class ProLinkViewModel(application: Application) : AndroidViewModel(application) {
    private val db = ProLinkDatabase.getInstance(application)
    private val sessionStore = SessionStore(application)
    val repository = ProLinkRepository(db.dao(), sessionStore)
    private val json = Json { ignoreUnknownKeys = true }

    val activeUserId: StateFlow<String?> = repository.activeUserIdFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentAccount: StateFlow<UserAccountEntity?> = activeUserId
        .flatMapLatest { uid -> if (uid == null) flowOf(null) else repository.observeAccount(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val directoryProfessionals: StateFlow<List<DirectoryProfessionalEntity>> = currentAccount
        .flatMapLatest { acct ->
            val cc = acct?.homeCountryCode.orEmpty()
            if (cc.isBlank()) flowOf(emptyList()) else repository.observeDirectory(cc)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedProfessionals: StateFlow<List<DirectoryProfessionalEntity>> = currentAccount
        .flatMapLatest { acct ->
            val cc = acct?.homeCountryCode.orEmpty()
            if (cc.isBlank()) flowOf(emptyList()) else repository.observeSavedProfessionals(cc)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myPortfolio: StateFlow<List<PortfolioPhotoEntity>> = activeUserId
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else repository.observePortfolio(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myReviewRecords: StateFlow<List<ReviewRecordEntity>> = activeUserId
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else repository.observeReviewRecords(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingAdminReviews: StateFlow<List<ReviewRecordEntity>> = repository.observeAllPendingReviews()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val profileChangeRequests: StateFlow<List<ProfileChangeRequestEntity>> = activeUserId
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else repository.observeProfileChangeRequests(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workRequests: StateFlow<List<WorkRequestEntity>> = activeUserId
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else repository.observeWorkRequests(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadWorkRequestCount: StateFlow<Int> = activeUserId
        .flatMapLatest { uid -> if (uid == null) flowOf(0) else repository.observeUnreadWorkRequestCount(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val supportMessages: StateFlow<List<SupportMessageEntity>> = activeUserId
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else repository.observeSupportMessages(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val supportTicket: StateFlow<SupportTicketEntity?> = activeUserId
        .flatMapLatest { uid -> if (uid == null) flowOf(null) else repository.observeSupportTicket(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val unreadSupportCount: StateFlow<Int> = activeUserId
        .flatMapLatest { uid -> if (uid == null) flowOf(0) else repository.observeUnreadSupportCount(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // UI State
    private val _authReady = MutableStateFlow(false)
    val authReady: StateFlow<Boolean> = _authReady.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _locationQuery = MutableStateFlow("")
    val locationQuery: StateFlow<String> = _locationQuery.asStateFlow()

    private val _locationBusy = MutableStateFlow(false)
    val locationBusy: StateFlow<Boolean> = _locationBusy.asStateFlow()

    private val _locationStatus = MutableStateFlow("")
    val locationStatus: StateFlow<String> = _locationStatus.asStateFlow()

    private val _detectedLocation = MutableStateFlow<DetectedLocationInfo?>(null)
    val detectedLocation: StateFlow<DetectedLocationInfo?> = _detectedLocation.asStateFlow()

    private val _selectedProfessional = MutableStateFlow<DirectoryProfessionalEntity?>(null)
    val selectedProfessional: StateFlow<DirectoryProfessionalEntity?> = _selectedProfessional.asStateFlow()

    val selectedProfessionalPortfolio: StateFlow<List<PortfolioPhotoEntity>> = _selectedProfessional
        .flatMapLatest { pro -> if (pro == null) flowOf(emptyList()) else repository.observePortfolio(pro.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeWorkRequestId = MutableStateFlow<String?>(null)
    val activeWorkRequestId: StateFlow<String?> = _activeWorkRequestId.asStateFlow()

    val activeWorkRequest: StateFlow<WorkRequestEntity?> = _activeWorkRequestId
        .flatMapLatest { id -> if (id == null) flowOf(null) else repository.observeWorkRequest(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeWorkMessages: StateFlow<List<WorkMessageEntity>> = _activeWorkRequestId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeWorkMessages(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeWorkInvoices: StateFlow<List<WorkInvoiceEntity>> = _activeWorkRequestId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeWorkInvoices(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _onboardingDraft = MutableStateFlow(OnboardingDraft())
    val onboardingDraft: StateFlow<OnboardingDraft> = _onboardingDraft.asStateFlow()

    private val _regionSuggestions = MutableStateFlow<List<String>>(emptyList())
    val regionSuggestions: StateFlow<List<String>> = _regionSuggestions.asStateFlow()

    val filteredDirectory: StateFlow<List<DirectoryProfessionalEntity>> = combine(
        directoryProfessionals,
        searchQuery,
        locationQuery,
        detectedLocation
    ) { list, q, loc, detected ->
        rankDirectory(list, q, loc, detected)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            repository.onboardingDraftFlow.collect { raw ->
                if (!raw.isNullOrBlank()) {
                    runCatching { json.decodeFromString<OnboardingDraft>(raw) }
                        .onSuccess { _onboardingDraft.value = it }
                }
                _authReady.value = true
            }
        }
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun updateSearchQuery(value: String) {
        _searchQuery.value = value
    }

    fun updateLocationQuery(value: String) {
        _locationQuery.value = value
        _detectedLocation.value = null
        _locationStatus.value = if (value.isNotBlank()) "Location filter" else ""
    }

    fun loadRegionSuggestions(iso3: String) {
        if (iso3.isBlank()) return
        viewModelScope.launch {
            _regionSuggestions.value = repository.fetchCountryAdminLevel1(iso3)
        }
    }

    fun updateOnboardingDraft(transform: (OnboardingDraft) -> OnboardingDraft) {
        val next = transform(_onboardingDraft.value)
        _onboardingDraft.value = next
        viewModelScope.launch {
            repository.saveOnboardingDraft(json.encodeToString(next))
        }
    }

    fun selectProfessional(professional: DirectoryProfessionalEntity?) {
        _selectedProfessional.value = professional
    }

    fun setActiveWorkRequest(requestId: String?) {
        _activeWorkRequestId.value = requestId
    }

    fun signUp(email: String, password: String, countryCode: String, onError: (String) -> Unit) {
        viewModelScope.launch {
            repository.signUpWithEmail(email, password, countryCode)
                .onFailure { onError(it.message ?: "Could not create account.") }
        }
    }

    fun signIn(email: String, password: String, onError: (String) -> Unit) {
        viewModelScope.launch {
            repository.signInWithEmail(email, password)
                .onFailure { onError(it.message ?: "Sign-in failed.") }
        }
    }

    fun signInWithGoogle(email: String, displayName: String, countryCode: String?, onError: (String) -> Unit) {
        viewModelScope.launch {
            repository.signInWithGoogle(email, displayName, countryCode)
                .onFailure { onError(it.message ?: "Google sign-in failed.") }
        }
    }

    fun setHomeCountry(countryCode: String, onError: (String) -> Unit) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.setHomeCountry(uid, countryCode)
                .onFailure { onError(it.message ?: "Could not save country.") }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            _selectedProfessional.value = null
            _activeWorkRequestId.value = null
            repository.signOut()
        }
    }

    fun toggleSaved(professional: DirectoryProfessionalEntity) {
        viewModelScope.launch {
            repository.toggleSavedProfessional(professional.id, professional.isSaved)
            if (_selectedProfessional.value?.id == professional.id) {
                _selectedProfessional.value = professional.copy(isSaved = !professional.isSaved)
            }
            showToast(if (!professional.isSaved) "Saved to your professionals." else "Removed from saved professionals.")
        }
    }

    fun saveProfile(updater: (UserAccountEntity) -> UserAccountEntity) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.updatePersonalOrProfessionalProfile(uid, updater)
                .onSuccess { showToast(it) }
                .onFailure { showToast(it.message ?: "Could not save profile.") }
        }
    }

    fun savePortrait(uri: Uri) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            val copied = copyUriToInternalStorage(getApplication(), uri, "portrait_${System.currentTimeMillis()}.jpg")
            if (copied != null) {
                repository.updatePortrait(uid, copied.uriString)
                showToast("Your profile portrait has been updated.")
            } else {
                showToast("Could not read selected portrait image.")
            }
        }
    }

    fun removePortrait() {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.updatePortrait(uid, "")
            showToast("Your profile portrait has been removed.")
        }
    }

    fun submitOnboardingStep1(
        workingIdName: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val uid = activeUserId.value ?: return
        val d = _onboardingDraft.value
        val dob = "${d.dobYear}-${d.dobMonth}-${d.dobDay}"
        viewModelScope.launch {
            repository.submitOnboardingStep1Legal(
                userId = uid,
                title = d.title,
                fullName = d.fullName.trim(),
                phone = d.phone,
                whatsapp = d.whatsapp,
                dob = dob,
                region = d.region.trim(),
                district = d.district.trim(),
                city = d.city.trim(),
                localArea = d.localArea.trim(),
                postalCode = d.postalCode.trim(),
                address = d.address.trim(),
                workingIdDocName = workingIdName
            ).onSuccess {
                showToast("Personal details and working ID submitted for manual review.")
                onSuccess()
            }.onFailure {
                onError(it.message ?: "Could not submit legal details.")
            }
        }
    }

    fun submitOnboardingStep2(
        portraitUri: Uri?,
        docSummaries: List<String>,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val uid = activeUserId.value ?: return
        val d = _onboardingDraft.value
        viewModelScope.launch {
            val savedPortrait = portraitUri?.let {
                copyUriToInternalStorage(getApplication(), it, "portrait_${System.currentTimeMillis()}.jpg")?.uriString
            }
            repository.submitOnboardingStep2Business(
                userId = uid,
                businessName = d.businessName.trim(),
                category = d.category,
                subcategory = d.subcategory,
                experience = d.experience,
                skills = d.skills.trim(),
                about = d.about.trim(),
                businessPhone = d.businessPhone,
                businessEmail = d.businessEmail,
                website = d.website,
                businessAddress = d.businessAddress,
                portraitUri = savedPortrait,
                docSummaries = docSummaries
            ).onSuccess {
                _onboardingDraft.value = OnboardingDraft()
                showToast("Your professional profile and skill documents have been submitted for manual Admin review.")
                onSuccess()
            }.onFailure {
                onError(it.message ?: "Could not submit professional profile.")
            }
        }
    }

    fun approveReviewForUser(userId: String) {
        viewModelScope.launch {
            repository.approvePendingApplication(userId)
                .onSuccess { showToast("Application approved and published to directory.") }
                .onFailure { showToast(it.message ?: "Approval failed.") }
        }
    }

    fun rejectReviewForUser(userId: String) {
        viewModelScope.launch {
            repository.rejectPendingApplication(userId)
                .onSuccess { showToast("Application marked as rejected.") }
                .onFailure { showToast(it.message ?: "Action failed.") }
        }
    }

    fun addPortfolioPhotos(uris: List<Uri>, caption: String) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            val saved = uris.mapNotNull { uri ->
                copyUriToInternalStorage(getApplication(), uri, "work_${System.currentTimeMillis()}_${uri.lastPathSegment?.takeLast(8) ?: "img"}.jpg")
                    ?.let { it.uriString to it.displayName }
            }
            repository.addPortfolioPhotos(uid, saved, caption)
            showToast("${saved.size} work photo(s) uploaded successfully.")
        }
    }

    fun removePortfolioPhoto(photoId: String) {
        viewModelScope.launch {
            repository.removePortfolioPhoto(photoId)
            showToast("Photo removed. You can now add a replacement.")
        }
    }

    fun sendWorkRequest(
        professional: DirectoryProfessionalEntity,
        description: String,
        preferredDate: String,
        location: String,
        onComplete: () -> Unit
    ) {
        val acct = currentAccount.value ?: return
        viewModelScope.launch {
            repository.sendWorkRequest(acct, professional, description, preferredDate, location)
            showToast("Your request was sent directly to the professional.")
            onComplete()
        }
    }

    fun updateWorkRequestStatus(requestId: String, status: String) {
        viewModelScope.launch {
            repository.updateWorkRequestStatus(requestId, status)
            showToast("Work request updated.")
        }
    }

    fun markWorkRequestsRead() {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.markWorkRequestsRead(uid)
        }
    }

    fun sendWorkMessage(requestId: String, body: String, pickedFile: PickedFileInfo? = null) {
        val acct = currentAccount.value ?: return
        viewModelScope.launch {
            repository.sendWorkMessage(
                workRequestId = requestId,
                senderUserId = acct.userId,
                senderName = acct.fullName.ifBlank { acct.email },
                body = body,
                attachmentUri = pickedFile?.uriString,
                attachmentName = pickedFile?.displayName,
                attachmentMimeType = pickedFile?.mimeType,
                attachmentSizeBytes = pickedFile?.sizeBytes ?: 0L
            )
        }
    }

    fun createWorkInvoice(
        workRequestId: String,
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
        notes: String,
        onSuccess: () -> Unit
    ) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.createWorkInvoice(
                workRequestId, uid, invoiceDate, dueDate, currency,
                fromName, fromAddress, fromContact, billToName, billToAddress,
                lineItems, discountAmount, taxPercent, notes
            )
            showToast("Invoice sent to customer.")
            onSuccess()
        }
    }

    fun respondToInvoice(invoiceId: String, status: String) {
        viewModelScope.launch {
            repository.respondToInvoice(invoiceId, status)
            showToast("Invoice $status.")
        }
    }

    fun sendSupportMessage(message: String) {
        val uid = activeUserId.value ?: return
        val acct = currentAccount.value
        viewModelScope.launch {
            repository.sendSupportMessage(uid, message, acct)
        }
    }

    fun sendSupportAttachment(info: PickedFileInfo) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.sendSupportAttachment(uid, info.displayName, info.mimeType, info.sizeBytes)
        }
    }

    fun requestHumanAdmin() {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.requestHumanAdmin(uid)
        }
    }

    fun markSupportRead() {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.markSupportRead(uid)
        }
    }

    fun createPasswordForGoogleAccount(newPassword: String, onDone: (Result<Unit>) -> Unit) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            onDone(repository.createPasswordForGoogleAccount(uid, newPassword))
        }
    }

    fun changePassword(currentPassword: String, newPassword: String, onDone: (Result<String>) -> Unit) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            onDone(repository.changePassword(uid, currentPassword, newPassword))
        }
    }

    fun deleteMyAccount() {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.deleteAccount(uid)
            showToast("Your account deletion request has been processed.")
        }
    }

    @Suppress("MissingPermission")
    fun detectDeviceLocation() {
        viewModelScope.launch {
            _locationBusy.value = true
            _locationStatus.value = "Finding your location…"
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val context = getApplication<Application>()
                    val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                    val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
                    var best: Location? = null
                    for (provider in providers) {
                        val loc = runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
                        if (loc != null && (best == null || loc.accuracy < best.accuracy)) {
                            best = loc
                        }
                    }
                    if (best == null) {
                        throw IllegalStateException("Location is temporarily unavailable. Enter your city manually.")
                    }
                    val geocoder = Geocoder(context, Locale.getDefault())
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(best.latitude, best.longitude, 1)
                    val addr = addresses?.firstOrNull()
                        ?: throw IllegalStateException("Could not resolve street/city name. Enter your city manually.")
                    val parts = listOfNotNull(addr.subLocality, addr.locality, addr.adminArea).distinct()
                    DetectedLocationInfo(
                        displayName = parts.joinToString(", ").ifBlank { addr.countryName ?: "Current location" },
                        localArea = addr.subLocality.orEmpty(),
                        city = addr.locality.orEmpty(),
                        district = addr.subAdminArea.orEmpty(),
                        region = addr.adminArea.orEmpty(),
                        country = addr.countryName.orEmpty(),
                        countryCode = addr.countryCode.orEmpty()
                    )
                }
            }
            result.onSuccess { info ->
                _detectedLocation.value = info
                _locationQuery.value = info.displayName
                _locationStatus.value = "Your current location"
            }.onFailure { err ->
                _locationStatus.value = err.message ?: "Location lookup failed. Enter your city manually."
            }
            _locationBusy.value = false
        }
    }

    fun resolvePickedFile(uri: Uri): PickedFileInfo? {
        return copyUriToInternalStorage(getApplication(), uri, "file_${System.currentTimeMillis()}")
    }

    private fun copyUriToInternalStorage(context: Context, uri: Uri, fallbackName: String): PickedFileInfo? {
        return runCatching {
            val resolver = context.contentResolver
            var name = fallbackName
            var size = 0L
            resolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (cursor.moveToFirst()) {
                    if (nameIdx >= 0) name = cursor.getString(nameIdx) ?: fallbackName
                    if (sizeIdx >= 0) size = cursor.getLong(sizeIdx)
                }
            }
            val mime = resolver.getType(uri) ?: "application/octet-stream"
            val dir = File(context.filesDir, "prolink_media").apply { mkdirs() }
            val safeName = "${System.currentTimeMillis()}_${name.replace(Regex("[^A-Za-z0-9._-]"), "_")}"
            val outFile = File(dir, safeName)
            resolver.openInputStream(uri)?.use { input ->
                outFile.outputStream().use { output -> input.copyTo(output) }
            }
            val actualSize = if (size > 0L) size else outFile.length()
            PickedFileInfo(
                uriString = Uri.fromFile(outFile).toString(),
                displayName = name,
                mimeType = mime,
                sizeBytes = actualSize
            )
        }.getOrNull()
    }

    private fun rankDirectory(
        list: List<DirectoryProfessionalEntity>,
        query: String,
        location: String,
        detected: DetectedLocationInfo?
    ): List<DirectoryProfessionalEntity> {
        fun norm(v: String?) = (v ?: "").lowercase().replace(Regex("[^a-z0-9]+"), " ").trim()
        val q = query.trim().lowercase()
        val typed = norm(location)
        val targetArea = norm(detected?.localArea?.ifBlank { typed.split(" ").take(3).joinToString(" ") } ?: typed.split(" ").take(3).joinToString(" "))
        val targetCity = norm(detected?.city)
        val targetDistrict = norm(detected?.district)
        val targetRegion = norm(detected?.region)
        val targetCountryCode = detected?.countryCode?.uppercase().orEmpty()

        return list.mapIndexedNotNull { index, pro ->
            val searchable = "${pro.professionalName} ${pro.fullName} ${pro.category} ${pro.subcategory} ${pro.city} ${pro.localArea} ${pro.region} ${pro.skillsCsv} ${pro.about}".lowercase()
            if (q.isNotBlank() && !searchable.contains(q)) return@mapIndexedNotNull null

            val area = norm(pro.localArea)
            val city = norm(pro.city)
            val district = norm(pro.district)
            val region = norm(pro.region)
            val countryCode = pro.countryCode.uppercase()

            var proximity = 0
            if (targetArea.isNotBlank() && area.isNotBlank() && (area == targetArea || area.contains(targetArea) || targetArea.contains(area))) proximity = 600
            else if (targetCity.isNotBlank() && city.isNotBlank() && (city == targetCity || city.contains(targetCity) || targetCity.contains(city))) proximity = 500
            else if (targetDistrict.isNotBlank() && district.isNotBlank() && (district == targetDistrict || district.contains(targetDistrict) || targetDistrict.contains(district))) proximity = 400
            else if (targetRegion.isNotBlank() && region.isNotBlank() && (region == targetRegion || region.contains(targetRegion) || targetRegion.contains(region))) proximity = 300
            else if (targetCountryCode.isNotBlank() && countryCode == targetCountryCode) proximity = 200
            else if (typed.isNotBlank()) {
                val fields = listOf(pro.localArea, pro.city, pro.district, pro.region, pro.countryName).map(::norm)
                val matchIdx = fields.indexOfFirst { it.isNotBlank() && (it == typed || it.contains(typed) || typed.contains(it)) }
                proximity = if (matchIdx < 0) 0 else maxOf(100, 550 - matchIdx * 100)
            }
            Triple(pro, proximity, index)
        }.sortedWith(compareByDescending<Triple<DirectoryProfessionalEntity, Int, Int>> { it.second }.thenBy { it.third })
            .map { it.first }
    }
}
