package com.wooya.mobile.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LiveRoomEntity::class,
        DynamicPostEntity::class,
        PostCommentEntity::class,
        DirectMessageEntity::class,
        WalletTransactionEntity::class,
        StoreOwnershipEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class LigoDatabase : RoomDatabase() {
    abstract fun ligoDao(): LigoDao

    companion object {
        @Volatile
        private var INSTANCE: LigoDatabase? = null

        fun getInstance(context: Context): LigoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LigoDatabase::class.java,
                    "ligo_live_local.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
