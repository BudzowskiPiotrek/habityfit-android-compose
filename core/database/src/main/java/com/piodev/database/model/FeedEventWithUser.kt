package com.piodev.database.model

import androidx.room.Embedded
import androidx.room.Relation
import com.piodev.database.entities.FeedEventEntity
import com.piodev.database.entities.UserEntity

class FeedEventWithUser(
    @Embedded val event: FeedEventEntity,

    @Relation(
        parentColumn = "USER_ID",
        entityColumn = "ID"
    )
    val user: UserEntity?
)
