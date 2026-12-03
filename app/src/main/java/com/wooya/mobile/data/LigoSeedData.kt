package com.wooya.mobile.data

import com.wooya.mobile.data.local.DirectMessageEntity
import com.wooya.mobile.data.local.DynamicPostEntity
import com.wooya.mobile.data.local.LiveRoomEntity
import com.wooya.mobile.data.local.PostCommentEntity
import com.wooya.mobile.data.local.StoreOwnershipEntity
import com.wooya.mobile.data.local.WalletTransactionEntity
import com.wooya.mobile.data.model.AgentSeller
import com.wooya.mobile.data.model.BroadcastItem
import com.wooya.mobile.data.model.CelebrityGiftCard
import com.wooya.mobile.data.model.ChatThread
import com.wooya.mobile.data.model.ClubInfo
import com.wooya.mobile.data.model.CountryOption
import com.wooya.mobile.data.model.DailyTaskItem
import com.wooya.mobile.data.model.DynamicNotification
import com.wooya.mobile.data.model.EventActivityItem
import com.wooya.mobile.data.model.FamilyInfo
import com.wooya.mobile.data.model.FriendContact
import com.wooya.mobile.data.model.GameRecord
import com.wooya.mobile.data.model.GiftCategory
import com.wooya.mobile.data.model.GiftItem
import com.wooya.mobile.data.model.LetterWelfare
import com.wooya.mobile.data.model.MedalItem
import com.wooya.mobile.data.model.MicQueueRequest
import com.wooya.mobile.data.model.MovieWatchItem
import com.wooya.mobile.data.model.MusicTrack
import com.wooya.mobile.data.model.RankEntry
import com.wooya.mobile.data.model.RoomAudienceMember
import com.wooya.mobile.data.model.RoomCategory
import com.wooya.mobile.data.model.RoomThemeStyle
import com.wooya.mobile.data.model.StoreCategory
import com.wooya.mobile.data.model.StoreItem
import com.wooya.mobile.data.model.VipTierSpec

object LigoSeedData {
    val countries = listOf(
        CountryOption("United Arab Emirates", "+971", "🇦🇪"),
        CountryOption("Saudi Arabia", "+966", "🇸🇦"),
        CountryOption("Egypt", "+20", "🇪🇬"),
        CountryOption("United States", "+1", "🇺🇸"),
        CountryOption("United Kingdom", "+44", "🇬🇧"),
        CountryOption("Indonesia", "+62", "🇮🇩"),
        CountryOption("Vietnam", "+84", "🇻🇳"),
        CountryOption("Brazil", "+55", "🇧🇷")
    )

    val interestsList = listOf("Music", "KTV", "Ludo", "Poetry", "Party", "Dating", "Esports", "Movies")

