package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProLinkDao {
    // Accounts
    @Query("SELECT * FROM user_accounts WHERE userId = :userId LIMIT 1")
    fun observeAccount(userId: String): Flow<UserAccountEntity?>

    @Query("SELECT * FROM user_accounts WHERE userId = :userId LIMIT 1")
    suspend fun getAccountById(userId: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE lower(email) = lower(:email) LIMIT 1")
    suspend fun getAccountByEmail(email: String): UserAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccount(account: UserAccountEntity)

    @Query("DELETE FROM user_accounts WHERE userId = :userId")
    suspend fun deleteAccount(userId: String)

    // Directory
    @Query("SELECT * FROM directory_professionals WHERE isPublished = 1 AND upper(countryCode) = upper(:countryCode) ORDER BY approvedAtMillis DESC")
    fun observeDirectoryByCountry(countryCode: String): Flow<List<DirectoryProfessionalEntity>>

    @Query("SELECT * FROM directory_professionals WHERE isSaved = 1 AND upper(countryCode) = upper(:countryCode) ORDER BY approvedAtMillis DESC")
    fun observeSavedProfessionals(countryCode: String): Flow<List<DirectoryProfessionalEntity>>

    @Query("SELECT * FROM directory_professionals WHERE id = :id LIMIT 1")
    suspend fun getProfessionalById(id: String): DirectoryProfessionalEntity?

    @Query("SELECT COUNT(*) FROM directory_professionals")
    suspend fun countDirectoryProfessionals(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfessionals(items: List<DirectoryProfessionalEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfessional(item: DirectoryProfessionalEntity)

    @Query("UPDATE directory_professionals SET isSaved = :saved WHERE id = :id")
    suspend fun setProfessionalSaved(id: String, saved: Boolean)

    // Portfolio
    @Query("SELECT * FROM portfolio_photos WHERE ownerUserId = :ownerUserId ORDER BY createdAtMillis DESC")
    fun observePortfolioPhotos(ownerUserId: String): Flow<List<PortfolioPhotoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPortfolioPhotos(photos: List<PortfolioPhotoEntity>)

    @Query("DELETE FROM portfolio_photos WHERE id = :photoId")
    suspend fun deletePortfolioPhoto(photoId: String)

    // Review records & profile change requests
    @Query("SELECT * FROM review_records WHERE userId = :userId ORDER BY submittedAtMillis DESC")
    fun observeReviewRecords(userId: String): Flow<List<ReviewRecordEntity>>

    @Query("SELECT * FROM review_records WHERE status = 'pending' ORDER BY submittedAtMillis DESC")
    fun observeAllPendingReviews(): Flow<List<ReviewRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviewRecord(record: ReviewRecordEntity)

    @Query("UPDATE review_records SET status = :status WHERE userId = :userId")
    suspend fun updateReviewStatusForUser(userId: String, status: String)

    @Query("SELECT * FROM profile_change_requests WHERE userId = :userId ORDER BY requestedAtMillis DESC")
    fun observeProfileChangeRequests(userId: String): Flow<List<ProfileChangeRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfileChangeRequest(request: ProfileChangeRequestEntity)

    // Work Requests, Messages & Invoices
    @Query("SELECT * FROM work_requests WHERE requesterUserId = :userId OR professionalUserId = :userId ORDER BY createdAtMillis DESC")
    fun observeWorkRequestsForUser(userId: String): Flow<List<WorkRequestEntity>>

    @Query("SELECT * FROM work_requests WHERE id = :requestId LIMIT 1")
    fun observeWorkRequest(requestId: String): Flow<WorkRequestEntity?>

    @Query("SELECT * FROM work_requests WHERE id = :requestId LIMIT 1")
    suspend fun getWorkRequest(requestId: String): WorkRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkRequest(request: WorkRequestEntity)

    @Query("UPDATE work_requests SET status = :status WHERE id = :requestId")
    suspend fun updateWorkRequestStatus(requestId: String, status: String)

    @Query("UPDATE work_requests SET professionalReadAtMillis = :readAt WHERE professionalUserId = :userId AND professionalReadAtMillis IS NULL")
    suspend fun markIncomingRequestsRead(userId: String, readAt: Long)

    @Query("SELECT COUNT(*) FROM work_requests WHERE professionalUserId = :userId AND professionalReadAtMillis IS NULL")
    fun observeUnreadWorkRequestCount(userId: String): Flow<Int>

    @Query("SELECT * FROM work_messages WHERE workRequestId = :workRequestId ORDER BY createdAtMillis ASC")
    fun observeWorkMessages(workRequestId: String): Flow<List<WorkMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkMessage(message: WorkMessageEntity)

    @Query("SELECT * FROM work_invoices WHERE workRequestId = :workRequestId ORDER BY createdAtMillis ASC")
    fun observeWorkInvoices(workRequestId: String): Flow<List<WorkInvoiceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkInvoice(invoice: WorkInvoiceEntity)

    @Query("UPDATE work_invoices SET status = :status WHERE id = :invoiceId")
    suspend fun updateWorkInvoiceStatus(invoiceId: String, status: String)

    // Support Chat
    @Query("SELECT * FROM support_messages WHERE userId = :userId ORDER BY createdAtMillis ASC")
    fun observeSupportMessages(userId: String): Flow<List<SupportMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupportMessage(message: SupportMessageEntity)

    @Query("UPDATE support_messages SET isReadByUser = 1 WHERE userId = :userId AND isReadByUser = 0")
    suspend fun markSupportMessagesReadByUser(userId: String)

    @Query("SELECT COUNT(*) FROM support_messages WHERE userId = :userId AND senderRole != 'user' AND isReadByUser = 0")
    fun observeUnreadSupportCount(userId: String): Flow<Int>

    @Query("SELECT * FROM support_tickets WHERE userId = :userId LIMIT 1")
    fun observeSupportTicket(userId: String): Flow<SupportTicketEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSupportTicket(ticket: SupportTicketEntity)
}
