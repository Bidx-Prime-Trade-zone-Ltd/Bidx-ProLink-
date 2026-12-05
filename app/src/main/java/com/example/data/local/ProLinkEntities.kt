package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey val userId: String,
    val email: String,
    val passwordHash: String,
    val authProvider: String = "email", // "email" or "google"
    val fullName: String = "",
    val title: String = "",
    val dateOfBirth: String = "",
    val phone: String = "",
    val whatsapp: String = "",
    val homeCountryCode: String = "",
    val homeCountryIso3: String = "",
    val homeCountryName: String = "",
    val preferredLanguage: String = "en",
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
    val skillsCsv: String = "",
    val about: String = "",
    val businessPhone: String = "",
    val businessEmail: String = "",
    val website: String = "",
    val businessAddress: String = "",
    val portraitUri: String = "",
    val onboardingStatus: String = "", // "", "submitted_for_review", "approved"
    val legalReviewStatus: String = "",
    val businessReviewStatus: String = "",
    val approvedAtMillis: Long? = null,
    val lockUntilMillis: Long? = null,
    val membershipStartsAtMillis: Long? = null,
    val membershipExpiresAtMillis: Long? = null
)

@Entity(tableName = "directory_professionals")
data class DirectoryProfessionalEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val professionalName: String,
    val category: String,
    val subcategory: String,
    val experience: String,
    val skillsCsv: String,
    val about: String,
    val countryCode: String,
    val countryName: String,
    val region: String,
    val district: String,
    val city: String,
    val localArea: String,
    val businessPhone: String,
    val whatsapp: String,
    val portraitUri: String = "",
    val isPublished: Boolean = true,
    val approvedAtMillis: Long = System.currentTimeMillis(),
    val completedJobs: Int = 0,
    val ratingLabel: String = "New",
    val reviewCount: Int = 0,
    val isSaved: Boolean = false
)

@Entity(tableName = "portfolio_photos")
data class PortfolioPhotoEntity(
    @PrimaryKey val id: String,
    val ownerUserId: String,
    val imageUri: String,
    val caption: String,
    val isPublic: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "review_records")
data class ReviewRecordEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val section: String, // "legal_identity" or "professional_profile"
    val status: String, // "pending", "approved", "rejected"
    val summary: String,
    val documentUrisCsv: String = "",
    val submittedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "profile_change_requests")
data class ProfileChangeRequestEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val summary: String,
    val status: String = "pending",
    val requestedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "work_requests")
data class WorkRequestEntity(
    @PrimaryKey val id: String,
    val requesterUserId: String,
    val requesterName: String,
    val professionalUserId: String,
    val professionalName: String,
    val jobDescription: String,
    val preferredDate: String,
    val jobLocation: String,
    val status: String = "pending", // "pending", "accepted", "declined", "cancelled", "completed"
    val createdAtMillis: Long = System.currentTimeMillis(),
    val professionalReadAtMillis: Long? = null,
    val requesterReadAtMillis: Long? = null
)

@Entity(tableName = "work_messages")
data class WorkMessageEntity(
    @PrimaryKey val id: String,
    val workRequestId: String,
    val senderUserId: String,
    val senderName: String,
    val body: String,
    val attachmentUri: String? = null,
    val attachmentName: String? = null,
    val attachmentMimeType: String? = null,
    val attachmentSizeBytes: Long = 0L,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val recipientReadAtMillis: Long? = null
)

@Serializable
data class InvoiceLineItem(
    val description: String,
    val quantity: Double,
    val unit: String,
    val unitPrice: Double,
    val lineTotal: Double
)

@Entity(tableName = "work_invoices")
data class WorkInvoiceEntity(
    @PrimaryKey val id: String,
    val workRequestId: String,
    val invoiceNumber: String,
    val senderUserId: String,
    val invoiceDate: String,
    val dueDate: String,
    val currency: String,
    val fromName: String,
    val fromAddress: String,
    val fromContact: String,
    val billToName: String,
    val billToAddress: String,
    val lineItemsJson: String,
    val subtotal: Double,
    val discountAmount: Double,
    val taxPercent: Double,
    val taxAmount: Double,
    val totalAmount: Double,
    val notes: String,
    val status: String = "sent", // "sent", "accepted", "declined", "paid"
    val createdAtMillis: Long = System.currentTimeMillis(),
    val recipientReadAtMillis: Long? = null
)

@Entity(tableName = "support_messages")
data class SupportMessageEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val senderRole: String, // "user", "ai", "admin", "system"
    val content: String,
    val attachmentName: String? = null,
    val attachmentMimeType: String? = null,
    val attachmentSizeBytes: Long = 0L,
    val pinnedForAdmin: Boolean = false,
    val isReadByUser: Boolean = true,
    val isReadByAdmin: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "support_tickets")
data class SupportTicketEntity(
    @PrimaryKey val userId: String,
    val status: String = "ai_active", // "ai_active", "admin_requested", "admin_attending", "resolved"
    val updatedAtMillis: Long = System.currentTimeMillis()
)
