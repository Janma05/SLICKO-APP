package com.example.data.cloud

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.data.fashion.SharedLookComment
import com.example.data.fashion.SharedLookSession
import com.example.data.fashion.SharedLookVoteItem
import com.example.data.model.Product
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

@Keep
@IgnoreExtraProperties
data class UserCloudSnapshot(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val walletBalanceInr: Long = 650L,
    val slickoCoins: Long = 180L,
    val selectedPinCode: String = "560041",
    val appLanguage: String = "EN",
    val wishlistSlugs: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TrialBagCloudRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val pinCode: String = "560041",
    val hubName: String = "Jayanagar Dark Store",
    val slotLabel: String = "Express 60-Min (Today)",
    val depositInr: Long = 199L,
    val status: String = "PACKING",
    val itemSlugs: List<String> = emptyList(),
    val keptSlugs: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

class SlickoCloudRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Please sign in with Google to enable live cloud sync.")
    }

    fun observeUserCloudSnapshot(): Flow<UserCloudSnapshot?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        UserCloudSnapshot::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun syncUserCloudSnapshot(
        displayName: String,
        email: String?,
        walletBalanceInr: Int,
        slickoCoins: Int,
        selectedPinCode: String,
        appLanguageCode: String,
        wishlistSlugs: List<String>
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val safeName = displayName.trim().ifBlank { "Slicko Shopper" }.take(80)
            val safePin = if (selectedPinCode.matches(Regex("^[0-9]{6}$"))) selectedPinCode else "560041"
            val safeLang = if (appLanguageCode in setOf("EN", "KN", "HI")) appLanguageCode else "EN"
            val boundedWishlist = wishlistSlugs.take(50)
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path

            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                val updateMap = mutableMapOf<String, Any>(
                    "displayName" to safeName,
                    "walletBalanceInr" to walletBalanceInr.coerceIn(0, 500_000),
                    "slickoCoins" to slickoCoins.coerceIn(0, 1_000_000),
                    "selectedPinCode" to safePin,
                    "appLanguage" to safeLang,
                    "wishlistSlugs" to boundedWishlist,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                email?.trim()?.take(160)?.takeIf { it.isNotEmpty() }?.let { updateMap["email"] = it }
                docRef.update(updateMap).await()
            } else {
                val createMap = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "walletBalanceInr" to walletBalanceInr.coerceIn(0, 500_000),
                    "slickoCoins" to slickoCoins.coerceIn(0, 1_000_000),
                    "selectedPinCode" to safePin,
                    "appLanguage" to safeLang,
                    "wishlistSlugs" to boundedWishlist,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                email?.trim()?.take(160)?.takeIf { it.isNotEmpty() }?.let { createMap["email"] = it }
                docRef.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun publishSharedLookPoll(session: SharedLookSession): Result<Unit> {
        val safeToken = sanitizeToken(session.token)
        val docPath = "shared_looks/$safeToken"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("shared_looks").document(safeToken)
            val itemsPayload = session.items.take(12).map { item ->
                mapOf(
                    "productSlug" to item.productSlug,
                    "title" to item.title.take(100),
                    "brand" to item.brand.take(60),
                    "variantLabel" to item.variantLabel.take(60),
                    "priceInr" to item.priceInr,
                    "loveVotes" to item.loveVotes,
                    "skipVotes" to item.skipVotes
                )
            }
            val commentsPayload = session.comments.take(40).map { c ->
                mapOf(
                    "id" to c.id,
                    "author" to c.author.take(50),
                    "note" to c.note.take(200),
                    "timestamp" to c.timestamp.take(40)
                )
            }

            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "items" to itemsPayload,
                        "comments" to commentsPayload,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "ownerId" to uid,
                        "token" to safeToken,
                        "title" to session.title.trim().ifBlank { "My SLICKO Look Poll" }.take(120),
                        "createdBy" to session.createdBy.trim().ifBlank { "Shopper" }.take(60),
                        "publicPoll" to true,
                        "items" to itemsPayload,
                        "comments" to commentsPayload,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeSharedLookPoll(
        token: String,
        catalogLookup: (String) -> Product?
    ): Flow<SharedLookSession?> = flow {
        val uid = requireUserId()
        val safeToken = sanitizeToken(token)
        val path = "shared_looks/$safeToken"
        emitAll(
            db.collection("shared_looks").document(safeToken)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) return@map null
                    val data = snapshot.data ?: return@map null
                    val title = (data["title"] as? String) ?: "SLICKO Outfit Poll"
                    val createdBy = (data["createdBy"] as? String) ?: "Friend"
                    val rawItems = (data["items"] as? List<*>) ?: emptyList<Any>()
                    val items = rawItems.mapNotNull { entry ->
                        val map = entry as? Map<*, *> ?: return@mapNotNull null
                        val slug = map["productSlug"] as? String ?: return@mapNotNull null
                        val catalogProd = catalogLookup(slug)
                        SharedLookVoteItem(
                            productSlug = slug,
                            title = (map["title"] as? String) ?: catalogProd?.title ?: slug,
                            brand = (map["brand"] as? String) ?: catalogProd?.brand ?: "Slicko",
                            variantLabel = (map["variantLabel"] as? String) ?: "Standard",
                            priceInr = (map["priceInr"] as? Number)?.toInt() ?: catalogProd?.priceInr ?: 0,
                            drawableRes = catalogProd?.primaryDrawable ?: R.drawable.img_prod_sneakers_1796796096825,
                            imageUrl = catalogProd?.imageUrl,
                            loveVotes = (map["loveVotes"] as? Number)?.toInt() ?: 0,
                            skipVotes = (map["skipVotes"] as? Number)?.toInt() ?: 0
                        )
                    }
                    val rawComments = (data["comments"] as? List<*>) ?: emptyList<Any>()
                    val comments = rawComments.mapNotNull { entry ->
                        val map = entry as? Map<*, *> ?: return@mapNotNull null
                        SharedLookComment(
                            id = (map["id"] as? String) ?: "c_${System.currentTimeMillis()}",
                            author = (map["author"] as? String) ?: "Friend",
                            note = (map["note"] as? String) ?: return@mapNotNull null,
                            timestamp = (map["timestamp"] as? String) ?: "Live"
                        )
                    }
                    if (items.isEmpty()) null else SharedLookSession(
                        token = safeToken,
                        title = title,
                        createdBy = createdBy,
                        items = items,
                        comments = comments
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveTrialBagOrder(
        bagId: String,
        pinCode: String,
        hubName: String,
        slotLabel: String,
        depositInr: Int,
        status: String,
        itemSlugs: List<String>,
        keptSlugs: List<String>
    ): Result<Unit> {
        val safeBagId = sanitizeToken(bagId)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/trial_bags/$safeBagId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("trial_bags").document(safeBagId)
            docPath = docRef.path
            val safePin = if (pinCode.matches(Regex("^[0-9]{6}$"))) pinCode else "560041"
            val safeStatus = if (status in setOf("PACKING", "EN_ROUTE_60_MIN", "DOORSTEP_TRIAL", "SETTLED")) {
                status
            } else {
                "PACKING"
            }

            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "status" to safeStatus,
                        "keptSlugs" to keptSlugs.take(3),
                        "slotLabel" to slotLabel.take(80),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "pinCode" to safePin,
                        "hubName" to hubName.take(80),
                        "slotLabel" to slotLabel.take(80),
                        "depositInr" to depositInr.coerceIn(0, 2000),
                        "status" to safeStatus,
                        "itemSlugs" to itemSlugs.take(3),
                        "keptSlugs" to keptSlugs.take(3),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    private fun sanitizeToken(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "").take(64)
        return cleaned.ifBlank { "SLK-LOOK-2026" }
    }
}
