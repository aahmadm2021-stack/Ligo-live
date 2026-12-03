package com.wooya.mobile.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "live_rooms")
data class LiveRoomEntity(
    @PrimaryKey val id: String,
    val title: String,
    val topic: String,
    val hostId: String,
    val hostName: String,
    val hostLevel: Int,
    val hostVipTier: Int,
    val categoryName: String,
    val themeStyleName: String,
    val onlineCount: Int,
    val isVideoRoom: Boolean,
    val pinCode: String?,
    val isFollowedHost: Boolean,
    val isPkActive: Boolean,
    val pkLeftScore: Int,
    val pkRightScore: Int,
    val luckyBagCoinsRemaining: Int,
    val isCreatedByUser: Boolean,
    val createdAt: Long
)

@Entity(tableName = "dynamic_posts")
data class DynamicPostEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val authorName: String,
    val authorLevel: Int,
    val vipTier: Int,
    val topicTag: String,
    val content: String,
    val imageUri: String?,
    val hasSketchBadge: Boolean,
    val sketchPathsData: String? = null,
    val visibilityName: String = "PUBLIC",
    val mentionsCsv: String = "",
    val likesCount: Int,
    val isLiked: Boolean,
    val commentsCount: Int,
    val timestampLabel: String,
    val isFollowedAuthor: Boolean,
    val createdAt: Long
)

@Entity(tableName = "post_comments")
data class PostCommentEntity(
    @PrimaryKey val id: String,
    val postId: String,
    val authorName: String,
    val content: String,
    val timestampLabel: String,
    val createdAt: Long
)

@Entity(tableName = "direct_messages")
data class DirectMessageEntity(
    @PrimaryKey val id: String,
    val threadId: String,
    val senderIsMe: Boolean,
    val content: String,
    val emojiAssetName: String?,
    val giftLabel: String?,
    val timestampLabel: String,
    val createdAt: Long
)

@Entity(tableName = "wallet_transactions")
data class WalletTransactionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val amountCoins: Long,
    val isCredit: Boolean,
    val timestampLabel: String,
    val createdAt: Long
)

@Entity(tableName = "store_ownership")
data class StoreOwnershipEntity(
    @PrimaryKey val itemId: String,
    val isOwned: Boolean,
    val isEquipped: Boolean
)
