package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val schoolName: String? = null,
    val county: String? = null,
    val tscNumber: String? = null,
    val role: String = "teacher",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TeachingResource(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val educationLevel: String = "Primary",
    val grade: String = "Grade 4",
    val learningArea: String = "Mathematics",
    val strand: String? = null,
    val subStrand: String? = null,
    val term: String = "Term 1",
    val academicYear: String = "2026",
    val category: String = "Lesson plans",
    val author: String = "",
    val copyrightLicence: String = "Educators Forum Licence",
    val fileType: String = "PDF",
    val fileSize: String = "0 KB",
    val priceKes: Long = 5L,
    val verificationStatus: String = "VERIFIED",
    val featured: Boolean = false,
    val downloadUrl: String? = null,
    val previewText: String? = null,
    val version: String = "1.0",
    val downloadCount: Long = 0L,
    val uploadedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedResource(
    @DocumentId val id: String = "",
    val resourceId: String = "",
    val title: String = "",
    val category: String = "",
    val grade: String = "",
    val learningArea: String = "",
    val priceKes: Long = 5L,
    val fileType: String = "PDF",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RecentView(
    @DocumentId val id: String = "",
    val resourceId: String = "",
    val title: String = "",
    val category: String = "",
    val grade: String = "",
    val priceKes: Long = 5L,
    @ServerTimestamp val viewedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiDraft(
    @DocumentId val id: String = "",
    val userId: String = "",
    val toolType: String = "Lesson Plan",
    val title: String = "",
    val grade: String = "Grade 4",
    val learningArea: String = "Mathematics",
    val strand: String? = null,
    val subStrand: String? = null,
    val content: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "INFO",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaymentOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val resourceId: String = "",
    val resourceTitle: String = "",
    val amountKes: Long = 5L,
    val paymentMethod: String = "QR_MANUAL",
    val phoneNumber: String? = null,
    val mpesaCode: String? = null,
    val status: String = "PENDING_VERIFICATION",
    val orderRef: String = "",
    val adminNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PurchaseRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val resourceId: String = "",
    val resourceTitle: String = "",
    val orderId: String = "",
    val amountKes: Long = 5L,
    val downloadUrl: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DownloadLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val resourceId: String = "",
    val resourceTitle: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val category: String = "Discussions",
    val title: String = "",
    val body: String = "",
    val likesCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ModerationReport(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val postId: String = "",
    val reason: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val authorName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLog(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val actorEmail: String = "",
    val action: String = "",
    val targetType: String = "",
    val targetId: String = "",
    val details: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
