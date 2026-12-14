package ru.vlyashuk.roadbuddy.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import roadbuddy.sharedui.generated.resources.Res
import roadbuddy.sharedui.generated.resources.auth_email
import roadbuddy.sharedui.generated.resources.cancel
import roadbuddy.sharedui.generated.resources.ic_email
import roadbuddy.sharedui.generated.resources.ic_photo_camera
import roadbuddy.sharedui.generated.resources.logout
import roadbuddy.sharedui.generated.resources.logout_confirm_desc
import roadbuddy.sharedui.generated.resources.logout_confirm_title
import roadbuddy.sharedui.generated.resources.profile_account_section
import roadbuddy.sharedui.generated.resources.profile_account_subtitle
import roadbuddy.sharedui.generated.resources.profile_active_help
import roadbuddy.sharedui.generated.resources.profile_avatar_content_description
import roadbuddy.sharedui.generated.resources.profile_change_avatar
import roadbuddy.sharedui.generated.resources.profile_completed_requests
import roadbuddy.sharedui.generated.resources.profile_created_requests
import roadbuddy.sharedui.generated.resources.profile_email_unknown
import roadbuddy.sharedui.generated.resources.profile_stats_section
import roadbuddy.sharedui.generated.resources.profile_title
import roadbuddy.sharedui.generated.resources.retry
import ru.vlyashuk.roadbuddy.presentation.components.RoadBuddyButton
import ru.vlyashuk.roadbuddy.presentation.components.RoadBuddyCard
import ru.vlyashuk.roadbuddy.theme.RoadBuddyTheme

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }
    val pickAvatar = rememberAvatarPicker(onAvatarPicked = viewModel::onAvatarPicked)

    Scaffold(
        containerColor = RoadBuddyTheme.colors.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.profile_title),
                        style = RoadBuddyTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            )
        }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { viewModel.refresh() },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = RoadBuddyTheme.spacing.medium)
                    .padding(bottom = RoadBuddyTheme.spacing.large),
                verticalArrangement = Arrangement.spacedBy(RoadBuddyTheme.spacing.medium)
            ) {
                ProfileHeader(
                    email = state.user?.email,
                    avatarBase64 = state.user?.avatarBase64,
                    isUploadingAvatar = state.isUploadingAvatar,
                    onPickAvatar = {
                        if (!state.isUploadingAvatar) pickAvatar()
                    }
                )

                Text(
                    text = stringResource(Res.string.profile_stats_section),
                    style = RoadBuddyTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = RoadBuddyTheme.colors.onSurface
                )

                if (state.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = RoadBuddyTheme.spacing.medium),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = RoadBuddyTheme.colors.primary,
                            strokeWidth = 2.dp
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(RoadBuddyTheme.spacing.small)
                    ) {
                        ProfileStatCard(
                            value = state.createdRequests,
                            label = stringResource(Res.string.profile_created_requests),
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatCard(
                            value = state.activeHelp,
                            label = stringResource(Res.string.profile_active_help),
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatCard(
                            value = state.completedRequests,
                            label = stringResource(Res.string.profile_completed_requests),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }


                if (state.error != null) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = state.error.orEmpty(),
                            color = RoadBuddyTheme.colors.error,
                            style = RoadBuddyTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                        TextButton(onClick = { viewModel.refresh() }) {
                            Text(
                                text = stringResource(Res.string.retry),
                                color = RoadBuddyTheme.colors.primary
                            )
                        }
                    }
                }

                RoadBuddyCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(RoadBuddyTheme.spacing.medium),
                        verticalArrangement = Arrangement.spacedBy(RoadBuddyTheme.spacing.small)
                    ) {
                        Text(
                            text = stringResource(Res.string.profile_account_section),
                            style = RoadBuddyTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = RoadBuddyTheme.colors.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(RoadBuddyTheme.spacing.small)
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_email),
                                contentDescription = null,
                                tint = RoadBuddyTheme.colors.primary
                            )
                            Column {
                                Text(
                                    text = stringResource(Res.string.auth_email),
                                    style = RoadBuddyTheme.typography.labelMedium,
                                    color = RoadBuddyTheme.colors.onSurfaceVariant
                                )
                                Text(
                                    text = state.user?.email
                                        ?: stringResource(Res.string.profile_email_unknown),
                                    style = RoadBuddyTheme.typography.bodyLarge,
                                    color = RoadBuddyTheme.colors.onSurface
                                )
                            }
                        }
                    }
                }

                RoadBuddyButton(
                    text = stringResource(Res.string.logout),
                    onClick = { showLogoutDialog = true },
                    isLoading = state.isSigningOut,
                    enabled = !state.isSigningOut,
                    containerColor = RoadBuddyTheme.colors.error,
                    contentColor = RoadBuddyTheme.colors.onError
                )
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text(
                    text = stringResource(Res.string.logout_confirm_title),
                    style = RoadBuddyTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = stringResource(Res.string.logout_confirm_desc),
                    style = RoadBuddyTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.signOut()
                    }
                ) {
                    Text(
                        text = stringResource(Res.string.logout),
                        color = RoadBuddyTheme.colors.error,
                        style = RoadBuddyTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(
                        text = stringResource(Res.string.cancel),
                        style = RoadBuddyTheme.typography.labelLarge.copy(
                            color = RoadBuddyTheme.colors.onSurfaceVariant
                        )
                    )
                }
            }
        )
    }
}

