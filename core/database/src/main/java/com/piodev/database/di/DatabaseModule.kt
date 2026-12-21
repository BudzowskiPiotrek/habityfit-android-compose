package com.piodev.database.di

import android.content.Context
import androidx.room.Room
import com.piodev.database.AppDatabase
import com.piodev.database.dao.*
import com.piodev.database.migrations.DatabaseMigrations
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "setpoint_db"
        )
            .addMigrations(*DatabaseMigrations.ALL)
            .build()
    }

    @Provides
    fun provideUserDao(db: AppDatabase): UserDao = db.userDao()

    @Provides
    fun provideUserRelationDao(db: AppDatabase): UserRelationDao = db.userRelationDao()

    @Provides
    fun provideUserInvitation(db: AppDatabase): UserInvitationDao = db.userInvitationDao()

    @Provides
    fun provideBodyDao(db: AppDatabase): BodyDao = db.bodyDao()

    @Provides
    fun provideExerciseDao(db: AppDatabase): ExerciseDao = db.exerciseDao()

    @Provides
    fun provideMuscleGroupDao(db: AppDatabase): MuscleGroupDao = db.muscleGroupDao()

    @Provides
    fun provideExerciseMuscleGroupDao(db: AppDatabase): ExerciseMuscleGroupDao =
        db.exerciseMuscleGroupDao()

    @Provides
    fun provideRoutineDao(db: AppDatabase): RoutineDao = db.routineDao()

    @Provides
    fun provideRoutineRequestDao(db: AppDatabase): RoutineRequestDao = db.routineRequestDao()

    @Provides
    fun provideRoutineExerciseDao(db: AppDatabase): RoutineExerciseDao = db.routineExerciseDao()

    @Provides
    fun provideWorkoutDao(db: AppDatabase): WorkoutDao = db.workoutDao()

    @Provides
    fun provideWorkoutExerciseDao(db: AppDatabase): WorkoutExerciseDao = db.workoutExerciseDao()

    @Provides
    fun provideExerciseSetDao(db: AppDatabase): ExerciseSetDao = db.exerciseSetDao()

    @Provides
    fun provideFeedEventDao(db: AppDatabase): FeedEventDao = db.feedEventDao()

    @Provides
    fun provideInformeDao(db: AppDatabase): InformeDao = db.informeDao()

    @Provides
    fun provideRecordSlotDao(db: AppDatabase): RecordSlotDao = db.recordSlotDao()

    @Provides
    fun provideRecordGoalDao(db: AppDatabase): RecordGoalDao = db.recordGoalDao()
}
