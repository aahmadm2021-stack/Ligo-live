# Ligo Live (Android)

Ligo Live is a Kotlin and Jetpack Compose Android application featuring live voice & party rooms, multi-seat mic stages, live gifting, interactive mini-games, social moments, clubs, families, direct messaging with custom WebP emojis, and a wallet & noble store.

## Architecture & Tech Stack
- **Language & UI**: Kotlin, Jetpack Compose, Material Design 3 (`LigoLiveTheme` with custom `Space Grotesk` and `Plus Jakarta Sans` typography).
- **Architecture**: MVVM (`LigoViewModel` + `StateFlow`) with local persistence via **Room** (`LigoDatabase`) and **DataStore Preferences** (`PreferencesManager`).
- **Navigation**: Navigation Compose with adaptive `NavigationBar` (phones) and `NavigationRail` (tablets/foldables), plus full-screen and minimized live room playback.
- **Media & Assets**: Coil for asynchronous image loading, 115 bundled WebP emojis (`app/src/main/assets/emoji/default/`), and parsed catalog of all 539 `clientResourceVOs` entries from `local_resource.json`.

## Key Features
- **Authentication & Onboarding**: Verification (OTP), Password, and Quick Guest login with country code selector and profile completion.
- **Live Discovery (`Live`)**: Live full-server broadcast ticker & Horn composer, Events Hub (RSVP & create events), Search rooms, filter by category (`Party`, `KTV`, `Birthday`, `Wedding`, `Dating`, `Games`), Charm & Wealth Rankings, Quick Games, PIN-protected room lock, and host new audio/video rooms.
- **Live Voice Stage**: 9-seat interactive mic grid (take/leave/lock seats, runtime `RECORD_AUDIO` mic toggle, Mic Queue apply/approve), Honor Throne ascending, Wish Gift goal bar, Audience/Contribution/Managers/Blacklist sheet, Watch Party movie selector, Voice PK tug-of-war bar, Lucky Bag drops & claims, live chat with 115 custom WebP emojis, multi-category Gift Drawer with auto full-server broadcasts, Room Music player, Room Session Summary on exit, and playable mini-games (`Crystal & Bomb`, `Plant Bean`, `Star Blind Box`, `Sud Ludo`, `Game Records`).
- **Moments & Clubs**: Square & Following feeds, trending `#Topic` filter chips, Moment Activity Notifications, post visibility & `@mention` friend tagging, Android Photo Picker, interactive sketch pad, comments, and Clubs.
- **Messages, Friends & Family**: Conversation inbox, 1:1 chat with WebP emojis and quick gifts, Friends/Following/Block management, and Family hub.
- **Me, Studios, Wallet & Settings**: Voice Bio recorder, Celebrity Gift Studio, Welfare Letters, Invitations & Divisions, Watch History, Agent Recharge, Store & Give Away, Resource Catalog browser, Account Security (Phone binding & Blocked Users), Gold Coin wallet & bills, Noble Store & Backpack, Medal Wall, CP Space, Dark Stage theme toggle, and English / Arabic (`RTL`) language switch.

## Build
```bash
gradle assembleDebug
```
