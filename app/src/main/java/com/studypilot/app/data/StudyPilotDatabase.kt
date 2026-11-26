package com.studypilot.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Subject::class, Chapter::class, Topic::class],
    version = 1,
    exportSchema = true
)
abstract class StudyPilotDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao
    abstract fun chapterDao(): ChapterDao
    abstract fun topicDao(): TopicDao

    companion object {
        @Volatile
        private var instance: StudyPilotDatabase? = null

        fun get(context: Context): StudyPilotDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudyPilotDatabase::class.java,
                    "studypilot.db"
                ).build().also { instance = it }
            }
    }
}
