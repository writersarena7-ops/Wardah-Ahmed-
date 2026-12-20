package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FirestoreUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val penName: String = "",
    val bio: String = "",
    val preferredLanguage: String = "BOTH",
    val specialty: String = "Poet & Storyteller",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreWritingPiece(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorPenName: String = "",
    val title: String = "",
    val body: String = "",
    val languageCode: String = "EN",
    val genreId: String = Genre.POETRY.id,
    val moodTag: String = "",
    val promptId: String = "",
    val coverImageData: String = "",
    val visibility: String = "PUBLIC",
    val readTimeMinutes: Long = 1L,
    val applauseCount: Long = 0L,
    val commentsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val language: WriteLanguage get() = WriteLanguage.fromCode(languageCode)
    val genre: Genre get() = Genre.fromId(genreId)
    val draftMode: Boolean get() = visibility == "PRIVATE"
}

@Keep
@IgnoreExtraProperties
data class FirestoreComment(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorPenName: String = "",
    val writingAuthorId: String = "",
    val visibility: String = "PUBLIC",
    val content: String = "",
    val scriptUrdu: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreBookmark(
    @DocumentId val id: String = "",
    val pieceId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreApplause(
    @DocumentId val id: String = "",
    val writingId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

/**
 * Unified UI model used across Arena Feed, Prompts, Library, Profile, and Reader.
 * Supports both live cloud-synced Firestore writings and optional local curated anthology items.
 */
data class WritingPieceUi(
    val id: String,
    val authorId: String,
    val authorName: String,
    val authorPenName: String,
    val title: String,
    val body: String,
    val languageCode: String,
    val genreId: String,
    val moodTag: String = "",
    val promptId: String = "",
    val coverImageData: String = "",
    val isDraft: Boolean = false,
    val isOwnedByCurrentUser: Boolean = false,
    val isClassicShowcase: Boolean = false,
    val isBookmarked: Boolean = false,
    val isApplauded: Boolean = false,
    val applauseCount: Int = 0,
    val commentsCount: Int = 0,
    val readTimeMinutes: Int = 1,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
) {
    val language: WriteLanguage get() = WriteLanguage.fromCode(languageCode)
    val genre: Genre get() = Genre.fromId(genreId)
}

data class CommentUi(
    val id: String,
    val authorId: String,
    val authorName: String,
    val authorPenName: String,
    val content: String,
    val scriptUrdu: Boolean,
    val createdAtMillis: Long
)

data class PromptItem(
    val id: String,
    val titleEn: String,
    val titleUr: String,
    val descriptionEn: String,
    val descriptionUr: String,
    val genreId: String,
    val languageCode: String,
    val targetGuide: String,
    val featured: Boolean = false,
    val deadlineLabel: String = "This Week"
) {
    val language: WriteLanguage get() = WriteLanguage.fromCode(languageCode)
    val genre: Genre get() = Genre.fromId(genreId)
}

data class WriterProfileUi(
    val userId: String = "",
    val displayName: String = "New Writer",
    val penName: String = "مسافر",
    val bio: String = "Bilingual storyteller crafting verses in Urdu and prose in English.",
    val preferredLanguage: String = "BOTH",
    val specialty: String = "Poet & Storyteller"
)

object CuratedAnthology {
    val prompts: List<PromptItem> = SeedData.prompts.map {
        PromptItem(
            id = "prompt_${it.id}",
            titleEn = it.titleEn,
            titleUr = it.titleUr,
            descriptionEn = it.descriptionEn,
            descriptionUr = it.descriptionUr,
            genreId = it.genreId,
            languageCode = it.languageCode,
            targetGuide = it.targetGuide,
            featured = it.isFeatured,
            deadlineLabel = it.deadlineLabel
        )
    }

    val classicPieces: List<WritingPieceUi> = SeedData.pieces
        .filter { !it.isDraft && !it.isUserCreated }
        .map {
            WritingPieceUi(
                id = "classic_${it.id}",
                authorId = "anthology",
                authorName = it.authorName,
                authorPenName = it.authorPenName,
                title = it.title,
                body = it.body,
                languageCode = it.languageCode,
                genreId = it.genreId,
                moodTag = it.moodTag,
                promptId = it.promptId?.let { pid -> "prompt_$pid" }.orEmpty(),
                isDraft = false,
                isOwnedByCurrentUser = false,
                isClassicShowcase = true,
                applauseCount = it.applauseCount,
                commentsCount = SeedData.comments.count { c -> c.pieceId == it.id },
                readTimeMinutes = it.readTimeMinutes,
                createdAtMillis = it.createdAt,
                updatedAtMillis = it.updatedAt
            )
        }

    fun classicComments(pieceId: String): List<CommentUi> {
        val rawId = pieceId.removePrefix("classic_").toLongOrNull() ?: return emptyList()
        return SeedData.comments.filter { it.pieceId == rawId }.map {
            CommentUi(
                id = "classic_comment_${it.id}",
                authorId = "anthology",
                authorName = it.authorName,
                authorPenName = it.authorPenName,
                content = it.content,
                scriptUrdu = it.isUrdu,
                createdAtMillis = it.createdAt
            )
        }
    }
}
