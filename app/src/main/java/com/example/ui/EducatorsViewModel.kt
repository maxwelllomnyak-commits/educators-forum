package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiAssistantRepository
import com.example.data.AiDraft
import com.example.data.AiGeneratorRequest
import com.example.data.Announcement
import com.example.data.AuditLog
import com.example.data.CommunityPost
import com.example.data.EducatorsRepository
import com.example.data.ModerationReport
import com.example.data.NotificationItem
import com.example.data.PaymentOrder
import com.example.data.PurchaseRecord
import com.example.data.RecentView
import com.example.data.SavedResource
import com.example.data.TeachingResource
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DataState<out T> {
    data object Loading : DataState<Nothing>
    data class Success<T>(val data: T) : DataState<T>
    data class Error(val message: String) : DataState<Nothing>
}

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String) : AiUiState
    data class Success(val text: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

data class ResourceFilter(
    val query: String = "",
    val educationLevel: String = "All",
    val grade: String = "All",
    val category: String = "All",
    val learningArea: String = "All",
    val term: String = "All",
    val fileType: String = "All",
    val priceFilter: String = "All", // All, Free, KSh 5, Paid
    val sortBy: String = "Newest" // Newest, Most Downloaded, Price Low
)

@OptIn(ExperimentalCoroutinesApi::class)
class EducatorsViewModel(
    private val repository: EducatorsRepository,
    private val aiRepository: AiAssistantRepository,
    val currentUserId: String
) : ViewModel() {

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _filter = MutableStateFlow(ResourceFilter())
    val filter: StateFlow<ResourceFilter> = _filter.asStateFlow()

    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    private val _editableAiDraft = MutableStateFlow("")
    val editableAiDraft: StateFlow<String> = _editableAiDraft.asStateFlow()

    val profile: StateFlow<DataState<UserProfile?>> =
        repository.observeProfile(currentUserId).toDataState("profile")

    val resources: StateFlow<DataState<List<TeachingResource>>> =
        repository.observeResources().toDataState("resources")

    val savedResources: StateFlow<DataState<List<SavedResource>>> =
        repository.observeSavedResources(currentUserId).toDataState("saved_resources")

    val recentViews: StateFlow<DataState<List<RecentView>>> =
        repository.observeRecentViews(currentUserId).toDataState("recent_views")

    val aiDrafts: StateFlow<DataState<List<AiDraft>>> =
        repository.observeAiDrafts(currentUserId).toDataState("ai_drafts")

    val notifications: StateFlow<DataState<List<NotificationItem>>> =
        repository.observeNotifications(currentUserId).toDataState("notifications")

    val userOrders: StateFlow<DataState<List<PaymentOrder>>> =
        repository.observeUserOrders(currentUserId).toDataState("user_orders")

    val userPurchases: StateFlow<DataState<List<PurchaseRecord>>> =
        repository.observeUserPurchases(currentUserId).toDataState("user_purchases")

    val communityPosts: StateFlow<DataState<List<CommunityPost>>> =
        repository.observeCommunityPosts().toDataState("community_posts")

    val announcements: StateFlow<DataState<List<Announcement>>> =
        repository.observeAnnouncements().toDataState("announcements")

    // Admin-only streams gated behind isAdmin check so teachers never trigger PERMISSION_DENIED
    val adminAllOrders: StateFlow<DataState<List<PaymentOrder>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeAllOrders() else flowOf(emptyList())
        }.toDataState("admin_orders")

    val adminReports: StateFlow<DataState<List<ModerationReport>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeReports() else flowOf(emptyList())
        }.toDataState("admin_reports")

    val adminAuditLogs: StateFlow<DataState<List<AuditLog>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeAuditLogs() else flowOf(emptyList())
        }.toDataState("admin_audit_logs")

    init {
        viewModelScope.launch {
            repository.ensureUserProfile()
            _isAdmin.value = repository.checkIsAdmin(currentUserId)
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun postFeedback(msg: String) {
        _feedbackMessage.value = msg
    }

    fun updateFilter(transform: (ResourceFilter) -> ResourceFilter) {
        _filter.value = transform(_filter.value)
    }

    fun resetFilters() {
        _filter.value = ResourceFilter()
    }

    fun updateEditableAiDraft(text: String) {
        _editableAiDraft.value = text
    }

    fun saveProfile(displayName: String, schoolName: String, county: String, tscNumber: String) {
        viewModelScope.launch {
            repository.updateProfile(displayName, schoolName, county, tscNumber)
                .onSuccess { _feedbackMessage.value = "Profile updated." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to update profile." }
        }
    }

    fun toggleSave(resource: TeachingResource, isSaved: Boolean) {
        viewModelScope.launch {
            repository.toggleSaveResource(resource, isSaved)
                .onSuccess {
                    _feedbackMessage.value = if (isSaved) "Removed from library." else "Saved to your library."
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not update bookmark." }
        }
    }

    fun onResourceOpened(resource: TeachingResource) {
        viewModelScope.launch {
            repository.recordRecentView(resource)
        }
    }

    fun submitManualQrPayment(resource: TeachingResource, mpesaCode: String, onDone: (String) -> Unit) {
        viewModelScope.launch {
            repository.submitManualQrOrder(resource, mpesaCode)
                .onSuccess { orderRef ->
                    _feedbackMessage.value = "Order $orderRef submitted (PENDING VERIFICATION)."
                    onDone(orderRef)
                }
                .onFailure {
                    _feedbackMessage.value = it.localizedMessage ?: "Failed to submit payment confirmation."
                }
        }
    }

    fun submitStkPushOrder(resource: TeachingResource, phoneNumber: String, onDone: (String) -> Unit) {
        viewModelScope.launch {
            repository.createStkPushOrder(resource, phoneNumber)
                .onSuccess { orderRef ->
                    _feedbackMessage.value = "STK order $orderRef created. Daraja server callback required to unlock."
                    onDone(orderRef)
                }
                .onFailure {
                    _feedbackMessage.value = it.localizedMessage ?: "Failed to create M-Pesa order."
                }
        }
    }

    fun logDownload(resource: TeachingResource) {
        viewModelScope.launch {
            repository.recordDownload(resource)
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    fun generateAiDraft(request: AiGeneratorRequest) {
        viewModelScope.launch {
            _aiState.value = AiUiState.Loading
            try {
                val result = aiRepository.generateDraftStream(request) { partial ->
                    if (partial.isNotEmpty()) {
                        _aiState.value = AiUiState.Streaming(partial)
                        _editableAiDraft.value = partial
                    }
                }
                if (result.isNotBlank()) {
                    _editableAiDraft.value = result
                    _aiState.value = AiUiState.Success(result)
                } else {
                    _aiState.value = AiUiState.Error("The AI model returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI generation timed out", e)
                _aiState.value = AiUiState.Error("Generation timed out. Please simplify your prompt and try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI generation failed", e)
                _aiState.value = AiUiState.Error(e.localizedMessage ?: "AI generation failed. Check connection and try again.")
            }
        }
    }

    fun saveCurrentAiDraft(toolType: String, grade: String, learningArea: String, strand: String, subStrand: String) {
        val text = _editableAiDraft.value.trim()
        if (text.isBlank()) {
            _feedbackMessage.value = "Generate a draft before saving."
            return
        }
        viewModelScope.launch {
            repository.saveAiDraft(
                toolType = toolType,
                title = "$grade $learningArea — $toolType",
                grade = grade,
                learningArea = learningArea,
                strand = strand,
                subStrand = subStrand,
                content = text
            ).onSuccess {
                _feedbackMessage.value = "AI draft saved to your personal library."
            }.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "Failed to save AI draft."
            }
        }
    }

    fun deleteAiDraft(draftId: String) {
        viewModelScope.launch {
            repository.deleteAiDraft(draftId)
                .onSuccess { _feedbackMessage.value = "Draft deleted." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to delete draft." }
        }
    }

    fun createPost(category: String, title: String, body: String, authorName: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.createCommunityPost(category, title, body, authorName)
                .onSuccess {
                    _feedbackMessage.value = "Post published to Educators Forum."
                    onDone()
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not publish post." }
        }
    }

    fun likePost(postId: String) {
        viewModelScope.launch {
            repository.likeCommunityPost(postId)
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not like post." }
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            repository.deleteCommunityPost(postId)
                .onSuccess { _feedbackMessage.value = "Post deleted." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not delete post." }
        }
    }

    fun reportPost(postId: String, reason: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.reportCommunityPost(postId, reason)
                .onSuccess {
                    _feedbackMessage.value = "Report submitted for moderator review."
                    onDone()
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to submit report." }
        }
    }

    // --- Admin Actions ---

    fun publishResource(resource: TeachingResource, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.adminPublishResource(resource)
                .onSuccess {
                    _feedbackMessage.value = "Resource published to marketplace."
                    onDone()
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to publish resource." }
        }
    }

    fun deleteResource(resource: TeachingResource) {
        viewModelScope.launch {
            repository.adminDeleteResource(resource.id, resource.title)
                .onSuccess { _feedbackMessage.value = "Resource removed." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to remove resource." }
        }
    }

    fun verifyOrder(order: PaymentOrder, approve: Boolean, note: String) {
        viewModelScope.launch {
            repository.adminVerifyOrder(order, approve, note)
                .onSuccess {
                    _feedbackMessage.value = if (approve) {
                        "Order ${order.orderRef} verified & document unlocked."
                    } else {
                        "Order ${order.orderRef} rejected."
                    }
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Order update failed." }
        }
    }

    fun publishAnnouncement(title: String, message: String, authorName: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.adminPublishAnnouncement(title, message, authorName)
                .onSuccess {
                    _feedbackMessage.value = "Announcement published."
                    onDone()
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to publish announcement." }
        }
    }

    fun resolveReport(reportId: String, status: String) {
        viewModelScope.launch {
            repository.adminResolveReport(reportId, status)
                .onSuccess { _feedbackMessage.value = "Report marked $status." }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to update report." }
        }
    }

    fun bulkImportCsv(csvText: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.adminBulkImportCsv(csvText)
                .onSuccess { count ->
                    _feedbackMessage.value = "Imported $count resources from CSV."
                    onDone()
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "CSV import failed." }
        }
    }

    private fun <T> Flow<T>.toDataState(label: String): StateFlow<DataState<T>> =
        this.map<T, DataState<T>> { DataState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(DataState.Error(rootError.localizedMessage ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = DataState.Loading
            )

    private companion object {
        const val TAG = "EducatorsVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
