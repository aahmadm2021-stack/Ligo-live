package com.wooya.mobile.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.wooya.mobile.R
import com.wooya.mobile.data.LigoSeedData
import com.wooya.mobile.data.model.ClubInfo
import com.wooya.mobile.data.model.DynamicNotification
import com.wooya.mobile.data.model.DynamicPost
import com.wooya.mobile.data.model.FriendContact
import com.wooya.mobile.data.model.PostComment
import com.wooya.mobile.data.model.PostVisibility
import com.wooya.mobile.ui.components.LevelVipBadges
import com.wooya.mobile.ui.components.LigoAvatar
import com.wooya.mobile.ui.components.SketchPreviewCanvas
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MomentsScreen(
    currentUserId: String,
    posts: List<DynamicPost>,
    clubs: List<ClubInfo>,
    friends: List<FriendContact>,
    notifications: List<DynamicNotification>,
    observeComments: (String) -> Flow<List<PostComment>>,
    onToggleLike: (DynamicPost) -> Unit,
    onCreatePost: (content: String, topicTag: String, imageUri: String?, sketchData: String?, visibility: PostVisibility, mentions: List<String>) -> Unit,
    onUpdateVisibility: (DynamicPost, PostVisibility) -> Unit,
    onDeletePost: (String) -> Unit,
    onReportPost: (String, String) -> Unit,
    onAddComment: (DynamicPost, String) -> Unit,
    onToggleJoinClub: (String) -> Unit,
    onCheckInClub: (String) -> Unit,
    onCreateClub: (name: String, tag: String, description: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) } // 0=Square, 1=Following, 2=Clubs
    var selectedTopic by remember { mutableStateOf<String?>(null) }
    var showCreatePostDialog by remember { mutableStateOf(false) }
    var showCreateClubDialog by remember { mutableStateOf(false) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var activeCommentPost by remember { mutableStateOf<DynamicPost?>(null) }
    var activeClubDetail by remember { mutableStateOf<ClubInfo?>(null) }
    var reportTargetPost by remember { mutableStateOf<DynamicPost?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.weight(1f)) {
                    listOf(
                        stringResource(R.string.moments_square),
                        stringResource(R.string.moments_following),
                        stringResource(R.string.moments_clubs)
                    ).forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = selectedSubTab == idx,
                            onClick = { selectedSubTab = idx },
                            shape = SegmentedButtonDefaults.itemShape(idx, 3),
                            modifier = Modifier.testTag("moments_tab_$idx")
                        ) { Text(label, maxLines = 1) }
                    }
                }
                IconButton(onClick = { showNotificationsSheet = true }, modifier = Modifier.testTag("moments_notifications_button")) {
                    Icon(Icons.Default.Notifications, contentDescription = "Moment Notifications")
                }
            }

            if (selectedSubTab < 2) {
                LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { FilterChip(selected = selectedTopic == null, onClick = { selectedTopic = null }, label = { Text("All Topics") }) }
                    items(LigoSeedData.trendingTopics) { topic ->
                        FilterChip(selected = selectedTopic == topic, onClick = { selectedTopic = if (selectedTopic == topic) null else topic }, label = { Text(topic) })
                    }
                }

                val visiblePosts = posts.filter { post ->
                    when (post.visibility) {
                        PostVisibility.PUBLIC -> true
                        PostVisibility.FRIENDS_ONLY -> post.isFollowedAuthor || post.authorId == currentUserId
                        PostVisibility.PRIVATE -> post.authorId == currentUserId
                    }
                }
                val basePosts = if (selectedSubTab == 1) visiblePosts.filter { it.isFollowedAuthor } else visiblePosts
                val displayPosts = if (selectedTopic == null) basePosts else basePosts.filter { it.topicTag.equals(selectedTopic, ignoreCase = true) }

                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(displayPosts, key = { it.id }) { post ->
                        PostCard(
                            post = post,
                            isOwnPost = post.authorId == currentUserId,
                            onLike = { onToggleLike(post) },
                            onComment = { activeCommentPost = post },
                            onCycleVisibility = {
                                val entries = PostVisibility.entries
                                val next = entries[(entries.indexOf(post.visibility) + 1) % entries.size]
                                onUpdateVisibility(post, next)
                            },
                            onDelete = { onDeletePost(post.id) },
                            onReport = { reportTargetPost = post }
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(clubs, key = { it.id }) { club ->
                        ClubCard(club = club, onOpen = { activeClubDetail = club }, onToggleJoin = { onToggleJoinClub(club.id) })
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { if (selectedSubTab == 2) showCreateClubDialog = true else showCreatePostDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp).testTag("moments_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Create")
        }
    }

    if (showCreatePostDialog) {
        CreateMomentDialog(
            friends = friends,
            onDismiss = { showCreatePostDialog = false },
            onPublish = { text, topic, uri, sketchData, visibility, mentions ->
                onCreatePost(text, topic, uri, sketchData, visibility, mentions)
                showCreatePostDialog = false
            }
        )
    }

    if (showCreateClubDialog) {
        CreateClubDialog(onDismiss = { showCreateClubDialog = false }, onCreate = { name, tag, desc -> onCreateClub(name, tag, desc); showCreateClubDialog = false })
    }

    if (showNotificationsSheet) {
        ModalBottomSheet(onDismissRequest = { showNotificationsSheet = false }) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Moment Activity", style = MaterialTheme.typography.headlineSmall)
                notifications.forEach { n ->
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${n.actorName} ${n.actionText}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Text(n.timeLabel, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    reportTargetPost?.let { post ->
        AlertDialog(
            onDismissRequest = { reportTargetPost = null },
            title = { Text("Report Moment by ${post.authorName}") },
            text = { Text("Submit this post (${post.topicTag}) to the Ligo Safety Center for moderation review?") },
            confirmButton = {
                Button(onClick = { onReportPost(post.authorName, "Moment: ${post.topicTag}"); reportTargetPost = null }) {
                    Text("Submit Report")
                }
            },
            dismissButton = { TextButton(onClick = { reportTargetPost = null }) { Text(stringResource(R.string.common_cancel)) } }
        )
    }

    activeCommentPost?.let { post ->
        val comments by observeComments(post.id).collectAsStateWithLifecycle(initialValue = emptyList())
        ModalBottomSheet(onDismissRequest = { activeCommentPost = null }) {
            PostCommentsSheet(comments = comments, onSend = { text -> onAddComment(post, text) })
        }
    }

    activeClubDetail?.let { club ->
        val latestClub = clubs.firstOrNull { it.id == club.id } ?: club
        ModalBottomSheet(onDismissRequest = { activeClubDetail = null }) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(latestClub.name, style = MaterialTheme.typography.headlineSmall)
                        Text("${latestClub.tag} • Lv.${latestClub.level} • ${stringResource(R.string.clubs_members, latestClub.memberCount)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Button(onClick = { onToggleJoinClub(latestClub.id) }) {
                        Text(stringResource(if (latestClub.isJoined) R.string.clubs_joined else R.string.clubs_join))
                    }
                }
                Text(latestClub.description, style = MaterialTheme.typography.bodyMedium)
                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("Pinned: ${latestClub.announcement}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(12.dp))
                }
                Text("Active Members", style = MaterialTheme.typography.titleSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(latestClub.membersPreview) { memberName ->
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp)) {
                            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                LigoAvatar(name = memberName, size = 28.dp, vipTier = 3)
                                Text(memberName, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
                if (latestClub.isJoined) {
                    OutlinedButton(
                        onClick = { onCheckInClub(latestClub.id) },
                        enabled = !latestClub.checkedInToday,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (latestClub.checkedInToday) "Club Checked In Today ✓" else "Club Daily Check-In (+50 Coins)")
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun PostCard(
    post: DynamicPost,
    isOwnPost: Boolean,
    onLike: () -> Unit,
    onComment: () -> Unit,
    onCycleVisibility: () -> Unit,
    onDelete: () -> Unit,
    onReport: () -> Unit
) {
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LigoAvatar(name = post.authorName, size = 42.dp, vipTier = post.vipTier)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(post.authorName, style = MaterialTheme.typography.titleSmall)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        LevelVipBadges(level = post.authorLevel, vipTier = post.vipTier)
                        Text("${post.timestampLabel} • ${post.visibility.label}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(10.dp)) {
                    Text(post.topicTag, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
            }

            Text(post.content, style = MaterialTheme.typography.bodyLarge)

            if (post.mentionedNames.isNotEmpty()) {
                Text(post.mentionedNames.joinToString(" ") { "@$it" }, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }

            if (!post.imageUri.isNullOrBlank()) {
                AsyncImage(model = post.imageUri, contentDescription = post.topicTag, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(14.dp)))
            }

            if (!post.sketchPathsData.isNullOrBlank()) {
                SketchPreviewCanvas(serializedPaths = post.sketchPathsData, modifier = Modifier.fillMaxWidth().height(110.dp))
            } else if (post.hasSketchBadge) {
                Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(10.dp)) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Brush, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("Hand-drawn Dynamic Sketch attached", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(modifier = Modifier.clickable(onClick = onLike).padding(vertical = 4.dp).testTag("like_post_${post.id}"), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(if (post.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = "Like", tint = if (post.isLiked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${post.likesCount}", style = MaterialTheme.typography.labelLarge)
                    }
                    Row(modifier = Modifier.clickable(onClick = onComment).padding(vertical = 4.dp).testTag("comment_post_${post.id}"), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.ChatBubbleOutline, contentDescription = "Comments", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${post.commentsCount}", style = MaterialTheme.typography.labelLarge)
                    }
                }
                if (isOwnPost) {
                    Row {
                        IconButton(onClick = onCycleVisibility, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Default.Public, contentDescription = "Change Visibility", modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Moment", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        }
                    }
                } else {
                    IconButton(onClick = onReport, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Default.Flag, contentDescription = "Report Moment", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ClubCard(club: ClubInfo, onOpen: () -> Unit, onToggleJoin: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(14.dp), modifier = Modifier.size(52.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Groups, contentDescription = club.name, tint = MaterialTheme.colorScheme.onPrimaryContainer) }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(club.name, style = MaterialTheme.typography.titleMedium)
                Text(club.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                Text("${club.tag} • Lv.${club.level} • ${stringResource(R.string.clubs_members, club.memberCount)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(8.dp))
            Button(onClick = onToggleJoin, modifier = Modifier.testTag("join_club_${club.id}")) { Text(stringResource(if (club.isJoined) R.string.clubs_joined else R.string.clubs_join)) }
        }
    }
}

@Composable
private fun CreateMomentDialog(
    friends: List<FriendContact>,
    onDismiss: () -> Unit,
    onPublish: (content: String, topicTag: String, imageUri: String?, sketchData: String?, visibility: PostVisibility, mentions: List<String>) -> Unit
) {
    var content by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("#LigoLive") }
    var visibility by remember { mutableStateOf(PostVisibility.PUBLIC) }
    val selectedMentions = remember { mutableStateListOf<String>() }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var showSketchPad by remember { mutableStateOf(false) }
    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> if (uri != null) pickedUri = uri }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.moments_create)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text(stringResource(R.string.moments_post_hint)) }, minLines = 2, maxLines = 4, modifier = Modifier.testTag("create_moment_content_input"))
                OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text("Topic Tag") }, singleLine = true)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(PostVisibility.entries) { vis ->
                        FilterChip(selected = visibility == vis, onClick = { visibility = vis }, label = { Text(vis.label) })
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(friends, key = { it.id }) { fr ->
                        val active = fr.name in selectedMentions
                        FilterChip(selected = active, onClick = { if (active) selectedMentions.remove(fr.name) else selectedMentions.add(fr.name) }, label = { Text("@${fr.name}") })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.moments_pick_photo))
                    }
                    OutlinedButton(onClick = { showSketchPad = !showSketchPad }) {
                        Icon(Icons.Default.Brush, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.moments_doodle))
                    }
                }
                if (showSketchPad) {
                    val strokeColor = MaterialTheme.colorScheme.secondary
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(96.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .onSizeChanged { canvasSize = it }
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = { pos -> currentStroke = listOf(pos) },
                                    onDrag = { change, _ -> currentStroke = currentStroke + change.position },
                                    onDragEnd = { if (currentStroke.isNotEmpty()) { strokes.add(currentStroke); currentStroke = emptyList() } }
                                )
                            }
                    ) {
                        (strokes + listOf(currentStroke)).forEach { pts ->
                            if (pts.size >= 2) {
                                val path = Path().apply { moveTo(pts.first().x, pts.first().y); pts.drop(1).forEach { lineTo(it.x, it.y) } }
                                drawPath(path, color = strokeColor, style = Stroke(width = 6f, cap = StrokeCap.Round))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (content.isNotBlank() || pickedUri != null || strokes.isNotEmpty()) {
                    val w = canvasSize.width.coerceAtLeast(1).toFloat()
                    val h = canvasSize.height.coerceAtLeast(1).toFloat()
                    val serializedSketch = strokes.takeIf { it.isNotEmpty() }?.joinToString("|") { stroke ->
                        stroke.joinToString(";") { pt -> "${(pt.x / w).coerceIn(0f, 1f)},${(pt.y / h).coerceIn(0f, 1f)}" }
                    }
                    onPublish(content.ifBlank { "Shared a sketch!" }, topic, pickedUri?.toString(), serializedSketch, visibility, selectedMentions.toList())
                }
            }, modifier = Modifier.testTag("publish_moment_button")) { Text(stringResource(R.string.moments_publish)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) } }
    )
}

@Composable
private fun CreateClubDialog(onDismiss: () -> Unit, onCreate: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("Music") }
    var desc by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.clubs_create)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Club Name") }, singleLine = true)
                OutlinedTextField(value = tag, onValueChange = { tag = it }, label = { Text("Category Tag") }, singleLine = true)
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, maxLines = 3)
            }
        },
        confirmButton = { Button(onClick = { onCreate(name, tag, desc) }) { Text(stringResource(R.string.common_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) } }
    )
}

@Composable
private fun PostCommentsSheet(comments: List<PostComment>, onSend: (String) -> Unit) {
    var input by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(R.string.moments_comments, comments.size), style = MaterialTheme.typography.titleLarge)
        LazyColumn(modifier = Modifier.height(220.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(comments, key = { it.id }) { comment ->
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(comment.authorName, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Text(comment.timestampLabel, style = MaterialTheme.typography.labelSmall)
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(comment.content, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = input, onValueChange = { input = it }, placeholder = { Text(stringResource(R.string.moments_add_comment)) }, singleLine = true, modifier = Modifier.weight(1f))
            IconButton(onClick = { if (input.isNotBlank()) { onSend(input); input = "" } }) {
                Icon(Icons.Default.Send, contentDescription = stringResource(R.string.room_send))
            }
        }
    }
}
