package com.wooya.mobile.data.model

enum class RoomCategory(val labelEn: String, val labelAr: String) {
    ALL("All", "الكل"),
    PARTY("Party", "حفلة"),
    KTV("KTV", "كاريوكي"),
    BIRTHDAY("Birthday", "عيد ميلاد"),
    WEDDING("Wedding", "زفاف"),
    DATING("Dating", "تعارف"),
    GAMES("Games", "ألعاب")
}

enum class RoomThemeStyle(val title: String) {
    PARTY_STAGE("Aurora Party"),
    KTV_NEON("Neon KTV Lounge"),
    ROYAL_BIRTHDAY("Royal Birthday"),
    ROSE_WEDDING("Rose Velvet"),
    STARLIGHT_DATING("Starlight Match")
}

enum class PostVisibility(val label: String, val labelAr: String) {
    PUBLIC("Public", "عام"),
    FRIENDS_ONLY("Friends Only", "للأصدقاء فقط"),
    PRIVATE("Private", "خاص")
}

data class UserProfile(
    val id: String,
    val ligoNumber: String,
    val nickname: String,
    val bio: String,
    val countryCode: String = "+971",
    val boundPhone: String = "+971 50•••4567",
    val gender: String = "Prefer not to say",
    val birthday: String = "1999-05-14",
    val interests: List<String> = listOf("Music", "Party", "Ludo"),
    val level: Int = 18,
    val charmLevel: Int = 12,
    val vipTier: Int = 3,
    val vipExp: Int = 2450,
    val nobleTitle: String = "Viscount",
    val avatarUri: String? = null,
    val voiceIntroLabel: String = "Tap to record Voice Bio",
    val voiceIntroPath: String? = null,
    val coins: Long = 5200L,
    val diamonds: Long = 1480L,
    val followersCount: Int = 342,
    val followingCount: Int = 89,
    val cpPartnerName: String? = "Layla ✨",
    val cpHeartPoints: Int = 2450,
    val youthModeEnabled: Boolean = false,
    val checkInStreak: Int = 2,
    val checkedInToday: Boolean = false,
    val equippedFrameId: String? = "frame_aurora",
    val equippedCarId: String? = "car_phantom",
    val equippedBubbleId: String? = "bubble_neon",
    val equippedThemeId: String? = null
)

data class LiveRoom(
    val id: String,
    val title: String,
    val topic: String,
    val hostId: String,
    val hostName: String,
    val hostLevel: Int,
    val hostVipTier: Int,
    val category: RoomCategory,
    val themeStyle: RoomThemeStyle,
    val onlineCount: Int,
    val isVideoRoom: Boolean = false,
    val pinCode: String? = null,
    val isFollowedHost: Boolean = false,
    val isPkActive: Boolean = false,
    val pkLeftScore: Int = 1240,
    val pkRightScore: Int = 980,
    val luckyBagCoinsRemaining: Int = 0,
    val isCreatedByUser: Boolean = false
)

data class MicSeat(
    val seatIndex: Int,
    val userId: String? = null,
    val userName: String? = null,
    val level: Int = 1,
    val vipTier: Int = 0,
    val isLocked: Boolean = false,
    val isMuted: Boolean = false,
    val isSpeaking: Boolean = false,
    val charmValue: Int = 0,
    val frameId: String? = null
)

data class WishGiftGoal(
    val giftId: String,
    val giftName: String,
    val giftEmoji: String,
    val currentCount: Int,
    val targetCount: Int,
    val rewardClaimed: Boolean = false
)

data class HonorThroneState(
    val holderName: String,
    val holderVipTier: Int,
    val blessingPoints: Int,
    val throneTitle: String
)

data class MicQueueRequest(
    val userId: String,
    val userName: String,
    val level: Int,
    val vipTier: Int,
    val requestedAtLabel: String
)

data class RoomAudienceMember(
    val id: String,
    val name: String,
    val level: Int,
    val vipTier: Int,
    val contributionCoins: Int,
    val isManager: Boolean = false,
    val isBlacklisted: Boolean = false
)

data class RoomSessionSummary(
    val roomTitle: String,
    val hostName: String,
    val durationLabel: String,
    val giftsValueCoins: Int,
    val messagesSent: Int,
    val peakOnline: Int
)

enum class GiftCategory(val label: String) {
    CLASSIC("Classic"),
    LUCKY("Lucky"),
    NOBLE("Noble"),
    BACKPACK("Backpack")
}

data class GiftItem(
    val id: String,
    val name: String,
    val category: GiftCategory,
    val priceCoins: Int,
    val emojiSymbol: String,
    val quantityOwned: Int = 0,
    val drawableResName: String? = null,
    val svgaResourceId: String? = null,
    val effectStyle: String = "BURST",
    val isFullStage: Boolean = false
)

data class GiftBannerEvent(
    val id: Long,
    val senderName: String,
    val receiverName: String,
    val giftName: String,
    val giftEmoji: String,
    val comboCount: Int,
    val totalCoins: Int,
    val isFullServer: Boolean,
    val drawableResName: String? = null,
    val svgaResourceId: String? = null,
    val effectStyle: String = "BURST",
    val isFullStage: Boolean = false
)

data class EntranceEffectEvent(
    val id: Long,
    val userName: String,
    val vipTier: Int,
    val carId: String,
    val carName: String,
    val carEmoji: String,
    val drawableResName: String? = null
)

data class VipTierSpec(
    val tier: Int,
    val titleEn: String,
    val titleAr: String,
    val minExp: Int,
    val unlockCostCoins: Long,
    val bgResourceId: String,
    val badgeResourceId: String?,
    val carRewardName: String,
    val perksEn: String,
    val perksAr: String
)

