package com.piodev.database.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseMigrations {

    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `USER_INVITATION` (
                    `ID` TEXT NOT NULL, 
                    `CREATED_AT` INTEGER NOT NULL, 
                    `UPDATED_AT` INTEGER, 
                    `DELETED_AT` INTEGER, 
                    `SYNC_STATUS` TEXT NOT NULL, 
                    `EMAIL` TEXT NOT NULL, 
                    `TOKEN` TEXT, 
                    `SENDER_USER_ID` TEXT NOT NULL, 
                    `EXPIRES_AT` INTEGER, 
                    `STATUS` TEXT NOT NULL, 
                    `SENDED` INTEGER NOT NULL, 
                    PRIMARY KEY(`ID`), 
                    FOREIGN KEY(`SENDER_USER_ID`) REFERENCES `USERS`(`ID`) ON UPDATE NO ACTION ON DELETE NO ACTION
                )
            """.trimIndent()
            )

            db.execSQL("CREATE INDEX IF NOT EXISTS `index_USER_INVITATION_SENDER_USER_ID` ON `USER_INVITATION` (`SENDER_USER_ID`)")
        }
    }

    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `USERS` ADD COLUMN `TERMS_ACCEPTED_AT` INTEGER")
        }
    }

    val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `MUSCLE_GROUP` ADD COLUMN `MIN_SETS` INTEGER")
            db.execSQL("ALTER TABLE `MUSCLE_GROUP` ADD COLUMN `MAX_SETS` INTEGER")
        }
    }

    val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("PRAGMA defer_foreign_keys = ON")
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `USERS_NEW` (
                    `ID` TEXT NOT NULL,
                    `CREATED_AT` INTEGER NOT NULL,
                    `UPDATED_AT` INTEGER,
                    `DELETED_AT` INTEGER,
                    `SYNC_STATUS` TEXT NOT NULL,
                    `EMAIL` TEXT NOT NULL,
                    `NAME` TEXT NOT NULL,
                    `SEX` TEXT,
                    `BIRTH_DATE` INTEGER,
                    `HEIGHT` REAL,
                    `LAST_SYNC_DATE` INTEGER,
                    `TERMS_ACCEPTED_AT` INTEGER,
                    PRIMARY KEY(`ID`)
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                INSERT INTO `USERS_NEW` (
                    `ID`, `CREATED_AT`, `UPDATED_AT`, `DELETED_AT`, `SYNC_STATUS`,
                    `EMAIL`, `NAME`, `SEX`, `BIRTH_DATE`, `HEIGHT`, `LAST_SYNC_DATE`,
                    `TERMS_ACCEPTED_AT`
                )
                SELECT
                    `ID`, `CREATED_AT`, `UPDATED_AT`, `DELETED_AT`, `SYNC_STATUS`,
                    `EMAIL`, `NAME`, `SEX`, `BIRTH_DATE`, `HEIGHT`, `LAST_SYNC_DATE`,
                    `TERMS_ACCEPTED_AT`
                FROM `USERS`
                """.trimIndent()
            )
            db.execSQL("DROP TABLE `USERS`")
            db.execSQL("ALTER TABLE `USERS_NEW` RENAME TO `USERS`")
        }
    }

    val MIGRATION_5_6 = object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `EXERCISE_SETS` ADD COLUMN `COMPLETED` INTEGER NOT NULL DEFAULT 0")
        }
    }

    val MIGRATION_6_7 = object : Migration(6, 7) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `WORKOUT_SESSIONS` ADD COLUMN `TITLE` TEXT")
        }
    }

    val MIGRATION_7_8 = object : Migration(7, 8) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `EXERCISE` ADD COLUMN `POSITION` TEXT")
        }
    }

    val ALL = arrayOf(
        MIGRATION_1_2,
        MIGRATION_2_3,
        MIGRATION_3_4,
        MIGRATION_4_5,
        MIGRATION_5_6,
        MIGRATION_6_7,
        MIGRATION_7_8
    )
}
