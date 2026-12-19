package com.devekene.happyplace.data.remote

import android.content.Context
import com.devekene.happyplace.R
import com.devekene.happyplace.data.local.AnonymousSubProgressEntity
import com.devekene.happyplace.data.local.AppGateState
import com.devekene.happyplace.data.local.AppNotificationEntity
import com.devekene.happyplace.data.local.ChatMediaType
import com.devekene.happyplace.data.local.ChatThreadSummary
import com.devekene.happyplace.data.local.CustomPlayItemEntity
import com.devekene.happyplace.data.local.DecryptedMessage
import com.devekene.happyplace.data.local.DevotionRewardEntity
import com.devekene.happyplace.data.local.KinkChecklistEntity
import com.devekene.happyplace.data.local.KinkConsentStatus
import com.devekene.happyplace.data.local.KycReviewStatus
import com.devekene.happyplace.data.local.ManagedMemberEntity
import com.devekene.happyplace.data.local.MasterDirectiveEntity
import com.devekene.happyplace.data.local.MemberAccountStatus
import com.devekene.happyplace.data.local.MemoryTagEntity
import com.devekene.happyplace.data.local.MoodLogEntity
import com.devekene.happyplace.data.local.ProfileVisibility
import com.devekene.happyplace.data.local.PreferencesManager
import com.devekene.happyplace.data.local.RitualEventEntity
import com.devekene.happyplace.data.local.SafewordLevel
import com.devekene.happyplace.data.local.SelfFocusCategory
import com.devekene.happyplace.data.local.SelfFocusEntryEntity
import com.devekene.happyplace.data.local.TimedChallengeEntity
import com.devekene.happyplace.data.local.UserProfileEntity
import com.devekene.happyplace.data.local.VaultMediaEntity
import com.devekene.happyplace.security.CryptoManager
import com.devekene.happyplace.security.GoogleAuthHelper
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

private data class CloudUserDoc(
    val uid: String,
    val email: String,
    val handle: String,
    val displayName: String,
    val bio: String,
    val interestsCsv: String,
    val boundariesNote: String,
    val city: String,
    val roleFocus: String,
    val visibilityMode: String,
    val kycStatus: String,
    val identityVerified: Boolean,
    val kycFullName: String,
    val kycIdType: String,
    val kycPhotoUri: String,
    val accountStatus: String,
    val devotionPoints: Int,
    val bratLevel: Int,
    val currentMood: String,
    val safewordLevel: String,
    val agreementSigned: Boolean,
    val agreementInitials: String,
    val agreementSignedAt: Long,
    val sceneAgreementSignedAt: Long,
    val sceneAgreementNotes: String,
    val subDropReminderAt: Long,
    val subDropCareNote: String,
    val safetyTimerEndAt: Long,
    val safetyTrustedContact: String,
    val safetyLocationNote: String,
    val lastActiveLabel: String,
    val createdAtMillis: Long
)