data class RoomChatMessage(
    val id: String,
    val senderName: String,
    val senderLevel: Int,
    val vipTier: Int,
    val content: String,
    val emojiAssetName: String? = null,
    val isSystem: Boolean = false,
    val isGiftNotice: Boolean = false,
    val bubbleId: String? = null
)

data class MusicTrack(
    val id: String,
    val title: String,
    val artist: String,
    val durationLabel: String,
    val baseFreqHz: Int = 262
)

data class MovieWatchItem(
    val id: String,
    val title: String,
    val category: String,
    val durationLabel: String,
    val durationSec: Int = 180
)

data class GameRecord(
    val id: String,
    val gameName: String,
    val costCoins: Int,
    val rewardCoins: Int,
    val outcomeLabel: String,
    val timeLabel: String
)

data class DynamicPost(
    val id: String,
    val authorId: String,
    val authorName: String,
    val authorLevel: Int,
    val vipTier: Int,
    val topicTag: String,
    val content: String,
    val imageUri: String? = null,
    val hasSketchBadge: Boolean = false,
    val sketchPathsData: String? = null,
    val visibility: PostVisibility = PostVisibility.PUBLIC,
    val mentionedNames: List<String> = emptyList(),
    val likesCount: Int,
    val isLiked: Boolean,
    val commentsCount: Int,
    val timestampLabel: String,
    val isFollowedAuthor: Boolean
)

data class PostComment(
    val id: String,
    val postId: String,
    val authorName: String,
    val content: String,
    val timestampLabel: String
)

data class DynamicNotification(
    val id: String,
    val actorName: String,
    val actionText: String,
    val timeLabel: String
)

data class ClubInfo(
    val id: String,
    val name: String,
    val tag: String,
    val description: String,
    val memberCount: Int,
    val level: Int,
    val isJoined: Boolean,
    val announcement: String,
    val checkedInToday: Boolean = false,
    val membersPreview: List<String> = listOf("Layla ✨", "Ziyad Beat", "Omar King", "Sara Crown")
)

data class FamilyInfo(
    val id: String,
    val name: String,
    val badge: String,
    val motto: String,
    val level: Int,
    val memberCount: Int,
    val weeklyPoints: Int,
    val isJoined: Boolean,
    val leaderName: String,
    val checkedInToday: Boolean = false
)

data class ChatThread(
    val threadId: String,
    val peerId: String,
    val peerName: String,
    val peerLevel: Int,
    val peerVip: Int,
    val lastMessage: String,
    val lastTimeLabel: String,
    val unreadCount: Int,
    val isOnline: Boolean,
    val isOfficial: Boolean = false
)

data class DirectMessage(
    val id: String,
    val threadId: String,
    val senderIsMe: Boolean,
    val content: String,
    val emojiAssetName: String? = null,
    val giftLabel: String? = null,
    val timestampLabel: String,
    val bubbleId: String? = null
)

enum class StoreCategory(val label: String) {
    CAR("Entrance Cars"),
    FRAME("Mic Frames"),
    BUBBLE("Chat Bubbles"),
    THEME("Room Themes")
}

data class StoreItem(
    val id: String,
    val name: String,
    val category: StoreCategory,
    val priceCoins: Int,
    val durationDays: Int,
    val description: String,
    val badgeEmoji: String,
    val isOwned: Boolean,
    val isEquipped: Boolean,
    val drawableResName: String? = null,
    val cdnResourceId: String? = null
)

data class WalletTransaction(
    val id: String,
    val title: String,
    val amountCoins: Long,
    val isCredit: Boolean,
    val timestampLabel: String
)

data class MedalItem(
    val id: String,
    val name: String,
    val description: String,
    val tier: String,
    val progress: Int,
    val target: Int,
    val isUnlocked: Boolean,
    val isDisplayed: Boolean
)

data class DailyTaskItem(
    val id: String,
    val titleEn: String,
    val titleAr: String,
    val progress: Int,
    val target: Int,
    val rewardCoins: Long,
    val rewardExp: Int,
    val isClaimed: Boolean
)

data class RankEntry(
    val rank: Int,
    val userName: String,
    val ligoNumber: String,
    val level: Int,
    val score: Long,
    val vipTier: Int
)

data class EmojiAsset(
    val fileName: String,
    val label: String
)

data class CountryOption(
    val name: String,
    val dialCode: String,
    val flag: String
)

data class FriendContact(
    val id: String,
    val name: String,
    val ligoNumber: String,
    val level: Int,
    val vipTier: Int,
    val statusText: String,
    val isFollowing: Boolean,
    val isFan: Boolean,
    val isBlocked: Boolean = false
)

data class BroadcastItem(
    val id: String,
    val senderName: String,
    val senderVip: Int,
    val category: String,
    val message: String,
    val timeLabel: String
)

data class EventActivityItem(
    val id: String,
    val title: String,
    val hostName: String,
    val scheduleLabel: String,
    val rewardText: String,
    val rulesText: String,
    val participantsCount: Int,
    val isJoined: Boolean
)

data class CelebrityGiftCard(
    val id: String,
    val title: String,
    val dedication: String,
    val styleEmoji: String,
    val musicTitle: String,
    val priceCoins: Int
)

data class LetterWelfare(
    val id: String,
    val title: String,
    val sender: String,
    val body: String,
    val rewardCoins: Long,
    val isOpened: Boolean
)

data class AgentSeller(
    val id: String,
    val name: String,
    val region: String,
    val rateLabel: String,
    val verifiedBadge: String
)

data class ClientResourceEntry(
    val resourceId: String,
    val name: String,
    val type: Int,
    val url: String
)
