package com.devekene.happyplace.ui.screens

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.devekene.happyplace.data.local.AnonymousSubProgressEntity
import com.devekene.happyplace.data.local.AppGateState
import com.devekene.happyplace.data.local.AppNotificationEntity
import com.devekene.happyplace.data.local.ChatThreadSummary
import com.devekene.happyplace.data.local.CustomPlayItemEntity
import com.devekene.happyplace.data.local.DevotionRewardEntity
import com.devekene.happyplace.data.local.KinkChecklistEntity
import com.devekene.happyplace.data.local.KinkConsentStatus
import com.devekene.happyplace.data.local.MasterDirectiveEntity
import com.devekene.happyplace.data.local.MemoryTagEntity
import com.devekene.happyplace.data.local.MoodLogEntity
import com.devekene.happyplace.data.local.ProfileVisibility
import com.devekene.happyplace.data.local.RitualEventEntity
import com.devekene.happyplace.data.local.SafewordLevel
import com.devekene.happyplace.data.local.SelfFocusCategory
import com.devekene.happyplace.data.local.SelfFocusEntryEntity
import com.devekene.happyplace.data.local.TimedChallengeEntity
import com.devekene.happyplace.data.local.UserProfileEntity
import com.devekene.happyplace.data.local.VaultMediaEntity
import com.devekene.happyplace.store.MasterChatReadiness
import com.devekene.happyplace.ui.components.VelvetAtmosphericBackground
import com.devekene.happyplace.ui.navigation.MainTab
import com.devekene.happyplace.ui.theme.BloodRedPrimary
import com.devekene.happyplace.ui.theme.HairlineOutline
import com.devekene.happyplace.ui.theme.PureWhite
import com.devekene.happyplace.ui.theme.SoftBlushSurface

