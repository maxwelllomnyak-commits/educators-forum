package com.example.data

import android.content.Context
import com.example.R
import com.example.core.EducatorsConstants
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class EducatorsRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before continuing.")

    private fun requireUserEmail(): String =
        auth.currentUser?.email ?: "educator@unknown"

    private fun isBootstrappedAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email == EducatorsConstants.BOOTSTRAPPED_ADMIN_EMAIL
    }

    suspend fun ensureUserProfile(): Result<Unit> = runCatchingFirestore(OperationType.WRITE, "users") {
        val user = auth.currentUser ?: throw IllegalStateException("Not signed in")
        val docRef = db.collection("users").document(user.uid)
        val snap = docRef.get().await()
        if (!snap.exists()) {
            val payload = mapOf(
                "userId" to user.uid,
                "displayName" to (user.displayName?.takeIf { it.isNotBlank() } ?: "Educator").take(120),
                "email" to (user.email ?: "educator@unknown").take(200),
                "photoUrl" to user.photoUrl?.toString()?.take(600),
                "role" to "teacher",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
        }
    }

    suspend fun checkIsAdmin(userId: String): Boolean {
        if (isBootstrappedAdmin()) return true
        return try {
            db.collection("admins").document(userId).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/$userId")
            false
        }
    }

    fun observeProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { snap -> snap.toObject(UserProfile::class.java, ServerTimestampBehavior.ESTIMATE) }

    suspend fun updateProfile(
        displayName: String,
        schoolName: String,
        county: String,
        tscNumber: String
    ): Result<Unit> = runCatchingFirestore(OperationType.UPDATE, "users") {
        val uid = requireUserId()
        val updates = mutableMapOf<String, Any>(
            "displayName" to displayName.trim().ifBlank { "Educator" }.take(120),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (schoolName.isNotBlank()) updates["schoolName"] = schoolName.trim().take(160)
        if (county.isNotBlank()) updates["county"] = county.trim().take(80)
        if (tscNumber.isNotBlank()) updates["tscNumber"] = tscNumber.trim().take(40)
        db.collection("users").document(uid).update(updates).await()
    }

    fun observeResources(): Flow<List<TeachingResource>> =
        db.collection("resources")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snap -> snap.toObjects(TeachingResource::class.java, ServerTimestampBehavior.ESTIMATE) }

    fun observeSavedResources(userId: String): Flow<List<SavedResource>> =
        db.collection("users").document(userId).collection("saved_resources")
            .snapshots()
            .map { snap -> snap.toObjects(SavedResource::class.java, ServerTimestampBehavior.ESTIMATE) }

    fun observeRecentViews(userId: String): Flow<List<RecentView>> =
        db.collection("users").document(userId).collection("recent_views")
            .snapshots()
            .map { snap -> snap.toObjects(RecentView::class.java, ServerTimestampBehavior.ESTIMATE) }

    fun observeAiDrafts(userId: String): Flow<List<AiDraft>> =
        db.collection("users").document(userId).collection("ai_drafts")
            .snapshots()
            .map { snap -> snap.toObjects(AiDraft::class.java, ServerTimestampBehavior.ESTIMATE) }

    fun observeNotifications(userId: String): Flow<List<NotificationItem>> =
        db.collection("users").document(userId).collection("notifications")
            .snapshots()
            .map { snap -> snap.toObjects(NotificationItem::class.java, ServerTimestampBehavior.ESTIMATE) }

    fun observeUserOrders(userId: String): Flow<List<PaymentOrder>> =
        db.collection("orders")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap -> snap.toObjects(PaymentOrder::class.java, ServerTimestampBehavior.ESTIMATE) }

    fun observeAllOrders(): Flow<List<PaymentOrder>> =
        db.collection("orders")
            .snapshots()
            .map { snap -> snap.toObjects(PaymentOrder::class.java, ServerTimestampBehavior.ESTIMATE) }

    fun observeUserPurchases(userId: String): Flow<List<PurchaseRecord>> =
        db.collection("purchases")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap -> snap.toObjects(PurchaseRecord::class.java, ServerTimestampBehavior.ESTIMATE) }

    fun observeCommunityPosts(): Flow<List<CommunityPost>> =
        db.collection("community_posts")
            .snapshots()
            .map { snap -> snap.toObjects(CommunityPost::class.java, ServerTimestampBehavior.ESTIMATE) }

    fun observeAnnouncements(): Flow<List<Announcement>> =
        db.collection("announcements")
            .snapshots()
            .map { snap -> snap.toObjects(Announcement::class.java, ServerTimestampBehavior.ESTIMATE) }

    fun observeReports(): Flow<List<ModerationReport>> =
        db.collection("reports")
            .snapshots()
            .map { snap -> snap.toObjects(ModerationReport::class.java, ServerTimestampBehavior.ESTIMATE) }

    fun observeAuditLogs(): Flow<List<AuditLog>> =
        db.collection("audit_logs")
            .snapshots()
            .map { snap -> snap.toObjects(AuditLog::class.java, ServerTimestampBehavior.ESTIMATE) }

    suspend fun toggleSaveResource(resource: TeachingResource, currentlySaved: Boolean): Result<Unit> =
        runCatchingFirestore(OperationType.WRITE, "users/saved_resources/${resource.id}") {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
                .collection("saved_resources").document(resource.id)
            if (currentlySaved) {
                ref.delete().await()
            } else {
                val payload = mapOf(
                    "resourceId" to resource.id,
                    "title" to resource.title.take(200),
                    "category" to resource.category.take(120),
                    "grade" to resource.grade.take(60),
                    "learningArea" to resource.learningArea.take(120),
                    "priceKes" to resource.priceKes,
                    "fileType" to resource.fileType.take(20),
                    "createdAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
        }

    suspend fun recordRecentView(resource: TeachingResource): Result<Unit> =
        runCatchingFirestore(OperationType.WRITE, "users/recent_views/${resource.id}") {
            val uid = requireUserId()
            val payload = mapOf(
                "resourceId" to resource.id,
                "title" to resource.title.take(200),
                "category" to resource.category.take(120),
                "grade" to resource.grade.take(60),
                "priceKes" to resource.priceKes,
                "viewedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid)
                .collection("recent_views").document(resource.id)
                .set(payload).await()
        }

    suspend fun submitManualQrOrder(
        resource: TeachingResource,
        mpesaCode: String
    ): Result<String> = runCatchingFirestore(OperationType.CREATE, "orders") {
        val uid = requireUserId()
        val email = requireUserEmail()
        val cleanedCode = mpesaCode.trim().uppercase().take(30)
        require(cleanedCode.length >= 6) { "Enter a valid M-Pesa confirmation code (at least 6 characters)." }
        val orderRef = "EF-" + UUID.randomUUID().toString().replace("-", "").take(8).uppercase()
        val docRef = db.collection("orders").document()
        val payload = mapOf(
            "userId" to uid,
            "userEmail" to email,
            "resourceId" to resource.id,
            "resourceTitle" to resource.title.take(200),
            "amountKes" to resource.priceKes,
            "paymentMethod" to "QR_MANUAL",
            "mpesaCode" to cleanedCode,
            "status" to "PENDING_VERIFICATION",
            "orderRef" to orderRef,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        docRef.set(payload).await()
        orderRef
    }

    suspend fun createStkPushOrder(
        resource: TeachingResource,
        phoneNumber: String
    ): Result<String> = runCatchingFirestore(OperationType.CREATE, "orders") {
        val uid = requireUserId()
        val email = requireUserEmail()
        val normalizedPhone = normalizeKenyanPhone(phoneNumber)
            ?: throw IllegalArgumentException("Enter a valid Safaricom phone number (e.g. 0712345678 or 254712345678).")
        val orderRef = "EF-" + UUID.randomUUID().toString().replace("-", "").take(8).uppercase()
        val docRef = db.collection("orders").document()
        val payload = mapOf(
            "userId" to uid,
            "userEmail" to email,
            "resourceId" to resource.id,
            "resourceTitle" to resource.title.take(200),
            "amountKes" to resource.priceKes,
            "paymentMethod" to "STK_PUSH",
            "phoneNumber" to normalizedPhone,
            "status" to "AWAITING_BACKEND",
            "orderRef" to orderRef,
            "adminNote" to "Awaiting Daraja STK Push backend callback.",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        docRef.set(payload).await()
        orderRef
    }

    suspend fun recordDownload(resource: TeachingResource): Result<Unit> =
        runCatchingFirestore(OperationType.CREATE, "downloads") {
            val uid = requireUserId()
            val payload = mapOf(
                "userId" to uid,
                "resourceId" to resource.id,
                "resourceTitle" to resource.title.take(200),
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("downloads").document().set(payload).await()
            db.collection("resources").document(resource.id)
                .update(
                    mapOf(
                        "downloadCount" to FieldValue.increment(1),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
        }

    suspend fun saveAiDraft(
        toolType: String,
        title: String,
        grade: String,
        learningArea: String,
        strand: String,
        subStrand: String,
        content: String
    ): Result<Unit> = runCatchingFirestore(OperationType.CREATE, "users/ai_drafts") {
        val uid = requireUserId()
        val payload = mapOf(
            "userId" to uid,
            "toolType" to toolType.take(80),
            "title" to title.trim().ifBlank { "$grade $learningArea $toolType" }.take(200),
            "grade" to grade.take(60),
            "learningArea" to learningArea.take(120),
            "strand" to strand.trim().take(200).ifBlank { null },
            "subStrand" to subStrand.trim().take(200).ifBlank { null },
            "content" to content.take(60000),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }
        db.collection("users").document(uid).collection("ai_drafts").document().set(payload).await()
    }

    suspend fun deleteAiDraft(draftId: String): Result<Unit> =
        runCatchingFirestore(OperationType.DELETE, "users/ai_drafts/$draftId") {
            val uid = requireUserId()
            db.collection("users").document(uid).collection("ai_drafts").document(draftId).delete().await()
        }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> =
        runCatchingFirestore(OperationType.UPDATE, "users/notifications/$notificationId") {
            val uid = requireUserId()
            db.collection("users").document(uid)
                .collection("notifications").document(notificationId)
                .update("read", true).await()
        }

    suspend fun createCommunityPost(
        category: String,
        title: String,
        body: String,
        authorName: String
    ): Result<Unit> = runCatchingFirestore(OperationType.CREATE, "community_posts") {
        val uid = requireUserId()
        require(title.trim().length >= 3) { "Post title must be at least 3 characters." }
        require(body.trim().length >= 5) { "Post content must be at least 5 characters." }
        val payload = mapOf(
            "authorId" to uid,
            "authorName" to authorName.ifBlank { "Educator" }.take(120),
            "category" to category.take(60),
            "title" to title.trim().take(180),
            "body" to body.trim().take(5000),
            "likesCount" to 0L,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("community_posts").document().set(payload).await()
    }

    suspend fun likeCommunityPost(postId: String): Result<Unit> =
        runCatchingFirestore(OperationType.UPDATE, "community_posts/$postId") {
            requireUserId()
            db.collection("community_posts").document(postId)
                .update(
                    mapOf(
                        "likesCount" to FieldValue.increment(1),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
        }

    suspend fun deleteCommunityPost(postId: String): Result<Unit> =
        runCatchingFirestore(OperationType.DELETE, "community_posts/$postId") {
            requireUserId()
            db.collection("community_posts").document(postId).delete().await()
        }

    suspend fun reportCommunityPost(postId: String, reason: String): Result<Unit> =
        runCatchingFirestore(OperationType.CREATE, "reports") {
            val uid = requireUserId()
            require(reason.trim().length >= 3) { "Please provide a brief reason for reporting." }
            val payload = mapOf(
                "reporterId" to uid,
                "postId" to postId,
                "reason" to reason.trim().take(500),
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("reports").document().set(payload).await()
        }

    // --- Admin Actions ---

    suspend fun adminPublishResource(resource: TeachingResource): Result<String> =
        runCatchingFirestore(OperationType.CREATE, "resources") {
            val uid = requireUserId()
            require(resource.title.trim().length >= 2) { "Resource title is required." }
            require(resource.description.trim().length >= 2) { "Description is required." }
            val docRef = if (resource.id.isNotBlank()) {
                db.collection("resources").document(resource.id)
            } else {
                db.collection("resources").document()
            }
            val payload = mapOf(
                "title" to resource.title.trim().take(200),
                "description" to resource.description.trim().take(2000),
                "educationLevel" to resource.educationLevel.take(60),
                "grade" to resource.grade.take(60),
                "learningArea" to resource.learningArea.take(120),
                "strand" to resource.strand?.trim()?.take(200)?.ifBlank { null },
                "subStrand" to resource.subStrand?.trim()?.take(200)?.ifBlank { null },
                "term" to resource.term.take(30),
                "academicYear" to resource.academicYear.take(10),
                "category" to resource.category.take(120),
                "author" to resource.author.trim().ifBlank { "Educators Forum" }.take(120),
                "copyrightLicence" to resource.copyrightLicence.trim().ifBlank { "Educators Forum Licence" }.take(160),
                "fileType" to resource.fileType.uppercase().take(16),
                "fileSize" to resource.fileSize.ifBlank { "100 KB" }.take(30),
                "priceKes" to resource.priceKes.coerceAtLeast(0L),
                "verificationStatus" to resource.verificationStatus,
                "featured" to resource.featured,
                "downloadUrl" to resource.downloadUrl?.trim()?.take(800)?.ifBlank { null },
                "previewText" to resource.previewText?.trim()?.take(20000)?.ifBlank { null },
                "version" to resource.version.ifBlank { "1.0" }.take(20),
                "downloadCount" to resource.downloadCount.coerceAtLeast(0L),
                "uploadedBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            writeAuditLog("PUBLISH_RESOURCE", "resource", docRef.id, "Published: ${resource.title.take(120)}")
            docRef.id
        }

    suspend fun adminDeleteResource(resourceId: String, title: String): Result<Unit> =
        runCatchingFirestore(OperationType.DELETE, "resources/$resourceId") {
            requireUserId()
            db.collection("resources").document(resourceId).delete().await()
            writeAuditLog("DELETE_RESOURCE", "resource", resourceId, "Deleted: ${title.take(120)}")
        }

    suspend fun adminVerifyOrder(order: PaymentOrder, approve: Boolean, note: String): Result<Unit> =
        runCatchingFirestore(OperationType.UPDATE, "orders/${order.id}") {
            requireUserId()
            val newStatus = if (approve) "VERIFIED" else "REJECTED"
            val adminNote = note.trim().ifBlank {
                if (approve) "Payment verified by administrator." else "Payment could not be verified."
            }.take(500)

            val orderRef = db.collection("orders").document(order.id)
            val batch = db.batch()
            batch.update(
                orderRef,
                mapOf(
                    "status" to newStatus,
                    "adminNote" to adminNote,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (approve) {
                val resSnap = db.collection("resources").document(order.resourceId).get().await()
                val downloadUrl = resSnap.getString("downloadUrl")
                val purchaseId = "${order.userId}_${order.resourceId}"
                val purchasePayload = mapOf(
                    "userId" to order.userId,
                    "resourceId" to order.resourceId,
                    "resourceTitle" to order.resourceTitle.take(200),
                    "orderId" to order.id,
                    "amountKes" to order.amountKes,
                    "downloadUrl" to downloadUrl,
                    "createdAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                batch.set(db.collection("purchases").document(purchaseId), purchasePayload)
            }
            val notifRef = db.collection("users").document(order.userId)
                .collection("notifications").document()
            batch.set(
                notifRef,
                mapOf(
                    "userId" to order.userId,
                    "title" to if (approve) "Payment Verified — Unlocked!" else "Payment Rejected",
                    "message" to if (approve) {
                        "Order ${order.orderRef} for ${order.resourceTitle} is verified. Download now in your Library."
                    } else {
                        "Order ${order.orderRef}: $adminNote"
                    },
                    "type" to if (approve) "PAYMENT_OK" else "PAYMENT_FAILED",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            writeAuditLog(
                if (approve) "APPROVE_ORDER" else "REJECT_ORDER",
                "order",
                order.id,
                "Order ${order.orderRef} (${order.mpesaCode ?: order.phoneNumber ?: "N/A"}) -> $newStatus"
            )
        }

    suspend fun adminPublishAnnouncement(title: String, message: String, authorName: String): Result<Unit> =
        runCatchingFirestore(OperationType.CREATE, "announcements") {
            requireUserId()
            val ref = db.collection("announcements").document()
            ref.set(
                mapOf(
                    "title" to title.trim().take(180),
                    "message" to message.trim().take(1500),
                    "authorName" to authorName.ifBlank { "Administrator" }.take(120),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog("PUBLISH_ANNOUNCEMENT", "announcement", ref.id, title.take(120))
        }

    suspend fun adminResolveReport(reportId: String, status: String): Result<Unit> =
        runCatchingFirestore(OperationType.UPDATE, "reports/$reportId") {
            requireUserId()
            db.collection("reports").document(reportId).update("status", status).await()
            writeAuditLog("RESOLVE_REPORT", "report", reportId, "Status -> $status")
        }

    suspend fun adminBulkImportCsv(csvText: String): Result<Int> =
        runCatchingFirestore(OperationType.CREATE, "resources") {
            val uid = requireUserId()
            val lines = csvText.lines().map { it.trim() }.filter { it.isNotBlank() }
            require(lines.isNotEmpty()) { "Paste at least one CSV row: title,level,grade,learningArea,category,term,fileType,priceKes" }
            var imported = 0
            lines.take(50).forEach { line ->
                val cols = line.split(",").map { it.trim() }
                if (cols.size >= 5) {
                    val title = cols[0].take(200)
                    if (title.equals("title", ignoreCase = true)) return@forEach
                    val ref = db.collection("resources").document()
                    val price = cols.getOrNull(7)?.toLongOrNull()?.coerceAtLeast(0L) ?: 5L
                    ref.set(
                        mapOf(
                            "title" to title,
                            "description" to "Imported via CSV bulk upload for Kenyan CBE teaching.",
                            "educationLevel" to cols[1].ifBlank { "Primary" }.take(60),
                            "grade" to cols[2].ifBlank { "Grade 4" }.take(60),
                            "learningArea" to cols[3].ifBlank { "Mathematics" }.take(120),
                            "term" to cols.getOrNull(5)?.ifBlank { "Term 1" }?.take(30).orEmpty().ifBlank { "Term 1" },
                            "academicYear" to "2026",
                            "category" to cols[4].ifBlank { "Lesson plans" }.take(120),
                            "author" to "Educators Forum",
                            "copyrightLicence" to "Educators Forum Licence",
                            "fileType" to cols.getOrNull(6)?.uppercase()?.ifBlank { "PDF" }?.take(16).orEmpty().ifBlank { "PDF" },
                            "fileSize" to "250 KB",
                            "priceKes" to price,
                            "verificationStatus" to "PENDING",
                            "featured" to false,
                            "version" to "1.0",
                            "downloadCount" to 0L,
                            "uploadedBy" to uid,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    imported++
                }
            }
            if (imported > 0) {
                writeAuditLog("CSV_BULK_IMPORT", "resource", "batch", "Imported $imported resources")
            }
            imported
        }

    private suspend fun writeAuditLog(action: String, targetType: String, targetId: String, details: String) {
        val uid = auth.currentUser?.uid ?: return
        val email = auth.currentUser?.email ?: "admin@unknown"
        db.collection("audit_logs").document().set(
            mapOf(
                "actorUid" to uid,
                "actorEmail" to email,
                "action" to action.take(80),
                "targetType" to targetType.take(60),
                "targetId" to targetId.take(128),
                "details" to details.take(1000),
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    private suspend inline fun <T> runCatchingFirestore(
        op: OperationType,
        path: String,
        block: suspend () -> T
    ): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, op, path)
        Result.failure(e)
    }

    companion object {
        fun normalizeKenyanPhone(raw: String): String? {
            val digits = raw.filter { it.isDigit() }
            return when {
                digits.matches(Regex("^254[17]\\d{8}$")) -> digits
                digits.matches(Regex("^0[17]\\d{8}$")) -> "254" + digits.substring(1)
                digits.matches(Regex("^[17]\\d{8}$")) -> "254$digits"
                else -> null
            }
        }
    }
}