@OptIn(ExperimentalCoroutinesApi::class)
class FirestoreHappyPlaceRepository(
    private val db: FirebaseFirestore,
    private val prefs: PreferencesManager,
    val crypto: CryptoManager,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        prefs = PreferencesManager(context.applicationContext),
        crypto = CryptoManager(),
        auth = Firebase.auth
    )

    // Maps stable UI Long IDs -> (ownerUid, firestoreDocId) for seamless delete/update actions
    private val selfFocusIdMap = ConcurrentHashMap<Long, String>()
    private val kinkIdMap = ConcurrentHashMap<Long, String>()
    private val vaultIdMap = ConcurrentHashMap<Long, Pair<String, String>>()
    private val ritualIdMap = ConcurrentHashMap<Long, String>()
    private val customPlayIdMap = ConcurrentHashMap<Long, String>()
    private val memoryIdMap = ConcurrentHashMap<Long, String>()
    private val notifIdMap = ConcurrentHashMap<Long, String>()
    private val messageIdMap = ConcurrentHashMap<Long, Pair<String, String>>()
    private val challengeOwnerMap = ConcurrentHashMap<String, String>()
    private val directiveOwnerMap = ConcurrentHashMap<String, String>()

    private fun currentUser(): FirebaseUser? = auth.currentUser

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun isMasterAdminSession(): Boolean = GoogleAuthHelper.isMasterAdminUser(auth.currentUser)

    fun currentMasterThreadId(): String = "dm_${requireUserId()}"

    // --- Cloud User Document Stream ---
    private fun observeCurrentCloudUser(uid: String): Flow<CloudUserDoc?> {
        val path = "users/$uid"
        return db.collection("users").document(uid)
            .snapshots()
            .map { snap -> if (snap.exists()) parseCloudUserDoc(snap) else null }
            .catch { err ->
                if (err is CancellationException) {
                    val cause = err.cause
                    if (cause is FirebaseFirestoreException) {
                        handleFirestoreError(cause, OperationType.GET, path)
                    }
                    throw err
                }
                handleFirestoreError(err, OperationType.GET, path)
                emit(null)
            }
    }

    /**
     * Combines device-only privacy preferences (DataStore) with live Cloud Firestore account state.
     */
    val gateState: Flow<AppGateState> = auth.currentUser?.uid?.let { uid ->
        combine(prefs.gateState, observeCurrentCloudUser(uid)) { local, cloud ->
            val firebaseUser = auth.currentUser
            val isMaster = GoogleAuthHelper.isMasterAdminUser(firebaseUser)
            if (cloud == null) {
                local.copy(
                    isLoggedIn = firebaseUser != null,
                    isMasterAdmin = isMaster,
                    accountCreated = firebaseUser != null,
                    registeredEmail = firebaseUser?.email.orEmpty(),
                    registeredHandle = local.registeredHandle
                )
            } else {
                local.copy(
                    agreementSigned = local.agreementSigned || cloud.agreementSigned,
                    agreementInitials = local.agreementInitials.ifBlank { cloud.agreementInitials },
                    agreementSignedAt = if (local.agreementSignedAt > 0L) local.agreementSignedAt else cloud.agreementSignedAt,
                    identityVerified = cloud.identityVerified,
                    kycStatus = cloud.kycStatus,
                    idDocumentType = cloud.kycIdType,
                    accountCreated = true,
                    registeredEmail = cloud.email,
                    registeredHandle = cloud.handle,
                    isLoggedIn = firebaseUser != null,
                    isMasterAdmin = isMaster,
                    localAccountStatus = cloud.accountStatus,
                    currentMood = cloud.currentMood,
                    devotionPoints = cloud.devotionPoints,
                    bratLevel = cloud.bratLevel,
                    safewordLevel = cloud.safewordLevel,
                    sceneAgreementSignedAt = cloud.sceneAgreementSignedAt,
                    sceneAgreementNotes = cloud.sceneAgreementNotes,
                    subDropReminderAt = cloud.subDropReminderAt,
                    subDropCareNote = cloud.subDropCareNote,
                    safetyTimerEndAt = cloud.safetyTimerEndAt,
                    safetyTrustedContact = cloud.safetyTrustedContact,
                    safetyLocationNote = cloud.safetyLocationNote
                )
            }
        }
    } ?: prefs.gateState.map { local ->
        local.copy(isLoggedIn = false, isMasterAdmin = false)
    }

    val userProfile: Flow<UserProfileEntity?> = auth.currentUser?.uid?.let { uid ->
        combine(observeCurrentCloudUser(uid), prefs.gateState) { cloud, local ->
            cloud?.let {
                UserProfileEntity(
                    uid = it.uid,
                    handle = it.handle,
                    displayName = it.displayName,
                    email = it.email,
                    city = it.city,
                    roleFocus = it.roleFocus,
                    bio = it.bio,
                    interestsCsv = it.interestsCsv,
                    boundariesNote = it.boundariesNote,
                    visibilityMode = it.visibilityMode,
                    ageVerified18Plus = it.identityVerified,
                    humanVerified = it.identityVerified,
                    biometricLocked = local.biometricEnrolled,
                    createdAt = it.createdAtMillis
                )
            }
        }
    } ?: flowOf(null)

    /**
     * Master Super Admin live roster of all submissives in `/users`.
     * Never attaches a `/users` list listener for non-admin accounts (matches firestore.rules).
     */
    val managedMembers: Flow<List<ManagedMemberEntity>> =
        if (isMasterAdminSession()) {
            val adminUid = auth.currentUser?.uid
            db.collection("users")
                .snapshots()
                .map { snapshot ->
                    snapshot.documents
                        .mapNotNull { doc -> parseCloudUserDoc(doc) }
                        .filter { it.uid != adminUid && !it.email.equals(GoogleAuthHelper.MASTER_ADMIN_EMAIL, ignoreCase = true) }
                        .map { doc ->
                            ManagedMemberEntity(
                                memberId = doc.uid,
                                email = doc.email,
                                handle = doc.handle,
                                displayName = doc.displayName,
                                city = doc.city.ifBlank { "Private Sanctuary" },
                                roleFocus = doc.roleFocus.ifBlank { "Devoted Submissive" },
                                kycStatus = doc.kycStatus,
                                kycFullName = doc.kycFullName,
                                kycIdType = doc.kycIdType,
                                kycPhotoUri = doc.kycPhotoUri,
                                accountStatus = doc.accountStatus,
                                currentMood = doc.currentMood,
                                safewordLevel = doc.safewordLevel,
                                devotionPoints = doc.devotionPoints,
                                obedienceStreakDays = (doc.devotionPoints / 15).coerceAtLeast(1),
                                bratLevel = doc.bratLevel,
                                threadId = "dm_${doc.uid}",
                                lastActiveLabel = doc.lastActiveLabel.ifBlank { "Synced via Cloud" },
                                isLocalUser = false
                            )
                        }
                        .sortedByDescending { it.kycStatus == KycReviewStatus.PENDING.name }
                }
                .catch { err ->
                    handleFlowError(err, OperationType.LIST, "users")
                    emit(emptyList())
                }
        } else {
            flowOf(emptyList())
        }

    val selfFocusEntries: Flow<List<SelfFocusEntryEntity>> = auth.currentUser?.uid?.let { uid ->
        val path = "users/$uid/selfFocus"
        db.collection("users").document(uid).collection("selfFocus")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    val longId = stableLongId(doc.id)
                    selfFocusIdMap[longId] = doc.id
                    SelfFocusEntryEntity(
                        id = longId,
                        category = safeEnumName<SelfFocusCategory>(data["category"] as? String, SelfFocusCategory.KINK.name),
                        title = data["title"] as? String ?: return@mapNotNull null,
                        reflectionNote = data["reflectionNote"] as? String ?: "",
                        focusLevel = data["focusLevel"] as? String ?: "Exploring",
                        isCompleted = data["completed"] as? Boolean ?: false,
                        createdAt = timestampMillis(doc, "createdAt")
                    )
                }
            }
            .catch { err ->
                handleFlowError(err, OperationType.LIST, path)
                emit(emptyList())
            }
    } ?: flowOf(emptyList())

    val anonymousSubProgress: Flow<List<AnonymousSubProgressEntity>> =
        if (auth.currentUser != null) {
            db.collection("anonymousProgress")
                .whereEqualTo("anonymous", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        val data = doc.data ?: return@mapNotNull null
                        AnonymousSubProgressEntity(
                            id = doc.id,
                            anonymousCode = data["codename"] as? String ?: "Submissive",
                            milestoneTitle = data["milestoneTitle"] as? String ?: return@mapNotNull null,
                            focusArea = data["focusTag"] as? String ?: "Devotion",
                            streakDays = (data["streakDays"] as? Number)?.toInt() ?: 1,
                            completionPercent = (data["completionPercent"] as? Number)?.toInt() ?: 50,
                            updatedLabel = formatRelativeLabel(timestampMillis(doc, "updatedAt"))
                        )
                    }.sortedByDescending { it.streakDays }
                }
                .catch { err ->
                    handleFlowError(err, OperationType.LIST, "anonymousProgress")
                    emit(emptyList())
                }
        } else {
            flowOf(emptyList())
        }

    val masterDirectives: Flow<List<MasterDirectiveEntity>> =
        if (isMasterAdminSession()) {
            managedMembers.flatMapLatest { members ->
                val targetMembers = members.take(10)
                if (targetMembers.isEmpty()) flowOf(emptyList())
                else combine(targetMembers.map { m -> observeDirectivesForUser(m.memberId) }) { arrays ->
                    arrays.flatMap { it.toList() }
                }
            }
        } else {
            auth.currentUser?.uid?.let { uid -> observeDirectivesForUser(uid) } ?: flowOf(emptyList())
        }

    private fun observeDirectivesForUser(uid: String): Flow<List<MasterDirectiveEntity>> {
        val path = "users/$uid/directives"
        return db.collection("users").document(uid).collection("directives")
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    directiveOwnerMap[doc.id] = uid
                    MasterDirectiveEntity(
                        id = doc.id,
                        title = data["title"] as? String ?: return@mapNotNull null,
                        guidance = data["instructions"] as? String ?: "",
                        category = data["cadence"] as? String ?: "Daily Ritual",
                        isAcknowledged = true,
                        isCompleted = data["completed"] as? Boolean ?: false,
                        proofUri = data["proofUri"] as? String,
                        proofNote = data["proofNote"] as? String,
                        proofApprovedByMaster = data["proofApprovedByMaster"] as? Boolean ?: false
                    )
                }
            }
            .catch { err ->
                handleFlowError(err, OperationType.LIST, path)
                emit(emptyList())
            }
    }

    val timedChallenges: Flow<List<TimedChallengeEntity>> =
        if (isMasterAdminSession()) {
            managedMembers.flatMapLatest { members ->
                val targetMembers = members.take(10)
                if (targetMembers.isEmpty()) flowOf(emptyList())
                else combine(targetMembers.map { m -> observeTimedChallengesForUser(m.memberId) }) { arrays ->
                    arrays.flatMap { it.toList() }
                }
            }
        } else {
            auth.currentUser?.uid?.let { uid -> observeTimedChallengesForUser(uid) } ?: flowOf(emptyList())
        }

    private fun observeTimedChallengesForUser(uid: String): Flow<List<TimedChallengeEntity>> {
        val path = "users/$uid/timedChallenges"
        return db.collection("users").document(uid).collection("timedChallenges")
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    challengeOwnerMap[doc.id] = uid
                    TimedChallengeEntity(
                        id = doc.id,
                        title = data["title"] as? String ?: return@mapNotNull null,
                        instructions = data["instructions"] as? String ?: "",
                        durationSeconds = (data["durationSeconds"] as? Number)?.toInt() ?: 180,
                        pointsReward = (data["pointsReward"] as? Number)?.toInt() ?: 20,
                        isCompleted = data["completed"] as? Boolean ?: false,
                        completedAt = timestampMillis(doc, "updatedAt"),
                        proofUri = data["proofUri"] as? String,
                        proofNote = data["proofNote"] as? String,
                        proofApprovedByMaster = data["proofApprovedByMaster"] as? Boolean ?: false,
                        assignedByMaster = data["assignedByMaster"] as? Boolean ?: false
                    )
                }
            }
            .catch { err ->
                handleFlowError(err, OperationType.LIST, path)
                emit(emptyList())
            }
    }

    val vaultMedia: Flow<List<VaultMediaEntity>> =
        if (isMasterAdminSession()) {
            managedMembers.flatMapLatest { members ->
                val targetMembers = members.take(10)
                if (targetMembers.isEmpty()) flowOf(emptyList())
                else combine(targetMembers.map { m -> observeVaultMediaForUser(m.memberId) }) { arrays ->
                    arrays.flatMap { it.toList() }
                }
            }
        } else {
            auth.currentUser?.uid?.let { uid -> observeVaultMediaForUser(uid) } ?: flowOf(emptyList())
        }

    private fun observeVaultMediaForUser(uid: String): Flow<List<VaultMediaEntity>> {
        val path = "users/$uid/vaultMedia"
        return db.collection("users").document(uid).collection("vaultMedia")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    val longId = stableLongId("${uid}_${doc.id}")
                    vaultIdMap[longId] = uid to doc.id
                    VaultMediaEntity(
                        id = longId,
                        title = data["title"] as? String ?: return@mapNotNull null,
                        caption = data["caption"] as? String ?: "",
                        category = data["folder"] as? String ?: "Boudoir",
                        folder = data["folder"] as? String ?: "Boudoir",
                        imageUri = data["mediaUri"] as? String,
                        bundledResName = data["drawableKey"] as? String,
                        isBlurredByDefault = data["blurredByDefault"] as? Boolean ?: true,
                        isMasterOutfitPick = data["masterOutfitPick"] as? Boolean ?: false,
                        createdAt = timestampMillis(doc, "createdAt")
                    )
                }
            }
            .catch { err ->
                handleFlowError(err, OperationType.LIST, path)
                emit(emptyList())
            }
    }

    val kinkChecklist: Flow<List<KinkChecklistEntity>> = auth.currentUser?.uid?.let { uid ->
        val path = "users/$uid/kinkChecklist"
        db.collection("users").document(uid).collection("kinkChecklist")
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    val longId = stableLongId(doc.id)
                    kinkIdMap[longId] = doc.id
                    KinkChecklistEntity(
                        id = longId,
                        name = data["name"] as? String ?: return@mapNotNull null,
                        category = data["category"] as? String ?: "General",
                        status = safeEnumName<KinkConsentStatus>(data["status"] as? String, KinkConsentStatus.MAYBE.name)
                    )
                }.sortedBy { it.name }
            }
            .catch { err ->
                handleFlowError(err, OperationType.LIST, path)
                emit(emptyList())
            }
    } ?: flowOf(emptyList())

    val devotionRewards: Flow<List<DevotionRewardEntity>> = auth.currentUser?.uid?.let { uid ->
        val path = "users/$uid/devotionRewards"
        db.collection("users").document(uid).collection("devotionRewards")
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    DevotionRewardEntity(
                        id = doc.id,
                        title = data["title"] as? String ?: return@mapNotNull null,
                        description = data["description"] as? String ?: "",
                        pointsCost = (data["pointsCost"] as? Number)?.toInt() ?: 50,
                        isUnlocked = data["unlocked"] as? Boolean ?: false,
                        redeemedAt = timestampMillis(doc, "updatedAt")
                    )
                }.sortedBy { it.pointsCost }
            }
            .catch { err ->
                handleFlowError(err, OperationType.LIST, path)
                emit(emptyList())
            }
    } ?: flowOf(emptyList())

    val ritualEvents: Flow<List<RitualEventEntity>> = auth.currentUser?.uid?.let { uid ->
        val path = "users/$uid/rituals"
        db.collection("users").document(uid).collection("rituals")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    val longId = stableLongId(doc.id)
                    ritualIdMap[longId] = doc.id
                    RitualEventEntity(
                        id = longId,
                        title = data["title"] as? String ?: return@mapNotNull null,
                        dayLabel = data["dayLabel"] as? String ?: "Daily",
                        timeLabel = data["timeLabel"] as? String ?: "9:00 PM",
                        category = data["category"] as? String ?: "Ritual",
                        isCompleted = data["completed"] as? Boolean ?: false,
                        createdAt = timestampMillis(doc, "createdAt")
                    )
                }
            }
            .catch { err ->
                handleFlowError(err, OperationType.LIST, path)
                emit(emptyList())
            }
    } ?: flowOf(emptyList())

    val customPlayItems: Flow<List<CustomPlayItemEntity>> = auth.currentUser?.uid?.let { uid ->
        val path = "users/$uid/customPlayItems"
        db.collection("users").document(uid).collection("customPlayItems")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    val longId = stableLongId(doc.id)
                    customPlayIdMap[longId] = doc.id
                    CustomPlayItemEntity(
                        id = longId,
                        itemType = data["itemType"] as? String ?: "DARE",
                        title = data["title"] as? String ?: return@mapNotNull null,
                        instructions = data["instructions"] as? String ?: "",
                        linkedKinkName = data["linkedKinkName"] as? String ?: "Custom",
                        pointsReward = (data["pointsReward"] as? Number)?.toInt() ?: 20,
                        createdByMaster = data["createdByMaster"] as? Boolean ?: false,
                        createdAt = timestampMillis(doc, "createdAt")
                    )
                }
            }
            .catch { err ->
                handleFlowError(err, OperationType.LIST, path)
                emit(emptyList())
            }
    } ?: flowOf(emptyList())

    val memories: Flow<List<MemoryTagEntity>> = auth.currentUser?.uid?.let { uid ->
        val path = "users/$uid/memories"
        db.collection("users").document(uid).collection("memories")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    val longId = stableLongId(doc.id)
                    memoryIdMap[longId] = doc.id
                    MemoryTagEntity(
                        id = longId,
                        title = data["title"] as? String ?: return@mapNotNull null,
                        note = data["note"] as? String ?: "",
                        placeLabel = data["placeLabel"] as? String ?: "Private Sanctuary",
                        latitude = (data["latitude"] as? Number)?.toDouble(),
                        longitude = (data["longitude"] as? Number)?.toDouble(),
                        moodTag = data["moodTag"] as? String ?: "Devoted",
                        privacyLevel = data["privacyLevel"] as? String ?: "Master Only",
                        photoUri = data["photoUri"] as? String,
                        createdAt = timestampMillis(doc, "createdAt")
                    )
                }
            }
            .catch { err ->
                handleFlowError(err, OperationType.LIST, path)
                emit(emptyList())
            }
    } ?: flowOf(emptyList())

    val moodLogs: Flow<List<MoodLogEntity>> = auth.currentUser?.uid?.let { uid ->
        val path = "users/$uid/moodLogs"
        db.collection("users").document(uid).collection("moodLogs")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    MoodLogEntity(
                        id = stableLongId(doc.id),
                        mood = data["mood"] as? String ?: "Playful",
                        devotionPointsSnapshot = (data["devotionScore"] as? Number)?.toInt() ?: 45,
                        dayLabel = data["dayLabel"] as? String ?: "Today",
                        timestamp = timestampMillis(doc, "createdAt")
                    )
                }
            }
            .catch { err ->
                handleFlowError(err, OperationType.LIST, path)
                emit(emptyList())
            }
    } ?: flowOf(emptyList())

    val notifications: Flow<List<AppNotificationEntity>> = auth.currentUser?.uid?.let { uid ->
        val path = "users/$uid/notifications"
        db.collection("users").document(uid).collection("notifications")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    val longId = stableLongId(doc.id)
                    notifIdMap[longId] = doc.id
                    AppNotificationEntity(
                        id = longId,
                        title = data["title"] as? String ?: return@mapNotNull null,
                        body = data["body"] as? String ?: "",
                        category = data["category"] as? String ?: "Sanctuary",
                        isRead = data["read"] as? Boolean ?: false,
                        timestamp = timestampMillis(doc, "createdAt")
                    )
                }
            }
            .catch { err ->
                handleFlowError(err, OperationType.LIST, path)
                emit(emptyList())
            }
    } ?: flowOf(emptyList())

    val chatThreads: Flow<List<ChatThreadSummary>> = auth.currentUser?.uid?.let { uid ->
        val query = if (isMasterAdminSession()) {
            db.collection("chatThreads")
        } else {
            db.collection("chatThreads").whereEqualTo("memberUid", uid)
        }
        query.snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    ChatThreadSummary(
                        threadId = doc.id,
                        title = data["title"] as? String ?: MASTER_THREAD_TITLE,
                        lastSender = data["memberDisplayName"] as? String ?: "Master",
                        lastPreview = data["lastPreview"] as? String ?: "",
                        lastTimestamp = timestampMillis(doc, "updatedAt"),
                        isGroup = false
                    )
                }.sortedByDescending { it.lastTimestamp }
            }
            .catch { err ->
                handleFlowError(err, OperationType.LIST, "chatThreads")
                emit(emptyList())
            }
    } ?: flowOf(emptyList())

    fun observeThreadMessages(threadId: String): Flow<List<DecryptedMessage>> {
        val currentUid = auth.currentUser?.uid ?: return flowOf(emptyList())
        val memberUid = extractMemberUid(threadId, currentUid)
        val path = "chatThreads/$threadId/messages"
        val query = if (isMasterAdminSession()) {
            db.collection("chatThreads").document(threadId).collection("messages")
        } else {
            db.collection("chatThreads").document(threadId).collection("messages")
                .whereEqualTo("memberUid", currentUid)
        }
        return query.snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    val data = doc.data ?: return@mapNotNull null
                    val longId = stableLongId("${threadId}_${doc.id}")
                    messageIdMap[longId] = threadId to doc.id
                    val senderUid = data["senderUid"] as? String ?: ""
                    val mediaType = runCatching {
                        ChatMediaType.valueOf(data["mediaType"] as? String ?: ChatMediaType.TEXT.name)
                    }.getOrDefault(ChatMediaType.TEXT)
                    val text = data["text"] as? String ?: ""
                    DecryptedMessage(
                        id = longId,
                        threadId = threadId,
                        threadTitle = if (isMasterAdminSession()) "Member Chat" else MASTER_THREAD_TITLE,
                        senderHandle = data["senderHandle"] as? String ?: "@member",
                        isFromMe = senderUid == currentUid,
                        plainText = text,
                        cipherPreview = text.take(28),
                        timestamp = timestampMillis(doc, "createdAt"),
                        isGroupMessage = false,
                        mediaType = mediaType,
                        mediaUri = data["mediaUri"] as? String,
                        isViewOnce = data["viewOnce"] as? Boolean ?: false,
                        isViewed = data["viewed"] as? Boolean ?: false,
                        watermarkText = data["watermarkText"] as? String,
                        audioDurationSec = (data["audioDurationSec"] as? Number)?.toInt() ?: 0
                    )
                }.sortedBy { it.timestamp }
            }
            .catch { err ->
                handleFlowError(err, OperationType.LIST, path)
                emit(emptyList())
            }
    }

    // --- Cloud Bootstrap on Google Sign-In ---

    suspend fun ensureUserBootstrap(user: FirebaseUser): Result<Boolean> {
        val uid = user.uid
        val email = (user.email ?: "").trim().lowercase()
        val isMaster = GoogleAuthHelper.isMasterAdminUser(user)
        val userDocRef = db.collection("users").document(uid)
        val path = "users/$uid"
        return try {
            val existing = userDocRef.get().await()
            if (!existing.exists()) {
                val baseName = user.displayName?.trim().takeUnless { it.isNullOrBlank() }
                    ?: email.substringBefore("@").replaceFirstChar { it.uppercase() }.ifBlank { "Member" }
                val handleSlug = email.substringBefore("@")
                    .lowercase()
                    .replace(Regex("[^a-z0-9_]+"), "_")
                    .trim('_')
                    .ifBlank { "member" }
                val handle = "@${handleSlug.take(24)}"

                val initialProfile = mapOf<String, Any?>(
                    "uid" to uid,
                    "email" to email.ifBlank { "member@happyplace.app" },
                    "handle" to handle,
                    "displayName" to baseName.take(80),
                    "bio" to "",
                    "interestsCsv" to "",
                    "boundariesNote" to "",
                    "city" to "",
                    "roleFocus" to if (isMaster) "Master Super Admin" else "Submissive",
                    "visibilityMode" to ProfileVisibility.PRIVATE.name,
                    "kycStatus" to "NONE",
                    "identityVerified" to false,
                    "kycFullName" to "",
                    "kycIdType" to "",
                    "kycPhotoUri" to "",
                    "accountStatus" to MemberAccountStatus.ACTIVE.name,
                    "devotionPoints" to 45,
                    "bratLevel" to 25,
                    "currentMood" to "Playful",
                    "safewordLevel" to SafewordLevel.GREEN.name,
                    "agreementSigned" to true,
                    "agreementInitials" to "",
                    "agreementSignedAt" to System.currentTimeMillis(),
                    "sceneAgreementSignedAt" to 0L,
                    "sceneAgreementNotes" to "",
                    "subDropReminderAt" to 0L,
                    "subDropCareNote" to "",
                    "safetyTimerEndAt" to 0L,
                    "safetyTrustedContact" to "",
                    "safetyLocationNote" to "",
                    "lastActiveLabel" to "Joined today",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }

                userDocRef.set(initialProfile).await()

                if (!isMaster) {
                    seedInitialSubcollections(uid)
                }
            }
            Result.success(isMaster)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private suspend fun seedInitialSubcollections(uid: String) {
        val batch = db.batch()
        val userRef = db.collection("users").document(uid)

        // Starter Master Directives
        val directives = listOf(
            Triple("dir_checkin", "Evening Kneeling & Headspace Check-In", "Spend 5 quiet minutes centering your mind, checking in with your body, and setting your intention for your submission." to "Daily Ritual"),
            Triple("dir_wants_list", "Write Down Your Kinks, Protocols & Fantasies", "Be completely honest with yourself. Add at least one kink, one protocol, and one sexual fantasy so Master truly understands you." to "Self-Discovery"),
            Triple("dir_boundaries", "Confirm Your Hard Limits & Aftercare Needs", "Write your firm boundaries and what helps you feel cared for afterward in your Profile." to "Consent & Care")
        )
        directives.forEach { (id, title, pair) ->
            batch.set(
                userRef.collection("directives").document(id),
                mapOf(
                    "userId" to uid,
                    "title" to title,
                    "instructions" to pair.first,
                    "cadence" to pair.second,
                    "completed" to false,
                    "proofUri" to "",
                    "proofNote" to "",
                    "proofApprovedByMaster" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }

        // Starter Timed Challenges (assignedByMaster=false on owner create per rules)
        val challenges = listOf(
            Triple("tc_kneel_3m", "3-Minute Quiet Kneeling", "Kneel comfortably with hands behind your back, slow breathing, and pure focus on your submission." to Pair(180, 20)),
            Triple("tc_blindfold_5m", "5-Minute Blindfold Sensory Tease", "Close your eyes or wear a soft silk blindfold for 5 minutes and notice every sensation along your neck and wrists." to Pair(300, 30)),
            Triple("tc_patience_10m", "10-Minute Hands-Off Anticipation", "Keep your hands off yourself for 10 full minutes while letting tension build and writing one confession." to Pair(600, 40))
        )
        challenges.forEach { (id, title, meta) ->
            batch.set(
                userRef.collection("timedChallenges").document(id),
                mapOf(
                    "userId" to uid,
                    "title" to title,
                    "instructions" to meta.first,
                    "durationSeconds" to meta.second.first,
                    "pointsReward" to meta.second.second,
                    "completed" to false,
                    "assignedByMaster" to false,
                    "proofUri" to "",
                    "proofNote" to "",
                    "proofApprovedByMaster" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }

        // Starter Kink Checklist
        val kinks = listOf(
            Triple("k_praise", "Praise & Degradation", "Verbal & Praise"),
            Triple("k_sensory", "Sensory Deprivation", "Sensory Play"),
            Triple("k_silk", "Silk & Soft Bondage", "Restraint"),
            Triple("k_rituals", "Obedience Rituals", "Protocol"),
            Triple("k_whispers", "Dirty Talk & Whispers", "Verbal & Praise"),
            Triple("k_denial", "Tease & Denial", "Anticipation"),
            Triple("k_collar", "Collaring & Ownership", "Devotion"),
            Triple("k_roleplay", "Intimate Roleplay", "Fantasy")
        )
        kinks.forEach { (id, name, category) ->
            batch.set(
                userRef.collection("kinkChecklist").document(id),
                mapOf(
                    "userId" to uid,
                    "name" to name,
                    "category" to category,
                    "status" to KinkConsentStatus.MAYBE.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }

        // Starter Devotion Rewards
        val rewards = listOf(
            Pair("rw_praise", Triple("Master's Custom Voice Praise", "Redeem for a personal, warm voice praise note from Master.", 60)),
            Pair("rw_outfit", Triple("Master Picks Tonight's Outfit", "Let Master pick a special look from your Sensual Vault.", 90)),
            Pair("rw_fantasy", Triple("Custom Evening Fantasy Scene", "Unlock a bespoke evening roleplay prompt crafted just for you.", 140)),
            Pair("rw_collar", Triple("Devoted Collar Ceremony", "Celebrate reaching deep trust with a ceremonial evening ritual.", 220))
        )
        rewards.forEach { (id, details) ->
            val (title, desc, cost) = details
            batch.set(
                userRef.collection("devotionRewards").document(id),
                mapOf(
                    "userId" to uid,
                    "title" to title,
                    "description" to desc,
                    "pointsCost" to cost,
                    "unlocked" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }

        // Starter Sensual Vault Artwork
        val vaultSeed = listOf(
            Triple("vm_boudoir_1", "Velvet Silhouette", "Moody candlelight silhouette kept private in your sanctuary." to Pair("Boudoir", "img_vault_velvet_silhouette")),
            Triple("vm_silk_2", "Crimson Silk Ribbon", "Soft crimson silk ready for tonight's tease." to Pair("Lingerie", "img_vault_crimson_silk")),
            Triple("vm_candle_3", "Midnight Candlelight", "Warm after-dark glow for your evening ritual." to Pair("For Master", "img_vault_candlelight_tease"))
        )
        vaultSeed.forEach { (id, title, meta) ->
            batch.set(
                userRef.collection("vaultMedia").document(id),
                mapOf(
                    "userId" to uid,
                    "title" to title,
                    "caption" to meta.first,
                    "folder" to meta.second.first,
                    "drawableKey" to meta.second.second,
                    "mediaUri" to "",
                    "blurredByDefault" to true,
                    "masterOutfitPick" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }

        // Starter Ritual Event
        batch.set(
            userRef.collection("rituals").document("ritual_evening_checkin"),
            mapOf(
                "userId" to uid,
                "title" to "Evening Kneeling & Mood Check-In",
                "dayLabel" to "Daily",
                "timeLabel" to "9:00 PM",
                "category" to "Daily Ritual",
                "completed" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        // Welcome Notification
        batch.set(
            userRef.collection("notifications").document("notif_welcome"),
            mapOf(
                "userId" to uid,
                "title" to "Welcome to Happy Place",
                "body" to "Complete your 18+ KYC check, profile, kinks, protocols, and sexual fantasies to unlock private chat with Master.",
                "category" to "Sanctuary",
                "read" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        // Starter Mood Log
        batch.set(
            userRef.collection("moodLogs").document("mood_init"),
            mapOf(
                "userId" to uid,
                "dayLabel" to dayLabelNow(),
                "mood" to "Playful",
                "devotionScore" to 45,
                "createdAt" to FieldValue.serverTimestamp()
            )
        )

        batch.commit().await()
    }

    // --- Local Device-Only Onboarding, Agreement & Privacy Settings ---

    suspend fun completeOnboarding() {
        prefs.saveOnboardingCompleted()
    }

    suspend fun signAgreement(initials: String, signatureSummary: String, pdfPath: String) {
        val now = System.currentTimeMillis()
        val hash = crypto.sha256Hex("$initials|$signatureSummary|$now")
        prefs.saveAgreementSigned(
            initials = initials.trim().uppercase(),
            signatureHash = hash,
            timestamp = now,
            pdfPath = pdfPath
        )
    }

    suspend fun updatePrivacySettings(
        privateMode: Boolean? = null,
        screenshotProtection: Boolean? = null,
        hideDistance: Boolean? = null,
        locationConsent: Boolean? = null
    ) {
        prefs.updatePrivacySettings(privateMode, screenshotProtection, hideDistance, locationConsent)
    }

    suspend fun updateDiscreetMode(enabled: Boolean, coverTitle: String? = null) {
        prefs.updateDiscreetMode(enabled, coverTitle)
    }

    suspend fun setLauncherDisguised(disguised: Boolean) {
        prefs.setLauncherDisguised(disguised)
    }

    suspend fun setShakeToHideEnabled(enabled: Boolean) {
        prefs.setShakeToHideEnabled(enabled)
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        prefs.setHapticsEnabled(enabled)
    }

    suspend fun updateAutoLockMinutes(minutes: Int) {
        prefs.updateAutoLockMinutes(minutes)
    }

    suspend fun setPrivacyPin(pin: String?): Result<Unit> {
        if (pin == null) {
            prefs.setPrivacyPin(null)
            return Result.success(Unit)
        }
        val clean = pin.trim()
        if (clean.length != 4 || !clean.all { it.isDigit() }) {
            return Result.failure(IllegalArgumentException("Enter a 4-digit numeric PIN."))
        }
        prefs.setPrivacyPin(crypto.sha256Hex("pin:$clean"))
        return Result.success(Unit)
    }

    suspend fun verifyPrivacyPin(enteredPin: String, savedHash: String): Boolean {
        if (savedHash.isBlank()) return true
        return crypto.sha256Hex("pin:${enteredPin.trim()}") == savedHash
    }

    // --- Submissive Cloud Actions ---

    suspend fun completeKycVerification(fullName: String, idType: String, idPhotoUri: String): Result<Unit> {
        val uid = requireUserId()
        if (fullName.trim().length < 2) {
            return Result.failure(IllegalArgumentException("Enter your full legal name as shown on your ID."))
        }
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "kycStatus" to KycReviewStatus.PENDING.name,
                    "kycFullName" to fullName.trim().take(120),
                    "kycIdType" to idType.trim().take(60),
                    "kycPhotoUri" to idPhotoUri.trim().take(1000),
                    "lastActiveLabel" to "Submitted 18+ KYC",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            addNotificationForUser(
                targetUid = uid,
                title = "18+ KYC Submitted",
                body = "Your $idType check has been sent to Master for review.",
                category = "Verification"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateFullProfile(
        handle: String,
        displayName: String,
        bio: String,
        interestsCsv: String,
        boundariesNote: String,
        city: String,
        roleFocus: String,
        visibility: ProfileVisibility,
        biometricLocked: Boolean
    ): Result<Unit> {
        val uid = requireUserId()
        val normalizedHandle = "@" + handle.trim().removePrefix("@").ifBlank { "member" }.take(60)
        prefs.setBiometricEnabled(biometricLocked)
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "handle" to normalizedHandle,
                    "displayName" to displayName.trim().ifBlank { "Member" }.take(80),
                    "bio" to bio.trim().take(600),
                    "interestsCsv" to interestsCsv.trim().take(400),
                    "boundariesNote" to boundariesNote.trim().take(600),
                    "city" to city.trim().take(100),
                    "roleFocus" to roleFocus.trim().take(80),
                    "visibilityMode" to visibility.name,
                    "lastActiveLabel" to "Updated profile",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (visibility != ProfileVisibility.PRIVATE) {
                syncAnonymousProgressEntry(uid, visibility)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateVisibility(visibility: ProfileVisibility): Result<Unit> {
        val uid = requireUserId()
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "visibilityMode" to visibility.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (visibility != ProfileVisibility.PRIVATE) {
                syncAnonymousProgressEntry(uid, visibility)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun syncAnonymousProgressEntry(uid: String, visibility: ProfileVisibility) {
        val docId = "anon_${uid.take(20)}"
        val path = "anonymousProgress/$docId"
        try {
            val snap = db.collection("users").document(uid).get().await()
            val points = (snap.get("devotionPoints") as? Number)?.toInt() ?: 45
            val streak = (points / 15).coerceAtLeast(1)
            val percent = ((points * 100) / 250).coerceIn(10, 100)
            val codeNum = (uid.hashCode().and(0x7fffffff) % 89) + 10
            val existing = db.collection("anonymousProgress").document(docId).get().await()
            if (existing.exists()) {
                db.collection("anonymousProgress").document(docId).update(
                    mapOf(
                        "codename" to "Submissive #$codeNum",
                        "milestoneTitle" to if (visibility == ProfileVisibility.LOCAL_DISCOVERY) {
                            "Maintaining a $streak-day devotion streak"
                        } else {
                            "Growing steadily in daily submission ($points pts)"
                        },
                        "streakDays" to streak,
                        "completionPercent" to percent,
                        "focusTag" to "Daily Protocols",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                db.collection("anonymousProgress").document(docId).set(
                    mapOf(
                        "ownerUid" to uid,
                        "anonymous" to true,
                        "codename" to "Submissive #$codeNum",
                        "milestoneTitle" to "Growing steadily in daily submission ($points pts)",
                        "streakDays" to streak,
                        "completionPercent" to percent,
                        "focusTag" to "Daily Protocols",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
        }
    }

    // --- Self-Focus Entries (Kinks, Protocols, Sexual Fantasies) ---

    suspend fun addSelfFocusEntry(
        category: SelfFocusCategory,
        title: String,
        reflectionNote: String,
        focusLevel: String
    ): Result<Unit> {
        val uid = requireUserId()
        if (title.trim().isEmpty()) return Result.failure(IllegalArgumentException("Please enter a title."))
        val docId = newId("sf")
        val path = "users/$uid/selfFocus/$docId"
        return try {
            db.collection("users").document(uid).collection("selfFocus").document(docId).set(
                mapOf(
                    "userId" to uid,
                    "category" to category.name,
                    "title" to title.trim().take(160),
                    "reflectionNote" to reflectionNote.trim().take(1000),
                    "focusLevel" to focusLevel.trim().ifBlank { "Exploring" }.take(40),
                    "completed" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            adjustOwnDevotionPoints(uid, 5)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleSelfFocusCompleted(entry: SelfFocusEntryEntity): Result<Unit> {
        val uid = requireUserId()
        val docId = selfFocusIdMap[entry.id] ?: return Result.failure(IllegalStateException("Entry not found."))
        val path = "users/$uid/selfFocus/$docId"
        return try {
            db.collection("users").document(uid).collection("selfFocus").document(docId).update(
                mapOf(
                    "completed" to !entry.isCompleted,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSelfFocusEntry(id: Long): Result<Unit> {
        val uid = requireUserId()
        val docId = selfFocusIdMap[id] ?: return Result.success(Unit)
        val path = "users/$uid/selfFocus/$docId"
        return try {
            db.collection("users").document(uid).collection("selfFocus").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Directives ---

    suspend fun toggleMasterDirectiveCompleted(directive: MasterDirectiveEntity): Result<Unit> {
        val uid = requireUserId()
        val path = "users/$uid/directives/${directive.id}"
        return try {
            db.collection("users").document(uid).collection("directives").document(directive.id).update(
                mapOf(
                    "completed" to !directive.isCompleted,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (!directive.isCompleted) adjustOwnDevotionPoints(uid, 10)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitDirectiveProof(directiveId: String, proofUri: String?, proofNote: String): Result<Unit> {
        val uid = requireUserId()
        val path = "users/$uid/directives/$directiveId"
        return try {
            db.collection("users").document(uid).collection("directives").document(directiveId).update(
                mapOf(
                    "completed" to true,
                    "proofUri" to (proofUri ?: "").take(1000),
                    "proofNote" to proofNote.trim().take(600),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            adjustOwnDevotionPoints(uid, 15)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Play Studio, Vault, Kink Checklist, Challenges, Rewards, Rituals, Custom Play ---

    suspend fun addVaultMedia(title: String, caption: String, folder: String, imageUri: String): Result<Unit> {
        val uid = requireUserId()
        if (title.trim().isEmpty()) return Result.failure(IllegalArgumentException("Enter a title for this photo."))
        val docId = newId("vm")
        val path = "users/$uid/vaultMedia/$docId"
        return try {
            db.collection("users").document(uid).collection("vaultMedia").document(docId).set(
                mapOf(
                    "userId" to uid,
                    "title" to title.trim().take(140),
                    "caption" to caption.trim().take(500),
                    "folder" to folder.trim().ifBlank { "Boudoir" }.take(60),
                    "drawableKey" to "",
                    "mediaUri" to imageUri.trim().take(1000),
                    "blurredByDefault" to true,
                    "masterOutfitPick" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            adjustOwnDevotionPoints(uid, 10)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteVaultMedia(id: Long): Result<Unit> {
        val uid = requireUserId()
        val pair = vaultIdMap[id] ?: return Result.success(Unit)
        val path = "users/$uid/vaultMedia/${pair.second}"
        return try {
            db.collection("users").document(uid).collection("vaultMedia").document(pair.second).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateKinkChecklistStatus(id: Long, status: KinkConsentStatus): Result<Unit> {
        val uid = requireUserId()
        val docId = kinkIdMap[id] ?: return Result.success(Unit)
        val path = "users/$uid/kinkChecklist/$docId"
        return try {
            db.collection("users").document(uid).collection("kinkChecklist").document(docId).update(
                mapOf(
                    "status" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addCustomKinkChecklistItem(name: String, category: String, status: KinkConsentStatus): Result<Unit> {
        val uid = requireUserId()
        if (name.trim().isEmpty()) return Result.failure(IllegalArgumentException("Enter a kink name."))
        val docId = newId("kink")
        val path = "users/$uid/kinkChecklist/$docId"
        return try {
            db.collection("users").document(uid).collection("kinkChecklist").document(docId).set(
                mapOf(
                    "userId" to uid,
                    "name" to name.trim().take(120),
                    "category" to category.trim().ifBlank { "Custom" }.take(80),
                    "status" to status.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addCustomPlayItem(
        itemType: String,
        title: String,
        instructions: String,
        linkedKinkName: String,
        pointsReward: Int,
        createdByMaster: Boolean
    ): Result<Unit> {
        val currentUid = requireUserId()
        if (title.trim().isEmpty()) return Result.failure(IllegalArgumentException("Enter a title."))
        val isMaster = isMasterAdminSession()
        val normalizedType = if (itemType.uppercase() == "CONSEQUENCE") "CONSEQUENCE" else "DARE"

        // If Master adds a global Master Dare, broadcast to all active submissives (or current user if submissive)
        val targetUids = if (isMaster && createdByMaster) {
            val usersSnap = db.collection("users").get().await()
            usersSnap.documents.map { it.id }.filter { it != currentUid }.ifEmpty { listOf(currentUid) }
        } else {
            listOf(currentUid)
        }

        return try {
            targetUids.forEach { targetUid ->
                val docId = newId("play")
                db.collection("users").document(targetUid).collection("customPlayItems").document(docId).set(
                    mapOf(
                        "userId" to targetUid,
                        "itemType" to normalizedType,
                        "title" to title.trim().take(140),
                        "instructions" to instructions.trim().take(600),
                        "linkedKinkName" to linkedKinkName.trim().ifBlank { "Custom" }.take(100),
                        "pointsReward" to pointsReward.coerceIn(0, 500),
                        "createdByMaster" to (isMaster && createdByMaster),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/$currentUid/customPlayItems")
            Result.failure(e)
        }
    }

    suspend fun deleteCustomPlayItem(id: Long): Result<Unit> {
        val uid = requireUserId()
        val docId = customPlayIdMap[id] ?: return Result.success(Unit)
        val path = "users/$uid/customPlayItems/$docId"
        return try {
            db.collection("users").document(uid).collection("customPlayItems").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun completeDareWheel(dareTitle: String, pointsReward: Int): Int {
        val uid = requireUserId()
        val total = adjustOwnDevotionPoints(uid, pointsReward)
        addNotificationForUser(
            targetUid = uid,
            title = "Dare Completed",
            body = "You completed '$dareTitle' and earned +$pointsReward Devotion Points.",
            category = "Play"
        )
        return total
    }

    suspend fun completeTimedChallenge(
        challenge: TimedChallengeEntity,
        proofUri: String?,
        proofNote: String?
    ): Int {
        val uid = requireUserId()
        val path = "users/$uid/timedChallenges/${challenge.id}"
        try {
            db.collection("users").document(uid).collection("timedChallenges").document(challenge.id).update(
                mapOf(
                    "completed" to true,
                    "proofUri" to (proofUri ?: "").take(1000),
                    "proofNote" to (proofNote ?: "").trim().take(600),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
        }
        return adjustOwnDevotionPoints(uid, challenge.pointsReward)
    }

    suspend fun redeemDevotionReward(reward: DevotionRewardEntity): Result<Int> {
        val uid = requireUserId()
        val path = "users/$uid/devotionRewards/${reward.id}"
        return try {
            val userSnap = db.collection("users").document(uid).get().await()
            val currentPoints = (userSnap.get("devotionPoints") as? Number)?.toInt() ?: 0
            if (currentPoints < reward.pointsCost) {
                return Result.failure(IllegalStateException("You need ${reward.pointsCost - currentPoints} more Devotion Points."))
            }
            val remaining = currentPoints - reward.pointsCost
            db.collection("users").document(uid).update(
                mapOf(
                    "devotionPoints" to remaining,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("users").document(uid).collection("devotionRewards").document(reward.id).update(
                mapOf(
                    "unlocked" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            addNotificationForUser(
                targetUid = uid,
                title = "Reward Unlocked",
                body = "You redeemed '${reward.title}'. Tell Master when you're ready to claim it!",
                category = "Rewards"
            )
            Result.success(remaining)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setCurrentMood(mood: String) {
        val uid = requireUserId()
        val cleanMood = mood.trim().ifBlank { "Playful" }.take(60)
        val path = "users/$uid"
        try {
            val snap = db.collection("users").document(uid).get().await()
            val pts = (snap.get("devotionPoints") as? Number)?.toInt() ?: 45
            db.collection("users").document(uid).update(
                mapOf(
                    "currentMood" to cleanMood,
                    "lastActiveLabel" to "Headspace: $cleanMood",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val logId = newId("mood")
            db.collection("users").document(uid).collection("moodLogs").document(logId).set(
                mapOf(
                    "userId" to uid,
                    "dayLabel" to dayLabelNow(),
                    "mood" to cleanMood,
                    "devotionScore" to pts.coerceIn(0, 100),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
        }
    }

    suspend fun setBratLevel(level: Int) {
        val uid = requireUserId()
        val path = "users/$uid"
        try {
            db.collection("users").document(uid).update(
                mapOf(
                    "bratLevel" to level.coerceIn(0, 100),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
        }
    }

    suspend fun recordBratConsequenceDrawn(title: String) {
        val uid = requireUserId()
        addNotificationForUser(
            targetUid = uid,
            title = "Consequence Drawn",
            body = "You pulled '$title' from the Consequence Jar.",
            category = "Play"
        )
    }

    suspend fun setSafewordLevel(level: SafewordLevel) {
        val uid = requireUserId()
        val path = "users/$uid"
        try {
            val updates = mutableMapOf<String, Any>(
                "safewordLevel" to level.name,
                "lastActiveLabel" to "Safeword: ${level.label}",
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (level == SafewordLevel.RED) {
                updates["subDropReminderAt"] = System.currentTimeMillis() + 86_400_000L
            }
            db.collection("users").document(uid).update(updates).await()
            addNotificationForUser(
                targetUid = uid,
                title = "Safeword Set to ${level.label}",
                body = level.summary,
                category = "Safety"
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
        }
    }

    suspend fun signalNeedAftercare() {
        val uid = requireUserId()
        val path = "users/$uid"
        try {
            db.collection("users").document(uid).update(
                mapOf(
                    "currentMood" to "Need Aftercare",
                    "subDropReminderAt" to (System.currentTimeMillis() + 86_400_000L),
                    "lastActiveLabel" to "Requested Aftercare",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            addNotificationForUser(
                targetUid = uid,
                title = "Aftercare Signal Sent",
                body = "Master has been signaled and your 24-hour sub-drop check-in reminder is active.",
                category = "Aftercare"
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
        }
    }

    suspend fun signSceneAgreement(customNotes: String, shareToMaster: Boolean) {
        val uid = requireUserId()
        val now = System.currentTimeMillis()
        val path = "users/$uid"
        try {
            db.collection("users").document(uid).update(
                mapOf(
                    "sceneAgreementSignedAt" to now,
                    "sceneAgreementNotes" to customNotes.trim().take(600),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            adjustOwnDevotionPoints(uid, 10)
            if (shareToMaster) {
                sendEncryptedMessage(
                    threadId = "dm_$uid",
                    threadTitle = MASTER_THREAD_TITLE,
                    text = "I just signed my Pre-Scene Agreement. Notes: ${customNotes.trim().ifBlank { "Ready and enthusiastic!" }}",
                    isGroup = false,
                    asMaster = false
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
        }
    }

    suspend fun completeSubDropCheckIn(feelingNote: String) {
        val uid = requireUserId()
        val path = "users/$uid"
        try {
            db.collection("users").document(uid).update(
                mapOf(
                    "subDropReminderAt" to 0L,
                    "subDropCareNote" to feelingNote.trim().take(600),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            adjustOwnDevotionPoints(uid, 10)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
        }
    }

    suspend fun startSafetyTimer(durationMinutes: Int, trustedContact: String, locationNote: String) {
        val uid = requireUserId()
        val endAt = System.currentTimeMillis() + (durationMinutes.coerceAtLeast(5) * 60_000L)
        val path = "users/$uid"
        try {
            db.collection("users").document(uid).update(
                mapOf(
                    "safetyTimerEndAt" to endAt,
                    "safetyTrustedContact" to trustedContact.trim().take(120),
                    "safetyLocationNote" to locationNote.trim().take(240),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
        }
    }

    suspend fun confirmSafetyTimerSafe() {
        val uid = requireUserId()
        val path = "users/$uid"
        try {
            db.collection("users").document(uid).update(
                mapOf(
                    "safetyTimerEndAt" to 0L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
        }
    }

    suspend fun addRitualEvent(title: String, dayLabel: String, timeLabel: String, category: String): Result<Unit> {
        val uid = requireUserId()
        if (title.trim().isEmpty()) return Result.failure(IllegalArgumentException("Enter a ritual title."))
        val docId = newId("rit")
        val path = "users/$uid/rituals/$docId"
        return try {
            db.collection("users").document(uid).collection("rituals").document(docId).set(
                mapOf(
                    "userId" to uid,
                    "title" to title.trim().take(140),
                    "dayLabel" to dayLabel.trim().ifBlank { "Daily" }.take(40),
                    "timeLabel" to timeLabel.trim().ifBlank { "9:00 PM" }.take(40),
                    "category" to category.trim().ifBlank { "Ritual" }.take(60),
                    "completed" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleRitualEvent(event: RitualEventEntity): Result<Unit> {
        val uid = requireUserId()
        val docId = ritualIdMap[event.id] ?: return Result.success(Unit)
        val path = "users/$uid/rituals/$docId"
        return try {
            db.collection("users").document(uid).collection("rituals").document(docId).update(
                mapOf(
                    "completed" to !event.isCompleted,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (!event.isCompleted) adjustOwnDevotionPoints(uid, 10)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteRitualEvent(id: Long): Result<Unit> {
        val uid = requireUserId()
        val docId = ritualIdMap[id] ?: return Result.success(Unit)
        val path = "users/$uid/rituals/$docId"
        return try {
            db.collection("users").document(uid).collection("rituals").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Memories & Notifications ---

    suspend fun addMemoryTag(
        title: String,
        note: String,
        placeLabel: String,
        latitude: Double?,
        longitude: Double?,
        moodTag: String,
        privacyLevel: String,
        photoUri: String?
    ): Result<Unit> {
        val uid = requireUserId()
        if (title.trim().isEmpty()) return Result.failure(IllegalArgumentException("Enter a memory title."))
        val docId = newId("mem")
        val path = "users/$uid/memories/$docId"
        return try {
            val data = mutableMapOf<String, Any>(
                "userId" to uid,
                "title" to title.trim().take(140),
                "note" to note.trim().take(1000),
                "placeLabel" to placeLabel.trim().ifBlank { "Private Sanctuary" }.take(120),
                "moodTag" to moodTag.trim().ifBlank { "Devoted" }.take(60),
                "privacyLevel" to privacyLevel.trim().ifBlank { "Master Only" }.take(40),
                "photoUri" to (photoUri ?: "").take(1000),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            latitude?.let { data["latitude"] = it }
            longitude?.let { data["longitude"] = it }
            db.collection("users").document(uid).collection("memories").document(docId).set(data).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMemory(id: Long): Result<Unit> {
        val uid = requireUserId()
        val docId = memoryIdMap[id] ?: return Result.success(Unit)
        val path = "users/$uid/memories/$docId"
        return try {
            db.collection("users").document(uid).collection("memories").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(id: Long) {
        val uid = requireUserId()
        val docId = notifIdMap[id] ?: return
        val path = "users/$uid/notifications/$docId"
        try {
            db.collection("users").document(uid).collection("notifications").document(docId).update(
                mapOf("read" to true, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
        }
    }

    suspend fun markAllNotificationsRead() {
        val uid = requireUserId()
        val path = "users/$uid/notifications"
        try {
            val unread = db.collection("users").document(uid).collection("notifications")
                .whereEqualTo("read", false).get().await()
            if (unread.isEmpty) return
            val batch = db.batch()
            unread.documents.forEach { doc ->
                batch.update(doc.reference, mapOf("read" to true, "updatedAt" to FieldValue.serverTimestamp()))
            }
            batch.commit().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
        }
    }

    // --- Two-Way Private Master–Submissive Chat ---

    suspend fun sendEncryptedMessage(
        threadId: String,
        threadTitle: String,
        text: String,
        isGroup: Boolean,
        asMaster: Boolean
    ): Result<Unit> {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) return Result.failure(IllegalArgumentException("Message cannot be empty."))
        return sendChatMessageInternal(
            threadId = threadId,
            threadTitle = threadTitle,
            text = cleanText.take(2000),
            mediaType = ChatMediaType.TEXT,
            mediaUri = "",
            audioDurationSec = 0,
            viewOnce = false,
            watermarkText = "",
            asMaster = asMaster
        )
    }

    suspend fun sendVoiceMessage(
        threadId: String,
        threadTitle: String,
        audioPath: String,
        durationSeconds: Int,
        asMaster: Boolean
    ): Result<Unit> = sendChatMessageInternal(
        threadId = threadId,
        threadTitle = threadTitle,
        text = "Voice whisper (${durationSeconds.coerceIn(1, 600)}s)",
        mediaType = ChatMediaType.VOICE,
        mediaUri = audioPath.take(1000),
        audioDurationSec = durationSeconds.coerceIn(0, 600),
        viewOnce = false,
        watermarkText = "",
        asMaster = asMaster
    )

    suspend fun sendPhotoMessage(
        threadId: String,
        threadTitle: String,
        photoUri: String,
        caption: String,
        isViewOnce: Boolean,
        includeWatermark: Boolean,
        asMaster: Boolean
    ): Result<Unit> = sendChatMessageInternal(
        threadId = threadId,
        threadTitle = threadTitle,
        text = caption.trim().ifBlank { if (isViewOnce) "View-once private photo" else "Private photo" }.take(2000),
        mediaType = ChatMediaType.PHOTO,
        mediaUri = photoUri.trim().take(1000),
        audioDurationSec = 0,
        viewOnce = isViewOnce,
        watermarkText = if (includeWatermark) "Happy Place • Private" else "",
        asMaster = asMaster
    )

    private suspend fun sendChatMessageInternal(
        threadId: String,
        threadTitle: String,
        text: String,
        mediaType: ChatMediaType,
        mediaUri: String,
        audioDurationSec: Int,
        viewOnce: Boolean,
        watermarkText: String,
        asMaster: Boolean
    ): Result<Unit> {
        val senderUid = requireUserId()
        val isMaster = asMaster && isMasterAdminSession()
        val memberUid = extractMemberUid(threadId, senderUid)
        val safeThreadId = "dm_$memberUid"
        val threadRef = db.collection("chatThreads").document(safeThreadId)
        val msgId = newId("msg")
        val path = "chatThreads/$safeThreadId/messages/$msgId"

        return try {
            val senderSnap = db.collection("users").document(senderUid).get().await()
            val senderHandle = if (isMaster) "@master" else (senderSnap.getString("handle") ?: "@submissive")
            val memberDisplayName = if (isMaster) {
                threadTitle.substringBefore(" (").ifBlank { "Submissive" }
            } else {
                senderSnap.getString("displayName") ?: "Submissive"
            }

            val preview = when (mediaType) {
                ChatMediaType.VOICE -> "Voice whisper (${audioDurationSec}s)"
                ChatMediaType.PHOTO -> if (viewOnce) "View-once photo" else "Private photo"
                ChatMediaType.TEXT -> text.take(280)
            }

            val threadSnap = threadRef.get().await()
            if (!threadSnap.exists()) {
                threadRef.set(
                    mapOf(
                        "memberUid" to memberUid,
                        "memberDisplayName" to memberDisplayName.take(100),
                        "title" to MASTER_THREAD_TITLE,
                        "lastPreview" to preview.take(300),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                threadRef.update(
                    mapOf(
                        "memberDisplayName" to memberDisplayName.take(100),
                        "title" to MASTER_THREAD_TITLE,
                        "lastPreview" to preview.take(300),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            threadRef.collection("messages").document(msgId).set(
                mapOf(
                    "memberUid" to memberUid,
                    "senderUid" to senderUid,
                    "senderHandle" to senderHandle.take(80),
                    "fromMaster" to isMaster,
                    "text" to text,
                    "mediaType" to mediaType.name,
                    "mediaUri" to mediaUri,
                    "audioDurationSec" to audioDurationSec,
                    "viewOnce" to viewOnce,
                    "viewed" to false,
                    "watermarkText" to watermarkText,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markMessageViewed(messageId: Long) {
        val pair = messageIdMap[messageId] ?: return
        val path = "chatThreads/${pair.first}/messages/${pair.second}"
        try {
            db.collection("chatThreads").document(pair.first)
                .collection("messages").document(pair.second)
                .update(
                    mapOf(
                        "viewed" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
        }
    }

    // --- Master Super Admin Cloud Operations (domdaddye@gmail.com) ---

    suspend fun adminApproveKyc(memberUid: String): Result<Unit> {
        val path = "users/$memberUid"
        return try {
            db.collection("users").document(memberUid).update(
                mapOf(
                    "kycStatus" to KycReviewStatus.APPROVED.name,
                    "identityVerified" to true,
                    "lastActiveLabel" to "KYC Approved by Master",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            addNotificationForUser(
                targetUid = memberUid,
                title = "18+ KYC Approved!",
                body = "Master has approved your 18+ identity verification. You can now unlock Master chat once your profile and kinks are complete.",
                category = "Verification"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminRejectKyc(memberUid: String, reason: String): Result<Unit> {
        val path = "users/$memberUid"
        return try {
            db.collection("users").document(memberUid).update(
                mapOf(
                    "kycStatus" to KycReviewStatus.REJECTED.name,
                    "identityVerified" to false,
                    "lastActiveLabel" to "KYC Needs Resubmission",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            addNotificationForUser(
                targetUid = memberUid,
                title = "KYC Needs Attention",
                body = reason.trim().ifBlank { "Please re-upload a clear 18+ ID photo for Master's approval." },
                category = "Verification"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSetMemberStatus(memberUid: String, status: MemberAccountStatus): Result<Unit> {
        val path = "users/$memberUid"
        return try {
            db.collection("users").document(memberUid).update(
                mapOf(
                    "accountStatus" to status.name,
                    "lastActiveLabel" to "Status: ${status.label}",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminAdjustMemberPoints(memberUid: String, delta: Int, note: String): Result<Unit> {
        val path = "users/$memberUid"
        return try {
            val snap = db.collection("users").document(memberUid).get().await()
            val current = (snap.get("devotionPoints") as? Number)?.toInt() ?: 45
            val updated = (current + delta).coerceIn(0, 100_000)
            db.collection("users").document(memberUid).update(
                mapOf(
                    "devotionPoints" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val sign = if (delta >= 0) "+$delta" else "$delta"
            addNotificationForUser(
                targetUid = memberUid,
                title = "Master Updated Your Points ($sign pts)",
                body = note.trim().ifBlank { "Your new Devotion Points total is $updated pts." },
                category = "Master"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminAssignTask(
        memberUid: String,
        title: String,
        instructions: String,
        durationSeconds: Int,
        pointsReward: Int
    ): Result<Unit> {
        if (title.trim().isEmpty()) return Result.failure(IllegalArgumentException("Enter a task title."))
        val docId = newId("task")
        val path = "users/$memberUid/timedChallenges/$docId"
        return try {
            db.collection("users").document(memberUid).collection("timedChallenges").document(docId).set(
                mapOf(
                    "userId" to memberUid,
                    "title" to title.trim().take(160),
                    "instructions" to instructions.trim().take(1000),
                    "durationSeconds" to durationSeconds.coerceIn(10, 86400),
                    "pointsReward" to pointsReward.coerceIn(0, 1000),
                    "completed" to false,
                    "assignedByMaster" to true,
                    "proofUri" to "",
                    "proofNote" to "",
                    "proofApprovedByMaster" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            addNotificationForUser(
                targetUid = memberUid,
                title = "New Assignment from Master",
                body = "${title.trim()} (+$pointsReward pts)",
                category = "Master"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminApproveTaskProof(challengeId: String): Result<Unit> {
        val ownerUid = challengeOwnerMap[challengeId] ?: return Result.failure(IllegalStateException("Challenge owner not found."))
        val path = "users/$ownerUid/timedChallenges/$challengeId"
        return try {
            db.collection("users").document(ownerUid).collection("timedChallenges").document(challengeId).update(
                mapOf(
                    "proofApprovedByMaster" to true,
                    "completed" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            adminAdjustMemberPoints(ownerUid, 15, "Master approved your timed task proof (+15 bonus pts)!")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminApproveDirectiveProof(directiveId: String): Result<Unit> {
        val ownerUid = directiveOwnerMap[directiveId] ?: return Result.failure(IllegalStateException("Directive owner not found."))
        val path = "users/$ownerUid/directives/$directiveId"
        return try {
            db.collection("users").document(ownerUid).collection("directives").document(directiveId).update(
                mapOf(
                    "proofApprovedByMaster" to true,
                    "completed" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            adminAdjustMemberPoints(ownerUid, 15, "Master approved your protocol proof (+15 bonus pts)!")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminPickOutfit(mediaId: Long): Result<Unit> {
        val pair = vaultIdMap[mediaId] ?: return Result.failure(IllegalStateException("Outfit not found."))
        val (ownerUid, docId) = pair
        val path = "users/$ownerUid/vaultMedia/$docId"
        return try {
            val allVault = db.collection("users").document(ownerUid).collection("vaultMedia").get().await()
            val batch = db.batch()
            allVault.documents.forEach { doc ->
                batch.update(
                    doc.reference,
                    mapOf(
                        "masterOutfitPick" to (doc.id == docId),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            addNotificationForUser(
                targetUid = ownerUid,
                title = "Master Picked Tonight's Outfit!",
                body = "Open your Sensual Vault to see what Master chose for you tonight.",
                category = "Master"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Helpers ---

    private suspend fun adjustOwnDevotionPoints(uid: String, delta: Int): Int {
        val path = "users/$uid"
        return try {
            val snap = db.collection("users").document(uid).get().await()
            val current = (snap.get("devotionPoints") as? Number)?.toInt() ?: 45
            val updated = (current + delta).coerceIn(0, 100_000)
            db.collection("users").document(uid).update(
                mapOf(
                    "devotionPoints" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            updated
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            45
        }
    }

    private suspend fun addNotificationForUser(
        targetUid: String,
        title: String,
        body: String,
        category: String
    ) {
        val docId = newId("notif")
        val path = "users/$targetUid/notifications/$docId"
        try {
            db.collection("users").document(targetUid).collection("notifications").document(docId).set(
                mapOf(
                    "userId" to targetUid,
                    "title" to title.take(140),
                    "body" to body.take(600),
                    "category" to category.take(40),
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
        }
    }

    private fun parseCloudUserDoc(doc: DocumentSnapshot): CloudUserDoc? {
        val data = doc.data ?: return null
        return CloudUserDoc(
            uid = data["uid"] as? String ?: doc.id,
            email = data["email"] as? String ?: "",
            handle = data["handle"] as? String ?: "@member",
            displayName = data["displayName"] as? String ?: "Member",
            bio = data["bio"] as? String ?: "",
            interestsCsv = data["interestsCsv"] as? String ?: "",
            boundariesNote = data["boundariesNote"] as? String ?: "",
            city = data["city"] as? String ?: "",
            roleFocus = data["roleFocus"] as? String ?: "Submissive",
            visibilityMode = safeEnumName<ProfileVisibility>(data["visibilityMode"] as? String, ProfileVisibility.PRIVATE.name),
            kycStatus = data["kycStatus"] as? String ?: "NONE",
            identityVerified = data["identityVerified"] as? Boolean ?: false,
            kycFullName = data["kycFullName"] as? String ?: "",
            kycIdType = data["kycIdType"] as? String ?: "",
            kycPhotoUri = data["kycPhotoUri"] as? String ?: "",
            accountStatus = safeEnumName<MemberAccountStatus>(data["accountStatus"] as? String, MemberAccountStatus.ACTIVE.name),
            devotionPoints = (data["devotionPoints"] as? Number)?.toInt() ?: 45,
            bratLevel = (data["bratLevel"] as? Number)?.toInt() ?: 25,
            currentMood = data["currentMood"] as? String ?: "Playful",
            safewordLevel = safeEnumName<SafewordLevel>(data["safewordLevel"] as? String, SafewordLevel.GREEN.name),
            agreementSigned = data["agreementSigned"] as? Boolean ?: false,
            agreementInitials = data["agreementInitials"] as? String ?: "",
            agreementSignedAt = (data["agreementSignedAt"] as? Number)?.toLong() ?: 0L,
            sceneAgreementSignedAt = (data["sceneAgreementSignedAt"] as? Number)?.toLong() ?: 0L,
            sceneAgreementNotes = data["sceneAgreementNotes"] as? String ?: "",
            subDropReminderAt = (data["subDropReminderAt"] as? Number)?.toLong() ?: 0L,
            subDropCareNote = data["subDropCareNote"] as? String ?: "",
            safetyTimerEndAt = (data["safetyTimerEndAt"] as? Number)?.toLong() ?: 0L,
            safetyTrustedContact = data["safetyTrustedContact"] as? String ?: "",
            safetyLocationNote = data["safetyLocationNote"] as? String ?: "",
            lastActiveLabel = data["lastActiveLabel"] as? String ?: "Active",
            createdAtMillis = timestampMillis(doc, "createdAt")
        )
    }

    private fun handleFlowError(err: Throwable, op: OperationType, path: String) {
        if (err is CancellationException) {
            val cause = err.cause
            if (cause is FirebaseFirestoreException) {
                handleFirestoreError(cause, op, path)
            }
            throw err
        }
        handleFirestoreError(err, op, path)
    }

    private fun timestampMillis(doc: DocumentSnapshot, field: String): Long {
        val ts = doc.getTimestamp(field, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        if (ts != null) return ts.toDate().time
        val raw = doc.get(field)
        return when (raw) {
            is Timestamp -> raw.toDate().time
            is Number -> raw.toLong()
            else -> System.currentTimeMillis()
        }
    }

    private inline fun <reified T : Enum<T>> safeEnumName(raw: String?, fallback: String): String {
        if (raw.isNullOrBlank()) return fallback
        return runCatching { enumValueOf<T>(raw).name }.getOrDefault(fallback)
    }

    private fun extractMemberUid(threadId: String, fallbackUid: String): String =
        if (threadId.startsWith("dm_") && threadId.length > 3) threadId.removePrefix("dm_") else fallbackUid

    private fun newId(prefix: String): String =
        "${prefix}_${System.currentTimeMillis()}_${UUID.randomUUID().toString().replace("-", "").take(8)}"

    private fun stableLongId(docId: String): Long {
        var h = 1125899906842597L
        for (ch in docId) {
            h = 31 * h + ch.code
        }
        return kotlin.math.abs(h).coerceAtLeast(1L)
    }

    private fun dayLabelNow(): String =
        SimpleDateFormat("EEE", Locale.US).format(Date())

    private fun formatRelativeLabel(millis: Long): String {
        val diffMin = ((System.currentTimeMillis() - millis) / 60_000L).coerceAtLeast(0L)
        return when {
            diffMin < 2 -> "Just now"
            diffMin < 60 -> "${diffMin}m ago"
            diffMin < 1440 -> "${diffMin / 60}h ago"
            else -> "Active recently"
        }
    }

    companion object {
        const val MASTER_THREAD_TITLE = "Master"
        const val MASTER_ADMIN_EMAIL = GoogleAuthHelper.MASTER_ADMIN_EMAIL
    }
}
