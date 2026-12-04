package com.example.lumiere.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE movie_entries_new (
                movieId INTEGER NOT NULL,
                mediaType TEXT NOT NULL,
                title TEXT NOT NULL,
                posterPath TEXT,
                watched INTEGER NOT NULL,
                wantToWatch INTEGER NOT NULL,
                favorite INTEGER NOT NULL,
                rating REAL NOT NULL,
                updatedAt INTEGER NOT NULL,
                PRIMARY KEY(movieId, mediaType)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            INSERT INTO movie_entries_new
                (movieId, mediaType, title, posterPath, watched, wantToWatch, favorite, rating, updatedAt)
            SELECT movieId, 'movie', title, posterPath, watched, wantToWatch, favorite, rating, updatedAt
            FROM movie_entries
            """.trimIndent()
        )
        db.execSQL("DROP TABLE movie_entries")
        db.execSQL("ALTER TABLE movie_entries_new RENAME TO movie_entries")
    }
}

@Database(entities = [MovieEntry::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun movieEntryDao(): MovieEntryDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "lumiere.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
    }
}