package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class WriterArenaCloudRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Please sign in with Google first.")
        }
        return uid
    }

    // Shared PUBLIC Arena feed (matches allow list: resource.data.visibility == 'PUBLIC')
    fun observePublicWritings(): Flow<List<FirestoreWritingPiece>> = flow {
        val uid = requireUserId()
        val path = "writings"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreWritingPiece::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // Current user's own writings including PRIVATE drafts (matches allow list: authorId == uid)
    fun observeMyWritings(userId: String): Flow<List<FirestoreWritingPiece>> = flow {
        if (userId.isBlank()) return@flow
        val path = "writings"
        emitAll(
            db.collection(path)
                .whereEqualTo("authorId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreWritingPiece::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeProfile(userId: String): Flow<FirestoreUserProfile?> = flow {
        if (userId.isBlank()) return@flow
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(
                            FirestoreUserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeBookmarkIds(userId: String): Flow<Set<String>> = flow {
        if (userId.isBlank()) return@flow
        val path = "users/$userId/bookmarks"
        emitAll(
            db.collection("users").document(userId).collection("bookmarks")
                .snapshots()
                .map { snap -> snap.documents.map { it.id }.toSet() }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeApplauseIds(userId: String): Flow<Set<String>> = flow {
        if (userId.isBlank()) return@flow
        val path = "users/$userId/applauses"
        emitAll(
            db.collection("users").document(userId).collection("applauses")
                .snapshots()
                .map { snap -> snap.documents.map { it.id }.toSet() }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeComments(writingId: String): Flow<List<FirestoreComment>> = flow {
        val uid = requireUserId()
        if (writingId.isBlank() || writingId.startsWith("classic_")) {
            emit(emptyList())
            return@flow
        }
        val path = "writings/$writingId/comments"
        emitAll(
            db.collection("writings").document(writingId).collection("comments")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        FirestoreComment::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfileExists(
        userId: String,
        fallbackDisplayName: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val docRef = db.collection("users").document(userId)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = fallbackDisplayName.trim().ifBlank { "Writer" }.take(60)
                val payload = mapOf(
                    "userId" to userId,
                    "displayName" to safeName,
                    "penName" to "مسافر",
                    "bio" to "Bilingual storyteller crafting verses in Urdu and prose in English.",
                    "preferredLanguage" to "BOTH",
                    "specialty" to "Poet & Storyteller",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        displayName: String,
        penName: String,
        bio: String,
        preferredLanguage: String,
        specialty: String
    ): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val docRef = db.collection("users").document(uid)
            val safeLang = if (preferredLanguage in listOf("EN", "UR", "BOTH")) preferredLanguage else "BOTH"
            val payload = mapOf(
                "displayName" to displayName.trim().ifBlank { "Writer" }.take(60),
                "penName" to penName.trim().take(40),
                "bio" to bio.trim().take(300),
                "preferredLanguage" to safeLang,
                "specialty" to specialty.trim().ifBlank { "Poet & Storyteller" }.take(60),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveWriting(
        editingId: String?,
        title: String,
        body: String,
        language: WriteLanguage,
        genre: Genre,
        moodTag: String,
        promptId: String?,
        coverImageData: String,
        isDraft: Boolean,
        profile: WriterProfileUi
    ): Result<String> {
        var path = "writings"
        return try {
            val uid = requireUserId()
            val safeTitle = title.trim().ifBlank {
                if (language == WriteLanguage.URDU) "بے عنوان تحریر" else "Untitled Piece"
            }.take(140)
            val safeBody = body.trim().take(15_000)
            val safePen = profile.penName.trim().take(40)
            val safeAuthor = profile.displayName.trim().ifBlank { "Writer" }.take(60)
            val safeMood = moodTag.trim().take(60)
            val safePrompt = promptId?.trim()?.take(64).orEmpty()
            val safeCover = coverImageData.take(450_000)
            val visibility = if (isDraft) "PRIVATE" else "PUBLIC"
            val readTime = estimateReadTimeMinutes(safeBody).toLong().coerceIn(1L, 200L)

            if (!editingId.isNullOrBlank() && !editingId.startsWith("classic_")) {
                val docRef = db.collection("writings").document(editingId)
                path = docRef.path
                val updates = mutableMapOf<String, Any>(
                    "authorName" to safeAuthor,
                    "authorPenName" to safePen,
                    "title" to safeTitle,
                    "body" to safeBody,
                    "languageCode" to language.code,
                    "genreId" to genre.id,
                    "moodTag" to safeMood,
                    "promptId" to safePrompt,
                    "coverImageData" to safeCover,
                    "visibility" to visibility,
                    "readTimeMinutes" to readTime,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
                Result.success(editingId)
            } else {
                val docRef = db.collection("writings").document()
                path = docRef.path
                val payload = buildMap<String, Any> {
                    put("authorId", uid)
                    put("authorName", safeAuthor)
                    if (safePen.isNotEmpty()) put("authorPenName", safePen)
                    put("title", safeTitle)
                    put("body", safeBody)
                    put("languageCode", language.code)
                    put("genreId", genre.id)
                    if (safeMood.isNotEmpty()) put("moodTag", safeMood)
                    if (safePrompt.isNotEmpty()) put("promptId", safePrompt)
                    if (safeCover.isNotEmpty()) put("coverImageData", safeCover)
                    put("visibility", visibility)
                    put("readTimeMinutes", readTime)
                    put("applauseCount", 0L)
                    put("commentsCount", 0L)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
                Result.success(docRef.id)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteWriting(writingId: String): Result<Unit> {
        var path = "writings/$writingId"
        return try {
            requireUserId()
            require(writingId.isNotBlank() && !writingId.startsWith("classic_")) {
                "Only your own cloud writings can be deleted."
            }
            val docRef = db.collection("writings").document(writingId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleBookmark(pieceId: String, currentlyBookmarked: Boolean): Result<Unit> {
        var path = "users/unknown/bookmarks/$pieceId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("bookmarks").document(pieceId)
            path = docRef.path
            if (currentlyBookmarked) {
                docRef.delete().await()
            } else {
                docRef.set(
                    mapOf(
                        "pieceId" to pieceId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleApplause(piece: WritingPieceUi): Result<Unit> {
        var path = "writings/${piece.id}"
        return try {
            val uid = requireUserId()
            val applauseRef = db.collection("users").document(uid).collection("applauses").document(piece.id)
            if (piece.isClassicShowcase) {
                if (piece.isApplauded) applauseRef.delete().await()
                else applauseRef.set(mapOf("writingId" to piece.id, "createdAt" to FieldValue.serverTimestamp())).await()
                return Result.success(Unit)
            }
            val writingRef = db.collection("writings").document(piece.id)
            path = writingRef.path
            val batch = db.batch()
            if (piece.isApplauded) {
                batch.delete(applauseRef)
                if (piece.applauseCount > 0) {
                    batch.update(writingRef, "applauseCount", FieldValue.increment(-1L))
                }
            } else {
                batch.set(
                    applauseRef,
                    mapOf("writingId" to piece.id, "createdAt" to FieldValue.serverTimestamp())
                )
                batch.update(writingRef, "applauseCount", FieldValue.increment(1L))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addComment(
        piece: WritingPieceUi,
        content: String,
        profile: WriterProfileUi
    ): Result<Unit> {
        var path = "writings/${piece.id}/comments"
        return try {
            val uid = requireUserId()
            val trimmed = content.trim().take(1000)
            require(trimmed.isNotEmpty()) { "Comment cannot be empty" }
            if (piece.isClassicShowcase) {
                return Result.failure(IllegalArgumentException("Publish your own piece or comment on live community writings."))
            }
            val hasUrdu = trimmed.any { it in '\u0600'..'\u06FF' }
            val commentRef = db.collection("writings").document(piece.id).collection("comments").document()
            val writingRef = db.collection("writings").document(piece.id)
            path = commentRef.path
            val safePen = profile.penName.trim().take(40)
            val payload = buildMap<String, Any> {
                put("authorId", uid)
                put("authorName", profile.displayName.trim().ifBlank { "Writer" }.take(60))
                if (safePen.isNotEmpty()) put("authorPenName", safePen)
                put("writingAuthorId", piece.authorId)
                put("visibility", if (piece.isDraft) "PRIVATE" else "PUBLIC")
                put("content", trimmed)
                put("scriptUrdu", hasUrdu)
                put("createdAt", FieldValue.serverTimestamp())
            }
            val batch = db.batch()
            batch.set(commentRef, payload)
            batch.update(writingRef, "commentsCount", FieldValue.increment(1L))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
