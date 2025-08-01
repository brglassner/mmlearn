package com.bigbrainmm.englishlearning.data.repository

import com.bigbrainmm.englishlearning.data.database.*
import com.bigbrainmm.englishlearning.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LearningRepository @Inject constructor(
    private val moduleDao: ModuleDao,
    private val chapterDao: ChapterDao,
    private val lessonDao: LessonDao
) {
    
    fun getAllModules(): Flow<List<Module>> = moduleDao.getAllModules()
    
    suspend fun getModuleById(id: Int): Module? = moduleDao.getModuleById(id)
    
    fun getChaptersByModule(moduleId: Int): Flow<List<Chapter>> = 
        chapterDao.getChaptersByModule(moduleId)
    
    suspend fun getChapterById(id: Int): Chapter? = chapterDao.getChapterById(id)
    
    fun getLessonsByChapter(chapterId: Int): Flow<List<Lesson>> = 
        lessonDao.getLessonsByChapter(chapterId)
    
    suspend fun getLessonById(id: Int): Lesson? = lessonDao.getLessonById(id)
    
    suspend fun completeLesson(lessonId: Int, score: Int, coinsEarned: Int) {
        lessonDao.updateLessonCompletion(lessonId, true, score, coinsEarned)
        
        // Update chapter progress
        val lesson = lessonDao.getLessonById(lessonId)
        lesson?.let {
            val chapters = chapterDao.getChaptersByModule(it.chapterId).first()
            val currentChapter = chapterDao.getChapterById(it.chapterId)
            currentChapter?.let { chapter ->
                val completedLessons = lessonDao.getLessonsByChapter(chapter.id).first()
                    .count { lesson -> lesson.isCompleted }
                chapterDao.updateChapterProgress(chapter.id, completedLessons)
                
                // Unlock next lesson if exists
                val lessons = lessonDao.getLessonsByChapter(chapter.id).first()
                val currentLessonIndex = lessons.indexOfFirst { lesson -> lesson.id == lessonId }
                if (currentLessonIndex >= 0 && currentLessonIndex < lessons.size - 1) {
                    val nextLesson = lessons[currentLessonIndex + 1]
                    lessonDao.updateLessonUnlockStatus(nextLesson.id, true)
                }
                
                // Check if chapter is completed and unlock next chapter
                if (completedLessons >= chapter.totalLessons) {
                    val allChapters = chapterDao.getChaptersByModule(chapter.moduleId).first()
                    val currentChapterIndex = allChapters.indexOfFirst { c -> c.id == chapter.id }
                    if (currentChapterIndex >= 0 && currentChapterIndex < allChapters.size - 1) {
                        val nextChapter = allChapters[currentChapterIndex + 1]
                        chapterDao.updateChapterUnlockStatus(nextChapter.id, true)
                        // Unlock first lesson of next chapter
                        val nextChapterLessons = lessonDao.getLessonsByChapter(nextChapter.id).first()
                        if (nextChapterLessons.isNotEmpty()) {
                            lessonDao.updateLessonUnlockStatus(nextChapterLessons.first().id, true)
                        }
                    }
                    
                    // Update module progress
                    val completedChapters = allChapters.count { c -> c.isCompleted }
                    moduleDao.updateModuleProgress(chapter.moduleId, completedChapters)
                    
                    // Check if module is completed and unlock next module
                    val currentModule = moduleDao.getModuleById(chapter.moduleId)
                    currentModule?.let { module ->
                        if (completedChapters >= module.totalChapters) {
                            val allModules = moduleDao.getAllModules().first()
                            val currentModuleIndex = allModules.indexOfFirst { m -> m.id == module.id }
                            if (currentModuleIndex >= 0 && currentModuleIndex < allModules.size - 1) {
                                val nextModule = allModules[currentModuleIndex + 1]
                                moduleDao.updateModuleUnlockStatus(nextModule.id, true)
                                // Unlock first chapter of next module
                                val nextModuleChapters = chapterDao.getChaptersByModule(nextModule.id).first()
                                if (nextModuleChapters.isNotEmpty()) {
                                    chapterDao.updateChapterUnlockStatus(nextModuleChapters.first().id, true)
                                    // Unlock first lesson of first chapter
                                    val firstChapterLessons = lessonDao.getLessonsByChapter(nextModuleChapters.first().id).first()
                                    if (firstChapterLessons.isNotEmpty()) {
                                        lessonDao.updateLessonUnlockStatus(firstChapterLessons.first().id, true)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    suspend fun initializeDefaultData() {
        // Check if data already exists
        val modules = moduleDao.getAllModules().first()
        if (modules.isEmpty()) {
            // Initialize with sample data
            initializeSampleData()
        }
    }
    
    private suspend fun initializeSampleData() {
        // Create 9 modules
        val sampleModules = (1..9).map { moduleIndex ->
            Module(
                id = moduleIndex,
                title = "Business English Module $moduleIndex",
                titleMM = "လုပ်ငန်း အင်္ဂလိပ် စာ $moduleIndex",
                description = "Learn essential business English skills for module $moduleIndex",
                descriptionMM = "လုပ်ငန်း အင်္ဂလိပ် စာ အခြေခံ ကျွမ်းကျင်မှုများ သင်ယူပါ",
                iconUrl = "",
                isUnlocked = moduleIndex == 1, // Only first module unlocked initially
                order = moduleIndex
            )
        }
        moduleDao.insertModules(sampleModules)
        
        // Create chapters and lessons for each module
        sampleModules.forEach { module ->
            val chapters = (1..9).map { chapterIndex ->
                Chapter(
                    id = module.id * 100 + chapterIndex,
                    moduleId = module.id,
                    title = "Chapter $chapterIndex",
                    titleMM = "အခန်း $chapterIndex",
                    description = "Business communication chapter $chapterIndex",
                    descriptionMM = "လုပ်ငန်း ဆက်သွယ်ရေး အခန်း $chapterIndex",
                    isUnlocked = module.id == 1 && chapterIndex == 1, // Only first chapter of first module unlocked
                    order = chapterIndex
                )
            }
            chapterDao.insertChapters(chapters)
            
            chapters.forEach { chapter ->
                val lessons = (1..9).map { lessonIndex ->
                    Lesson(
                        id = chapter.id * 100 + lessonIndex,
                        chapterId = chapter.id,
                        title = "Lesson $lessonIndex",
                        titleMM = "သင်ခန်းစာ $lessonIndex",
                        description = "Practice business English skills",
                        descriptionMM = "လုပ်ငန်း အင်္ဂလိပ် စာ ကျွမ်းကျင်မှုများ ကျင့်သုံးပါ",
                        content = """{"type": "vocabulary", "words": ["hello", "business", "meeting"]}""",
                        isUnlocked = module.id == 1 && chapter.order == 1 && lessonIndex == 1, // Only first lesson unlocked
                        order = lessonIndex
                    )
                }
                lessonDao.insertLessons(lessons)
            }
        }
    }
}
