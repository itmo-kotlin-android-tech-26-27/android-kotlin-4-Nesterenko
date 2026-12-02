package ru.performanceugc.lr3.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BriefDao {
    @Query("SELECT * FROM briefs ORDER BY updatedAt DESC, id ASC")
    fun observeAll(): Flow<List<BriefEntity>>

    @Query("SELECT * FROM briefs WHERE id = :id")
    fun observeById(id: String): Flow<BriefEntity?>

    @Query("SELECT * FROM briefs WHERE id = :id")
    suspend fun findById(id: String): BriefEntity?

    @Insert
    suspend fun insert(brief: BriefEntity)

    @Update
    suspend fun update(brief: BriefEntity): Int

    @Query("DELETE FROM briefs WHERE id = :id")
    suspend fun deleteById(id: String): Int
}
