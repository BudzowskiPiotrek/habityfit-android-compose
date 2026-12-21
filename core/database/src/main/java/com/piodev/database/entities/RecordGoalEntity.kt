package com.piodev.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.piodev.database.model.RecordGoalType
import com.piodev.database.model.SyncStatus

@Entity(
    tableName = "RECORD_GOALS",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["ID"],
            childColumns = ["USER_ID"],
            onDelete = ForeignKey.NO_ACTION
        )
    ],
    indices = [
        Index(value = ["USER_ID", "EXERCISE_ID"]),
        Index(value = ["USER_ID", "COMPLETED_AT"])
    ]
)
data class RecordGoalEntity(

    @PrimaryKey
    @ColumnInfo(name = "ID") override var ID: String,

    @ColumnInfo(name = "CREATED_AT") override var CREATED_AT: Long,

    @ColumnInfo(name = "UPDATED_AT") override var UPDATED_AT: Long?,

    @ColumnInfo(name = "DELETED_AT") override var DELETED_AT: Long?,

    @ColumnInfo(name = "SYNC_STATUS") override var SYNC_STATUS: SyncStatus,

    @ColumnInfo(name = "USER_ID") val userId: String,

    @ColumnInfo(name = "EXERCISE_ID") val exerciseId: String,

    @ColumnInfo(name = "GOAL_TYPE") val goalType: RecordGoalType,

    @ColumnInfo(name = "TARGET_VALUE") val targetValue: Double,

    @ColumnInfo(name = "TARGET_WEIGHT") val targetWeight: Double?,

    @ColumnInfo(name = "DEADLINE") val deadline: Long?,

    @ColumnInfo(name = "COMPLETED_AT") val completedAt: Long?

) : BaseEntity(
    ID = ID,
    CREATED_AT = CREATED_AT,
    UPDATED_AT = UPDATED_AT,
    DELETED_AT = DELETED_AT,
    SYNC_STATUS = SYNC_STATUS
)
