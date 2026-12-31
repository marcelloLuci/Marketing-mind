package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ProjectEntity
import com.example.data.model.SavedAssetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    suspend fun getAll(): List<ProjectEntity>

    @Query("SELECT COUNT(*) FROM projects")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(project: ProjectEntity)

    @Update
    suspend fun update(project: ProjectEntity)

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface SavedAssetDao {
    @Query("SELECT * FROM saved_assets ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<SavedAssetEntity>>

    @Query("SELECT COUNT(*) FROM saved_assets")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(asset: SavedAssetEntity)

    @Update
    suspend fun update(asset: SavedAssetEntity)

    @Delete
    suspend fun delete(asset: SavedAssetEntity)

    @Query("DELETE FROM saved_assets WHERE id = :id")
    suspend fun deleteById(id: String)
}
