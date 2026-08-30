package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfile
import com.example.ui.theme.LocalThemeProperties
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ThemeAdaptiveHeader(
    title: String,
    noteCount: Int,
    userProfile: UserProfile,
    isGridView: Boolean,
    onToggleView: () -> Unit,
    onSearchClick: () -> Unit,
    onSortClick: () -> Unit,
    onProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val themeProps = LocalThemeProperties.current

    when (themeProps.headerStyle) {
        "SLEEK" -> {
            SleekHeader(
                title = title,
                noteCount = noteCount,
                userProfile = userProfile,
                isGridView = isGridView,
                onToggleView = onToggleView,
                onSearchClick = onSearchClick,
                onSortClick = onSortClick,
                onProfileClick = onProfileClick,
                onSettingsClick = onSettingsClick,
                modifier = modifier
            )
        }
        "MINIMAL" -> {
            MinimalHeader(
                title = title,
                noteCount = noteCount,
                userProfile = userProfile,
                isGridView = isGridView,
                onToggleView = onToggleView,
                onSearchClick = onSearchClick,
                onSortClick = onSortClick,
                onProfileClick = onProfileClick,
                onSettingsClick = onSettingsClick,
                modifier = modifier
            )
        }
        "SAMSUNG" -> {
            SamsungHeader(
                title = title,
                noteCount = noteCount,
                userProfile = userProfile,
                isGridView = isGridView,
                onToggleView = onToggleView,
                onSearchClick = onSearchClick,
                onSortClick = onSortClick,
                onProfileClick = onProfileClick,
                onSettingsClick = onSettingsClick,
                modifier = modifier
            )
        }
        "CREATIVE" -> {
            CreativeHeader(
                title = title,
                noteCount = noteCount,
                userProfile = userProfile,
                isGridView = isGridView,
                onToggleView = onToggleView,
                onSearchClick = onSearchClick,
                onSortClick = onSortClick,
                onProfileClick = onProfileClick,
                onSettingsClick = onSettingsClick,
                modifier = modifier
            )
        }
        else -> {
            MaterialHeader(
                title = title,
                noteCount = noteCount,
                userProfile = userProfile,
                isGridView = isGridView,
                onToggleView = onToggleView,
                onSearchClick = onSearchClick,
                onSortClick = onSortClick,
                onProfileClick = onProfileClick,
                onSettingsClick = onSettingsClick,
                modifier = modifier
            )
        }
    }
}

// 0. SLEEK INTERFACE HEADER
@Composable
fun SleekHeader(
    title: String,
    noteCount: Int,
    userProfile: UserProfile,
    isGridView: Boolean,
    onToggleView: () -> Unit,
    onSearchClick: () -> Unit,
    onSortClick: () -> Unit,
    onProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp)
    ) {
        // User Profile & Action Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile Info (Left)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable(onClick = onProfileClick)
                    .testTag("profile_section_header")
            ) {
                UserAvatarButton(
                    userProfile = userProfile,
                    onClick = onProfileClick,
                    modifier = Modifier.size(42.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = userProfile.displayName.ifBlank { "Your Name" },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "LOCAL PROFILE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            letterSpacing = 1.4.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Sleek Action Buttons (Right)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // View toggle
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(36.dp)
                ) {
                    IconButton(onClick = onToggleView, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = if (isGridView) Icons.Default.ViewList else Icons.Default.GridView,
                            contentDescription = "Toggle Grid/List View",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Sort
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(36.dp)
                ) {
                    IconButton(onClick = onSortClick, modifier = Modifier.size(36.dp).testTag("sort_button")) {
                        Icon(
                            imageVector = Icons.Default.Sort,
                            contentDescription = "Sort Notes",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Settings
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(36.dp)
                ) {
                    IconButton(onClick = onSettingsClick, modifier = Modifier.size(36.dp).testTag("settings_header_button")) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Status & Note Count Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Offline Active Pill
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFDCFCE7), // Soft Emerald Green
                border = BorderStroke(1.dp, Color(0xFFBBF7D0))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF16A34A))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "OFFLINE-FIRST ACTIVE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            letterSpacing = 1.2.sp
                        ),
                        color = Color(0xFF15803D)
                    )
                }
            }

            // Note count badge
            Text(
                text = "$noteCount saved locally",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Sleek Search Bar Trigger
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onSearchClick)
                .testTag("search_bar_trigger")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Search notes, checklists, tags...",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// 1. MINIMAL HEADER
