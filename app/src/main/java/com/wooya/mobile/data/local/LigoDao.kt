package com.wooya.mobile.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LigoDao {
    @Query("SELECT * FROM live_rooms ORDER BY createdAt DESC")
    fun observeRooms(): Flow<List<LiveRoomEntity>>

    @Query("SELECT COUNT(*) FROM live_rooms")
    suspend fun getRoomCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRooms(rooms: List<LiveRoomEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoom(room: LiveRoomEntity)

    @Query("SELECT * FROM dynamic_posts ORDER BY createdAt DESC")
    fun observePosts(): Flow<List<DynamicPostEntity>>

    @Query("SELECT COUNT(*) FROM dynamic_posts")
    suspend fun getPostCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(posts: List<DynamicPostEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPost(post: DynamicPostEntity)

    @Query("DELETE FROM dynamic_posts WHERE id = :postId")
    suspend fun deletePost(postId: String)

    @Query("SELECT * FROM post_comments WHERE postId = :postId ORDER BY createdAt ASC")
    fun observeCommentsForPost(postId: String): Flow<List<PostCommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComments(comments: List<PostCommentEntity>)

    @Query("SELECT * FROM direct_messages ORDER BY createdAt ASC")
    fun observeAllDirectMessages(): Flow<List<DirectMessageEntity>>

    @Query("SELECT COUNT(*) FROM direct_messages")
    suspend fun getDirectMessageCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDirectMessages(messages: List<DirectMessageEntity>)

    @Query("SELECT * FROM wallet_transactions ORDER BY createdAt DESC")
    fun observeTransactions(): Flow<List<WalletTransactionEntity>>

    @Query("SELECT COUNT(*) FROM wallet_transactions")
    suspend fun getTransactionCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(transactions: List<WalletTransactionEntity>)

    @Query("SELECT * FROM store_ownership")
    fun observeStoreOwnership(): Flow<List<StoreOwnershipEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStoreOwnership(items: List<StoreOwnershipEntity>)

    @Query("SELECT COUNT(*) FROM store_ownership")
    suspend fun getStoreOwnershipCount(): Int
}
