package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "day_progress")
data class DayProgressEntity(
    @PrimaryKey val day: Int,
    val math: Boolean = false,
    val python: Boolean = false,
    val english: Boolean = false,
    val review: Boolean = false,
    val optional: Boolean = false,
    val notes: String = ""
)

@Entity(tableName = "exam_records")
data class ExamRecordEntity(
    @PrimaryKey val id: String,
    val mathScore: Int = 0,
    val pythonScore: Int = 0,
    val englishScore: Int = 0,
    val problemScore: Int = 0,
    val weaknessNotes: String = "",
    val saved: Boolean = false
)

@Entity(tableName = "project_records")
data class ProjectRecordEntity(
    @PrimaryKey val id: String,
    val status: String = "not_started",
    val notes: String = ""
)

@Entity(tableName = "meta_entries")
data class MetaEntryEntity(
    @PrimaryKey val key: String,
    val value: String
)

@Dao
interface ProgressDao {
    @Query("SELECT * FROM day_progress ORDER BY day ASC")
    fun observeAll(): Flow<List<DayProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DayProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<DayProgressEntity>)

    @Query("DELETE FROM day_progress WHERE day = :day")
    suspend fun deleteDay(day: Int)

    @Query("DELETE FROM day_progress")
    suspend fun clearAll()
}

@Dao
interface ExamDao {
    @Query("SELECT * FROM exam_records")
    fun observeAll(): Flow<List<ExamRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ExamRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<ExamRecordEntity>)

    @Query("DELETE FROM exam_records")
    suspend fun clearAll()
}

@Dao
interface ProjectDao {
    @Query("SELECT * FROM project_records")
    fun observeAll(): Flow<List<ProjectRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ProjectRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<ProjectRecordEntity>)

    @Query("DELETE FROM project_records")
    suspend fun clearAll()
}

@Dao
interface MetaDao {
    @Query("SELECT * FROM meta_entries")
    fun observeAll(): Flow<List<MetaEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: MetaEntryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entries: List<MetaEntryEntity>)

    @Query("DELETE FROM meta_entries")
    suspend fun clearAll()
}

@Database(
    entities = [
        DayProgressEntity::class,
        ExamRecordEntity::class,
        ProjectRecordEntity::class,
        MetaEntryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun progressDao(): ProgressDao
    abstract fun examDao(): ExamDao
    abstract fun projectDao(): ProjectDao
    abstract fun metaDao(): MetaDao

    suspend fun clearAndRestoreAll(
        progress: List<DayProgressEntity>,
        exams: List<ExamRecordEntity>,
        projects: List<ProjectRecordEntity>,
        meta: List<MetaEntryEntity>
    ) {
        withTransaction {
            progressDao().clearAll()
            examDao().clearAll()
            projectDao().clearAll()
            metaDao().clearAll()
            if (progress.isNotEmpty()) progressDao().upsertAll(progress)
            if (exams.isNotEmpty()) examDao().upsertAll(exams)
            if (projects.isNotEmpty()) projectDao().upsertAll(projects)
            if (meta.isNotEmpty()) metaDao().upsertAll(meta)
        }
    }

    suspend fun wipeAllData() {
        withTransaction {
            progressDao().clearAll()
            examDao().clearAll()
            projectDao().clearAll()
            metaDao().clearAll()
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ai_eng_365_grade7_dark_v2.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
