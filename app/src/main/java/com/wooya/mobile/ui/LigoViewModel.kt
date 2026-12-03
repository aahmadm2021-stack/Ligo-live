package com.wooya.mobile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.wooya.mobile.data.ActiveRoomSession
import com.wooya.mobile.data.LigoRepository
import com.wooya.mobile.data.local.UserPrefsSnapshot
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
import com.wooya.mobile.data.model.EventActivityItem
import com.wooya.mobile.data.model.FamilyInfo
import com.wooya.mobile.data.model.FriendContact
import com.wooya.mobile.data.model.GameRecord
import com.wooya.mobile.data.model.GiftItem
import com.wooya.mobile.data.model.LetterWelfare
import com.wooya.mobile.data.model.LiveRoom
import com.wooya.mobile.data.model.MedalItem
import com.wooya.mobile.data.model.PostComment
import com.wooya.mobile.data.model.PostVisibility
import com.wooya.mobile.data.model.RankEntry
import com.wooya.mobile.data.model.RoomAudienceMember
import com.wooya.mobile.data.model.RoomCategory
import com.wooya.mobile.data.model.RoomSessionSummary
import com.wooya.mobile.data.model.RoomThemeStyle
import com.wooya.mobile.data.model.StoreItem
import com.wooya.mobile.data.model.UserProfile
import com.wooya.mobile.data.model.WalletTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LigoViewModel(private val repository: LigoRepository) : ViewModel() {

    val prefs: StateFlow<UserPrefsSnapshot> = repository.prefs.prefsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPrefsSnapshot())

    val userProfile: StateFlow<UserProfile> = repository.userProfile
    val allRooms: StateFlow<List<LiveRoom>> = repository.rooms
    val posts: StateFlow<List<DynamicPost>> = repository.posts
    val clubs: StateFlow<List<ClubInfo>> = repository.clubs
    val families: StateFlow<List<FamilyInfo>> = repository.families
    val chatThreads: StateFlow<List<ChatThread>> = repository.chatThreads
    val directMessages: StateFlow<List<DirectMessage>> = repository.directMessages
    val storeItems: StateFlow<List<StoreItem>> = repository.storeItems
    val transactions: StateFlow<List<WalletTransaction>> = repository.transactions
    val medals: StateFlow<List<MedalItem>> = repository.medals
    val dailyTasks: StateFlow<List<DailyTaskItem>> = repository.dailyTasks
    val friends: StateFlow<List<FriendContact>> = repository.friends
    val gifts: StateFlow<List<GiftItem>> = repository.gifts
    val broadcasts: StateFlow<List<BroadcastItem>> = repository.broadcasts
    val events: StateFlow<List<EventActivityItem>> = repository.events
    val celebrityGifts: StateFlow<List<CelebrityGiftCard>> = repository.celebrityGifts
    val letters: StateFlow<List<LetterWelfare>> = repository.letters
    val gameRecords: StateFlow<List<GameRecord>> = repository.gameRecords
    val watchHistory: StateFlow<List<LiveRoom>> = repository.watchHistory
    val lastRoomSummary: StateFlow<RoomSessionSummary?> = repository.lastRoomSummary
    val activeRoomSession: StateFlow<ActiveRoomSession?> = repository.activeRoomSession
    val beanGrowthStage: StateFlow<Int> = repository.beanGrowthStage
    val charmRankings: StateFlow<List<RankEntry>> = repository.charmRankings
    val wealthRankings: StateFlow<List<RankEntry>> = repository.wealthRankings
    val dynamicNotifications: StateFlow<List<DynamicNotification>> = repository.dynamicNotifications
    val reportsLog: StateFlow<List<String>> = repository.reportsLog

    val emojiAssets: List<EmojiAsset> = repository.emojiAssets
    val clientResources: List<ClientResourceEntry> = repository.clientResources
    val localResourceCount: Int = repository.localResourceCount

    private val _isRecordingVoiceBio = MutableStateFlow(false)
    val isRecordingVoiceBio: StateFlow<Boolean> = _isRecordingVoiceBio.asStateFlow()

    private val _isPlayingVoiceBio = MutableStateFlow(false)
    val isPlayingVoiceBio: StateFlow<Boolean> = _isPlayingVoiceBio.asStateFlow()

    private val _selectedCategory = MutableStateFlow(RoomCategory.ALL)
    val selectedCategory: StateFlow<RoomCategory> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filteredRooms: StateFlow<List<LiveRoom>> = combine(
        allRooms,
        _selectedCategory,
        _searchQuery
    ) { rooms, cat, query ->
        rooms.filter { room ->
            val matchCat = cat == RoomCategory.ALL || room.category == cat
            val q = query.trim().lowercase()
            val matchQuery = q.isEmpty() ||
                room.title.lowercase().contains(q) ||
                room.hostName.lowercase().contains(q) ||
                room.id.lowercase().contains(q)
            matchCat && matchQuery
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    fun setCategory(category: RoomCategory) { _selectedCategory.value = category }
    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun getResourceUrl(resourceId: String?): String? = repository.resourceUrl(resourceId)

    suspend fun verifyPasswordLogin(phoneOrId: String, password: String): Boolean =
        repository.verifyPasswordLogin(phoneOrId, password)

    suspend fun resetPassword(newPass: String) = repository.resetPassword(newPass)

    fun signIn(countryCode: String, phone: String, isNewUser: Boolean) {
        viewModelScope.launch { repository.signInWithVerifiedAuth(countryCode, phone, needsProfileCompletion = isNewUser) }
    }

    fun completeOnboarding(nickname: String, bio: String, avatarUri: String?, gender: String, birthday: String, interests: List<String>) {
        viewModelScope.launch {
            repository.completeOnboardingProfile(nickname.ifBlank { "Tariq Nova" }, bio, avatarUri, gender, birthday, interests)
        }
    }

    fun updateProfile(nickname: String, bio: String, avatarUri: String?) {
        viewModelScope.launch {
            repository.updateProfile(nickname.ifBlank { userProfile.value.nickname }, bio, avatarUri)
            _toastEvents.tryEmit("Profile saved")
        }
    }

    fun updateBoundPhone(phone: String) {
        viewModelScope.launch {
            repository.updateBoundPhone(phone)
            _toastEvents.tryEmit("Phone number updated")
        }
    }

    fun toggleVoiceBioRecording() {
        if (!_isRecordingVoiceBio.value) {
            val started = repository.audioEngine.startVoiceBioRecording()
            if (started) {
                _isRecordingVoiceBio.value = true
                _toastEvents.tryEmit("Recording Voice Bio… tap again to save")
            } else {
                _toastEvents.tryEmit("Microphone unavailable")
            }
        } else {
            _isRecordingVoiceBio.value = false
            val saved = repository.audioEngine.stopVoiceBioRecording(discard = false)
            if (saved != null) {
                viewModelScope.launch {
                    repository.saveRecordedVoiceBio(saved.first, saved.second)
                    _toastEvents.tryEmit("Voice Bio saved (${saved.second}s)")
                }
            }
        }
    }

    fun togglePlayVoiceBio() {
        val path = userProfile.value.voiceIntroPath
        if (path.isNullOrBlank()) {
            _toastEvents.tryEmit("Record your Voice Bio first!")
            return
        }
        if (_isPlayingVoiceBio.value) {
            repository.audioEngine.stopVoiceBioPlayback()
            _isPlayingVoiceBio.value = false
        } else {
            val ok = repository.audioEngine.playVoiceBio(path) {
                _isPlayingVoiceBio.value = false
            }
            _isPlayingVoiceBio.value = ok
            if (!ok) _toastEvents.tryEmit("Recording file not found")
        }
    }

    fun logout() { viewModelScope.launch { repository.logout() } }
    fun deleteAccount() { viewModelScope.launch { repository.deleteAccountLocal() } }

    fun claimDailyCheckIn() {
        viewModelScope.launch {
            val reward = repository.claimDailyCheckIn()
            _toastEvents.tryEmit(if (reward > 0) "Daily Check-In claimed: +$reward Gold Coins!" else "Already checked in today!")
        }
    }

    fun claimTaskReward(taskId: String) {
        viewModelScope.launch {
            val ok = repository.claimTaskReward(taskId)
            _toastEvents.tryEmit(if (ok) "Mission reward claimed!" else "Complete the mission first")
        }
    }

    fun exchangeDiamonds(diamonds: Long) {
        viewModelScope.launch {
            val coins = repository.exchangeDiamondsToCoins(diamonds)
            _toastEvents.tryEmit(if (coins > 0) "Exchanged $diamonds 💎 -> +$coins Coins" else "Need at least $diamonds Diamonds")
        }
    }

    fun withdrawDiamonds(diamonds: Long, target: String) {
        viewModelScope.launch {
            val ok = repository.withdrawDiamonds(diamonds, target)
            _toastEvents.tryEmit(if (ok) "Withdrawal request submitted ($diamonds 💎)" else "Need >= 500 💎 and payout account")
        }
    }

    fun claimReferralCode(code: String) {
        viewModelScope.launch {
            when (repository.claimReferralCode(code)) {
                "OK" -> _toastEvents.tryEmit("Referral bonus claimed: +200 Gold Coins!")
                "ALREADY_CLAIMED" -> _toastEvents.tryEmit("Referral bonus already claimed")
                "SELF_CODE" -> _toastEvents.tryEmit("Cannot redeem your own code")
                else -> _toastEvents.tryEmit("Enter a valid invite code")
            }
        }
    }

    fun createAndEnterRoom(title: String, topic: String, category: RoomCategory, themeStyle: RoomThemeStyle, isVideo: Boolean, pinCode: String?) {
        viewModelScope.launch { repository.createRoom(title, topic, category, themeStyle, isVideo, pinCode) }
    }

    fun enterRoom(room: LiveRoom) {
        val ok = repository.enterRoom(room)
        if (!ok) _toastEvents.tryEmit("Blocked by Youth Guard Mode (Dating rooms restricted)")
    }
    fun dismissCarBanner() = repository.dismissCarBanner()
    fun dismissEntranceEffect() = repository.dismissEntranceEffect()
    fun replayEquippedEntrance() = repository.replayEquippedEntrance()
    fun minimizeRoom() = repository.minimizeRoom()
    fun leaveRoom() = repository.leaveRoom()
    fun dismissRoomSummary() = repository.dismissRoomSummary()
    fun toggleFollowRoomHost() = repository.toggleFollowRoomHost()

    fun updateRoomSettings(title: String, topic: String, themeStyle: RoomThemeStyle, pkActive: Boolean, pin: String?, lockAllEmpty: Boolean) =
        repository.updateRoomSettings(title, topic, themeStyle, pkActive, pin, lockAllEmpty)

    fun toggleMicSeat(seatIndex: Int) = repository.toggleMicSeat(seatIndex)
    fun toggleSeatLock(seatIndex: Int) = repository.toggleSeatLock(seatIndex)
    fun toggleOtherSeatMute(seatIndex: Int) = repository.toggleOtherSeatMute(seatIndex)
    fun kickUserFromSeat(seatIndex: Int) = repository.kickUserFromSeat(seatIndex)
    fun toggleSelfMute(allowSpeak: Boolean) = repository.toggleSelfMute(allowSpeak)

    fun inviteAudienceToMic(member: RoomAudienceMember) {
        val ok = repository.inviteAudienceToMic(member)
        if (!ok) _toastEvents.tryEmit("${member.name} cannot be invited (blacklisted or seats full)")
    }

    fun requestMicQueue() {
        repository.requestMicQueue()
        _toastEvents.tryEmit("Added to Mic Link Queue")
    }

    fun cancelMicQueue(userId: String) = repository.cancelMicQueue(userId)
    fun approveMicQueue(userId: String) = repository.approveMicQueue(userId)
    fun toggleAudienceManager(memberId: String) = repository.toggleAudienceManager(memberId)
    fun toggleAudienceBlacklist(memberId: String) = repository.toggleAudienceBlacklist(memberId)
    fun updateWishGiftGoal(gift: GiftItem, targetCount: Int) {
        repository.updateWishGiftGoal(gift, targetCount)
        _toastEvents.tryEmit("Updated Wish Gift Goal: ${gift.name} x$targetCount")
    }

    fun claimHonorThrone() {
        viewModelScope.launch {
            val ok = repository.claimHonorThrone()
            _toastEvents.tryEmit(if (ok) "You ascended the Golden Honor Throne!" else "Need 500 coins for Honor Throne")
        }
    }

    fun sendRoomChat(text: String, emojiAsset: String? = null) = repository.sendRoomChat(text, emojiAsset)
    fun dismissGiftBanner() = repository.dismissGiftBanner()
    fun toggleMusicPlayback() = repository.toggleMusicPlayback()
    fun selectMusicTrack(index: Int) = repository.selectMusicTrack(index)
    fun selectWatchPartyMovie(movieId: String?) = repository.selectWatchPartyMovie(movieId)
    fun toggleWatchPartyPlayback() = repository.toggleWatchPartyPlayback()

    fun sendRoomGift(gift: GiftItem, comboCount: Int, recipientName: String, fromBackpackOnly: Boolean = false) {
        viewModelScope.launch {
            val res = repository.sendRoomGift(gift, comboCount, recipientName, fromBackpackOnly)
            when (res) {
                "YOUTH_LIMIT" -> _toastEvents.tryEmit("Youth Guard Mode limits single gifts over 200 Coins")
                "INSUFFICIENT_COINS" -> _toastEvents.tryEmit("Not enough coins! Top up in Wallet.")
                "SENT_FROM_BACKPACK" -> _toastEvents.tryEmit("Sent from Backpack (0 Coins)!")
            }
        }
    }

    fun sendCelebrityGiftInRoom(card: CelebrityGiftCard, recipientName: String) {
        viewModelScope.launch {
            val ok = repository.sendCelebrityGiftInRoom(card, recipientName)
            _toastEvents.tryEmit(if (ok) "Sent Celebrity Gift ${card.title}!" else "Need ${card.priceCoins} coins")
        }
    }

    fun playMiniGame(gameType: String, costCoins: Int, explicitWon: Boolean? = null, explicitReward: Int? = null) {
        viewModelScope.launch {
            val res = repository.playRoomMiniGame(gameType, costCoins, explicitWon, explicitReward)
            _toastEvents.tryEmit(if (res == "INSUFFICIENT_COINS") "Not enough coins!" else res)
        }
    }

    fun triggerLuckyBag(isDrop: Boolean) {
        viewModelScope.launch {
            val res = repository.dropOrClaimLuckyBag(isDrop)
            _toastEvents.tryEmit(if (res == "INSUFFICIENT_COINS") "Need 100 coins to drop Lucky Bag" else res)
        }
    }

    fun postBroadcast(category: String, message: String) {
        viewModelScope.launch {
            val ok = repository.postBroadcast(category, message)
            _toastEvents.tryEmit(if (ok) "Full-server broadcast sent (-200 Coins)" else "Need 200 coins & a message")
        }
    }

    fun toggleJoinEvent(eventId: String) = repository.toggleJoinEvent(eventId)
    fun createEvent(title: String, schedule: String, reward: String, rules: String) {
        repository.createEvent(title, schedule, reward, rules)
        _toastEvents.tryEmit("Event created")
    }

    fun createCelebrityGift(title: String, dedication: String, emoji: String, musicTitle: String) {
        viewModelScope.launch {
            val ok = repository.createCelebrityGift(title, dedication, emoji, musicTitle)
            _toastEvents.tryEmit(if (ok) "Celebrity Gift created (-300 Coins)" else "Need 300 coins")
        }
    }

    fun openWelfareLetter(letterId: String) {
        viewModelScope.launch {
            val reward = repository.openWelfareLetter(letterId)
            if (reward > 0) _toastEvents.tryEmit("Claimed +$reward Gold Coins!")
        }
    }

    fun giftStoreItemToFriend(item: StoreItem, friendName: String) {
        viewModelScope.launch {
            val ok = repository.giftStoreItemToFriend(item, friendName)
            _toastEvents.tryEmit(if (ok) "Gifted ${item.name} to $friendName!" else "Not enough coins")
        }
    }

    fun observeComments(postId: String): Flow<List<PostComment>> = repository.observeComments(postId)
    fun toggleLikePost(post: DynamicPost) { viewModelScope.launch { repository.toggleLikePost(post) } }
    fun createPost(content: String, topicTag: String, imageUri: String?, sketchData: String?, visibility: PostVisibility, mentions: List<String>) {
        viewModelScope.launch {
            repository.createPost(content, topicTag, imageUri, sketchData, visibility, mentions)
            _toastEvents.tryEmit("Moment published")
        }
    }
    fun updatePostVisibility(post: DynamicPost, visibility: PostVisibility) {
        viewModelScope.launch { repository.updatePostVisibility(post, visibility) }
    }
    fun deletePost(postId: String) {
        viewModelScope.launch {
            repository.deletePost(postId)
            _toastEvents.tryEmit("Moment deleted")
        }
    }
    fun addComment(post: DynamicPost, content: String) { viewModelScope.launch { repository.addComment(post, content) } }
    fun toggleJoinClub(clubId: String) = repository.toggleJoinClub(clubId)
    fun checkInClub(clubId: String) {
        viewModelScope.launch {
            val ok = repository.checkInClub(clubId)
            _toastEvents.tryEmit(if (ok) "Club check-in: +50 Gold Coins!" else "Already checked in or not a member")
        }
    }
    fun createClub(name: String, tag: String, description: String) = repository.createClub(name, tag, description)
    fun toggleJoinFamily(familyId: String) = repository.toggleJoinFamily(familyId)
    fun checkInFamily(familyId: String) {
        viewModelScope.launch {
            val ok = repository.checkInFamily(familyId)
            _toastEvents.tryEmit(if (ok) "Family check-in: +80 Coins & +120 Glory!" else "Join family first or already checked in")
        }
    }
    fun createFamily(name: String, badge: String, motto: String) = repository.createFamily(name, badge, motto)

    fun openFriendChat(friend: FriendContact): ChatThread = repository.openOrCreateThreadForFriend(friend)
    fun openAgentChat(agent: AgentSeller): ChatThread = repository.openOrCreateAgentThread(agent)
    fun markThreadRead(threadId: String) = repository.markThreadRead(threadId)

    fun sendDirectMessage(threadId: String, text: String, emojiAsset: String? = null, giftLabel: String? = null) {
        viewModelScope.launch { repository.sendDirectMessage(threadId, text, emojiAsset, giftLabel) }
    }

    fun sendDirectGift(threadId: String, peerName: String, gift: GiftItem) {
        viewModelScope.launch {
            val ok = repository.sendDirectGift(threadId, peerName, gift)
            _toastEvents.tryEmit(if (ok) "Sent ${gift.emojiSymbol} ${gift.name} to $peerName!" else "Not enough coins")
        }
    }

    fun toggleFollowFriend(friendId: String) = repository.toggleFollowFriend(friendId)
    fun toggleBlockFriend(friendId: String) = repository.toggleBlockFriend(friendId)
    fun rechargeCoins(amount: Long) {
        viewModelScope.launch {
            val ok = repository.rechargeCoins(amount)
            _toastEvents.tryEmit(if (ok) "+$amount Gold Coins added to Wallet" else "Blocked by Youth Guard Mode")
        }
    }
    fun bindCpPartner(partnerName: String?) {
        viewModelScope.launch {
            repository.bindCpPartner(partnerName)
            _toastEvents.tryEmit(if (partnerName == null) "CP Link removed" else "CP linked with $partnerName!")
        }
    }
    fun sendCpHeartGift() {
        viewModelScope.launch {
            val ok = repository.sendCpHeartGift()
            _toastEvents.tryEmit(if (ok) "Sent CP Heart Ring (+150 Affinity Pts)!" else "Need 100 Coins & a CP Partner")
        }
    }
    fun toggleYouthMode(enable: Boolean, pinAttempt: String) {
        viewModelScope.launch {
            val ok = repository.toggleYouthMode(enable, pinAttempt)
            _toastEvents.tryEmit(when {
                ok && enable -> "Youth Guard Mode activated"
                ok && !enable -> "Youth Guard Mode disabled"
                else -> "Incorrect Youth Guard PIN"
            })
        }
    }
    fun submitReport(targetName: String, reason: String) {
        repository.submitReport(targetName, reason)
        _toastEvents.tryEmit("Report submitted for review ($targetName)")
    }
    fun submitFeedback(category: String, details: String) {
        repository.submitFeedback(category, details)
        _toastEvents.tryEmit("Feedback submitted! Thank you.")
    }
    fun buyOrEquipStoreItem(item: StoreItem) {
        viewModelScope.launch {
            val ok = repository.buyOrEquipStoreItem(item)
            _toastEvents.tryEmit(if (ok) "Updated ${item.name}" else "Not enough coins for ${item.name}")
        }
    }
    fun upgradeVipTier(tier: Int) {
        viewModelScope.launch {
            when (repository.upgradeVipWithCoins(tier)) {
                "OK" -> _toastEvents.tryEmit("Upgraded to VIP$tier!")
                "ALREADY_UNLOCKED" -> _toastEvents.tryEmit("VIP$tier is already unlocked")
                "INSUFFICIENT_COINS" -> _toastEvents.tryEmit("Not enough coins to unlock VIP$tier")
                else -> _toastEvents.tryEmit("Invalid VIP tier")
            }
        }
    }
    fun toggleMedalDisplay(medalId: String) = repository.toggleMedalDisplay(medalId)
    fun setDarkTheme(enabled: Boolean) { viewModelScope.launch { repository.prefs.setDarkTheme(enabled) } }
    fun setNotifications(enabled: Boolean) { viewModelScope.launch { repository.prefs.setNotifications(enabled) } }
    fun setLanguage(code: String) { viewModelScope.launch { repository.prefs.setLanguage(code) } }

    class Factory(private val repository: LigoRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = LigoViewModel(repository) as T
    }
}
