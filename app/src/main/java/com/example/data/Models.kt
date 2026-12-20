package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class WriteLanguage(
    val code: String,
    val labelEn: String,
    val labelNative: String,
    val isRtl: Boolean
) {
    ENGLISH("EN", "English", "English", false),
    URDU("UR", "Urdu", "اردو", true);

    companion object {
        fun fromCode(code: String): WriteLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}

enum class LanguageFilter(val label: String) {
    ALL("All"),
    ENGLISH("English"),
    URDU("اردو")
}

enum class Genre(
    val id: String,
    val labelEn: String,
    val labelUr: String,
    val isPoetryGroup: Boolean
) {
    GHAZAL("GHAZAL", "Ghazal", "غزل", true),
    NAZM("NAZM", "Nazm", "نظم", true),
    POETRY("POETRY", "Poetry", "شاعری", true),
    SHORT_STORY("SHORT_STORY", "Short Story", "کہانی", false),
    AFSANA("AFSANA", "Afsana", "افسانہ", false),
    MICRO_FICTION("MICRO_FICTION", "Micro-Fiction", "مختصر کہانی", false),
    ESSAY("ESSAY", "Essay", "مضمون", false),
    ARTICLE("ARTICLE", "Article / Column", "کالم", false),
    SCRIPT("SCRIPT", "Script / Dialogue", "مکالمہ", false),
    TRAVELOGUE("TRAVELOGUE", "Travelogue", "سفرنامہ", false),
    QUOTES("QUOTES", "Quotes & Thoughts", "اقوال و خیالات", true);

    fun displayLabel(language: WriteLanguage): String =
        if (language == WriteLanguage.URDU) labelUr else labelEn

    companion object {
        fun fromId(id: String): Genre =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: POETRY
    }
}

enum class PaperMode(val label: String) {
    PARCHMENT("Blush"),
    IVORY("White"),
    NIGHT("Black")
}

@Entity(tableName = "writing_pieces")
data class WritingPieceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val body: String,
    val authorName: String,
    val authorPenName: String,
    val languageCode: String,
    val genreId: String,
    val moodTag: String = "",
    val promptId: Long? = null,
    val isDraft: Boolean = false,
    val isUserCreated: Boolean = false,
    val isBookmarked: Boolean = false,
    val isApplauded: Boolean = false,
    val applauseCount: Int = 0,
    val commentsCount: Int = 0,
    val readTimeMinutes: Int = 1,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val language: WriteLanguage get() = WriteLanguage.fromCode(languageCode)
    val genre: Genre get() = Genre.fromId(genreId)
}

@Entity(tableName = "arena_prompts")
data class PromptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val titleEn: String,
    val titleUr: String,
    val descriptionEn: String,
    val descriptionUr: String,
    val genreId: String,
    val languageCode: String,
    val targetGuide: String,
    val isFeatured: Boolean = false,
    val deadlineLabel: String = "This Week"
) {
    val language: WriteLanguage get() = WriteLanguage.fromCode(languageCode)
    val genre: Genre get() = Genre.fromId(genreId)
}

@Entity(tableName = "piece_comments")
data class CommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val pieceId: Long,
    val authorName: String,
    val authorPenName: String,
    val content: String,
    val isUrdu: Boolean,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "writer_profile")
data class WriterProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String,
    val penName: String,
    val bio: String,
    val preferredLanguage: String,
    val specialty: String
)

fun estimateReadTimeMinutes(body: String): Int {
    val words = countWords(body)
    return (words / 140).coerceAtLeast(1)
}

fun countWords(text: String): Int =
    text.trim().split(Regex("\\s+")).count { it.isNotBlank() }

fun countLines(text: String): Int =
    text.lines().count { it.isNotBlank() }
