package com.dongian.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UnknotEntryEntity::class,
        DrillCompletionEntity::class,
        BookmarkEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DonGianDatabase : RoomDatabase() {
    abstract fun unknotDao(): UnknotDao
    abstract fun drillCompletionDao(): DrillCompletionDao
    abstract fun bookmarkDao(): BookmarkDao

    companion object {
        fun build(context: Context): DonGianDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                DonGianDatabase::class.java,
                "dongian.db"
            ).build()
    }
}
