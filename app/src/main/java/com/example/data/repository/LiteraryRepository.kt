package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.core.unwrapFirestoreException
import com.example.data.model.DocumentCategory
import com.example.data.model.LiteraryDocument
import com.example.data.model.Notebook
import com.example.data.model.StoryElement
import com.example.data.model.UserPreferences
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class LiteraryRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        Firebase.auth
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Sintraverse cloud storage.")
    }

    // --- User Profile ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val docRef = db.collection("users").document(userId)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = error.unwrapFirestoreException()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path, auth)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(
        displayName: String = "Literary Author",
        email: String? = null,
        photoUrl: String? = null
    ): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid)
        return try {
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("displayName", displayName.trim().ifBlank { "Literary Author" }.take(100))
                    if (!email.isNullOrBlank()) put("email", email.take(254))
                    if (!photoUrl.isNullOrBlank()) put("photoUrl", photoUrl.take(1000))
                    put("dailyWordGoal", 500L)
                    put("totalWordsWritten", 0L)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path, auth)
            Result.failure(e)
        }
    }

    suspend fun updateDisplayName(name: String): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid)
        val cleaned = name.trim().ifBlank { "Literary Author" }.take(100)
        return try {
            docRef.update(
                mapOf(
                    "displayName" to cleaned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path, auth)
            Result.failure(e)
        }
    }

    suspend fun updateDailyGoal(goal: Long): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid)
        val safeGoal = goal.coerceIn(50L, 100_000L)
        return try {
            docRef.update(
                mapOf(
                    "dailyWordGoal" to safeGoal,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path, auth)
            Result.failure(e)
        }
    }

    // --- Documents ---

    fun observeDocuments(userId: String): Flow<List<LiteraryDocument>> = flow {
        val colRef = db.collection("users").document(userId).collection("documents")
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LiteraryDocument::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<LiteraryDocument> { it.isPinned }
                            .thenByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                    )
                }
                .catch { error ->
                    val firestoreError = error.unwrapFirestoreException()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, colRef.path, auth)
                    }
                    throw error
                }
        )
    }

    suspend fun getDocument(documentId: String): Result<LiteraryDocument?> {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid).collection("documents").document(documentId)
        return try {
            val snap = docRef.get().await()
            val doc = snap.toObject(
                LiteraryDocument::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            Result.success(doc)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path, auth)
            Result.failure(e)
        }
    }

    suspend fun createDocument(doc: LiteraryDocument): Result<String> {
        val uid = requireUserId()
        val colRef = db.collection("users").document(uid).collection("documents")
        val docRef = if (doc.id.isNotBlank()) colRef.document(doc.id) else colRef.document()
        val payload = buildMap<String, Any> {
            put("userId", uid)
            put("title", doc.title.take(200))
            put("content", doc.content.take(300_000))
            doc.richDataJson?.take(500_000)?.let { put("richDataJson", it) }
            put("category", DocumentCategory.fromString(doc.category).displayName)
            doc.notebookId?.take(128)?.takeIf { it.isNotBlank() }?.let { put("notebookId", it) }
            put("tags", doc.tags.take(15))
            put("isFavourite", doc.isFavourite)
            put("isPinned", doc.isPinned)
            put("isTrashed", doc.isTrashed)
            put("wordCount", doc.wordCount.coerceAtLeast(0L))
            put("characterCount", doc.characterCount.coerceAtLeast(0L))
            doc.fontPreference?.take(60)?.takeIf { it.isNotBlank() }?.let { put("fontPreference", it) }
            put("createdAt", FieldValue.serverTimestamp())
            put("updatedAt", FieldValue.serverTimestamp())
        }
        return try {
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path, auth)
            Result.failure(e)
        }
    }

    suspend fun updateDocument(doc: LiteraryDocument): Result<Unit> {
        val uid = requireUserId()
        require(doc.id.isNotBlank()) { "Document ID must not be blank for update" }
        val docRef = db.collection("users").document(uid).collection("documents").document(doc.id)
        val updates = mapOf<String, Any?>(
            "title" to doc.title.take(200),
            "content" to doc.content.take(300_000),
            "richDataJson" to (doc.richDataJson?.take(500_000) ?: "{}"),
            "category" to DocumentCategory.fromString(doc.category).displayName,
            "notebookId" to doc.notebookId?.take(128)?.takeIf { it.isNotBlank() },
            "tags" to doc.tags.take(15),
            "isFavourite" to doc.isFavourite,
            "isPinned" to doc.isPinned,
            "isTrashed" to doc.isTrashed,
            "wordCount" to doc.wordCount.coerceAtLeast(0L),
            "characterCount" to doc.characterCount.coerceAtLeast(0L),
            "fontPreference" to doc.fontPreference?.take(60)?.takeIf { it.isNotBlank() },
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return try {
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path, auth)
            Result.failure(e)
        }
    }

    suspend fun toggleDocumentFlags(
        documentId: String,
        isFavourite: Boolean? = null,
        isPinned: Boolean? = null,
        isTrashed: Boolean? = null
    ): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid).collection("documents").document(documentId)
        val updates = buildMap<String, Any> {
            isFavourite?.let { put("isFavourite", it) }
            isPinned?.let { put("isPinned", it) }
            isTrashed?.let { put("isTrashed", it) }
            put("updatedAt", FieldValue.serverTimestamp())
        }
        return try {
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path, auth)
            Result.failure(e)
        }
    }

    suspend fun deleteDocumentPermanently(documentId: String): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid).collection("documents").document(documentId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path, auth)
            Result.failure(e)
        }
    }

    // --- Notebooks ---

    fun observeNotebooks(userId: String): Flow<List<Notebook>> = flow {
        val colRef = db.collection("users").document(userId).collection("notebooks")
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Notebook::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = error.unwrapFirestoreException()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, colRef.path, auth)
                    }
                    throw error
                }
        )
    }

    suspend fun createNotebook(name: String, description: String?, accentColor: String?): Result<String> {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid).collection("notebooks").document()
        val payload = buildMap<String, Any> {
            put("userId", uid)
            put("name", name.trim().ifBlank { "Untitled Notebook" }.take(100))
            description?.take(300)?.takeIf { it.isNotBlank() }?.let { put("description", it) }
            accentColor?.take(30)?.takeIf { it.isNotBlank() }?.let { put("accentColor", it) }
            put("createdAt", FieldValue.serverTimestamp())
            put("updatedAt", FieldValue.serverTimestamp())
        }
        return try {
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path, auth)
            Result.failure(e)
        }
    }

    suspend fun deleteNotebook(notebookId: String): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid).collection("notebooks").document(notebookId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path, auth)
            Result.failure(e)
        }
    }

    // --- Story Elements (Plots, Characters, Worlds) ---

    fun observeStoryElements(userId: String): Flow<List<StoryElement>> = flow {
        val colRef = db.collection("users").document(userId).collection("storyElements")
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StoryElement::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = error.unwrapFirestoreException()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, colRef.path, auth)
                    }
                    throw error
                }
        )
    }

    suspend fun saveStoryElement(element: StoryElement): Result<String> {
        val uid = requireUserId()
        val colRef = db.collection("users").document(uid).collection("storyElements")
        val isNew = element.id.isBlank()
        val docRef = if (isNew) colRef.document() else colRef.document(element.id)
        return try {
            if (isNew) {
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("elementType", element.elementType)
                    put("title", element.title.ifBlank { "Untitled Story Element" }.take(200))
                    element.genre?.take(100)?.takeIf { it.isNotBlank() }?.let { put("genre", it) }
                    put("themes", element.themes.take(15))
                    put("summary", element.summary.take(10_000))
                    put("detailsJson", element.detailsJson.take(200_000))
                    element.linkedDocumentId?.take(128)?.takeIf { it.isNotBlank() }?.let { put("linkedDocumentId", it) }
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
            } else {
                val updates = mapOf<String, Any?>(
                    "elementType" to element.elementType,
                    "title" to element.title.ifBlank { "Untitled Story Element" }.take(200),
                    "genre" to element.genre?.take(100)?.takeIf { it.isNotBlank() },
                    "themes" to element.themes.take(15),
                    "summary" to element.summary.take(10_000),
                    "detailsJson" to element.detailsJson.take(200_000),
                    "linkedDocumentId" to element.linkedDocumentId?.take(128)?.takeIf { it.isNotBlank() },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path, auth)
            Result.failure(e)
        }
    }

    suspend fun deleteStoryElement(elementId: String): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid).collection("storyElements").document(elementId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path, auth)
            Result.failure(e)
        }
    }

    // --- Preferences ---

    fun observePreferences(userId: String): Flow<UserPreferences?> = flow {
        val docRef = db.collection("users").document(userId).collection("preferences").document("settings")
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        UserPreferences::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = error.unwrapFirestoreException()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path, auth)
                    }
                    throw error
                }
        )
    }

    suspend fun savePreferences(prefs: UserPreferences): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid).collection("preferences").document("settings")
        val payload = mapOf(
            "userId" to uid,
            "themeMode" to prefs.themeMode,
            "editorFont" to prefs.editorFont.take(60),
            "fontSizeSp" to prefs.fontSizeSp.coerceIn(12L, 36L),
            "lineSpacingMultiplier" to prefs.lineSpacingMultiplier.coerceIn(1.0, 2.5),
            "paragraphSpacingDp" to prefs.paragraphSpacingDp.coerceIn(0L, 32L),
            "pageColorMode" to prefs.pageColorMode.take(40),
            "showSidebarOnWide" to prefs.showSidebarOnWide,
            "pageViewEnabled" to prefs.pageViewEnabled,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return try {
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path, auth)
            Result.failure(e)
        }
    }
}
