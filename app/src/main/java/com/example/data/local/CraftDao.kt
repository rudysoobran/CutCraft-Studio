package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CraftDao {
    @Query("SELECT * FROM designs ORDER BY isBuiltIn ASC, createdAt DESC")
    fun observeAllDesigns(): Flow<List<DesignEntity>>

    @Query("SELECT * FROM designs WHERE id = :id LIMIT 1")
    suspend fun getDesignById(id: String): DesignEntity?

    @Query("SELECT COUNT(*) FROM designs WHERE isBuiltIn = 1")
    suspend fun countBuiltInDesigns(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDesigns(designs: List<DesignEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDesign(design: DesignEntity)

    @Query("UPDATE designs SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: String, isFavorite: Boolean)

    @Query("DELETE FROM designs WHERE id = :id AND isBuiltIn = 0")
    suspend fun deleteImportedDesign(id: String)

    @Query("SELECT * FROM cut_history ORDER BY timestamp DESC LIMIT 50")
    fun observeCutHistory(): Flow<List<CutHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCutHistory(entry: CutHistoryEntity)

    @Query("SELECT * FROM tutorial_progress")
    fun observeTutorialProgress(): Flow<List<TutorialProgressEntity>>

    @Query("SELECT * FROM tutorial_progress WHERE tutorialId = :tutorialId LIMIT 1")
    suspend fun getTutorialProgress(tutorialId: String): TutorialProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTutorialProgress(progress: TutorialProgressEntity)
}
