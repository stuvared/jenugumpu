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
    val pricePerKg: Double = 0.0,
    val location: String,
    val date: Long = System.currentTimeMillis()
)

@Dao
interface HoneyDao {
    @Insert
    suspend fun insertHarvest(harvest: HoneyHarvest)

    // NEW: Command to delete a specific harvest
    @Delete
    suspend fun deleteHarvest(harvest: HoneyHarvest)

    @Query("SELECT * FROM honey_harvest ORDER BY date DESC")
    fun getAllHarvests(): Flow<List<HoneyHarvest>>

    @Query("SELECT SUM(quantityKg) FROM honey_harvest")
    fun getTotalStock(): Flow<Double?>
}

@Database(entities = [HoneyHarvest::class, User::class], version = 7, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun honeyDao(): HoneyDao
}