@Composable
fun MinimalHeader(
    title: String,
    noteCount: Int,
    userProfile: UserProfile,
    isGridView: Boolean,
    onToggleView: () -> Unit,
    onSearchClick: () -> Unit,
    onSortClick: () -> Unit,
    onProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp,
                        fontSize = 20.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$noteCount notes / offline",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onSearchClick, modifier = Modifier.testTag("search_button")) {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.onSurface)
                }
                IconButton(onClick = onSortClick, modifier = Modifier.testTag("sort_button")) {
                    Icon(Icons.Default.Sort, contentDescription = "Sort", tint = MaterialTheme.colorScheme.onSurface)
                }
                IconButton(onClick = onToggleView) {
                    Icon(if (isGridView) Icons.Default.ViewList else Icons.Default.GridView, contentDescription = "Toggle View", tint = MaterialTheme.colorScheme.onSurface)
                }
                UserAvatarButton(userProfile = userProfile, onClick = onProfileClick)
            }
        }
    }
}

// 2. MATERIAL HEADER
@Composable
fun MaterialHeader(
    title: String,
    noteCount: Int,
    userProfile: UserProfile,
    isGridView: Boolean,
    onToggleView: () -> Unit,
    onSearchClick: () -> Unit,
    onSortClick: () -> Unit,
    onProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // App bar top
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = "✨", fontSize = 18.sp)
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Local On-Device",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onSortClick, modifier = Modifier.testTag("sort_button")) {
                    Icon(Icons.Default.Sort, contentDescription = "Sort")
                }
                IconButton(onClick = onToggleView) {
                    Icon(if (isGridView) Icons.Default.ViewList else Icons.Default.GridView, contentDescription = "View")
                }
                UserAvatarButton(userProfile = userProfile, onClick = onProfileClick)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Search Bar Pill
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onSearchClick)
                .testTag("search_bar_trigger")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Search notes, checklists, tags...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// 3. SAMSUNG-INSPIRED ONE-HAND REACH HEADER
@Composable
fun SamsungHeader(
    title: String,
    noteCount: Int,
    userProfile: UserProfile,
    isGridView: Boolean,
    onToggleView: () -> Unit,
    onSearchClick: () -> Unit,
    onSortClick: () -> Unit,
    onProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 12.dp)
    ) {
        // Small Top Action Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "OmniNotes",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onSortClick) {
                    Icon(Icons.Default.Sort, contentDescription = "Sort")
                }
                IconButton(onClick = onToggleView) {
                    Icon(if (isGridView) Icons.Default.ViewList else Icons.Default.GridView, contentDescription = "View")
                }
                UserAvatarButton(userProfile = userProfile, onClick = onProfileClick)
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Large One-Hand Reach Heading
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(
                    text = "All Notes",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$noteCount saved locally",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .size(44.dp)
                    .clickable(onClick = onSearchClick)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

// 4. CREATIVE JOURNAL HEADER
@Composable
fun CreativeHeader(
    title: String,
    noteCount: Int,
    userProfile: UserProfile,
    isGridView: Boolean,
    onToggleView: () -> Unit,
    onSearchClick: () -> Unit,
    onSortClick: () -> Unit,
    onProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateStr = remember {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Surface(
                    shape = RoundedCornerShape(topStart = 8.dp, topEnd = 2.dp, bottomEnd = 8.dp, bottomStart = 2.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = dateStr.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Personal Notebook",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onSearchClick) {
                    Icon(Icons.Default.Search, contentDescription = "Search")
                }
                IconButton(onClick = onSortClick) {
                    Icon(Icons.Default.Sort, contentDescription = "Sort")
                }
                IconButton(onClick = onToggleView) {
                    Icon(if (isGridView) Icons.Default.ViewList else Icons.Default.GridView, contentDescription = "View")
                }
                UserAvatarButton(userProfile = userProfile, onClick = onProfileClick)
            }
        }
    }
}

@Composable
fun UserAvatarButton(
    userProfile: UserProfile,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val avatarEmoji = when (userProfile.avatarId) {
        "avatar_2" -> "🚀"
        "avatar_3" -> "🌿"
        "avatar_4" -> "🦊"
        "avatar_5" -> "🎨"
        "avatar_6" -> "💡"
        else -> "✍️"
    }

    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
        modifier = modifier
            .size(38.dp)
            .clickable(onClick = onClick)
            .testTag("profile_avatar_button")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = avatarEmoji, fontSize = 18.sp)
        }
    }
}
