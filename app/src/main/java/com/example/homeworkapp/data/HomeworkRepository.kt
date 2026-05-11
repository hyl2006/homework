package com.example.homeworkapp.data

import kotlinx.coroutines.flow.Flow

class HomeworkRepository(private val dao: HomeworkDao) {

    val allHomework: Flow<List<HomeworkEntity>> = dao.getAll()
    val pendingHomework: Flow<List<HomeworkEntity>> = dao.getPending()
    val completedHomework: Flow<List<HomeworkEntity>> = dao.getCompleted()

    suspend fun getById(id: Long): HomeworkEntity? = dao.getById(id)

    suspend fun insert(homework: HomeworkEntity): Long = dao.insert(homework)

    suspend fun update(homework: HomeworkEntity) = dao.update(homework)

    suspend fun deleteById(id: Long) = dao.deleteById(id)
}
