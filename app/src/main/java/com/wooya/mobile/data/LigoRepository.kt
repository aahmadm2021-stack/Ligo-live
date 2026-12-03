package com.wooya.mobile.data

import android.content.Context
import com.wooya.mobile.data.audio.LigoAudioEngine
import com.wooya.mobile.data.local.DirectMessageEntity
import com.wooya.mobile.data.local.DynamicPostEntity
import com.wooya.mobile.data.local.LigoDao
import com.wooya.mobile.data.local.LigoDatabase
import com.wooya.mobile.data.local.LiveRoomEntity
import com.wooya.mobile.data.local.PostCommentEntity
import com.wooya.mobile.data.local.PreferencesManager
import com.wooya.mobile.data.local.StoreOwnershipEntity
import com.wooya.mobile.data.local.WalletTransactionEntity
import com.wooya.mobile.data.model.AgentSeller
import com.wooya.mobile.data.model.BroadcastItem
import com.wooya.mobile.data.model.CelebrityGiftCard
import com.wooya.mobile.data.model.ChatThread
import com.wooya.mobile.data.model.ClientResourceEntry
import com.wooya.mobile.data.model.ClubInfo
import com.wooya.mobile.data.model.DailyTaskItem
import com.wooya.mobile.data.model.DirectMessage
import com.wooya.mobile.data.model.DynamicNotification
import com.wooya.mobile.data.model.DynamicPost
import com.wooya.mobile.data.model.EmojiAsset
import com.wooya.mobile.data.model.EntranceEffectEvent
import com.wooya.mobile.data.model.EventActivityItem
import com.wooya.mobile.data.model.FamilyInfo
import com.wooya.mobile.data.model.FriendContact
import com.wooya.mobile.data.model.GameRecord
import com.wooya.mobile.data.model.GiftBannerEvent
import com.wooya.mobile.data.model.GiftCategory
import com.wooya.mobile.data.model.GiftItem
import com.wooya.mobile.data.model.HonorThroneState
import com.wooya.mobile.data.model.LetterWelfare
import com.wooya.mobile.data.model.LiveRoom
import com.wooya.mobile.data.model.MedalItem
import com.wooya.mobile.data.model.MicQueueRequest
import com.wooya.mobile.data.model.MicSeat
import com.wooya.mobile.data.model.PostComment
import com.wooya.mobile.data.model.PostVisibility
import com.wooya.mobile.data.model.RankEntry
import com.wooya.mobile.data.model.RoomAudienceMember
import com.wooya.mobile.data.model.RoomCategory
import com.wooya.mobile.data.model.RoomChatMessage
import com.wooya.mobile.data.model.RoomSessionSummary
import com.wooya.mobile.data.model.RoomThemeStyle
import com.wooya.mobile.data.model.StoreItem
import com.wooya.mobile.data.model.UserProfile
import com.wooya.mobile.data.model.WalletTransaction
import com.wooya.mobile.data.model.WishGiftGoal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID
import kotlin.random.Random

data class ActiveRoomSession(
    val room: LiveRoom,
    val micSeats: List<MicSeat>,
    val chatMessages: List<RoomChatMessage>,
    val audience: List<RoomAudienceMember>,
    val micQueue: List<MicQueueRequest>,
    val wishGift: WishGiftGoal,
    val honorThrone: HonorThroneState,
    val latestGiftBanner: GiftBannerEvent? = null,
    val isMinimized: Boolean = false,
    val isSelfMuted: Boolean = true,
    val currentMusicIndex: Int = 0,
    val isMusicPlaying: Boolean = false,
    val musicElapsedSec: Int = 0,
    val selectedMovieId: String? = null,
    val isWatchPartyPlaying: Boolean = true,
    val watchPartyElapsedSec: Int = 0,
    val pkRemainingSec: Int = 120,
    val pkOpponentName: String = "Neon KTV Squad",
    val lastGameResult: String? = null,
    val entranceCarBanner: String? = null,
    val activeEntranceEffect: EntranceEffectEvent? = null,
    val messagesSentCount: Int = 0,
    val giftsSentCoins: Int = 0,
    val enteredAtMs: Long = System.currentTimeMillis()
)

