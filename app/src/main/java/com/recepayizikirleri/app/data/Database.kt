package com.recepayizikirleri.app.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "zikir_progress", indices = [Index(value = ["programDay", "zikirIndex"], unique = true)])
data class ZikirProgress(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val programDay: Int,
    val zikirIndex: Int,
    val count: Int = 0,
    val completedAt: Long? = null,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "completion_record")
data class CompletionRecord(
    @PrimaryKey val id: Int = 1,
    val prayerDone: Boolean = false,
    val duaDone: Boolean = false
)

@Dao
interface ZikirDao {
    @Query("SELECT * FROM zikir_progress ORDER BY programDay, zikirIndex")
    fun observeAll(): Flow<List<ZikirProgress>>

    @Query("SELECT * FROM zikir_progress ORDER BY programDay, zikirIndex")
    suspend fun getAllSnapshot(): List<ZikirProgress>

    @Query("SELECT * FROM zikir_progress WHERE programDay=:day AND zikirIndex=:index LIMIT 1")
    suspend fun get(day: Int, index: Int): ZikirProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(item: ZikirProgress)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putAll(items: List<ZikirProgress>)

    @Query("DELETE FROM zikir_progress")
    suspend fun clearProgress()

    @Query("SELECT * FROM completion_record WHERE id=1")
    suspend fun getCompletion(): CompletionRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putCompletion(item: CompletionRecord)

    @Transaction
    suspend fun replaceAll(items: List<ZikirProgress>, completion: CompletionRecord) {
        clearProgress()
        putAll(items)
        putCompletion(completion)
    }
}

@Database(entities = [ZikirProgress::class, CompletionRecord::class], version = 1, exportSchema = false)
abstract class ZikirDatabase : RoomDatabase() {
    abstract fun dao(): ZikirDao

    companion object {
        @Volatile private var instance: ZikirDatabase? = null
        fun get(context: Context): ZikirDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, ZikirDatabase::class.java, "recep-zikirleri.db")
                .build().also { instance = it }
        }
    }
}
