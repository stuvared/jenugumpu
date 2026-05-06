package com.example.jenugumpu

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "users")
data class User(
    @PrimaryKey val username: String,
    val password: String
)

@Entity(tableName = "honey_harvest")
data class HoneyHarvest(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val floralSource: String,
    val quantityKg: Double,
    val location: String, // Tracks where the honey was found
    val date: Long = System.currentTimeMillis()
)

@Dao
interface HoneyDao {
    @Insert
    suspend fun insertHarvest(harvest: HoneyHarvest)

    // FIX: Changed 'harvest_table' to 'honey_harvest'
    @Query("SELECT * FROM honey_harvest ORDER BY date DESC")
    fun getAllHarvests(): Flow<List<HoneyHarvest>>

    // FIX: Ensure this also says 'honey_harvest'
    @Query("SELECT SUM(quantityKg) FROM honey_harvest")
    fun getTotalStock(): Flow<Double?>
}

@Database(entities = [HoneyHarvest::class, User::class], version = 6, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun honeyDao(): HoneyDao
}