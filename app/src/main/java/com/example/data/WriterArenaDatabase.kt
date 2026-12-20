package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        WritingPieceEntity::class,
        PromptEntity::class,
        CommentEntity::class,
        WriterProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class WriterArenaDatabase : RoomDatabase() {
    abstract fun writerArenaDao(): WriterArenaDao

    companion object {
        @Volatile
        private var INSTANCE: WriterArenaDatabase? = null

        fun getInstance(context: Context): WriterArenaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(appContext: Context): WriterArenaDatabase {
            lateinit var db: WriterArenaDatabase
            db = Room.databaseBuilder(
                appContext,
                WriterArenaDatabase::class.java,
                "writer_arena.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(sqliteDb: SupportSQLiteDatabase) {
                        super.onCreate(sqliteDb)
                        CoroutineScope(Dispatchers.IO).launch {
                            seedIfNeeded(db.writerArenaDao())
                        }
                    }
                })
                .build()
            return db
        }

        suspend fun seedIfNeeded(dao: WriterArenaDao) {
            if (dao.countPrompts() == 0) {
                dao.insertPrompts(SeedData.prompts)
            }
            if (dao.countAllPieces() == 0) {
                dao.insertPieces(SeedData.pieces)
                dao.insertComments(SeedData.comments)
            }
            dao.upsertProfile(SeedData.defaultProfile)
        }
    }
}
