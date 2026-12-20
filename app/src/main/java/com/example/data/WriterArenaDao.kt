package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WriterArenaDao {

    @Query("SELECT * FROM writing_pieces WHERE isDraft = 0 ORDER BY createdAt DESC")
    fun observePublishedPieces(): Flow<List<WritingPieceEntity>>

    @Query("SELECT * FROM writing_pieces WHERE isBookmarked = 1 ORDER BY updatedAt DESC")
    fun observeBookmarkedPieces(): Flow<List<WritingPieceEntity>>

    @Query("SELECT * FROM writing_pieces WHERE isUserCreated = 1 AND isDraft = 0 ORDER BY updatedAt DESC")
    fun observeUserPublishedPieces(): Flow<List<WritingPieceEntity>>

    @Query("SELECT * FROM writing_pieces WHERE isDraft = 1 ORDER BY updatedAt DESC")
    fun observeDrafts(): Flow<List<WritingPieceEntity>>

    @Query("SELECT * FROM writing_pieces WHERE id = :pieceId LIMIT 1")
    fun observePieceById(pieceId: Long): Flow<WritingPieceEntity?>

    @Query("SELECT * FROM writing_pieces WHERE id = :pieceId LIMIT 1")
    suspend fun getPieceById(pieceId: Long): WritingPieceEntity?

    @Query("SELECT COUNT(*) FROM writing_pieces")
    suspend fun countAllPieces(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPiece(piece: WritingPieceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPieces(pieces: List<WritingPieceEntity>)

    @Update
    suspend fun updatePiece(piece: WritingPieceEntity)

    @Query("DELETE FROM writing_pieces WHERE id = :pieceId")
    suspend fun deletePieceById(pieceId: Long)

    @Query("UPDATE writing_pieces SET isBookmarked = :bookmarked, updatedAt = :timestamp WHERE id = :pieceId")
    suspend fun setBookmark(pieceId: Long, bookmarked: Boolean, timestamp: Long)

    @Query("UPDATE writing_pieces SET isApplauded = :applauded, applauseCount = :newCount WHERE id = :pieceId")
    suspend fun setApplause(pieceId: Long, applauded: Boolean, newCount: Int)

    @Query("UPDATE writing_pieces SET commentsCount = commentsCount + 1 WHERE id = :pieceId")
    suspend fun incrementCommentsCount(pieceId: Long)

    @Query("SELECT * FROM arena_prompts ORDER BY isFeatured DESC, id ASC")
    fun observePrompts(): Flow<List<PromptEntity>>

    @Query("SELECT COUNT(*) FROM arena_prompts")
    suspend fun countPrompts(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrompts(prompts: List<PromptEntity>)

    @Query("SELECT * FROM piece_comments WHERE pieceId = :pieceId ORDER BY createdAt DESC")
    fun observeCommentsForPiece(pieceId: Long): Flow<List<CommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComments(comments: List<CommentEntity>)

    @Query("DELETE FROM piece_comments WHERE pieceId = :pieceId")
    suspend fun deleteCommentsForPiece(pieceId: Long)

    @Query("SELECT * FROM writer_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<WriterProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: WriterProfileEntity)
}
