package com.rendox.grocerygenius.database

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `StoreEntity` (
                    `id` TEXT NOT NULL,
                    `name` TEXT NOT NULL,
                    `colorArgb` INTEGER NOT NULL,
                    `sortingPriority` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                ALTER TABLE `ProductEntity`
                ADD COLUMN `preferredStoreId` TEXT DEFAULT NULL
                REFERENCES `StoreEntity`(`id`) ON UPDATE CASCADE ON DELETE SET NULL
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE INDEX IF NOT EXISTS `index_ProductEntity_preferredStoreId`
                ON `ProductEntity` (`preferredStoreId`)
                """.trimIndent()
            )
        }
    }

    @Provides
    @Singleton
    fun providesDatabase(@ApplicationContext context: Context): AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        "grocery-genius-database"
    )
        .addMigrations(MIGRATION_1_2)
        .build()
}
