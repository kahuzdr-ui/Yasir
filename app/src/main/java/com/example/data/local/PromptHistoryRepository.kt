package com.example.data.local

import kotlinx.coroutines.flow.Flow

class PromptHistoryRepository(private val dao: PromptHistoryDao) {
    fun observeHistory(): Flow<List<PromptHistoryEntity>> = dao.observeAllPrompts()

    suspend fun savePrompt(entity: PromptHistoryEntity): Long = dao.insertPrompt(entity)

    suspend fun updatePrompt(entity: PromptHistoryEntity) = dao.updatePrompt(entity)

    suspend fun deletePrompt(id: Long) = dao.deleteById(id)

    suspend fun clearAll() = dao.clearAll()
}