class LigoRepository private constructor(
    private val context: Context,
    private val dao: LigoDao,
    val prefs: PreferencesManager
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val audioEngine = LigoAudioEngine(context)

    val emojiAssets: List<EmojiAsset> = loadEmojiAssets()
    val clientResources: List<ClientResourceEntry> = parseClientResources()
    val localResourceCount: Int = clientResources.size
    private val resourceUrlMap: Map<String, String> = clientResources.associate { it.resourceId to it.url }

    fun resourceUrl(resourceId: String?): String? = resourceId?.let { resourceUrlMap[it] }

    private val _clubs = MutableStateFlow(LigoSeedData.clubs)
    val clubs: StateFlow<List<ClubInfo>> = _clubs.asStateFlow()

    private val _families = MutableStateFlow(LigoSeedData.families)
    val families: StateFlow<List<FamilyInfo>> = _families.asStateFlow()

    private val _medals = MutableStateFlow(LigoSeedData.medals)
    val medals: StateFlow<List<MedalItem>> = _medals.asStateFlow()

    private val _friends = MutableStateFlow(LigoSeedData.friends)
    val friends: StateFlow<List<FriendContact>> = _friends.asStateFlow()

    private val _gifts = MutableStateFlow(LigoSeedData.gifts)
    val gifts: StateFlow<List<GiftItem>> = _gifts.asStateFlow()

    private val _dailyTasks = MutableStateFlow(LigoSeedData.initialDailyTasks)
    val dailyTasks: StateFlow<List<DailyTaskItem>> = _dailyTasks.asStateFlow()

    private val _broadcasts = MutableStateFlow(LigoSeedData.broadcasts)
    val broadcasts: StateFlow<List<BroadcastItem>> = _broadcasts.asStateFlow()

    private val _events = MutableStateFlow(LigoSeedData.events)
    val events: StateFlow<List<EventActivityItem>> = _events.asStateFlow()

    private val _celebrityGifts = MutableStateFlow(LigoSeedData.celebrityGifts)
    val celebrityGifts: StateFlow<List<CelebrityGiftCard>> = _celebrityGifts.asStateFlow()

    private val _letters = MutableStateFlow(LigoSeedData.letters)
    val letters: StateFlow<List<LetterWelfare>> = _letters.asStateFlow()

    private val _gameRecords = MutableStateFlow(LigoSeedData.initialGameRecords)
    val gameRecords: StateFlow<List<GameRecord>> = _gameRecords.asStateFlow()

    private val _watchHistory = MutableStateFlow<List<LiveRoom>>(emptyList())
    val watchHistory: StateFlow<List<LiveRoom>> = _watchHistory.asStateFlow()

    private val _lastRoomSummary = MutableStateFlow<RoomSessionSummary?>(null)
    val lastRoomSummary: StateFlow<RoomSessionSummary?> = _lastRoomSummary.asStateFlow()

    private val _activeRoomSession = MutableStateFlow<ActiveRoomSession?>(null)
    val activeRoomSession: StateFlow<ActiveRoomSession?> = _activeRoomSession.asStateFlow()

    private val _customThreads = MutableStateFlow(LigoSeedData.chatThreads)
    private val _beanGrowthStage = MutableStateFlow(1)
    val beanGrowthStage: StateFlow<Int> = _beanGrowthStage.asStateFlow()

    private val _dynamicNotifications = MutableStateFlow(LigoSeedData.dynamicNotifications)
    val dynamicNotifications: StateFlow<List<DynamicNotification>> = _dynamicNotifications.asStateFlow()

    private val _reportsLog = MutableStateFlow<List<String>>(emptyList())
    val reportsLog: StateFlow<List<String>> = _reportsLog.asStateFlow()

    private var roomTickerJob: Job? = null

    private fun computeVipTierAndTitle(exp: Int): Pair<Int, String> {
        val matched = LigoSeedData.vipTiers.lastOrNull { exp >= it.minExp } ?: LigoSeedData.vipTiers.first()
        return matched.tier to matched.titleEn
    }

    suspend fun upgradeVipWithCoins(targetTier: Int): String {
        val spec = LigoSeedData.vipTiers.firstOrNull { it.tier == targetTier } ?: return "INVALID"
        val snap = prefs.prefsFlow.first()
        val (currentTier, _) = computeVipTierAndTitle(snap.vipExp)
        if (currentTier >= targetTier) return "ALREADY_UNLOCKED"
        if (snap.coins < spec.unlockCostCoins) return "INSUFFICIENT_COINS"
        val neededExp = (spec.minExp - snap.vipExp).coerceAtLeast(100)
        prefs.updateBalance(snap.coins - spec.unlockCostCoins, snap.diamonds, addVipExp = neededExp)
        dao.insertTransactions(
            listOf(
                WalletTransactionEntity(
                    "tx_${UUID.randomUUID().toString().take(8)}",
                    "VIP Upgrade: VIP${spec.tier} ${spec.titleEn}",
                    spec.unlockCostCoins,
                    false,
                    "Just now",
                    System.currentTimeMillis()
                )
            )
        )
        return "OK"
    }

    val userProfile: StateFlow<UserProfile> = combine(
        prefs.prefsFlow,
        dao.observeStoreOwnership(),
        _friends
    ) { snapshot, ownership, friendsList ->
        val equipped = ownership.filter { it.isEquipped }.map { it.itemId }.toSet()
        val (vipTier, nobleTitle) = computeVipTierAndTitle(snapshot.vipExp)
        val todayEpoch = LocalDate.now().toEpochDay()
        val voiceLabel = if (!snapshot.voiceBioPath.isNullOrBlank() && snapshot.voiceBioSec > 0) {
            "0:${snapshot.voiceBioSec.toString().padStart(2, '0')} Voice Bio Recorded"
        } else {
            "Tap mic to record Voice Bio"
        }
        UserProfile(
            id = "u_self",
            ligoNumber = "100688",
            nickname = snapshot.nickname,
            bio = snapshot.bio,
            countryCode = snapshot.countryCode,
            boundPhone = snapshot.boundPhone,
            gender = snapshot.gender,
            birthday = snapshot.birthday,
            interests = snapshot.interestsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
            level = 12 + (snapshot.vipExp / 400),
            vipTier = vipTier,
            vipExp = snapshot.vipExp,
            nobleTitle = nobleTitle,
            avatarUri = snapshot.avatarUri,
            voiceIntroLabel = voiceLabel,
            voiceIntroPath = snapshot.voiceBioPath,
            coins = snapshot.coins,
            diamonds = snapshot.diamonds,
            followingCount = 85 + friendsList.count { it.isFollowing },
            cpPartnerName = snapshot.cpPartnerName,
            cpHeartPoints = snapshot.cpHeartPoints,
            youthModeEnabled = snapshot.youthModeEnabled,
            checkInStreak = snapshot.checkInStreak,
            checkedInToday = snapshot.lastCheckInEpochDay == todayEpoch,
            equippedCarId = equipped.firstOrNull { it.startsWith("car_") },
            equippedFrameId = equipped.firstOrNull { it.startsWith("frame_") },
            equippedBubbleId = equipped.firstOrNull { it.startsWith("bubble_") },
            equippedThemeId = equipped.firstOrNull { it.startsWith("theme_") }
        )
    }.stateIn(scope, SharingStarted.Eagerly, UserProfile("u_self", "100688", "Tariq Nova", ""))

    val charmRankings: StateFlow<List<RankEntry>> = userProfile.map { me ->
        val base = LigoSeedData.charmRankings.filterNot { it.ligoNumber == me.ligoNumber }
        val userEntry = RankEntry(0, me.nickname, me.ligoNumber, me.level, me.diamonds * 60L, me.vipTier)
        (base + userEntry).sortedByDescending { it.score }.mapIndexed { idx, entry -> entry.copy(rank = idx + 1) }
    }.stateIn(scope, SharingStarted.Eagerly, LigoSeedData.charmRankings)

    val wealthRankings: StateFlow<List<RankEntry>> = userProfile.map { me ->
        val base = LigoSeedData.wealthRankings.filterNot { it.ligoNumber == me.ligoNumber }
        val userEntry = RankEntry(0, me.nickname, me.ligoNumber, me.level, 150000L + me.vipExp * 12L, me.vipTier)
        (base + userEntry).sortedByDescending { it.score }.mapIndexed { idx, entry -> entry.copy(rank = idx + 1) }
    }.stateIn(scope, SharingStarted.Eagerly, LigoSeedData.wealthRankings)

    val rooms: StateFlow<List<LiveRoom>> = dao.observeRooms().map { list ->
        list.map { it.toModel() }
    }.stateIn(scope, SharingStarted.Eagerly, emptyList())

    val posts: StateFlow<List<DynamicPost>> = dao.observePosts().map { list ->
        list.map { it.toModel() }
    }.stateIn(scope, SharingStarted.Eagerly, emptyList())

    val storeItems: StateFlow<List<StoreItem>> = dao.observeStoreOwnership().map { ownership ->
        val map = ownership.associateBy { it.itemId }
        LigoSeedData.storeCatalog.map { item ->
            val st = map[item.id]
            item.copy(
                isOwned = st?.isOwned ?: item.isOwned,
                isEquipped = st?.isEquipped ?: item.isEquipped
            )
        }
    }.stateIn(scope, SharingStarted.Eagerly, LigoSeedData.storeCatalog)

    val transactions: StateFlow<List<WalletTransaction>> = dao.observeTransactions().map { list ->
        list.map { WalletTransaction(it.id, it.title, it.amountCoins, it.isCredit, it.timestampLabel) }
    }.stateIn(scope, SharingStarted.Eagerly, emptyList())

    val directMessages: StateFlow<List<DirectMessage>> = dao.observeAllDirectMessages().map { list ->
        list.map { DirectMessage(it.id, it.threadId, it.senderIsMe, it.content, it.emojiAssetName, it.giftLabel, it.timestampLabel) }
    }.stateIn(scope, SharingStarted.Eagerly, emptyList())

    val chatThreads: StateFlow<List<ChatThread>> = combine(_customThreads, directMessages) { threads, msgs ->
        threads.map { thread ->
            val last = msgs.lastOrNull { it.threadId == thread.threadId }
            if (last != null) {
                val preview = last.giftLabel ?: if (last.content.isNotBlank()) last.content else "[Emoji]"
                thread.copy(lastMessage = preview, lastTimeLabel = last.timestampLabel)
            } else {
                thread
            }
        }
    }.stateIn(scope, SharingStarted.Eagerly, LigoSeedData.chatThreads)

    init {
        scope.launch {
            seedIfNeeded()
            restoreSavedStockAndTasks()
        }
    }

    private suspend fun restoreSavedStockAndTasks() {
        val snap = prefs.prefsFlow.first()
        if (snap.giftStockCsv.isNotBlank()) {
            val stockMap = snap.giftStockCsv.split(";").mapNotNull { entry ->
                val parts = entry.split(":")
                val qty = parts.getOrNull(1)?.toIntOrNull()
                if (parts.size == 2 && qty != null) parts[0] to qty else null
            }.toMap()
            _gifts.value = _gifts.value.map { g -> g.copy(quantityOwned = stockMap[g.id] ?: g.quantityOwned) }
        }
        if (snap.tasksStateCsv.isNotBlank()) {
            val taskMap = snap.tasksStateCsv.split(";").mapNotNull { entry ->
                val parts = entry.split(":")
                val prog = parts.getOrNull(1)?.toIntOrNull()
                val claimed = parts.getOrNull(2)?.toBooleanStrictOrNull()
                if (parts.size == 3 && prog != null && claimed != null) parts[0] to (prog to claimed) else null
            }.toMap()
            _dailyTasks.value = _dailyTasks.value.map { t ->
                val saved = taskMap[t.id]
                if (saved != null) t.copy(progress = saved.first.coerceAtMost(t.target), isClaimed = saved.second) else t
            }
        }
    }

    private fun persistGiftStock() {
        val csv = _gifts.value.joinToString(";") { "${it.id}:${it.quantityOwned}" }
        scope.launch { prefs.saveGiftStockCsv(csv) }
    }

    private fun persistTasksState() {
        val csv = _dailyTasks.value.joinToString(";") { "${it.id}:${it.progress}:${it.isClaimed}" }
        scope.launch { prefs.saveTasksStateCsv(csv) }
    }

    private suspend fun seedIfNeeded() {
        if (dao.getRoomCount() == 0) dao.insertRooms(LigoSeedData.initialRooms())
        if (dao.getPostCount() == 0) {
            dao.insertPosts(LigoSeedData.initialPosts())
            dao.insertComments(LigoSeedData.initialComments())
        }
        if (dao.getDirectMessageCount() == 0) dao.insertDirectMessages(LigoSeedData.initialDirectMessages())
        if (dao.getTransactionCount() == 0) dao.insertTransactions(LigoSeedData.initialTransactions())
        if (dao.getStoreOwnershipCount() == 0) dao.insertStoreOwnership(LigoSeedData.initialStoreOwnership())
    }

    private fun loadEmojiAssets(): List<EmojiAsset> {
        return try {
            val files = context.assets.list("emoji/default")?.sorted().orEmpty()
            files.filter { it.endsWith(".webp") }.map { name ->
                EmojiAsset(fileName = name, label = name.substringAfter("_").substringBeforeLast(".").replace("_", " "))
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseClientResources(): List<ClientResourceEntry> {
        return try {
            val text = context.assets.open("local_resource.json").bufferedReader().use { it.readText() }
            val arr = JSONObject(text).optJSONArray("clientResourceVOs") ?: return emptyList()
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        ClientResourceEntry(
                            resourceId = obj.optString("resourceId"),
                            name = obj.optString("name"),
                            type = obj.optInt("type", 1),
                            url = obj.optString("url").ifBlank { obj.optString("rtlUrl") }
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun incrementTask(taskId: String) {
        _dailyTasks.value = _dailyTasks.value.map { task ->
            if (task.id == taskId && task.progress < task.target) {
                task.copy(progress = (task.progress + 1).coerceAtMost(task.target))
            } else task
        }
        persistTasksState()
    }

    private fun incrementMedal(medalId: String, delta: Int = 1) {
        _medals.value = _medals.value.map { medal ->
            if (medal.id == medalId) {
                val nextProg = (medal.progress + delta).coerceAtMost(medal.target)
                medal.copy(progress = nextProg, isUnlocked = medal.isUnlocked || nextProg >= medal.target)
            } else medal
        }
    }

    private fun pushMomentNotification(actor: String, actionText: String) {
        val item = DynamicNotification("dn_${UUID.randomUUID().toString().take(5)}", actor, actionText, "Just now")
        _dynamicNotifications.value = (listOf(item) + _dynamicNotifications.value).take(25)
    }

    fun observeComments(postId: String): Flow<List<PostComment>> =
        dao.observeCommentsForPost(postId).map { list ->
            list.map { PostComment(it.id, it.postId, it.authorName, it.content, it.timestampLabel) }
        }

    suspend fun verifyPasswordLogin(phoneOrId: String, password: String): Boolean {
        val snap = prefs.prefsFlow.first()
        return phoneOrId.isNotBlank() && password == snap.savedPassword
    }

    suspend fun signInWithVerifiedAuth(countryCode: String, phone: String, needsProfileCompletion: Boolean) {
        prefs.setLoggedIn(loggedIn = true, needsProfile = needsProfileCompletion, countryCode = countryCode, phone = phone)
    }

    suspend fun resetPassword(newPassword: String) {
        prefs.updatePassword(newPassword)
    }

    suspend fun completeOnboardingProfile(nickname: String, bio: String, avatarUri: String?, gender: String, birthday: String, interests: List<String>) {
        prefs.updateProfile(
            nickname = nickname,
            bio = bio,
            avatarUri = avatarUri,
            gender = gender,
            birthday = birthday,
            interestsCsv = interests.joinToString(","),
            completeOnboarding = true
        )
    }

    suspend fun updateProfile(nickname: String, bio: String, avatarUri: String?) {
        prefs.updateProfile(nickname = nickname, bio = bio, avatarUri = avatarUri, completeOnboarding = false)
    }

    suspend fun updateBoundPhone(newPhone: String) {
        if (newPhone.isNotBlank()) prefs.updateBoundPhone(newPhone.trim())
    }

    suspend fun saveRecordedVoiceBio(path: String, durationSec: Int) {
        prefs.saveVoiceBio(path, durationSec.coerceAtLeast(1))
    }

    suspend fun logout() {
        stopRoomLoopAndAudio()
        _activeRoomSession.value = null
        prefs.setLoggedIn(loggedIn = false, needsProfile = false)
    }

    suspend fun deleteAccountLocal() {
        stopRoomLoopAndAudio()
        _activeRoomSession.value = null
        prefs.clearAccountData()
    }

    suspend fun claimDailyCheckIn(): Long {
        val snap = prefs.prefsFlow.first()
        val today = LocalDate.now().toEpochDay()
        if (snap.lastCheckInEpochDay == today) return 0L
        val nextStreak = if (snap.lastCheckInEpochDay == today - 1L) (snap.checkInStreak % 7) + 1 else 1
        val reward = (50 + nextStreak * 30).toLong()
        prefs.updateBalance(snap.coins + reward, snap.diamonds, addVipExp = 40)
        prefs.saveCheckIn(nextStreak, today)
        dao.insertTransactions(listOf(WalletTransactionEntity("tx_${UUID.randomUUID().toString().take(8)}", "Day $nextStreak Check-In Bonus", reward, true, "Just now", System.currentTimeMillis())))
        return reward
    }

    suspend fun claimTaskReward(taskId: String): Boolean {
        val task = _dailyTasks.value.firstOrNull { it.id == taskId } ?: return false
        if (task.isClaimed || task.progress < task.target) return false
        val snap = prefs.prefsFlow.first()
        prefs.updateBalance(snap.coins + task.rewardCoins, snap.diamonds, addVipExp = task.rewardExp)
        dao.insertTransactions(listOf(WalletTransactionEntity("tx_${UUID.randomUUID().toString().take(8)}", "Mission: ${task.titleEn}", task.rewardCoins, true, "Just now", System.currentTimeMillis())))
        _dailyTasks.value = _dailyTasks.value.map { if (it.id == taskId) it.copy(isClaimed = true) else it }
        persistTasksState()
        return true
    }

    suspend fun bindCpPartner(partnerName: String?) {
        val snap = prefs.prefsFlow.first()
        prefs.saveCpState(partnerName, if (partnerName == null) 0 else snap.cpHeartPoints.coerceAtLeast(100))
    }

    suspend fun sendCpHeartGift(): Boolean {
        val snap = prefs.prefsFlow.first()
        if (snap.cpPartnerName.isNullOrBlank() || snap.coins < 100L) return false
        prefs.updateBalance(snap.coins - 100L, snap.diamonds, addVipExp = 30)
        prefs.saveCpState(snap.cpPartnerName, snap.cpHeartPoints + 150)
        dao.insertTransactions(listOf(WalletTransactionEntity("tx_${UUID.randomUUID().toString().take(8)}", "CP Heart Ring -> ${snap.cpPartnerName}", 100L, false, "Just now", System.currentTimeMillis())))
        return true
    }

    suspend fun toggleYouthMode(enable: Boolean, pinAttempt: String): Boolean {
        val snap = prefs.prefsFlow.first()
        return if (enable) {
            prefs.saveYouthMode(true, pinAttempt.ifBlank { snap.youthModePin })
            true
        } else {
            if (pinAttempt == snap.youthModePin) {
                prefs.saveYouthMode(false, snap.youthModePin)
                true
            } else false
        }
    }

    fun submitReport(targetName: String, reason: String) {
        val entry = "$targetName: $reason"
        _reportsLog.value = (listOf(entry) + _reportsLog.value).take(20)
        pushMomentNotification("Safety Center", "Report logged against $targetName ($reason)")
    }

    fun submitFeedback(category: String, details: String) {
        _reportsLog.value = (listOf("Feedback [$category]: $details") + _reportsLog.value).take(20)
    }

    suspend fun exchangeDiamondsToCoins(diamondsToConvert: Long): Long {
        if (diamondsToConvert < 100L) return 0L
        val snap = prefs.prefsFlow.first()
        if (snap.diamonds < diamondsToConvert) return 0L
        val coinsEarned = (diamondsToConvert * 70L) / 100L
        prefs.updateBalance(snap.coins + coinsEarned, snap.diamonds - diamondsToConvert)
        dao.insertTransactions(listOf(WalletTransactionEntity("tx_${UUID.randomUUID().toString().take(8)}", "Exchanged $diamondsToConvert Diamonds -> $coinsEarned Coins", coinsEarned, true, "Just now", System.currentTimeMillis())))
        return coinsEarned
    }

    suspend fun withdrawDiamonds(diamondsToWithdraw: Long, payoutTarget: String): Boolean {
        if (diamondsToWithdraw < 500L || payoutTarget.isBlank()) return false
        val snap = prefs.prefsFlow.first()
        if (snap.diamonds < diamondsToWithdraw) return false
        prefs.updateBalance(snap.coins, snap.diamonds - diamondsToWithdraw)
        dao.insertTransactions(listOf(WalletTransactionEntity("tx_${UUID.randomUUID().toString().take(8)}", "Creator Withdrawal ($diamondsToWithdraw 💎 -> $payoutTarget)", diamondsToWithdraw, false, "Pending • Just now", System.currentTimeMillis())))
        return true
    }

    suspend fun claimReferralCode(code: String): String {
        val clean = code.trim().uppercase()
        if (clean.length < 5) return "INVALID"
        val snap = prefs.prefsFlow.first()
        if (!snap.claimedReferralCode.isNullOrBlank()) return "ALREADY_CLAIMED"
        if (clean == "LIGO-${userProfile.value.ligoNumber}") return "SELF_CODE"
        prefs.saveClaimedReferral(clean)
        prefs.updateBalance(snap.coins + 200L, snap.diamonds, addVipExp = 50)
        dao.insertTransactions(listOf(WalletTransactionEntity("tx_${UUID.randomUUID().toString().take(8)}", "Referral Bonus ($clean)", 200L, true, "Just now", System.currentTimeMillis())))
        return "OK"
    }

    suspend fun createRoom(
        title: String,
        topic: String,
        category: RoomCategory,
        themeStyle: RoomThemeStyle,
        isVideo: Boolean,
        pinCode: String?
    ): LiveRoom {
        val me = userProfile.value
        val resolvedTheme = when (me.equippedThemeId) {
            "theme_ktv" -> RoomThemeStyle.KTV_NEON
            "theme_royal" -> RoomThemeStyle.ROYAL_BIRTHDAY
            else -> themeStyle
        }
        val id = "room_${UUID.randomUUID().toString().take(6)}"
        val entity = LiveRoomEntity(
            id = id,
            title = title.ifBlank { "${me.nickname}'s Party Stage" },
            topic = topic.ifBlank { "Welcome to ${me.nickname}'s room!" },
            hostId = me.id,
            hostName = me.nickname,
            hostLevel = me.level,
            hostVipTier = me.vipTier,
            categoryName = category.name,
            themeStyleName = resolvedTheme.name,
            onlineCount = 12,
            isVideoRoom = isVideo,
            pinCode = pinCode?.takeIf { it.isNotBlank() },
            isFollowedHost = false,
            isPkActive = false,
            pkLeftScore = 0,
            pkRightScore = 0,
            luckyBagCoinsRemaining = 0,
            isCreatedByUser = true,
            createdAt = System.currentTimeMillis()
        )
        dao.upsertRoom(entity)
        val room = entity.toModel()
        enterRoom(room)
        return room
    }

    fun enterRoom(room: LiveRoom): Boolean {
        if (userProfile.value.youthModeEnabled && room.category == RoomCategory.DATING) {
            return false
        }
        incrementTask("t_room")
        incrementMedal("med_1", 1)
        _watchHistory.value = (listOf(room) + _watchHistory.value.filterNot { it.id == room.id }).take(15)
        val existing = _activeRoomSession.value
        if (existing != null && existing.room.id == room.id) {
            _activeRoomSession.value = existing.copy(isMinimized = false)
            return true
        }
        val me = userProfile.value
        val sampleGuests = listOf("Layla ✨" to 34, "Ziyad Beat" to 29, "Noor Velvet" to 27, "Omar King" to 24)
        val seats = (0..8).map { idx ->
            when {
                idx == 0 -> MicSeat(0, room.hostId, room.hostName, room.hostLevel, room.hostVipTier, isMuted = false, isSpeaking = true, charmValue = 1240, frameId = if (room.hostId == me.id) me.equippedFrameId else "frame_royal")
                idx in 1..3 && !room.isCreatedByUser -> {
                    val guest = sampleGuests[idx]
                    MicSeat(idx, "guest_$idx", guest.first, guest.second, 3 - (idx % 2), isMuted = idx == 3, isSpeaking = idx == 1, charmValue = 420 - idx * 80)
                }
                idx == 8 -> MicSeat(8, isLocked = true)
                else -> MicSeat(idx)
            }
        }
        val carItem = LigoSeedData.storeCatalog.firstOrNull { it.id == me.equippedCarId }
        val carBanner = carItem?.let { "${it.badgeEmoji} ${me.nickname} entered riding ${it.name}!" }
            ?: if (me.vipTier >= 1) "👑 ${me.nickname} (VIP${me.vipTier}) entered the stage!" else null
        val entranceEffect = carItem?.let {
            EntranceEffectEvent(
                id = System.currentTimeMillis(),
                userName = me.nickname,
                vipTier = me.vipTier,
                carId = it.id,
                carName = it.name,
                carEmoji = it.badgeEmoji,
                drawableResName = it.drawableResName
            )
        }
        val welcomeMsgs = listOf(
            RoomChatMessage("sys_1", "System", 0, 0, "Welcome to ${room.title}. Respectful voice chat guidelines apply.", isSystem = true),
            RoomChatMessage("sys_2", room.hostName, room.hostLevel, room.hostVipTier, room.topic),
            RoomChatMessage("sys_join", "System", 0, 0, carBanner ?: "${me.nickname} joined the room", isSystem = true)
        )
        _activeRoomSession.value = ActiveRoomSession(
            room = room,
            micSeats = seats,
            chatMessages = welcomeMsgs,
            audience = LigoSeedData.initialAudience,
            micQueue = LigoSeedData.initialMicQueue,
            wishGift = WishGiftGoal("g_crown", "Crystal Crown", "👑", 3, 10),
            honorThrone = HonorThroneState("Karim Duke", 5, 4200, "Golden Stage Throne"),
            entranceCarBanner = carBanner,
            activeEntranceEffect = entranceEffect
        )
        startRoomTicker()
        return true
    }

    fun dismissCarBanner() {
        _activeRoomSession.value = _activeRoomSession.value?.copy(entranceCarBanner = null, activeEntranceEffect = null)
    }

    fun dismissEntranceEffect() {
        _activeRoomSession.value = _activeRoomSession.value?.copy(activeEntranceEffect = null)
    }

    fun replayEquippedEntrance() {
        val session = _activeRoomSession.value ?: return
        val me = userProfile.value
        val carItem = LigoSeedData.storeCatalog.firstOrNull { it.id == me.equippedCarId }
            ?: LigoSeedData.storeCatalog.first { it.id == "car_phantom" }
        val banner = "${carItem.badgeEmoji} ${me.nickname} entered riding ${carItem.name}!"
        _activeRoomSession.value = session.copy(
            entranceCarBanner = banner,
            activeEntranceEffect = EntranceEffectEvent(
                id = System.currentTimeMillis(),
                userName = me.nickname,
                vipTier = me.vipTier,
                carId = carItem.id,
                carName = carItem.name,
                carEmoji = carItem.badgeEmoji,
                drawableResName = carItem.drawableResName
            )
        )
    }

    private fun startRoomTicker() {
        roomTickerJob?.cancel()
        roomTickerJob = scope.launch {
            while (true) {
                delay(1000L)
                val session = _activeRoomSession.value ?: break
                var nextSession = session

                if (session.isMusicPlaying) {
                    nextSession = nextSession.copy(musicElapsedSec = (session.musicElapsedSec + 1) % 210)
                }
                if (session.selectedMovieId != null && session.isWatchPartyPlaying) {
                    nextSession = nextSession.copy(watchPartyElapsedSec = session.watchPartyElapsedSec + 1)
                }
                if (session.room.isPkActive) {
                    val leftSecs = session.pkRemainingSec - 1
                    val rivalBump = if (leftSecs % 6 == 0) Random.nextInt(15, 75) else 0
                    val updatedRoom = session.room.copy(pkRightScore = session.room.pkRightScore + rivalBump)
                    if (leftSecs <= 0) {
                        val won = updatedRoom.pkLeftScore >= updatedRoom.pkRightScore
                        val msg = if (won) {
                            "PK Victory! Red Stage defeated ${session.pkOpponentName} (${updatedRoom.pkLeftScore} vs ${updatedRoom.pkRightScore})! +80 💎 Host Bonus"
                        } else {
                            "PK Round Ended: ${session.pkOpponentName} won (${updatedRoom.pkRightScore} vs ${updatedRoom.pkLeftScore})."
                        }
                        if (won) {
                            val snap = prefs.prefsFlow.first()
                            prefs.updateBalance(snap.coins, snap.diamonds + 80L, addVipExp = 35)
                            incrementMedal("med_5", 1)
                        }
                        val finishedRoom = updatedRoom.copy(isPkActive = false, pkLeftScore = 0, pkRightScore = 0)
                        nextSession = nextSession.copy(
                            room = finishedRoom,
                            pkRemainingSec = 120,
                            chatMessages = (nextSession.chatMessages + RoomChatMessage("pk_end_${System.currentTimeMillis()}", "System", 0, 0, msg, isGiftNotice = true)).takeLast(60)
                        )
                    } else {
                        nextSession = nextSession.copy(room = updatedRoom, pkRemainingSec = leftSecs)
                    }
                }
                if (nextSession !== session) {
                    _activeRoomSession.value = nextSession
                }
            }
        }
    }

    private fun stopRoomLoopAndAudio() {
        roomTickerJob?.cancel()
        roomTickerJob = null
        audioEngine.stopMusic()
    }

    fun minimizeRoom() {
        _activeRoomSession.value = _activeRoomSession.value?.copy(isMinimized = true)
    }

    fun leaveRoom() {
        stopRoomLoopAndAudio()
        val session = _activeRoomSession.value
        if (session != null) {
            val secs = ((System.currentTimeMillis() - session.enteredAtMs) / 1000L).coerceAtLeast(1L)
            val mins = secs / 60L
            val rem = secs % 60L
            _lastRoomSummary.value = RoomSessionSummary(
                roomTitle = session.room.title,
                hostName = session.room.hostName,
                durationLabel = "${mins}m ${rem}s",
                giftsValueCoins = session.giftsSentCoins,
                messagesSent = session.messagesSentCount,
                peakOnline = session.room.onlineCount
            )
        }
        _activeRoomSession.value = null
    }

    fun dismissRoomSummary() {
        _lastRoomSummary.value = null
    }

    fun toggleFollowRoomHost() {
        val session = _activeRoomSession.value ?: return
        val updated = session.room.copy(isFollowedHost = !session.room.isFollowedHost)
        _activeRoomSession.value = session.copy(room = updated)
        scope.launch { dao.upsertRoom(updated.toEntity()) }
    }

    fun updateRoomSettings(title: String, topic: String, themeStyle: RoomThemeStyle, pkActive: Boolean, newPin: String?, lockAllEmpty: Boolean) {
        val session = _activeRoomSession.value ?: return
        val updatedSeats = if (lockAllEmpty) {
            session.micSeats.map { if (it.userId == null && it.seatIndex > 0) it.copy(isLocked = true) else it }
        } else session.micSeats
        val updatedRoom = session.room.copy(
            title = title.ifBlank { session.room.title },
            topic = topic.ifBlank { session.room.topic },
            themeStyle = themeStyle,
            pinCode = newPin?.takeIf { it.length == 4 },
            isPkActive = pkActive,
            pkLeftScore = if (pkActive && !session.room.isPkActive) 100 else session.room.pkLeftScore,
            pkRightScore = if (pkActive && !session.room.isPkActive) 100 else session.room.pkRightScore
        )
        _activeRoomSession.value = session.copy(
            room = updatedRoom,
            micSeats = updatedSeats,
            pkRemainingSec = if (pkActive && !session.room.isPkActive) 120 else session.pkRemainingSec
        )
        scope.launch { dao.upsertRoom(updatedRoom.toEntity()) }
    }

    fun toggleMicSeat(seatIndex: Int) {
        val session = _activeRoomSession.value ?: return
        val me = userProfile.value
        val currentSeat = session.micSeats.firstOrNull { it.seatIndex == seatIndex } ?: return
        if (currentSeat.isLocked) return

        val updatedSeats = session.micSeats.map { seat ->
            when {
                seat.seatIndex == seatIndex && seat.userId == me.id -> MicSeat(seatIndex = seat.seatIndex)
                seat.seatIndex == seatIndex && seat.userId == null -> MicSeat(
                    seatIndex = seat.seatIndex,
                    userId = me.id,
                    userName = me.nickname,
                    level = me.level,
                    vipTier = me.vipTier,
                    isMuted = session.isSelfMuted,
                    isSpeaking = !session.isSelfMuted,
                    frameId = me.equippedFrameId
                )
                seat.userId == me.id -> MicSeat(seatIndex = seat.seatIndex)
                else -> seat
            }
        }
        _activeRoomSession.value = session.copy(micSeats = updatedSeats)
    }

    fun toggleOtherSeatMute(seatIndex: Int) {
        val session = _activeRoomSession.value ?: return
        val updated = session.micSeats.map { seat ->
            if (seat.seatIndex == seatIndex && seat.userId != null) {
                val muted = !seat.isMuted
                seat.copy(isMuted = muted, isSpeaking = !muted)
            } else seat
        }
        _activeRoomSession.value = session.copy(micSeats = updated)
    }

    fun kickUserFromSeat(seatIndex: Int) {
        val session = _activeRoomSession.value ?: return
        val target = session.micSeats.firstOrNull { it.seatIndex == seatIndex } ?: return
        if (target.userId == null || seatIndex == 0) return
        val updated = session.micSeats.map { if (it.seatIndex == seatIndex) MicSeat(seatIndex = seatIndex) else it }
        val msg = RoomChatMessage("kick_${UUID.randomUUID().toString().take(5)}", "System", 0, 0, "${target.userName} stepped down from Mic #${seatIndex + 1}", isSystem = true)
        _activeRoomSession.value = session.copy(micSeats = updated, chatMessages = (session.chatMessages + msg).takeLast(60))
    }

    fun inviteAudienceToMic(member: RoomAudienceMember): Boolean {
        val session = _activeRoomSession.value ?: return false
        if (member.isBlacklisted) return false
        if (session.micSeats.any { it.userId == member.id }) return false
        val freeSeat = session.micSeats.firstOrNull { it.userId == null && !it.isLocked } ?: return false
        val updatedSeats = session.micSeats.map {
            if (it.seatIndex == freeSeat.seatIndex) {
                MicSeat(freeSeat.seatIndex, member.id, member.name, member.level, member.vipTier, isMuted = false, isSpeaking = true, charmValue = member.contributionCoins / 10)
            } else it
        }
        val updatedQueue = session.micQueue.filterNot { it.userId == member.id }
        val sys = RoomChatMessage("inv_${UUID.randomUUID().toString().take(5)}", "System", 0, 0, "${member.name} stepped onto Mic #${freeSeat.seatIndex + 1}", isSystem = true)
        _activeRoomSession.value = session.copy(
            micSeats = updatedSeats,
            micQueue = updatedQueue,
            chatMessages = (session.chatMessages + sys).takeLast(60)
        )
        return true
    }

    fun requestMicQueue() {
        val session = _activeRoomSession.value ?: return
        val me = userProfile.value
        if (session.micQueue.any { it.userId == me.id }) return
        val req = MicQueueRequest(me.id, me.nickname, me.level, me.vipTier, "Just now")
        _activeRoomSession.value = session.copy(micQueue = listOf(req) + session.micQueue)
    }

    fun cancelMicQueue(userId: String) {
        val session = _activeRoomSession.value ?: return
        _activeRoomSession.value = session.copy(micQueue = session.micQueue.filterNot { it.userId == userId })
    }

    fun approveMicQueue(userId: String) {
        val session = _activeRoomSession.value ?: return
        val req = session.micQueue.firstOrNull { it.userId == userId } ?: return
        inviteAudienceToMic(RoomAudienceMember(req.userId, req.userName, req.level, req.vipTier, 200))
    }

    fun toggleAudienceManager(memberId: String) {
        val session = _activeRoomSession.value ?: return
        _activeRoomSession.value = session.copy(
            audience = session.audience.map { if (it.id == memberId) it.copy(isManager = !it.isManager) else it }
        )
    }

    fun toggleAudienceBlacklist(memberId: String) {
        val session = _activeRoomSession.value ?: return
        val target = session.audience.firstOrNull { it.id == memberId } ?: return
        val nowBanned = !target.isBlacklisted
        val updatedAudience = session.audience.map { if (it.id == memberId) it.copy(isBlacklisted = nowBanned) else it }
        val updatedSeats = if (nowBanned) {
            session.micSeats.map { if (it.userId == memberId || it.userName == target.name) MicSeat(seatIndex = it.seatIndex) else it }
        } else session.micSeats
        val updatedQueue = if (nowBanned) session.micQueue.filterNot { it.userId == memberId } else session.micQueue
        val sys = RoomChatMessage("bl_${UUID.randomUUID().toString().take(5)}", "System", 0, 0, if (nowBanned) "${target.name} was blacklisted and removed from stage." else "${target.name} was unbanned.", isSystem = true)
        _activeRoomSession.value = session.copy(
            audience = updatedAudience,
            micSeats = updatedSeats,
            micQueue = updatedQueue,
            chatMessages = (session.chatMessages + sys).takeLast(60)
        )
    }

    fun updateWishGiftGoal(gift: GiftItem, targetCount: Int) {
        val session = _activeRoomSession.value ?: return
        _activeRoomSession.value = session.copy(
            wishGift = WishGiftGoal(gift.id, gift.name, gift.emojiSymbol, 0, targetCount.coerceIn(1, 99), false)
        )
    }

    suspend fun claimHonorThrone(): Boolean {
        val session = _activeRoomSession.value ?: return false
        val me = userProfile.value
        val snapshot = prefs.prefsFlow.first()
        if (snapshot.coins < 500) return false
        prefs.updateBalance(snapshot.coins - 500, snapshot.diamonds, addVipExp = 80)
        val throne = session.honorThrone.copy(holderName = me.nickname, holderVipTier = me.vipTier, blessingPoints = session.honorThrone.blessingPoints + 500)
        val msg = RoomChatMessage("th_${UUID.randomUUID().toString().take(5)}", "System", 0, 0, "${me.nickname} ascended the Golden Honor Throne!", isGiftNotice = true)
        val banner = GiftBannerEvent(
            id = System.currentTimeMillis(),
            senderName = me.nickname,
            receiverName = "Stage Throne",
            giftName = throne.throneTitle,
            giftEmoji = "👑",
            comboCount = 1,
            totalCoins = 500,
            isFullServer = true,
            svgaResourceId = "room_throne_glory_seat",
            effectStyle = "THRONE",
            isFullStage = true
        )
        _activeRoomSession.value = session.copy(honorThrone = throne, latestGiftBanner = banner, chatMessages = (session.chatMessages + msg).takeLast(60))
        return true
    }

    fun toggleSeatLock(seatIndex: Int) {
        val session = _activeRoomSession.value ?: return
        if (seatIndex == 0) return
        val updated = session.micSeats.map {
            if (it.seatIndex == seatIndex && it.userId == null) it.copy(isLocked = !it.isLocked) else it
        }
        _activeRoomSession.value = session.copy(micSeats = updated)
    }

    fun toggleSelfMute(allowSpeak: Boolean) {
        val session = _activeRoomSession.value ?: return
        val me = userProfile.value
        val newMuted = if (allowSpeak) !session.isSelfMuted else true
        val updatedSeats = session.micSeats.map {
            if (it.userId == me.id) it.copy(isMuted = newMuted, isSpeaking = !newMuted) else it
        }
        _activeRoomSession.value = session.copy(isSelfMuted = newMuted, micSeats = updatedSeats)
    }

    fun sendRoomChat(text: String, emojiAsset: String? = null) {
        val session = _activeRoomSession.value ?: return
        if (text.isBlank() && emojiAsset == null) return
        val me = userProfile.value
        val msg = RoomChatMessage("rc_${UUID.randomUUID().toString().take(6)}", me.nickname, me.level, me.vipTier, text.trim(), emojiAsset, bubbleId = me.equippedBubbleId)
        _activeRoomSession.value = session.copy(
            chatMessages = (session.chatMessages + msg).takeLast(60),
            messagesSentCount = session.messagesSentCount + 1
        )
        incrementTask("t_chat")
    }

    suspend fun sendRoomGift(gift: GiftItem, comboCount: Int, recipientName: String, fromBackpackOnly: Boolean = false): String {
        val session = _activeRoomSession.value ?: return "NO_ROOM"
        val me = userProfile.value
        val currentSnapshot = prefs.prefsFlow.first()
        val currentGift = _gifts.value.firstOrNull { it.id == gift.id } ?: gift

        val backpackUsed = if (fromBackpackOnly || currentGift.quantityOwned > 0) {
            minOf(currentGift.quantityOwned, comboCount)
        } else 0
        val paidCount = (comboCount - backpackUsed).coerceAtLeast(0)
        val totalCost = (currentGift.priceCoins * paidCount).toLong()

        if (currentSnapshot.youthModeEnabled && totalCost > 200L) return "YOUTH_LIMIT"
        if (currentSnapshot.coins < totalCost) return "INSUFFICIENT_COINS"

        // Deduct backpack stock if used
        if (backpackUsed > 0) {
            _gifts.value = _gifts.value.map {
                if (it.id == currentGift.id) it.copy(quantityOwned = (it.quantityOwned - backpackUsed).coerceAtLeast(0)) else it
            }
            persistGiftStock()
        }

        // Convert 25% of value to host/creator diamonds when gifted
        val giftTotalValue = (currentGift.priceCoins * comboCount).toLong()
        val diamondBonus = if (recipientName == me.nickname || session.room.hostId == me.id) (giftTotalValue / 4L).coerceAtLeast(1L) else 0L
        prefs.updateBalance(currentSnapshot.coins - totalCost, currentSnapshot.diamonds + diamondBonus, addVipExp = (giftTotalValue / 10L).toInt().coerceAtLeast(1))

        if (totalCost > 0) {
            dao.insertTransactions(listOf(WalletTransactionEntity("tx_${UUID.randomUUID().toString().take(8)}", "Gift ${currentGift.name} x$comboCount to $recipientName" + if (backpackUsed > 0) " ($backpackUsed free)" else "", totalCost, false, "Just now", System.currentTimeMillis())))
        } else {
            dao.insertTransactions(listOf(WalletTransactionEntity("tx_${UUID.randomUUID().toString().take(8)}", "Used Backpack ${currentGift.name} x$backpackUsed -> $recipientName", 0L, true, "Just now", System.currentTimeMillis())))
        }

        val updatedSeats = session.micSeats.map { seat ->
            if (seat.userName == recipientName) seat.copy(charmValue = seat.charmValue + giftTotalValue.toInt()) else seat
        }
        val updatedRoom = if (session.room.isPkActive) session.room.copy(pkLeftScore = session.room.pkLeftScore + giftTotalValue.toInt()) else session.room
        var updatedWish = if (currentGift.id == session.wishGift.giftId) {
            session.wishGift.copy(currentCount = (session.wishGift.currentCount + comboCount).coerceAtMost(session.wishGift.targetCount))
        } else session.wishGift

        val extraChats = mutableListOf(
            RoomChatMessage("gift_${UUID.randomUUID().toString().take(6)}", me.nickname, me.level, me.vipTier, "sent ${currentGift.emojiSymbol} ${currentGift.name} x$comboCount to $recipientName", isGiftNotice = true)
        )
        if (!updatedWish.rewardClaimed && updatedWish.currentCount >= updatedWish.targetCount) {
            updatedWish = updatedWish.copy(rewardClaimed = true)
            val snap2 = prefs.prefsFlow.first()
            prefs.updateBalance(snap2.coins, snap2.diamonds + 150L, addVipExp = 100)
            extraChats.add(RoomChatMessage("wish_done_${System.currentTimeMillis()}", "System", 0, 0, "🎉 Room Wish Goal (${updatedWish.giftName} x${updatedWish.targetCount}) completed! +150 💎 Reward!", isGiftNotice = true))
        }

        val banner = GiftBannerEvent(
            id = System.currentTimeMillis(),
            senderName = me.nickname,
            receiverName = recipientName,
            giftName = currentGift.name,
            giftEmoji = currentGift.emojiSymbol,
            comboCount = comboCount,
            totalCoins = giftTotalValue.toInt(),
            isFullServer = giftTotalValue >= 500,
            drawableResName = currentGift.drawableResName,
            svgaResourceId = currentGift.svgaResourceId,
            effectStyle = currentGift.effectStyle,
            isFullStage = currentGift.isFullStage || comboCount >= 10
        )
        if (giftTotalValue >= 500) {
            _broadcasts.value = listOf(BroadcastItem("bc_${UUID.randomUUID().toString().take(5)}", me.nickname, me.vipTier, "Big Gift", "Sent ${currentGift.name} x$comboCount to $recipientName in ${session.room.title}", "Just now")) + _broadcasts.value
        }

        _activeRoomSession.value = session.copy(
            room = updatedRoom,
            micSeats = updatedSeats,
            wishGift = updatedWish,
            chatMessages = (session.chatMessages + extraChats).takeLast(60),
            latestGiftBanner = banner,
            giftsSentCoins = session.giftsSentCoins + giftTotalValue.toInt()
        )
        incrementTask("t_gift")
        incrementMedal("med_2", giftTotalValue.toInt())
        return if (backpackUsed > 0 && paidCount == 0) "SENT_FROM_BACKPACK" else "SENT_OK"
    }

    suspend fun sendCelebrityGiftInRoom(card: CelebrityGiftCard, recipientName: String): Boolean {
        val session = _activeRoomSession.value ?: return false
        val me = userProfile.value
        val snap = prefs.prefsFlow.first()
        if (snap.coins < card.priceCoins) return false
        prefs.updateBalance(snap.coins - card.priceCoins, snap.diamonds, addVipExp = 60)
        dao.insertTransactions(listOf(WalletTransactionEntity("tx_${UUID.randomUUID().toString().take(8)}", "Celebrity Gift: ${card.title} -> $recipientName", card.priceCoins.toLong(), false, "Just now", System.currentTimeMillis())))
        val notice = RoomChatMessage("cg_${UUID.randomUUID().toString().take(5)}", me.nickname, me.level, me.vipTier, "dedicated Celebrity Card ${card.styleEmoji} \"${card.title}\" to $recipientName: ${card.dedication}", isGiftNotice = true)
        val banner = GiftBannerEvent(
            id = System.currentTimeMillis(),
            senderName = me.nickname,
            receiverName = recipientName,
            giftName = card.title,
            giftEmoji = card.styleEmoji,
            comboCount = 1,
            totalCoins = card.priceCoins,
            isFullServer = true,
            svgaResourceId = "lucky_blessing_gift_tips_2",
            effectStyle = "CELEBRITY",
            isFullStage = true
        )
        _activeRoomSession.value = session.copy(
            chatMessages = (session.chatMessages + notice).takeLast(60),
            latestGiftBanner = banner,
            giftsSentCoins = session.giftsSentCoins + card.priceCoins
        )
        return true
    }

    fun dismissGiftBanner() {
        _activeRoomSession.value = _activeRoomSession.value?.copy(latestGiftBanner = null)
    }

    fun toggleMusicPlayback() {
        val session = _activeRoomSession.value ?: return
        val nextPlaying = !session.isMusicPlaying
        val track = LigoSeedData.musicPlaylist.getOrElse(session.currentMusicIndex) { LigoSeedData.musicPlaylist.first() }
        if (nextPlaying) audioEngine.startMusicLoop(track.baseFreqHz) else audioEngine.stopMusic()
        _activeRoomSession.value = session.copy(isMusicPlaying = nextPlaying)
    }

    fun selectMusicTrack(index: Int) {
        val session = _activeRoomSession.value ?: return
        val track = LigoSeedData.musicPlaylist.getOrElse(index) { LigoSeedData.musicPlaylist.first() }
        audioEngine.startMusicLoop(track.baseFreqHz)
        _activeRoomSession.value = session.copy(currentMusicIndex = index, isMusicPlaying = true, musicElapsedSec = 0)
    }

    fun selectWatchPartyMovie(movieId: String?) {
        val session = _activeRoomSession.value ?: return
        if (movieId == null) {
            _activeRoomSession.value = session.copy(selectedMovieId = null, watchPartyElapsedSec = 0)
            return
        }
        val movie = LigoSeedData.watchPartyMovies.firstOrNull { it.id == movieId } ?: return
        val msg = RoomChatMessage("mv_${UUID.randomUUID().toString().take(5)}", "System", 0, 0, "Watch Party started: ${movie.title}", isSystem = true)
        _activeRoomSession.value = session.copy(selectedMovieId = movieId, isWatchPartyPlaying = true, watchPartyElapsedSec = 0, chatMessages = (session.chatMessages + msg).takeLast(60))
    }

    fun toggleWatchPartyPlayback() {
        val session = _activeRoomSession.value ?: return
        _activeRoomSession.value = session.copy(isWatchPartyPlaying = !session.isWatchPartyPlaying)
    }

    suspend fun playRoomMiniGame(gameType: String, costCoins: Int, explicitWon: Boolean? = null, explicitReward: Int? = null): String {
        val snapshot = prefs.prefsFlow.first()
        if (snapshot.coins < costCoins) return "INSUFFICIENT_COINS"
        val (label, rewardCoins, outcome) = when (gameType) {
            "PLANT_BEAN" -> {
                val stage = _beanGrowthStage.value
                val nextStage = if (stage >= 4) 1 else stage + 1
                _beanGrowthStage.value = nextStage
                val r = if (stage == 4) 240 else listOf(20, 50, 95).random()
                val text = if (stage == 4) "Golden Pod Harvest!" else "Stage $nextStage Watered"
                Triple("Plant Bean", r, text)
            }
            "BLIND_BOX" -> {
                val roll = Random.nextInt(100)
                val r = when {
                    roll < 15 -> 500
                    roll < 40 -> 260
                    else -> listOf(40, 80, 100).random()
                }
                Triple("Star Blind Box", r, if (r >= 260) "Mythic Box Drop" else "Classic Box Drop")
            }
            "CRYSTAL" -> {
                val r = explicitReward ?: listOf(110, 160, 260).random()
                Triple("Crystal Arena", r, "Crystal Streak")
            }
            "BOMB" -> {
                val r = explicitReward ?: 0
                Triple("Crystal Arena", r, if (r == 0) "Hit Hidden Bomb!" else "Safe Tile")
            }
            else -> {
                val won = explicitWon ?: true
                val r = if (won) 180 else 20
                incrementMedal("med_3", 1)
                Triple("Sud Ludo", r, if (won) "Reached Goal — 1st Place!" else "Board Advance")
            }
        }
        val newBalance = snapshot.coins - costCoins + rewardCoins
        prefs.updateBalance(newBalance, snapshot.diamonds, addVipExp = 15)
        dao.insertTransactions(listOf(WalletTransactionEntity("tx_${UUID.randomUUID().toString().take(8)}", "$label ($outcome)", rewardCoins.toLong(), rewardCoins >= costCoins, "Just now", System.currentTimeMillis())))
        _gameRecords.value = (listOf(GameRecord("gr_${UUID.randomUUID().toString().take(5)}", label, costCoins, rewardCoins, outcome, "Just now")) + _gameRecords.value).take(20)
        val resultMsg = if (rewardCoins > 0) "$label ($outcome): +$rewardCoins coins!" else "$label ($outcome): 0 coins"
        val session = _activeRoomSession.value
        if (session != null) {
            val chat = RoomChatMessage("gm_${UUID.randomUUID().toString().take(6)}", "System", 0, 0, "${snapshot.nickname}: $resultMsg", isSystem = true)
            _activeRoomSession.value = session.copy(chatMessages = (session.chatMessages + chat).takeLast(60), lastGameResult = resultMsg)
        }
        return resultMsg
    }

    suspend fun dropOrClaimLuckyBag(isDrop: Boolean): String {
        val session = _activeRoomSession.value ?: return ""
        val snapshot = prefs.prefsFlow.first()
        return if (isDrop) {
            if (snapshot.coins < 100) return "INSUFFICIENT_COINS"
            prefs.updateBalance(snapshot.coins - 100, snapshot.diamonds, addVipExp = 20)
            val updatedRoom = session.room.copy(luckyBagCoinsRemaining = session.room.luckyBagCoinsRemaining + 100)
            val notice = RoomChatMessage("bag_${UUID.randomUUID().toString().take(6)}", "System", 0, 0, "${snapshot.nickname} dropped a 100-coin Lucky Bag!", isGiftNotice = true)
            _activeRoomSession.value = session.copy(room = updatedRoom, chatMessages = (session.chatMessages + notice).takeLast(60))
            "Dropped 100-coin Lucky Bag!"
        } else {
            val available = session.room.luckyBagCoinsRemaining
            if (available <= 0) return "No Lucky Bag active right now."
            val claim = minOf(available, Random.nextInt(15, 65))
            prefs.updateBalance(snapshot.coins + claim, snapshot.diamonds)
            val updatedRoom = session.room.copy(luckyBagCoinsRemaining = available - claim)
            _activeRoomSession.value = session.copy(room = updatedRoom)
            "Claimed $claim Gold Coins from Lucky Bag!"
        }
    }

    suspend fun postBroadcast(category: String, message: String): Boolean {
        if (message.isBlank()) return false
        val snapshot = prefs.prefsFlow.first()
        if (snapshot.coins < 200) return false
        prefs.updateBalance(snapshot.coins - 200, snapshot.diamonds, addVipExp = 30)
        val item = BroadcastItem("bc_${UUID.randomUUID().toString().take(6)}", snapshot.nickname, userProfile.value.vipTier, category, message.trim(), "Just now")
        _broadcasts.value = listOf(item) + _broadcasts.value
        return true
    }

    fun toggleJoinEvent(eventId: String) {
        _events.value = _events.value.map {
            if (it.id == eventId) it.copy(isJoined = !it.isJoined, participantsCount = if (it.isJoined) it.participantsCount - 1 else it.participantsCount + 1) else it
        }
    }

    fun createEvent(title: String, schedule: String, reward: String, rules: String) {
        if (title.isBlank()) return
        val me = userProfile.value
        val ev = EventActivityItem("ev_${UUID.randomUUID().toString().take(5)}", title.trim(), me.nickname, schedule.ifBlank { "Tonight • 22:00" }, reward.ifBlank { "1,000 Coins" }, rules.ifBlank { "Open stage party." }, 1, true)
        _events.value = listOf(ev) + _events.value
    }

    suspend fun createCelebrityGift(title: String, dedication: String, emoji: String, musicTitle: String): Boolean {
        val snapshot = prefs.prefsFlow.first()
        if (snapshot.coins < 300) return false
        prefs.updateBalance(snapshot.coins - 300, snapshot.diamonds, addVipExp = 40)
        val card = CelebrityGiftCard("cg_${UUID.randomUUID().toString().take(5)}", title.ifBlank { "Custom Dedication" }, dedication.ifBlank { "Made with Ligo Studio" }, emoji, musicTitle, 300)
        _celebrityGifts.value = listOf(card) + _celebrityGifts.value
        return true
    }

    suspend fun openWelfareLetter(letterId: String): Long {
        val letter = _letters.value.firstOrNull { it.id == letterId } ?: return 0L
        if (letter.isOpened) return 0L
        val snapshot = prefs.prefsFlow.first()
        prefs.updateBalance(snapshot.coins + letter.rewardCoins, snapshot.diamonds)
        dao.insertTransactions(listOf(WalletTransactionEntity("tx_${UUID.randomUUID().toString().take(8)}", "Letter Bonus: ${letter.title}", letter.rewardCoins, true, "Just now", System.currentTimeMillis())))
        _letters.value = _letters.value.map { if (it.id == letterId) it.copy(isOpened = true) else it }
        return letter.rewardCoins
    }

    suspend fun giftStoreItemToFriend(item: StoreItem, friendName: String): Boolean {
        val snapshot = prefs.prefsFlow.first()
        if (snapshot.coins < item.priceCoins) return false
        prefs.updateBalance(snapshot.coins - item.priceCoins, snapshot.diamonds, addVipExp = 50)
        dao.insertTransactions(listOf(WalletTransactionEntity("tx_${UUID.randomUUID().toString().take(8)}", "Gave ${item.name} to $friendName", item.priceCoins.toLong(), false, "Just now", System.currentTimeMillis())))
        return true
    }

    suspend fun toggleLikePost(post: DynamicPost) {
        val nextLiked = !post.isLiked
        val updated = post.copy(isLiked = nextLiked, likesCount = if (post.isLiked) (post.likesCount - 1).coerceAtLeast(0) else post.likesCount + 1)
        dao.upsertPost(updated.toEntity())
        if (nextLiked) pushMomentNotification(userProfile.value.nickname, "liked ${post.authorName}'s moment ${post.topicTag}")
    }

    suspend fun createPost(content: String, topicTag: String, imageUri: String?, sketchPathsData: String?, visibility: PostVisibility, mentions: List<String>) {
        val me = userProfile.value
        val id = "post_${UUID.randomUUID().toString().take(6)}"
        val resolvedTag = if (topicTag.startsWith("#")) topicTag else "#${topicTag.ifBlank { "LigoMoments" }}"
        val entity = DynamicPostEntity(
            id = id,
            authorId = me.id,
            authorName = me.nickname,
            authorLevel = me.level,
            vipTier = me.vipTier,
            topicTag = resolvedTag,
            content = content.trim(),
            imageUri = imageUri,
            hasSketchBadge = !sketchPathsData.isNullOrBlank(),
            sketchPathsData = sketchPathsData,
            visibilityName = visibility.name,
            mentionsCsv = mentions.joinToString(","),
            likesCount = 0,
            isLiked = false,
            commentsCount = 0,
            timestampLabel = "Just now",
            isFollowedAuthor = true,
            createdAt = System.currentTimeMillis()
        )
        dao.upsertPost(entity)
        incrementTask("t_moment")
        if (mentions.isNotEmpty()) {
            pushMomentNotification(me.nickname, "mentioned ${mentions.joinToString(", ")} in $resolvedTag")
        }
    }

    suspend fun updatePostVisibility(post: DynamicPost, visibility: PostVisibility) {
        dao.upsertPost(post.copy(visibility = visibility).toEntity())
    }

    suspend fun deletePost(postId: String) {
        dao.deletePost(postId)
    }

    suspend fun addComment(post: DynamicPost, content: String) {
        if (content.isBlank()) return
        val me = userProfile.value
        dao.insertComments(listOf(PostCommentEntity("c_${UUID.randomUUID().toString().take(6)}", post.id, me.nickname, content.trim(), "Just now", System.currentTimeMillis())))
        dao.upsertPost(post.copy(commentsCount = post.commentsCount + 1).toEntity())
        pushMomentNotification(me.nickname, "commented on ${post.authorName}'s moment: ${content.trim().take(28)}")
    }

    fun toggleJoinClub(clubId: String) {
        _clubs.value = _clubs.value.map { if (it.id == clubId) it.copy(isJoined = !it.isJoined, memberCount = if (it.isJoined) it.memberCount - 1 else it.memberCount + 1) else it }
        incrementMedal("med_4", 1)
    }

    suspend fun checkInClub(clubId: String): Boolean {
        val club = _clubs.value.firstOrNull { it.id == clubId } ?: return false
        if (club.checkedInToday || !club.isJoined) return false
        val snap = prefs.prefsFlow.first()
        prefs.updateBalance(snap.coins + 50L, snap.diamonds, addVipExp = 20)
        _clubs.value = _clubs.value.map { if (it.id == clubId) it.copy(checkedInToday = true) else it }
        return true
    }

    fun createClub(name: String, tag: String, description: String) {
        if (name.isBlank()) return
        _clubs.value = listOf(ClubInfo("club_${UUID.randomUUID().toString().take(6)}", name.trim(), tag.ifBlank { "Social" }, description.ifBlank { "New Ligo community club." }, 1, 1, true, "Club created! Invite friends to join.")) + _clubs.value
        incrementMedal("med_4", 1)
    }

    fun toggleJoinFamily(familyId: String) {
        _families.value = _families.value.map { if (it.id == familyId) it.copy(isJoined = !it.isJoined, memberCount = if (it.isJoined) it.memberCount - 1 else it.memberCount + 1) else it }
    }

    suspend fun checkInFamily(familyId: String): Boolean {
        val fam = _families.value.firstOrNull { it.id == familyId } ?: return false
        if (fam.checkedInToday || !fam.isJoined) return false
        val snap = prefs.prefsFlow.first()
        prefs.updateBalance(snap.coins + 80L, snap.diamonds, addVipExp = 30)
        _families.value = _families.value.map { if (it.id == familyId) it.copy(checkedInToday = true, weeklyPoints = it.weeklyPoints + 120) else it }
        return true
    }

    fun createFamily(name: String, badge: String, motto: String) {
        if (name.isBlank()) return
        val me = userProfile.value
        _families.value = listOf(FamilyInfo("fam_${UUID.randomUUID().toString().take(6)}", name.trim(), badge.uppercase().take(3).ifBlank { "LGO" }, motto.ifBlank { "United on Ligo Live!" }, 1, 1, 100, true, me.nickname)) + _families.value
    }

    fun openOrCreateThreadForFriend(friend: FriendContact): ChatThread {
        val existing = _customThreads.value.firstOrNull { it.peerId == friend.id }
        if (existing != null) {
            markThreadRead(existing.threadId)
            return existing
        }
        val created = ChatThread("th_${friend.id}", friend.id, friend.name, friend.level, friend.vipTier, friend.statusText, "Now", 0, true, false)
        _customThreads.value = listOf(created) + _customThreads.value
        return created
    }

    fun openOrCreateAgentThread(agent: AgentSeller): ChatThread {
        val existing = _customThreads.value.firstOrNull { it.peerId == agent.id }
        if (existing != null) return existing
        val thread = ChatThread("th_${agent.id}", agent.id, agent.name, 50, 6, "${agent.verifiedBadge} • ${agent.rateLabel}", "Now", 0, true, true)
        _customThreads.value = listOf(thread) + _customThreads.value
        scope.launch {
            dao.insertDirectMessages(listOf(DirectMessageEntity("dm_${UUID.randomUUID().toString().take(8)}", thread.threadId, false, "Hello! This is ${agent.name} (${agent.region}). Tell us your Coin package request.", null, null, "Now", System.currentTimeMillis())))
        }
        return thread
    }

    fun markThreadRead(threadId: String) {
        _customThreads.value = _customThreads.value.map { if (it.threadId == threadId) it.copy(unreadCount = 0) else it }
    }

    suspend fun sendDirectMessage(threadId: String, text: String, emojiAsset: String? = null, giftLabel: String? = null) {
        if (text.isBlank() && emojiAsset == null && giftLabel == null) return
        dao.insertDirectMessages(listOf(DirectMessageEntity("dm_${UUID.randomUUID().toString().take(8)}", threadId, true, text.trim(), emojiAsset, giftLabel, "Just now", System.currentTimeMillis())))
    }

    suspend fun sendDirectGift(threadId: String, peerName: String, gift: GiftItem): Boolean {
        val currentGift = _gifts.value.firstOrNull { it.id == gift.id } ?: gift
        val snap = prefs.prefsFlow.first()
        val useBackpack = currentGift.quantityOwned > 0
        if (!useBackpack && snap.coins < currentGift.priceCoins) return false
        if (useBackpack) {
            _gifts.value = _gifts.value.map { if (it.id == currentGift.id) it.copy(quantityOwned = it.quantityOwned - 1) else it }
            persistGiftStock()
        } else {
            if (snap.youthModeEnabled && currentGift.priceCoins > 200) return false
            prefs.updateBalance(snap.coins - currentGift.priceCoins, snap.diamonds, addVipExp = 15)
            dao.insertTransactions(listOf(WalletTransactionEntity("tx_${UUID.randomUUID().toString().take(8)}", "DM Gift ${currentGift.name} -> $peerName", currentGift.priceCoins.toLong(), false, "Just now", System.currentTimeMillis())))
        }
        dao.insertDirectMessages(listOf(DirectMessageEntity("dm_${UUID.randomUUID().toString().take(8)}", threadId, true, "", null, "${currentGift.emojiSymbol} ${currentGift.name} x1", "Just now", System.currentTimeMillis())))
        incrementTask("t_gift")
        incrementMedal("med_2", currentGift.priceCoins)
        return true
    }

    fun toggleFollowFriend(friendId: String) {
        _friends.value = _friends.value.map { if (it.id == friendId) it.copy(isFollowing = !it.isFollowing) else it }
    }

    fun toggleBlockFriend(friendId: String) {
        _friends.value = _friends.value.map { if (it.id == friendId) it.copy(isBlocked = !it.isBlocked) else it }
    }

    suspend fun rechargeCoins(coinsToAdd: Long): Boolean {
        val snapshot = prefs.prefsFlow.first()
        if (snapshot.youthModeEnabled) return false
        prefs.updateBalance(snapshot.coins + coinsToAdd, snapshot.diamonds, addVipExp = (coinsToAdd / 20L).toInt())
        dao.insertTransactions(listOf(WalletTransactionEntity("tx_${UUID.randomUUID().toString().take(8)}", "Wallet Recharge (+$coinsToAdd Coins)", coinsToAdd, true, "Just now", System.currentTimeMillis())))
        return true
    }

    suspend fun buyOrEquipStoreItem(item: StoreItem): Boolean {
        val currentList = storeItems.value
        if (!item.isOwned) {
            val snapshot = prefs.prefsFlow.first()
            if (snapshot.coins < item.priceCoins) return false
            prefs.updateBalance(snapshot.coins - item.priceCoins, snapshot.diamonds, addVipExp = item.priceCoins / 10)
            dao.insertTransactions(listOf(WalletTransactionEntity("tx_${UUID.randomUUID().toString().take(8)}", "Purchased ${item.name}", item.priceCoins.toLong(), false, "Just now", System.currentTimeMillis())))
        }
        val updates = currentList.filter { it.category == item.category }.map { sameCat ->
            if (sameCat.id == item.id) StoreOwnershipEntity(sameCat.id, isOwned = true, isEquipped = !item.isEquipped || !item.isOwned)
            else StoreOwnershipEntity(sameCat.id, isOwned = sameCat.isOwned, isEquipped = false)
        }
        dao.insertStoreOwnership(updates)
        return true
    }

    fun toggleMedalDisplay(medalId: String) {
        _medals.value = _medals.value.map { if (it.id == medalId && it.isUnlocked) it.copy(isDisplayed = !it.isDisplayed) else it }
    }

    private fun LiveRoomEntity.toModel(): LiveRoom = LiveRoom(
        id, title, topic, hostId, hostName, hostLevel, hostVipTier,
        runCatching { RoomCategory.valueOf(categoryName) }.getOrDefault(RoomCategory.PARTY),
        runCatching { RoomThemeStyle.valueOf(themeStyleName) }.getOrDefault(RoomThemeStyle.PARTY_STAGE),
        onlineCount, isVideoRoom, pinCode, isFollowedHost, isPkActive, pkLeftScore, pkRightScore, luckyBagCoinsRemaining, isCreatedByUser
    )

    private fun LiveRoom.toEntity(): LiveRoomEntity = LiveRoomEntity(
        id, title, topic, hostId, hostName, hostLevel, hostVipTier, category.name, themeStyle.name,
        onlineCount, isVideoRoom, pinCode, isFollowedHost, isPkActive, pkLeftScore, pkRightScore, luckyBagCoinsRemaining, isCreatedByUser, System.currentTimeMillis()
    )

    private fun DynamicPostEntity.toModel(): DynamicPost = DynamicPost(
        id = id,
        authorId = authorId,
        authorName = authorName,
        authorLevel = authorLevel,
        vipTier = vipTier,
        topicTag = topicTag,
        content = content,
        imageUri = imageUri,
        hasSketchBadge = hasSketchBadge,
        sketchPathsData = sketchPathsData,
        visibility = runCatching { PostVisibility.valueOf(visibilityName) }.getOrDefault(PostVisibility.PUBLIC),
        mentionedNames = mentionsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
        likesCount = likesCount,
        isLiked = isLiked,
        commentsCount = commentsCount,
        timestampLabel = timestampLabel,
        isFollowedAuthor = isFollowedAuthor
    )

    private fun DynamicPost.toEntity(): DynamicPostEntity = DynamicPostEntity(
        id, authorId, authorName, authorLevel, vipTier, topicTag, content, imageUri, hasSketchBadge,
        sketchPathsData, visibility.name, mentionedNames.joinToString(","),
        likesCount, isLiked, commentsCount, timestampLabel, isFollowedAuthor, System.currentTimeMillis()
    )

    companion object {
        @Volatile
        private var INSTANCE: LigoRepository? = null

        fun create(context: Context): LigoRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: LigoRepository(
                    context = context.applicationContext,
                    dao = LigoDatabase.getInstance(context).ligoDao(),
                    prefs = PreferencesManager(context)
                ).also { INSTANCE = it }
            }
        }
    }
}
