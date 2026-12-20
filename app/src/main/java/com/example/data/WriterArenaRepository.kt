package com.example.data

import kotlinx.coroutines.flow.Flow

class WriterArenaRepository(private val dao: WriterArenaDao) {

    val publishedPieces: Flow<List<WritingPieceEntity>> = dao.observePublishedPieces()
    val bookmarkedPieces: Flow<List<WritingPieceEntity>> = dao.observeBookmarkedPieces()
    val userPublishedPieces: Flow<List<WritingPieceEntity>> = dao.observeUserPublishedPieces()
    val drafts: Flow<List<WritingPieceEntity>> = dao.observeDrafts()
    val prompts: Flow<List<PromptEntity>> = dao.observePrompts()
    val profile: Flow<WriterProfileEntity?> = dao.observeProfile()

    suspend fun ensureSeeded() {
        if (dao.countPrompts() == 0) {
            dao.insertPrompts(SeedData.prompts)
        }
        if (dao.countAllPieces() == 0) {
            dao.insertPieces(SeedData.pieces)
            dao.insertComments(SeedData.comments)
            dao.upsertProfile(SeedData.defaultProfile)
        }
    }

    fun observePiece(pieceId: Long): Flow<WritingPieceEntity?> = dao.observePieceById(pieceId)

    fun observeComments(pieceId: Long): Flow<List<CommentEntity>> =
        dao.observeCommentsForPiece(pieceId)

    suspend fun savePiece(
        editingId: Long?,
        title: String,
        body: String,
        language: WriteLanguage,
        genre: Genre,
        moodTag: String,
        promptId: Long?,
        isDraft: Boolean,
        profile: WriterProfileEntity
    ): Long {
        val now = System.currentTimeMillis()
        val readTime = estimateReadTimeMinutes(body)
        if (editingId != null) {
            val existing = dao.getPieceById(editingId)
            if (existing != null) {
                dao.updatePiece(
                    existing.copy(
                        title = title.trim(),
                        body = body.trim(),
                        languageCode = language.code,
                        genreId = genre.id,
                        moodTag = moodTag.trim(),
                        promptId = promptId,
                        isDraft = isDraft,
                        readTimeMinutes = readTime,
                        updatedAt = now
                    )
                )
                return existing.id
            }
        }
        val newPiece = WritingPieceEntity(
            title = title.trim(),
            body = body.trim(),
            authorName = profile.displayName.ifBlank { "Writer" },
            authorPenName = profile.penName,
            languageCode = language.code,
            genreId = genre.id,
            moodTag = moodTag.trim(),
            promptId = promptId,
            isDraft = isDraft,
            isUserCreated = true,
            readTimeMinutes = readTime,
            createdAt = now,
            updatedAt = now
        )
        return dao.insertPiece(newPiece)
    }

    suspend fun deletePiece(pieceId: Long) {
        dao.deleteCommentsForPiece(pieceId)
        dao.deletePieceById(pieceId)
    }

    suspend fun toggleBookmark(piece: WritingPieceEntity) {
        dao.setBookmark(piece.id, !piece.isBookmarked, System.currentTimeMillis())
    }

    suspend fun toggleApplause(piece: WritingPieceEntity) {
        val nextApplauded = !piece.isApplauded
        val nextCount = if (nextApplauded) piece.applauseCount + 1 else (piece.applauseCount - 1).coerceAtLeast(0)
        dao.setApplause(piece.id, nextApplauded, nextCount)
    }

    suspend fun addComment(pieceId: Long, content: String, profile: WriterProfileEntity) {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) return
        val hasUrdu = trimmed.any { it in '\u0600'..'\u06FF' }
        dao.insertComment(
            CommentEntity(
                pieceId = pieceId,
                authorName = profile.displayName.ifBlank { "Writer" },
                authorPenName = profile.penName,
                content = trimmed,
                isUrdu = hasUrdu,
                createdAt = System.currentTimeMillis()
            )
        )
        dao.incrementCommentsCount(pieceId)
    }

    suspend fun updateProfile(profile: WriterProfileEntity) {
        dao.upsertProfile(profile.copy(id = 1))
    }
}