    fun initialRooms(): List<LiveRoomEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            LiveRoomEntity("room_101", "Midnight Oud & Acoustic Lounge", "Welcome! Drop a song request or grab a free mic seat.", "u_layla", "Layla ✨", 34, 5, RoomCategory.PARTY.name, RoomThemeStyle.PARTY_STAGE.name, 184, false, null, true, true, 3420, 2890, 120, false, now - 1000),
            LiveRoomEntity("room_102", "Neon KTV Voice Battle", "Singing marathon — Winner gets Rose Crown combo!", "u_ziyad", "Ziyad Beat", 29, 4, RoomCategory.KTV.name, RoomThemeStyle.KTV_NEON.name, 136, true, null, false, false, 1100, 950, 0, false, now - 2000),
            LiveRoomEntity("room_103", "Sud Ludo & Bean Champions", "4-player Ludo tables open now! Plant beans for rewards.", "u_omar", "Omar King", 24, 3, RoomCategory.GAMES.name, RoomThemeStyle.PARTY_STAGE.name, 92, false, null, true, false, 0, 0, 250, false, now - 3000),
            LiveRoomEntity("room_104", "Sara's Royal Birthday Bash", "Celebrate with cake gifts & lucky rain!", "u_sara", "Sara Crown", 41, 6, RoomCategory.BIRTHDAY.name, RoomThemeStyle.ROYAL_BIRTHDAY.name, 265, false, null, false, true, 5120, 4780, 400, false, now - 4000),
            LiveRoomEntity("room_105", "Starlight Blind Date Stage", "8 mics open — introduce yourself & match!", "u_noor", "Noor Velvet", 27, 3, RoomCategory.DATING.name, RoomThemeStyle.STARLIGHT_DATING.name, 118, false, null, false, false, 0, 0, 0, false, now - 5000),
            LiveRoomEntity("room_106", "VIP Afterparty (PIN: 2026)", "Private family hangout — enter PIN 2026 to unlock.", "u_karim", "Karim Duke", 38, 5, RoomCategory.WEDDING.name, RoomThemeStyle.ROSE_WEDDING.name, 44, true, "2026", false, false, 0, 0, 0, false, now - 6000)
        )
    }

    val gifts = listOf(
        GiftItem("g_rose", "Velvet Rose", GiftCategory.CLASSIC, 10, "🌹", 5, svgaResourceId = "gift_batter_effect_1", effectStyle = "PETALS"),
        GiftItem("g_coffee", "Midnight Latte", GiftCategory.CLASSIC, 25, "☕", 2, svgaResourceId = "gift_batter_effect_2", effectStyle = "BURST"),
        GiftItem("g_mic", "Golden Mic", GiftCategory.CLASSIC, 99, "🎤", 0, svgaResourceId = "room_throne_sound_wave", effectStyle = "SOUNDWAVE"),
        GiftItem("g_crown", "Crystal Crown", GiftCategory.CLASSIC, 299, "👑", 0, svgaResourceId = "gift_batter_effect_3", effectStyle = "CROWN"),
        GiftItem("g_clover", "Lucky Clover", GiftCategory.LUCKY, 50, "🍀", 3, svgaResourceId = "lucky_gift_tips_250", effectStyle = "LUCKY"),
        GiftItem("g_box", "Star Blind Box", GiftCategory.LUCKY, 120, "🎁", 1, svgaResourceId = "ic_blind_box", effectStyle = "BLINDBOX"),
        GiftItem("g_redpacket", "Lucky Red Packet", GiftCategory.LUCKY, 200, "🧧", 0, svgaResourceId = "room_lucky_red_packet", effectStyle = "REDPACKET"),
        GiftItem("g_bomb", "Stage Bomb", GiftCategory.LUCKY, 350, "💣", 0, svgaResourceId = "svga_room_boom_level5", effectStyle = "BOMB"),
        GiftItem("g_rocket", "Neon Rocket", GiftCategory.LUCKY, 520, "🚀", 0, svgaResourceId = "gift_count_520", effectStyle = "ROCKET", isFullStage = true),
        GiftItem("g_cpring", "Eternal CP Ring", GiftCategory.NOBLE, 1314, "💍", 0, svgaResourceId = "gift_cp_banner_level7", effectStyle = "CP_HEART", isFullStage = true),
        GiftItem("g_dragon", "Aurora Phoenix", GiftCategory.NOBLE, 1888, "🐉", 0, drawableResName = "img_gift_aurora_phoenix_1796271507638", svgaResourceId = "lucky_blessing_gift_tips_3", effectStyle = "PHOENIX", isFullStage = true),
        GiftItem("g_scepter", "Honor Scepter", GiftCategory.NOBLE, 3888, "🔱", 0, svgaResourceId = "room_throne_glory_seat", effectStyle = "CROWN", isFullStage = true),
        GiftItem("g_castle", "Skyline Castle", GiftCategory.NOBLE, 5200, "🏰", 0, drawableResName = "img_gift_skyline_castle_1796271507791", svgaResourceId = "lucky_blessing_gift_tips_4", effectStyle = "CASTLE", isFullStage = true),
        GiftItem("g_yacht", "Royal Yacht", GiftCategory.NOBLE, 9999, "🛥️", 0, drawableResName = "img_gift_royal_yacht_1796271519738", svgaResourceId = "gift_count_1314", effectStyle = "YACHT", isFullStage = true)
    )

    val musicPlaylist = listOf(
        MusicTrack("m_1", "Desert Neon Echoes", "Ligo Studio", "03:24", 262),
        MusicTrack("m_2", "Midnight Oud Chill", "Layla Ensemble", "04:12", 294),
        MusicTrack("m_3", "Starlight KTV Instrumental", "Ligo Beats", "02:58", 330),
        MusicTrack("m_4", "Velvet Rooftop Lo-Fi", "Nightwave", "03:45", 220)
    )

    val watchPartyMovies = listOf(
        MovieWatchItem("mv_1", "Ligo Acoustic Live Sessions", "Concert", "18:40", 1120),
        MovieWatchItem("mv_2", "KTV Championship Highlights", "Show", "12:15", 735),
        MovieWatchItem("mv_3", "Midnight Skyline Ambience 4K", "Chill", "45:00", 2700)
    )

    val initialAudience = listOf(
        RoomAudienceMember("u_karim", "Karim Duke", 38, 5, 4200, isManager = true),
        RoomAudienceMember("u_layla", "Layla ✨", 34, 5, 3150, isManager = true),
        RoomAudienceMember("u_omar", "Omar King", 24, 3, 1890),
        RoomAudienceMember("u_noor", "Noor Velvet", 27, 3, 960),
        RoomAudienceMember("u_ziyad", "Ziyad Beat", 29, 4, 620)
    )

    val initialMicQueue = listOf(
        MicQueueRequest("u_noor", "Noor Velvet", 27, 3, "1m ago"),
        MicQueueRequest("u_rami", "Rami Echo", 16, 2, "Just now")
    )

    val initialGameRecords = listOf(
        GameRecord("gr_1", "Crystal Smash", 80, 240, "3x Ruby Multiplier", "15m ago"),
        GameRecord("gr_2", "Plant Bean", 50, 120, "Golden Bean Harvest", "1h ago"),
        GameRecord("gr_3", "Sud Ludo", 60, 150, "1st Place Victory", "Yesterday")
    )

    val initialDailyTasks = listOf(
        DailyTaskItem("t_room", "Join a Live Voice Room", "الانضمام لغرفة صوتية", 0, 1, 80L, 50, false),
        DailyTaskItem("t_chat", "Send 3 Stage Messages", "إرسال 3 رسائل في الغرف", 0, 3, 100L, 80, false),
        DailyTaskItem("t_gift", "Send Any Gift or Backpack Item", "إرسال هدية أو عنصر حقيبة", 0, 1, 150L, 120, false),
        DailyTaskItem("t_moment", "Publish a Moment", "نشر لحظة جديدة", 0, 1, 120L, 100, false)
    )

    fun initialPosts(): List<DynamicPostEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            DynamicPostEntity("post_1", "u_layla", "Layla ✨", 34, 5, "#MidnightOud", "Just wrapped a 2-hour acoustic voice party! Thank you everyone for the 520 Rose combo tonight.", null, false, null, "PUBLIC", "", 148, true, 2, "12m ago", true, now - 1000),
            DynamicPostEntity("post_2", "u_omar", "Omar King", 24, 3, "#SudLudoChampions", "Four straight Ludo wins in Room #103! Who wants to challenge our family squad tonight?", null, false, null, "PUBLIC", "", 92, false, 1, "45m ago", true, now - 2000),
            DynamicPostEntity("post_3", "u_sara", "Sara Crown", 41, 6, "#BirthdayBash", "Birthday countdown starts in 1 hour! Dropping lucky bags in the room every 15 minutes.", null, false, null, "PUBLIC", "", 315, false, 1, "2h ago", false, now - 3000)
        )
    }

    fun initialComments(): List<PostCommentEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            PostCommentEntity("c_1", "post_1", "Ziyad Beat", "Your oud solo was unreal tonight!", "8m ago", now - 3000),
            PostCommentEntity("c_2", "post_1", "Noor Velvet", "Count me in for tomorrow's KTV PK!", "4m ago", now - 2000),
            PostCommentEntity("c_3", "post_2", "Karim Duke", "Sending our squad after 10 PM!", "20m ago", now - 1500),
            PostCommentEntity("c_4", "post_3", "Layla ✨", "Happy Birthday Sara!!", "1h ago", now - 1000)
        )
    }

    val dynamicNotifications = listOf(
        DynamicNotification("dn_1", "Layla ✨", "liked your moment #MidnightOud", "5m ago"),
        DynamicNotification("dn_2", "Omar King", "mentioned you in #SudLudoChampions", "22m ago"),
        DynamicNotification("dn_3", "Sara Crown", "commented: Join Room #104!", "1h ago")
    )

    val trendingTopics = listOf("#MidnightOud", "#SudLudoChampions", "#BirthdayBash", "#KTVBattles", "#LigoLive", "#AuroraDynasty")

    val clubs = listOf(
        ClubInfo("club_1", "Arabian Night Singers", "KTV", "Daily vocal battles, acoustic jams, and live duets.", 1280, 9, true, "Weekly KTV finals start Friday at 21:00."),
        ClubInfo("club_2", "Ludo & Bean Tacticians", "Games", "Competitive Sud Ludo & Plant Bean reward hunters.", 860, 7, false, "Double bean harvest event active now."),
        ClubInfo("club_3", "Midnight Chill & Poetry", "Lounge", "Late-night storytelling, soft beats, and calm talks.", 645, 6, true, "Share your favorite lyric in Moments!"),
        ClubInfo("club_4", "Royal Collectors Guild", "Noble", "Exclusive badge, entrance car, and room theme collectors.", 420, 8, false, "New Aurora Phoenix car preview unlocked.")
    )

    val families = listOf(
        FamilyInfo("fam_1", "Aurora Dynasty", "AUR", "One voice, endless rhythm across every stage.", 14, 68, 94500, true, "Layla ✨"),
        FamilyInfo("fam_2", "Phantom Legends", "PHM", "Champions of Weekly Hour Rank and Voice PK.", 12, 54, 81200, false, "Karim Duke"),
        FamilyInfo("fam_3", "Velvet Harmony", "VLV", "KTV vocalists, musicians, and night owls.", 10, 41, 63400, false, "Noor Velvet")
    )

    val chatThreads = listOf(
        ChatThread("th_system", "sys_ligo", "Ligo Official", 99, 7, "Welcome to Ligo Live! Check Daily Missions for bonus coins.", "Now", 1, true, true),
        ChatThread("th_layla", "u_layla", "Layla ✨", 34, 5, "Hop into Room #101, we saved seat #2 for you!", "3m", 2, true, false),
        ChatThread("th_omar", "u_omar", "Omar King", 24, 3, "Ready for a 2v2 Sud Ludo rematch?", "28m", 0, true, false),
        ChatThread("th_sara", "u_sara", "Sara Crown", 41, 6, "Thanks for the Crystal Crown gift!", "2h", 0, false, false)
    )

    fun initialDirectMessages(): List<DirectMessageEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            DirectMessageEntity("dm_1", "th_system", false, "Welcome to Ligo Live! Explore voice parties, send animated gifts, and unlock medals.", null, null, "09:00", now - 5000),
            DirectMessageEntity("dm_2", "th_layla", false, "Hey! We are starting the acoustic round soon.", "01_eye_smile.webp", null, "20:14", now - 4000),
            DirectMessageEntity("dm_3", "th_layla", true, "On my way! Bringing the Midnight Latte gift.", "28_party.webp", null, "20:15", now - 3000),
            DirectMessageEntity("dm_4", "th_layla", false, "Hop into Room #101, we saved seat #2 for you!", null, null, "20:18", now - 2000),
            DirectMessageEntity("dm_5", "th_omar", false, "Ready for a 2v2 Sud Ludo rematch?", "81_star_struck.webp", null, "19:40", now - 1000),
            DirectMessageEntity("dm_6", "th_sara", false, "Thanks for the Crystal Crown gift!", null, "👑 Crystal Crown x1", "18:05", now - 500)
        )
    }

    val storeCatalog = listOf(
        StoreItem("car_phantom", "Neon Phantom GT", StoreCategory.CAR, 1200, 30, "Luminous violet entrance hypercar when joining any room.", "🏎️", true, true, drawableResName = "img_car_neon_phantom_1796271507294"),
        StoreItem("car_pegasus", "Golden Pegasus Chariot", StoreCategory.CAR, 2800, 30, "Royal golden wings chariot across the live stage.", "🦄", false, false, drawableResName = "img_car_golden_pegasus_1796271507223"),
        StoreItem("car_yacht", "Imperial Star Yacht", StoreCategory.CAR, 5200, 30, "Grand sapphire & gold fleet entrance for SVIP nobles.", "🛥️", false, false, drawableResName = "img_gift_royal_yacht_1796271519738"),
        StoreItem("frame_aurora", "Aurora Halo", StoreCategory.FRAME, 450, 15, "Pulsing cyan-violet halo around your mic avatar.", "💫", true, true, cdnResourceId = "iv_noble_frame_info_third"),
        StoreItem("frame_royal", "Imperial Crown Ring", StoreCategory.FRAME, 950, 30, "Golden animated crest for VIP stage seats.", "👑", false, false, cdnResourceId = "iv_noble_frame_info_first"),
        StoreItem("frame_svip10", "SVIP10 Monarch Frame", StoreCategory.FRAME, 2400, 30, "Supreme Emperor crest frame from Noble Hall.", "🔱", false, false, cdnResourceId = "ic_user_info_noble_svip_10"),
        StoreItem("bubble_neon", "Cyber Neon Bubble", StoreCategory.BUBBLE, 300, 15, "Electric gradient chat frame in live rooms.", "💬", true, true, cdnResourceId = "ic_send_vip_im_bg2"),
        StoreItem("bubble_velvet", "Rose Velvet Bubble", StoreCategory.BUBBLE, 600, 30, "Romantic magenta frame for room & DM messages.", "🎀", false, false, cdnResourceId = "ic_send_vip_im_bg4"),
        StoreItem("bubble_emperor", "Golden Emperor Bubble", StoreCategory.BUBBLE, 1200, 30, "Royal gold VIP chat flare visible to the whole stage.", "✨", false, false, cdnResourceId = "ic_send_vip_im_bg5"),
        StoreItem("theme_ktv", "KTV Neon Stage", StoreCategory.THEME, 800, 30, "Custom equalizer KTV backdrop for your own rooms.", "🎶", true, false, cdnResourceId = "ic_room_mode_detail_bg_3"),
        StoreItem("theme_royal", "Royal Palace Stage", StoreCategory.THEME, 1500, 30, "Luxury velvet throne backdrop for celebration rooms.", "🏛️", false, false, cdnResourceId = "ic_room_bg_throne")
    )

    val vipTiers = listOf(
        VipTierSpec(1, "Knight", "فارس", 0, 0L, "ic_user_center_vip_bg1", null, "Standard Flare", "Knight badge & basic room entry flare", "شارة فارس وتأثير دخول أساسي"),
        VipTierSpec(2, "Baron", "بارون", 600, 300L, "ic_user_center_vip_bg2", null, "Bronze Spark", "+5% Check-In bonus & bronze halo", "مكافأة حضور +5% وهالة برونزية"),
        VipTierSpec(3, "Viscount", "فيكونت", 1500, 600L, "ic_user_center_vip_bg3", null, "Neon Phantom GT", "VIP3 badge, priority mic queue & custom frames", "شارة VIP3 وأولوية طابور المايك والإطارات"),
        VipTierSpec(4, "Earl", "إيرل", 3200, 1000L, "ic_user_center_vip_bg4", null, "Aurora Halo", "VIP4 golden chat flare & exclusive store access", "فقاعة دردشة ذهبية ووصول للمتجر الملكي"),
        VipTierSpec(5, "Marquis", "ماركيز", 6000, 1800L, "ic_user_center_vip_bg5", null, "Velvet Crest", "Full-server broadcast badge & Lucky Bag boost", "شارة بث عالمي وتعزيز حقيبة الحظ"),
        VipTierSpec(6, "Duke", "دوق", 10000, 2800L, "ic_user_center_vip_bg6", "v6@3x", "Golden Pegasus", "SVIP6 Royal Crest + Pegasus preview + Anti-mute", "شعار SVIP6 الملكي + مركبة بيغاسوس + حماية الكتم"),
        VipTierSpec(7, "Archduke", "أرشدوق", 16000, 4200L, "ic_user_center_vip_bg7", "v7@3x", "Skyline Wing", "SVIP7 Noble Frame & priority Honor Throne discount", "إطار نبيل SVIP7 وخصم عرش الشرف"),
        VipTierSpec(8, "Prince", "أمير", 24000, 6000L, "ic_user_center_vip_bg8", "v8@3x", "Imperial Fleet", "SVIP8 Prince Entrance + Mystery Gift Box perks", "دخولية الأمير SVIP8 ومزايا صناديق الهدايا"),
        VipTierSpec(9, "King", "ملك", 36000, 8800L, "ic_user_center_vip_bg9", "v9@3x", "Aurora Phoenix", "SVIP9 King Stage Aura & full-server announcement", "هالة الملك SVIP9 وإعلان دخول شامل في السيرفر"),
        VipTierSpec(10, "Supreme Emperor", "الإمبراطور الأعظم", 50000, 12800L, "ic_user_center_vip_bg10", "v10@3x", "Imperial Star Yacht", "SVIP10 Supreme Crown, Throne Shield & all VIP frames", "تاج الإمبراطور الأعظم SVIP10 ودرع العرش وكافة الإطارات")
    )

    fun initialStoreOwnership(): List<StoreOwnershipEntity> = listOf(
        StoreOwnershipEntity("car_phantom", isOwned = true, isEquipped = true),
        StoreOwnershipEntity("frame_aurora", isOwned = true, isEquipped = true),
        StoreOwnershipEntity("bubble_neon", isOwned = true, isEquipped = true),
        StoreOwnershipEntity("theme_ktv", isOwned = true, isEquipped = false)
    )

    fun initialTransactions(): List<WalletTransactionEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            WalletTransactionEntity("tx_1", "Daily Check-In Bonus", 200L, true, "Today, 09:00", now - 3000),
            WalletTransactionEntity("tx_2", "Crystal Smash Reward", 380L, true, "Yesterday, 22:15", now - 2000),
            WalletTransactionEntity("tx_3", "Sent Velvet Rose x5", 50L, false, "Yesterday, 21:40", now - 1000)
        )
    }

    val medals = listOf(
        MedalItem("med_1", "Voice Pioneer", "Join 5 live voice rooms and speak on mic", "Gold", 5, 5, true, true),
        MedalItem("med_2", "Generous Patron", "Send 1,000 coins in gifts to hosts", "Platinum", 1000, 1000, true, true),
        MedalItem("med_3", "Ludo Strategist", "Play Sud Ludo matches in game rooms", "Silver", 3, 5, false, false),
        MedalItem("med_4", "Club Founder", "Join or create a community club", "Emerald", 1, 1, true, false),
        MedalItem("med_5", "PK Champion", "Contribute to 3 winning Voice PK rounds", "Royal", 2, 3, false, false)
    )

    val charmRankings = listOf(
        RankEntry(1, "Sara Crown", "100842", 41, 184200, 6),
        RankEntry(2, "Layla ✨", "100319", 34, 152900, 5),
        RankEntry(3, "Karim Duke", "100511", 38, 129450, 5),
        RankEntry(4, "Ziyad Beat", "100774", 29, 98300, 4),
        RankEntry(5, "Noor Velvet", "100902", 27, 84120, 3)
    )

    val wealthRankings = listOf(
        RankEntry(1, "Karim Duke", "100511", 38, 240500, 5),
        RankEntry(2, "Tariq Nova", "100688", 18, 165200, 3),
        RankEntry(3, "Omar King", "100214", 24, 141900, 3),
        RankEntry(4, "Sara Crown", "100842", 41, 118400, 6),
        RankEntry(5, "Layla ✨", "100319", 34, 96800, 5)
    )

    val friends = listOf(
        FriendContact("u_layla", "Layla ✨", "100319", 34, 5, "Live in Midnight Oud", true, true),
        FriendContact("u_omar", "Omar King", "100214", 24, 3, "Playing Sud Ludo", true, true),
        FriendContact("u_sara", "Sara Crown", "100842", 41, 6, "Birthday Party Live", false, true),
        FriendContact("u_ziyad", "Ziyad Beat", "100774", 29, 4, "Online in KTV", true, false),
        FriendContact("u_noor", "Noor Velvet", "100902", 27, 3, "Recently active", false, true)
    )

    val broadcasts = listOf(
        BroadcastItem("bc_1", "Karim Duke", 5, "Big Gift", "Sent Aurora Phoenix x10 to Sara Crown in Room #104!", "2m ago"),
        BroadcastItem("bc_2", "Layla ✨", 5, "Blessing", "Acoustic PK finals starting right now — grab a mic!", "9m ago"),
        BroadcastItem("bc_3", "Omar King", 3, "Beans", "Harvested 500x Golden Bean Bonus in Room #103!", "21m ago")
    )

    val events = listOf(
        EventActivityItem("ev_1", "Arabian Acoustic Cup", "Layla ✨", "Tonight • 21:00 GMT+4", "Winner: 10,000 Coins + Crown Frame", "Each performer gets 3 minutes on mic #1. Audience gifts decide the winner.", 142, true),
        EventActivityItem("ev_2", "Sud Ludo Grand Prix", "Omar King", "Tomorrow • 19:30 GMT+4", "Top 4 share 8,000 Gold Coins", "4-player knockout matches in Room #103. Zero entry fee for Family members.", 98, false),
        EventActivityItem("ev_3", "Royal Collectors Gala", "Sara Crown", "Friday • 22:00 GMT+4", "Limited Phoenix Badge", "Show off your entrance car and gift a Velvet Rose to RSVP.", 215, false)
    )

    val celebrityGifts = listOf(
        CelebrityGiftCard("cg_1", "Starlight Dedication", "For our Midnight Oud family — keep shining!", "🌟", "Desert Neon Echoes", 520),
        CelebrityGiftCard("cg_2", "Royal Birthday Melody", "Wishing Sara an unforgettable year ahead!", "🎂", "Midnight Oud Chill", 888)
    )

    val letters = listOf(
        LetterWelfare("lt_1", "Welcome Golden Envelope", "Ligo Live Team", "Thank you for joining Ligo Live! Open this welcome letter to claim bonus coins for your first gift.", 300L, false),
        LetterWelfare("lt_2", "Aurora Family Invitation", "Layla ✨", "Our family Aurora Dynasty invites you to join tonight's Voice PK stage and earn weekly glory points!", 150L, false),
        LetterWelfare("lt_3", "Founder Appreciation Note", "Ligo Official", "Your VIP3 milestone unlocks custom mic frames and priority support.", 100L, true)
    )

    val agents = listOf(
        AgentSeller("ag_1", "Gulf Crown Agency", "UAE / KSA", "Instant • 0% Fee", "Official Partner"),
        AgentSeller("ag_2", "Nile Star Recharge", "Egypt / MENA", "Fast • Bonus +5%", "Verified Gold"),
        AgentSeller("ag_3", "Global Horizon Pay", "International", "24/7 Support", "Verified")
    )
}
