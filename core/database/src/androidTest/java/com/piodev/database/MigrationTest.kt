package com.piodev.database

import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.piodev.database.migrations.DatabaseMigrations
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private var helper: SupportSQLiteOpenHelper? = null
    private var dbName: String = ""

    private fun openAt(
        name: String,
        version: Int,
        create: (SupportSQLiteDatabase) -> Unit
    ) {
        dbName = name
        context.deleteDatabase(name)
        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(name)
            .callback(object : SupportSQLiteOpenHelper.Callback(version) {
                override fun onCreate(db: SupportSQLiteDatabase) = create(db)
                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()
        helper = FrameworkSQLiteOpenHelperFactory().create(config)
    }

    @After
    fun tearDown() {
        helper?.close()
        helper = null
        context.deleteDatabase(dbName)
    }

    @Test
    fun migration1To2CreatesInvitationTableAndPreservesUsers() {
        openAt("migration_1_2_test.db", 1) { db ->
            db.execSQL(
                """
                CREATE TABLE `USERS` (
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
                    PRIMARY KEY(`ID`)
                )
                """.trimIndent()
            )
            db.execSQL(
                "INSERT INTO `USERS` VALUES ('u1', 1, NULL, NULL, 'SYNCED', 'ana@test.com', 'Ana', NULL, NULL, NULL, NULL)"
            )
        }

        val db = helper!!.writableDatabase
        DatabaseMigrations.MIGRATION_1_2.migrate(db)

        assertTrue(tableExists(db, "USER_INVITATION"))
        assertTrue(indexExists(db, "USER_INVITATION", "index_USER_INVITATION_SENDER_USER_ID"))
        assertEquals(1, count(db, "USERS"))
        assertEquals("ana@test.com", stringValue(db, "SELECT `EMAIL` FROM `USERS` WHERE `ID` = 'u1'"))

        db.execSQL(
            """
            INSERT INTO `USER_INVITATION` (
                `ID`, `CREATED_AT`, `UPDATED_AT`, `DELETED_AT`, `SYNC_STATUS`,
                `EMAIL`, `TOKEN`, `SENDER_USER_ID`, `EXPIRES_AT`, `STATUS`, `SENDED`
            ) VALUES ('i1', 1, NULL, NULL, 'SYNCED', 'bob@test.com', NULL, 'u1', NULL, 'PENDING', 0)
            """.trimIndent()
        )
        assertEquals(1, count(db, "USER_INVITATION"))
    }

    @Test
    fun migration2To3AddsTermsAcceptedAtAndPreservesUsers() {
        openAt("migration_2_3_test.db", 2) { db ->
            db.execSQL(
                """
                CREATE TABLE `USERS` (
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
                    PRIMARY KEY(`ID`)
                )
                """.trimIndent()
            )
            db.execSQL(
                "INSERT INTO `USERS` VALUES ('u1', 1, NULL, NULL, 'SYNCED', 'ana@test.com', 'Ana', 'F', 100, 170.5, NULL)"
            )
        }

        val db = helper!!.writableDatabase
        DatabaseMigrations.MIGRATION_2_3.migrate(db)

        assertTrue(hasColumn(db, "USERS", "TERMS_ACCEPTED_AT"))
        assertNull(longValue(db, "SELECT `TERMS_ACCEPTED_AT` FROM `USERS` WHERE `ID` = 'u1'"))
        assertEquals("Ana", stringValue(db, "SELECT `NAME` FROM `USERS` WHERE `ID` = 'u1'"))
        assertEquals(170.5, doubleValue(db, "SELECT `HEIGHT` FROM `USERS` WHERE `ID` = 'u1'")!!, 0.0)
    }

    @Test
    fun migration3To4AddsMinAndMaxSetsAndPreservesMuscleGroups() {
        openAt("migration_3_4_test.db", 3) { db ->
            db.execSQL(
                """
                CREATE TABLE `MUSCLE_GROUP` (
                    `ID` TEXT NOT NULL,
                    `CREATED_AT` INTEGER NOT NULL,
                    `UPDATED_AT` INTEGER,
                    `DELETED_AT` INTEGER,
                    `SYNC_STATUS` TEXT NOT NULL,
                    `NAME` TEXT NOT NULL,
                    `DESCRIPTION` TEXT,
                    PRIMARY KEY(`ID`)
                )
                """.trimIndent()
            )
            db.execSQL(
                "INSERT INTO `MUSCLE_GROUP` VALUES ('m1', 1, NULL, NULL, 'SYNCED', 'Pecho', 'Pectoral')"
            )
        }

        val db = helper!!.writableDatabase
        DatabaseMigrations.MIGRATION_3_4.migrate(db)

        assertTrue(hasColumn(db, "MUSCLE_GROUP", "MIN_SETS"))
        assertTrue(hasColumn(db, "MUSCLE_GROUP", "MAX_SETS"))
        assertNull(longValue(db, "SELECT `MIN_SETS` FROM `MUSCLE_GROUP` WHERE `ID` = 'm1'"))
        assertNull(longValue(db, "SELECT `MAX_SETS` FROM `MUSCLE_GROUP` WHERE `ID` = 'm1'"))
        assertEquals("Pecho", stringValue(db, "SELECT `NAME` FROM `MUSCLE_GROUP` WHERE `ID` = 'm1'"))
    }

    @Test
    fun migration4To5RebuildsUsersPreservingData() {
        openAt("migration_4_5_test.db", 4) { db ->
            db.execSQL(
                """
                CREATE TABLE `USERS` (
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
                "INSERT INTO `USERS` VALUES ('u1', 1, 2, NULL, 'SYNCED', 'ana@test.com', 'Ana', 'F', 100, 170.5, 1720000000000, 1710000000000)"
            )
        }

        val db = helper!!.writableDatabase
        DatabaseMigrations.MIGRATION_4_5.migrate(db)

        assertTrue(tableExists(db, "USERS"))
        assertTrue(hasColumn(db, "USERS", "LAST_SYNC_DATE"))
        assertTrue(hasColumn(db, "USERS", "TERMS_ACCEPTED_AT"))
        assertEquals(1, count(db, "USERS"))
        assertEquals("ana@test.com", stringValue(db, "SELECT `EMAIL` FROM `USERS` WHERE `ID` = 'u1'"))
        assertEquals(1720000000000L, longValue(db, "SELECT `LAST_SYNC_DATE` FROM `USERS` WHERE `ID` = 'u1'") ?: -1L)
        assertEquals(1710000000000L, longValue(db, "SELECT `TERMS_ACCEPTED_AT` FROM `USERS` WHERE `ID` = 'u1'") ?: -1L)
        assertTrue(foreignKeysValid(db))
    }

    @Test
    fun migration5To6AddsCompletedWithDefaultZero() {
        openAt("migration_5_6_test.db", 5) { db ->
            db.execSQL(
                """
                CREATE TABLE `EXERCISE_SETS` (
                    `ID` TEXT NOT NULL,
                    `CREATED_AT` INTEGER NOT NULL,
                    `UPDATED_AT` INTEGER,
                    `DELETED_AT` INTEGER,
                    `SYNC_STATUS` TEXT NOT NULL,
                    `WORKOUT_EXERCISE_ID` TEXT NOT NULL,
                    `SET_NUMBER` INTEGER NOT NULL,
                    `REPS` INTEGER NOT NULL,
                    `WEIGHT` REAL,
                    `RPE` REAL,
                    PRIMARY KEY(`ID`)
                )
                """.trimIndent()
            )
            db.execSQL(
                "INSERT INTO `EXERCISE_SETS` VALUES ('s1', 1, NULL, NULL, 'SYNCED', 'we1', 1, 10, 50.0, 8.5)"
            )
        }

        val db = helper!!.writableDatabase
        DatabaseMigrations.MIGRATION_5_6.migrate(db)

        assertTrue(hasColumn(db, "EXERCISE_SETS", "COMPLETED"))
        assertEquals(0L, longValue(db, "SELECT `COMPLETED` FROM `EXERCISE_SETS` WHERE `ID` = 's1'") ?: -1L)
        assertEquals(10L, longValue(db, "SELECT `REPS` FROM `EXERCISE_SETS` WHERE `ID` = 's1'") ?: -1L)
    }

    @Test
    fun migration6To7AddsNullableTitleColumn() {
        openAt("migration_6_7_test.db", 6) { db ->
            db.execSQL(
                """
                CREATE TABLE `WORKOUT_SESSIONS` (
                    `ID` TEXT NOT NULL,
                    `CREATED_AT` INTEGER NOT NULL,
                    `UPDATED_AT` INTEGER,
                    `DELETED_AT` INTEGER,
                    `SYNC_STATUS` TEXT NOT NULL,
                    `USER_ID` TEXT NOT NULL,
                    `DATE` INTEGER NOT NULL,
                    `DURATION` INTEGER NOT NULL,
                    `NOTES` TEXT,
                    PRIMARY KEY(`ID`)
                )
                """.trimIndent()
            )
            db.execSQL(
                "INSERT INTO `WORKOUT_SESSIONS` VALUES ('w1', 1, NULL, NULL, 'SYNCED', 'u1', 100, 60, 'Nota')"
            )
        }

        val db = helper!!.writableDatabase
        DatabaseMigrations.MIGRATION_6_7.migrate(db)

        assertTrue(hasColumn(db, "WORKOUT_SESSIONS", "TITLE"))
        assertNull(stringValue(db, "SELECT `TITLE` FROM `WORKOUT_SESSIONS` WHERE `ID` = 'w1'"))
        assertEquals("Nota", stringValue(db, "SELECT `NOTES` FROM `WORKOUT_SESSIONS` WHERE `ID` = 'w1'"))
    }

    @Test
    fun migration7To8AddsNullablePositionColumn() {
        openAt("migration_7_8_test.db", 7) { db ->
            db.execSQL(
                """
                CREATE TABLE `EXERCISE` (
                    `ID` TEXT NOT NULL,
                    `CREATED_AT` INTEGER NOT NULL,
                    `UPDATED_AT` INTEGER,
                    `DELETED_AT` INTEGER,
                    `SYNC_STATUS` TEXT NOT NULL,
                    `NAME` TEXT NOT NULL,
                    `DESCRIPTION` TEXT,
                    `IMAGE_URL` TEXT,
                    `EQUIPMENT_TYPE` TEXT,
                    PRIMARY KEY(`ID`)
                )
                """.trimIndent()
            )
            db.execSQL(
                "INSERT INTO `EXERCISE` VALUES ('e1', 1, NULL, NULL, 'SYNCED', 'Press banca', 'Descripción', 'bench.gif', 'BARBELL')"
            )
        }

        val db = helper!!.writableDatabase
        DatabaseMigrations.MIGRATION_7_8.migrate(db)

        assertTrue(hasColumn(db, "EXERCISE", "POSITION"))
        assertNull(stringValue(db, "SELECT `POSITION` FROM `EXERCISE` WHERE `ID` = 'e1'"))
        assertEquals("Press banca", stringValue(db, "SELECT `NAME` FROM `EXERCISE` WHERE `ID` = 'e1'"))
        assertEquals("BARBELL", stringValue(db, "SELECT `EQUIPMENT_TYPE` FROM `EXERCISE` WHERE `ID` = 'e1'"))
    }

    @Test
    fun migration8To9CreatesRecordTablesAndPreservesUsers() {
        openAt("migration_8_9_test.db", 8) { db ->
            db.execSQL(
                """
                CREATE TABLE `USERS` (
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
                "INSERT INTO `USERS` VALUES ('u1', 1, NULL, NULL, 'SYNCED', 'ana@test.com', 'Ana', NULL, NULL, NULL, NULL, NULL)"
            )
        }

        val db = helper!!.writableDatabase
        DatabaseMigrations.MIGRATION_8_9.migrate(db)

        assertTrue(tableExists(db, "RECORD_SLOTS"))
        assertTrue(tableExists(db, "RECORD_GOALS"))
        listOf(
            "ID", "CREATED_AT", "UPDATED_AT", "DELETED_AT", "SYNC_STATUS",
            "USER_ID", "SLOT_INDEX", "EXERCISE_ID"
        ).forEach { column ->
            assertTrue("RECORD_SLOTS.$column", hasColumn(db, "RECORD_SLOTS", column))
        }
        listOf(
            "ID", "CREATED_AT", "UPDATED_AT", "DELETED_AT", "SYNC_STATUS",
            "USER_ID", "EXERCISE_ID", "GOAL_TYPE", "TARGET_VALUE",
            "TARGET_WEIGHT", "DEADLINE", "COMPLETED_AT"
        ).forEach { column ->
            assertTrue("RECORD_GOALS.$column", hasColumn(db, "RECORD_GOALS", column))
        }
        assertTrue(indexExists(db, "RECORD_SLOTS", "index_RECORD_SLOTS_USER_ID_SLOT_INDEX"))
        assertTrue(indexExists(db, "RECORD_GOALS", "index_RECORD_GOALS_USER_ID_EXERCISE_ID"))
        assertTrue(indexExists(db, "RECORD_GOALS", "index_RECORD_GOALS_USER_ID_COMPLETED_AT"))

        assertEquals(1, count(db, "USERS"))
        assertEquals("ana@test.com", stringValue(db, "SELECT `EMAIL` FROM `USERS` WHERE `ID` = 'u1'"))

        db.execSQL(
            """
            INSERT INTO `RECORD_SLOTS` (
                `ID`, `CREATED_AT`, `UPDATED_AT`, `DELETED_AT`, `SYNC_STATUS`,
                `USER_ID`, `SLOT_INDEX`, `EXERCISE_ID`
            ) VALUES ('s1', 1, NULL, NULL, 'PENDING', 'u1', 0, 'e1')
            """.trimIndent()
        )
        db.execSQL(
            """
            INSERT INTO `RECORD_GOALS` (
                `ID`, `CREATED_AT`, `UPDATED_AT`, `DELETED_AT`, `SYNC_STATUS`,
                `USER_ID`, `EXERCISE_ID`, `GOAL_TYPE`, `TARGET_VALUE`,
                `TARGET_WEIGHT`, `DEADLINE`, `COMPLETED_AT`
            ) VALUES ('g1', 1, NULL, NULL, 'PENDING', 'u1', 'e1', 'ONE_RM', 100.0, NULL, NULL, NULL)
            """.trimIndent()
        )

        assertEquals(1, count(db, "RECORD_SLOTS"))
        assertEquals(1, count(db, "RECORD_GOALS"))
        assertEquals(
            "ONE_RM",
            stringValue(db, "SELECT `GOAL_TYPE` FROM `RECORD_GOALS` WHERE `ID` = 'g1'")
        )
        assertNull(longValue(db, "SELECT `COMPLETED_AT` FROM `RECORD_GOALS` WHERE `ID` = 'g1'"))

        var duplicateRejected = false
        try {
            db.execSQL(
                """
                INSERT INTO `RECORD_SLOTS` (
                    `ID`, `CREATED_AT`, `UPDATED_AT`, `DELETED_AT`, `SYNC_STATUS`,
                    `USER_ID`, `SLOT_INDEX`, `EXERCISE_ID`
                ) VALUES ('s2', 1, NULL, NULL, 'PENDING', 'u1', 0, 'e2')
                """.trimIndent()
            )
        } catch (e: android.database.sqlite.SQLiteConstraintException) {
            duplicateRejected = true
        }
        assertTrue(duplicateRejected)
        assertTrue(foreignKeysValid(db))
    }

    private fun tableExists(db: SupportSQLiteDatabase, table: String): Boolean =
        db.query(
            "SELECT name FROM sqlite_master WHERE type='table' AND name=?",
            arrayOf(table)
        ).use { it.moveToFirst() }

    private fun indexExists(db: SupportSQLiteDatabase, table: String, index: String): Boolean {
        db.query("PRAGMA index_list(`$table`)").use { cursor ->
            val nameIndex = cursor.getColumnIndexOrThrow("name")
            while (cursor.moveToNext()) {
                if (cursor.getString(nameIndex) == index) return true
            }
        }
        return false
    }

    private fun hasColumn(db: SupportSQLiteDatabase, table: String, column: String): Boolean {
        db.query("PRAGMA table_info(`$table`)").use { cursor ->
            val nameIndex = cursor.getColumnIndexOrThrow("name")
            while (cursor.moveToNext()) {
                if (cursor.getString(nameIndex) == column) return true
            }
        }
        return false
    }

    private fun count(db: SupportSQLiteDatabase, table: String): Int =
        db.query("SELECT COUNT(*) FROM `$table`").use { cursor ->
            cursor.moveToFirst()
            cursor.getInt(0)
        }

    private fun stringValue(db: SupportSQLiteDatabase, sql: String): String? =
        db.query(sql).use { cursor ->
            if (!cursor.moveToFirst()) return null
            if (cursor.isNull(0)) null else cursor.getString(0)
        }

    private fun longValue(db: SupportSQLiteDatabase, sql: String): Long? =
        db.query(sql).use { cursor ->
            if (!cursor.moveToFirst()) return null
            if (cursor.isNull(0)) null else cursor.getLong(0)
        }

    private fun doubleValue(db: SupportSQLiteDatabase, sql: String): Double? =
        db.query(sql).use { cursor ->
            if (!cursor.moveToFirst()) return null
            if (cursor.isNull(0)) null else cursor.getDouble(0)
        }

    private fun foreignKeysValid(db: SupportSQLiteDatabase): Boolean =
        db.query("PRAGMA foreign_key_check").use { !it.moveToFirst() }
}
