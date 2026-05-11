package com.example.homeworkapp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HomeworkDao {

    @Query("SELECT * FROM homework ORDER BY deadline ASC")
    fun getAll(): Flow<List<HomeworkEntity>>

    @Query("SELECT * FROM homework WHERE id = :id")
    suspend fun getById(id: Long): HomeworkEntity?

    @Query("SELECT * FROM homework WHERE isCompleted = 0 ORDER BY deadline ASC")
    fun getPending(): Flow<List<HomeworkEntity>>

    @Query("SELECT * FROM homework WHERE isCompleted = 1 ORDER BY deadline DESC")
    fun getCompleted(): Flow<List<HomeworkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(homework: HomeworkEntity): Long

    @Update
    suspend fun update(homework: HomeworkEntity)

    @Delete
    suspend fun delete(homework: HomeworkEntity)

    @Query("DELETE FROM homework WHERE id = :id")
    suspend fun deleteById(id: Long)
}
