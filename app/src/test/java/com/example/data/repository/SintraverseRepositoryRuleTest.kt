package com.example.data.repository

import com.example.base.FirestoreEmulatorTestBase
import com.example.data.model.DocumentCategory
import com.example.data.model.LiteraryDocument
import com.example.data.model.StoryElement
import com.example.data.model.StoryElementType
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class SintraverseRepositoryRuleTest : FirestoreEmulatorTestBase() {

    @Test
    fun createAndObserveDocument_authenticatedOwner_succeeds() = runBlocking {
        val uid = signInTestUser(ALICE_EMAIL)
        val repository = LiteraryRepository(firestore, auth)

        val uniqueTitle = "Sonnet_${UUID.randomUUID().toString().take(8)}"
        val createResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.createDocument(
                LiteraryDocument(
                    userId = uid,
                    title = uniqueTitle,
                    content = "Shall I compare thee to a velvet night?",
                    category = DocumentCategory.POEMS.displayName,
                    tags = listOf("sonnet"),
                    wordCount = 8L,
                    characterCount = 40L
                )
            )
        }
        assertTrue(createResult.isSuccess)
        val docId = createResult.getOrThrow()
        assertTrue(docId.isNotBlank())

        val docs = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeDocuments(uid).first { list -> list.any { it.id == docId } }
        }
        val created = docs.first { it.id == docId }
        assertEquals(uniqueTitle, created.title)
        assertNotNull(created.createdAt)
        assertNotNull(created.updatedAt)

        val updateResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.updateDocument(created.copy(title = "$uniqueTitle Revised"))
        }
        assertTrue(updateResult.isSuccess)
    }

    @Test
    fun saveStoryElementAndNotebook_authenticatedOwner_succeeds() = runBlocking {
        val uid = signInTestUser(ALICE_EMAIL)
        val repository = LiteraryRepository(firestore, auth)

        val nbResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.createNotebook("Gothic Essays", "Criticism & drafts", "burgundy")
        }
        assertTrue(nbResult.isSuccess)

        val elemResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.saveStoryElement(
                StoryElement(
                    userId = uid,
                    elementType = StoryElementType.PLOT_OUTLINE.name,
                    title = "The Clockwork Library",
                    genre = "Gothic Mystery",
                    themes = listOf("Memory", "Obsession"),
                    summary = "An archivist decodes her own future handwriting.",
                    detailsJson = "[]"
                )
            )
        }
        assertTrue(elemResult.isSuccess)
    }

    @Test
    fun observeDocuments_unauthenticatedCaller_failsWithPermissionDenied() = runBlocking {
        auth.signOut()
        val repository = LiteraryRepository(firestore, auth)

        var caught: Exception? = null
        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                repository.observeDocuments("alice_placeholder_uid").first()
            }
        } catch (e: Exception) {
            caught = e
        }
        assertNotNull(caught)
        val firestoreException = checkNotNull(caught?.unwrapFirestoreException()) {
            "Expected nested FirebaseFirestoreException, got $caught"
        }
        assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreException.code)
    }

    @Test
    fun getDocument_crossUserAccess_failsWithPermissionDenied() = runBlocking {
        val aliceUid = signInTestUser(ALICE_EMAIL)
        val aliceRepo = LiteraryRepository(firestore, auth)
        val docId = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.createDocument(
                LiteraryDocument(
                    userId = aliceUid,
                    title = "Alice Private Draft",
                    content = "For Alice's eyes only.",
                    category = DocumentCategory.JOURNALS.displayName,
                    wordCount = 4L,
                    characterCount = 22L
                )
            ).getOrThrow()
        }

        signInTestUser(BOB_EMAIL)
        var denied = false
        try {
            withTimeout(DEFAULT_TIMEOUT_MS) {
                firestore.collection("users").document(aliceUid)
                    .collection("documents").document(docId)
                    .get().await()
            }
        } catch (e: FirebaseFirestoreException) {
            denied = e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
        }
        assertTrue("Expected Bob's cross-user read to fail with PERMISSION_DENIED", denied)
    }

    private companion object {
        const val ALICE_EMAIL = "alice_sintraverse@test.com"
        const val BOB_EMAIL = "bob_sintraverse@test.com"
        const val DEFAULT_TIMEOUT_MS = 5000L
        const val FLOW_TIMEOUT_MS = 4000L
    }
}
