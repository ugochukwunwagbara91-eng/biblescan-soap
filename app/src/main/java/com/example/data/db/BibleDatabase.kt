package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.BibleCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

@Database(
    entities = [
        BibleVerseEntity::class,
        SoapEntryEntity::class,
        ScanHistoryEntity::class,
        FavoriteVerseEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BibleDatabase : RoomDatabase() {
    abstract fun bibleVerseDao(): BibleVerseDao
    abstract fun soapEntryDao(): SoapEntryDao
    abstract fun scanHistoryDao(): ScanHistoryDao
    abstract fun favoriteVerseDao(): FavoriteVerseDao

    companion object {
        @Volatile
        private var INSTANCE: BibleDatabase? = null

        fun getInstance(context: Context): BibleDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BibleDatabase::class.java,
                    "biblescan_soap.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

object BibleAssetSeeder {
    private val assetFiles = listOf("bible_kjv_ot.json", "bible_kjv_nt.json")

    suspend fun ensureSeeded(context: Context, dao: BibleVerseDao) = withContext(Dispatchers.IO) {
        if (dao.getVerseCount() > 0) return@withContext
        val verses = mutableListOf<BibleVerseEntity>()
        assetFiles.forEach { fileName ->
            val jsonText = context.assets.open(fileName).bufferedReader().use { it.readText() }
            val array = JSONArray(jsonText)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val book = obj.getString("b")
                val chapter = obj.getInt("c")
                val verse = obj.getInt("v")
                val text = obj.getString("t")
                val testament = BibleCatalog.findByName(book)?.testament ?: "OT"
                verses.add(
                    BibleVerseEntity(
                        book = book,
                        chapter = chapter,
                        verse = verse,
                        text = text,
                        testament = testament
                    )
                )
            }
        }
        if (verses.isNotEmpty()) {
            dao.insertAll(verses)
        }
    }
}
