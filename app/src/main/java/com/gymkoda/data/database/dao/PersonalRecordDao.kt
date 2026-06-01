package com.gymkoda.data.database.dao

import androidx.room.*
import com.gymkoda.data.database.entities.PersonalRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonalRecordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(record: PersonalRecord)

    @Query("SELECT * FROM personal_records ORDER BY exerciseName ASC")
    fun getAllRecords(): Flow<List<PersonalRecord>>

    @Query("SELECT * FROM personal_records WHERE exerciseName = :name LIMIT 1")
    suspend fun getRecordForExercise(name: String): PersonalRecord?

    @Delete
    suspend fun delete(record: PersonalRecord)
}
