package com.example.lr4

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHandler(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = """
            CREATE TABLE $TABLE_ALBUMS (
                $KEY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_TITLE TEXT NOT NULL,
                $KEY_ARTIST TEXT NOT NULL,
                $KEY_GENRE TEXT NOT NULL,
                $KEY_RELEASE_YEAR INTEGER NOT NULL,
                $KEY_TRACK_COUNT INTEGER NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ALBUMS")
        onCreate(db)
    }

    fun addAlbum(album: MusicAlbum) {
        writableDatabase.use { db ->
            val values = ContentValues().apply {
                put(KEY_TITLE, album.title)
                put(KEY_ARTIST, album.artist)
                put(KEY_GENRE, album.genre)
                put(KEY_RELEASE_YEAR, album.releaseYear)
                put(KEY_TRACK_COUNT, album.trackCount)
            }
            db.insert(TABLE_ALBUMS, null, values)
        }
    }

    fun getAllAlbums(): List<MusicAlbum> {
        val albums = mutableListOf<MusicAlbum>()
        val selectQuery = "SELECT * FROM $TABLE_ALBUMS ORDER BY $KEY_ID DESC"

        readableDatabase.rawQuery(selectQuery, null).use { cursor ->
            if (cursor.moveToFirst()) {
                do {
                    albums.add(
                        MusicAlbum(
                            id = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)),
                            title = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TITLE)),
                            artist = cursor.getString(cursor.getColumnIndexOrThrow(KEY_ARTIST)),
                            genre = cursor.getString(cursor.getColumnIndexOrThrow(KEY_GENRE)),
                            releaseYear = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_RELEASE_YEAR)),
                            trackCount = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_TRACK_COUNT))
                        )
                    )
                } while (cursor.moveToNext())
            }
        }

        return albums
    }

    companion object {
        private const val DATABASE_VERSION = 1
        private const val DATABASE_NAME = "musicCollectionManager"
        private const val TABLE_ALBUMS = "albums"

        private const val KEY_ID = "id"
        private const val KEY_TITLE = "title"
        private const val KEY_ARTIST = "artist"
        private const val KEY_GENRE = "genre"
        private const val KEY_RELEASE_YEAR = "releaseYear"
        private const val KEY_TRACK_COUNT = "trackCount"
    }
}
