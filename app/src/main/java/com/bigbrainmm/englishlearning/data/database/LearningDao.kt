package com.bigbrainmm.englishlearning.data.database

import androidx.room.*
import com.bigbrainmm.englishlearning.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ModuleDao {
    @Query("SELECT * FROM modules ORDER BY `order` ASC")
    fun getAllModules(): Flow<List<Module>>
    
    @Query("SELECT * FROM modules WHERE id = :id")
    suspend fun getModuleById(id: Int): Module?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertModule(module: Module)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertModules(modules: List<Module>)
    
    @Update
    suspend fun updateModule(module: Module)
    
    @Query("UPDATE modules SET isUnlocked = :isUnlocked WHERE id = :id")
    suspend fun updateModuleUnlockStatus(id: Int, isUnlocked: Boolean)
    
    @Query("UPDATE modules SET completedChapters = :completedChapters WHERE id = :id")
    suspend fun updateModuleProgress(id: Int, completedChapters: Int)
}

@Dao
interface ChapterDao {
    @Query("SELECT * FROM chapters WHERE moduleId = :moduleId ORDER BY `order` ASC")
    fun getChaptersByModule(moduleId: Int): Flow<List<Chapter>>
    
    @Query("SELECT * FROM chapters WHERE id = :id")
    suspend fun getChapterById(id: Int): Chapter?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapter(chapter: Chapter)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapters(chapters: List<Chapter>)
    
    @Update
    suspend fun updateChapter(chapter: Chapter)
    
    @Query("UPDATE chapters SET isUnlocked = :isUnlocked WHERE id = :id")
    suspend fun updateChapterUnlockStatus(id: Int, isUnlocked: Boolean)
    
    @Query("UPDATE chapters SET completedLessons = :completedLessons WHERE id = :id")
    suspend fun updateChapterProgress(id: Int, completedLessons: Int)
}

@Dao
interface LessonDao {
    @Query("SELECT * FROM lessons WHERE chapterId = :chapterId ORDER BY `order` ASC")
    fun getLessonsByChapter(chapterId: Int): Flow<List<Lesson>>
    
    @Query("SELECT * FROM lessons WHERE id = :id")
    suspend fun getLessonById(id: Int): Lesson?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLesson(lesson: Lesson)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessons(lessons: List<Lesson>)
    
    @Update
    suspend fun updateLesson(lesson: Lesson)
    
    @Query("UPDATE lessons SET isCompleted = :isCompleted, score = :score, coinsEarned = :coinsEarned WHERE id = :id")
    suspend fun updateLessonCompletion(id: Int, isCompleted: Boolean, score: Int, coinsEarned: Int)
    
    @Query("UPDATE lessons SET isUnlocked = :isUnlocked WHERE id = :id")
    suspend fun updateLessonUnlockStatus(id: Int, isUnlocked: Boolean)
}