@Composable
fun MainTabsScreen(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    gateState: AppGateState,
    userProfile: UserProfileEntity?,
    masterReadiness: MasterChatReadiness,
    selfFocusEntries: List<SelfFocusEntryEntity>,
    anonymousSubProgress: List<AnonymousSubProgressEntity>,
    masterDirectives: List<MasterDirectiveEntity>,
    chatThreads: List<ChatThreadSummary>,
    memories: List<MemoryTagEntity>,
    notifications: List<AppNotificationEntity>,
    vaultMedia: List<VaultMediaEntity>,
    kinkChecklist: List<KinkChecklistEntity>,
    timedChallenges: List<TimedChallengeEntity>,
    devotionRewards: List<DevotionRewardEntity>,
    ritualEvents: List<RitualEventEntity>,
    customPlayItems: List<CustomPlayItemEntity>,
    moodLogs: List<MoodLogEntity>,
    statusBanner: String?,
    onClearStatusBanner: () -> Unit,
    onOpenMasterChat: () -> Unit,
    onOpenAftercare: () -> Unit,
    onQuickHide: () -> Unit,
    onSetCurrentMood: (String) -> Unit,
    onSetSafeword: (SafewordLevel) -> Unit,
    onCompleteDare: (String, Int) -> Unit,
    onAddCustomPlayItem: (itemType: String, title: String, instructions: String, kink: String, pts: Int) -> Unit,
    onCompleteTimedChallenge: (TimedChallengeEntity, String?, String?) -> Unit,
    onAddVaultMedia: (title: String, caption: String, folder: String, uri: String) -> Unit,
    onDeleteVaultMedia: (Long) -> Unit,
    onUpdateKinkStatus: (Long, KinkConsentStatus) -> Unit,
    onAddCustomKink: (String, String, KinkConsentStatus) -> Unit,
    onAddReward: (title: String, description: String, pointsCost: Int) -> Unit,
    onRedeemReward: (DevotionRewardEntity) -> Unit,
    onSetBratLevel: (Int) -> Unit,
    onConsequenceDrawn: (String) -> Unit,
    onSignSceneAgreement: (String, Boolean) -> Unit,
    onCompleteSubDropCheckIn: (String) -> Unit,
    onStartSafetyTimer: (Int, String, String) -> Unit,
    onConfirmSafetyTimerSafe: () -> Unit,
    onAddRitual: (title: String, day: String, time: String, category: String) -> Unit,
    onToggleRitual: (RitualEventEntity) -> Unit,
    onDeleteRitual: (Long) -> Unit,
    onUpdateDiscreetMode: (enabled: Boolean, coverTitle: String?) -> Unit,
    onToggleLauncherIconDisguise: (Boolean) -> Unit,
    onSetShakeToHide: (Boolean) -> Unit,
    onSetHaptics: (Boolean) -> Unit,
    onUpdateAutoLockMinutes: (Int) -> Unit,
    onSetPrivacyPin: (String?) -> Unit,
    onLockWithPinNow: () -> Unit,
    onCompleteKyc: (fullName: String, idType: String, idPhotoUri: String) -> Unit,
    onAddSelfFocusEntry: (
        category: SelfFocusCategory,
        title: String,
        reflectionNote: String,
        focusLevel: String
    ) -> Unit,
    onToggleSelfFocusCompleted: (SelfFocusEntryEntity) -> Unit,
    onDeleteSelfFocusEntry: (Long) -> Unit,
    onToggleMasterDirectiveCompleted: (MasterDirectiveEntity) -> Unit,
    onAddMemoryTag: (
        title: String,
        note: String,
        placeLabel: String,
        latitude: Double?,
        longitude: Double?,
        moodTag: String,
        privacyLevel: String,
        photoUri: String?
    ) -> Unit,
    onDeleteMemory: (Long) -> Unit,
    onUpdateVisibility: (ProfileVisibility) -> Unit,
    onUpdateFullProfile: (
        handle: String,
        displayName: String,
        bio: String,
        interestsCsv: String,
        boundariesNote: String,
        city: String,
        roleFocus: String,
        visibility: ProfileVisibility,
        biometricLocked: Boolean
    ) -> Unit,
    onUpdatePrivacySettings: (
        privateMode: Boolean?,
        screenshotProtection: Boolean?,
        hideDistance: Boolean?,
        locationConsent: Boolean?
    ) -> Unit,
    onMarkNotificationRead: (Long) -> Unit,
    onMarkAllNotificationsRead: () -> Unit,
    onLockSanctuary: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val unreadCount = notifications.count { !it.isRead }

    LaunchedEffect(statusBanner) {
        if (!statusBanner.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusBanner)
            onClearStatusBanner()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 700.dp

        VelvetAtmosphericBackground(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.navigationBars,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavRail) {
                        Column {
                            HorizontalDivider(color = HairlineOutline, thickness = 1.dp)
                            NavigationBar(
                                containerColor = PureWhite,
                                tonalElevation = 0.dp
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = selectedTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { onSelectTab(tab) },
                                        icon = {
                                            TabIcon(tab = tab, selected = selected, unreadCount = unreadCount)
                                        },
                                        label = { Text(tab.label) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = PureWhite,
                                            selectedTextColor = BloodRedPrimary,
                                            indicatorColor = BloodRedPrimary,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag("bottom_tab_${tab.route}")
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavRail) {
                        NavigationRail(
                            containerColor = SoftBlushSurface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = selectedTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { onSelectTab(tab) },
                                    icon = {
                                        TabIcon(tab = tab, selected = selected, unreadCount = unreadCount)
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = PureWhite,
                                        selectedTextColor = BloodRedPrimary,
                                        indicatorColor = BloodRedPrimary,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("rail_tab_${tab.route}")
                                )
                            }
                        }
                    }

                    when (selectedTab) {
                        MainTab.DASHBOARD -> DashboardTab(
                            gateState = gateState,
                            userProfile = userProfile,
                            masterReadiness = masterReadiness,
                            selfFocusEntries = selfFocusEntries,
                            anonymousSubProgress = anonymousSubProgress,
                            masterDirectives = masterDirectives,
                            chatThreads = chatThreads,
                            memories = memories,
                            onOpenMasterChat = onOpenMasterChat,
                            onNavigateToProfile = { onSelectTab(MainTab.PROFILE) },
                            onNavigateToPlay = { onSelectTab(MainTab.PLAY) },
                            onOpenAftercare = onOpenAftercare,
                            onQuickHide = onQuickHide,
                            onSetCurrentMood = onSetCurrentMood,
                            onAddSelfFocusEntry = onAddSelfFocusEntry,
                            onToggleSelfFocusCompleted = onToggleSelfFocusCompleted,
                            onDeleteSelfFocusEntry = onDeleteSelfFocusEntry,
                            onToggleMasterDirectiveCompleted = onToggleMasterDirectiveCompleted,
                            onAddMemoryTag = onAddMemoryTag,
                            onDeleteMemory = onDeleteMemory
                        )
                        MainTab.PLAY -> PlayStudioTab(
                            gateState = gateState,
                            userProfile = userProfile,
                            selfFocusEntries = selfFocusEntries,
                            vaultMedia = vaultMedia,
                            kinkChecklist = kinkChecklist,
                            timedChallenges = timedChallenges,
                            devotionRewards = devotionRewards,
                            ritualEvents = ritualEvents,
                            customPlayItems = customPlayItems,
                            moodLogs = moodLogs,
                            onQuickHide = onQuickHide,
                            onSetSafeword = onSetSafeword,
                            onOpenAftercare = onOpenAftercare,
                            onCompleteDare = onCompleteDare,
                            onAddCustomPlayItem = onAddCustomPlayItem,
                            onSavePromptToFantasies = onAddSelfFocusEntry,
                            onOpenMasterChat = onOpenMasterChat,
                            onCompleteTimedChallenge = onCompleteTimedChallenge,
                            onAddVaultMedia = onAddVaultMedia,
                            onDeleteVaultMedia = onDeleteVaultMedia,
                            onUpdateKinkStatus = onUpdateKinkStatus,
                            onAddCustomKink = onAddCustomKink,
                            onAddReward = onAddReward,
                            onRedeemReward = onRedeemReward,
                            onSetBratLevel = onSetBratLevel,
                            onConsequenceDrawn = onConsequenceDrawn,
                            onSignSceneAgreement = onSignSceneAgreement,
                            onCompleteSubDropCheckIn = onCompleteSubDropCheckIn,
                            onStartSafetyTimer = onStartSafetyTimer,
                            onConfirmSafetyTimerSafe = onConfirmSafetyTimerSafe,
                            onAddRitual = onAddRitual,
                            onToggleRitual = onToggleRitual,
                            onDeleteRitual = onDeleteRitual
                        )
                        MainTab.PROFILE -> ProfileTab(
                            gateState = gateState,
                            userProfile = userProfile,
                            onUpdateVisibility = onUpdateVisibility,
                            onCompleteKyc = onCompleteKyc,
                            onUpdateFullProfile = onUpdateFullProfile
                        )
                        MainTab.NOTIFICATIONS -> NotificationsTab(
                            notifications = notifications,
                            onMarkRead = onMarkNotificationRead,
                            onMarkAllRead = onMarkAllNotificationsRead
                        )
                        MainTab.SETTINGS -> SettingsTab(
                            gateState = gateState,
                            onUpdatePrivacySettings = onUpdatePrivacySettings,
                            onUpdateDiscreetMode = onUpdateDiscreetMode,
                            onToggleLauncherIconDisguise = onToggleLauncherIconDisguise,
                            onSetShakeToHide = onSetShakeToHide,
                            onSetHaptics = onSetHaptics,
                            onTriggerQuickHide = onQuickHide,
                            onUpdateAutoLockMinutes = onUpdateAutoLockMinutes,
                            onSetPrivacyPin = onSetPrivacyPin,
                            onLockWithPinNow = onLockWithPinNow,
                            onLockSanctuary = onLockSanctuary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TabIcon(tab: MainTab, selected: Boolean, unreadCount: Int) {
    val icon = when (tab) {
        MainTab.DASHBOARD -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        MainTab.PLAY -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
        MainTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
        MainTab.NOTIFICATIONS -> if (selected) Icons.Filled.Notifications else Icons.Outlined.Notifications
        MainTab.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
    }
    if (tab == MainTab.NOTIFICATIONS && unreadCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = BloodRedPrimary,
                    contentColor = PureWhite
                ) {
                    Text(unreadCount.coerceAtMost(99).toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = tab.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = tab.label)
    }
}