@OptIn(ExperimentalEncodingApi::class)
@Composable
private fun ProfileHeader(
    email: String?,
    avatarBase64: String?,
    isUploadingAvatar: Boolean,
    onPickAvatar: () -> Unit
) {
    val avatarBytes = remember(avatarBase64) {
        avatarBase64
            ?.takeIf { it.isNotBlank() }
            ?.let { encoded -> runCatching { Base64.Default.decode(encoded) }.getOrNull() }
    }
    RoadBuddyCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(RoadBuddyTheme.spacing.large),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(RoadBuddyTheme.spacing.small)
        ) {
            Box(modifier = Modifier.size(88.dp)) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(CircleShape)
                        .background(RoadBuddyTheme.colors.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = avatarInitial(email),
                        style = RoadBuddyTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = RoadBuddyTheme.colors.onPrimaryContainer
                    )
                    if (avatarBytes != null) {
                        AsyncImage(
                            model = avatarBytes,
                            contentDescription = stringResource(
                                Res.string.profile_avatar_content_description
                            ),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                    }
                    if (isUploadingAvatar) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    RoadBuddyTheme.colors.scrim.copy(alpha = 0.4f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(28.dp),
                                color = RoadBuddyTheme.colors.onPrimary,
                                strokeWidth = 2.dp
                            )
                        }
                    }
                }
                Surface(
                    onClick = onPickAvatar,
                    enabled = !isUploadingAvatar,
                    shape = CircleShape,
                    color = RoadBuddyTheme.colors.primary,
                    contentColor = RoadBuddyTheme.colors.onPrimary,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(30.dp)
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_photo_camera),
                        contentDescription = stringResource(Res.string.profile_change_avatar),
                        modifier = Modifier.padding(7.dp)
                    )
                }
            }

            Text(
                text = email ?: stringResource(Res.string.profile_email_unknown),
                style = RoadBuddyTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = RoadBuddyTheme.colors.onSurface,
                textAlign = TextAlign.Center
            )

            Text(
                text = stringResource(Res.string.profile_account_subtitle),
                style = RoadBuddyTheme.typography.bodySmall,
                color = RoadBuddyTheme.colors.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ProfileStatCard(
    value: Int,
    label: String,
    modifier: Modifier = Modifier
) {
    RoadBuddyCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = RoadBuddyTheme.spacing.medium,
                    horizontal = RoadBuddyTheme.spacing.small
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(RoadBuddyTheme.spacing.extraSmall)
        ) {
            Text(
                text = value.toString(),
                style = RoadBuddyTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = RoadBuddyTheme.colors.primary
            )
            Text(
                text = label,
                style = RoadBuddyTheme.typography.labelSmall,
                color = RoadBuddyTheme.colors.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun avatarInitial(email: String?): String =
    email?.trim()?.take(1)?.uppercase().orEmpty().ifEmpty { "?" }

