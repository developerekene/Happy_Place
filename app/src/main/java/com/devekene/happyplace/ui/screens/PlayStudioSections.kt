package com.devekene.happyplace.ui.screens

import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.devekene.happyplace.R
import com.devekene.happyplace.data.local.BratConsequenceItem
import com.devekene.happyplace.data.local.DevotionRewardEntity
import com.devekene.happyplace.data.local.KinkChecklistEntity
import com.devekene.happyplace.data.local.KinkConsentStatus
import com.devekene.happyplace.data.local.RitualEventEntity
import com.devekene.happyplace.data.local.VaultMediaEntity
import com.devekene.happyplace.ui.components.SanctuaryOutlinedButton
import com.devekene.happyplace.ui.components.SanctuaryPrimaryButton
import com.devekene.happyplace.ui.theme.BloodRedContainer
import com.devekene.happyplace.ui.theme.BloodRedPrimary
import com.devekene.happyplace.ui.theme.HairlineOutline
import com.devekene.happyplace.ui.theme.InkCharcoal
import com.devekene.happyplace.ui.theme.InkMuted
import com.devekene.happyplace.ui.theme.PureWhite
import com.devekene.happyplace.ui.theme.SoftBlushElevated
import com.devekene.happyplace.ui.theme.SoftBlushSurface
import com.devekene.happyplace.ui.theme.VerifiedEmerald
import com.devekene.happyplace.ui.theme.VerifiedEmeraldContainer
import com.devekene.happyplace.ui.theme.WarningAmber
import com.devekene.happyplace.ui.theme.WarningAmberContainer
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun SensualMediaVaultSection(
    vaultMedia: List<VaultMediaEntity>,
    onAddVaultMedia: (title: String, caption: String, category: String, uri: String) -> Unit,
    onDeleteVaultMedia: (Long) -> Unit
) {
    val revealedMap = remember { mutableStateMapOf<Long, Boolean>() }
    var pendingPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var photoTitle by remember { mutableStateOf("") }
    var photoCaption by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingPhotoUri = uri
            photoTitle = ""
            photoCaption = ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .testTag("sensual_vault_section"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Blurred Sensual Media Vault",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkCharcoal,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Every naughty image stays blurred until you tap to unveil it.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
            TextButton(
                onClick = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.testTag("vault_add_photo_button")
            ) {
                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = "Add photo", tint = BloodRedPrimary)
                Text(" Add", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
            }
        }

        vaultMedia.forEach { item ->
            val isRevealed = revealedMap[item.id] == true
            val drawableRes = resolveBundledVaultDrawable(item.bundledResName)

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                border = BorderStroke(1.dp, HairlineOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                            .clickable { revealedMap[item.id] = !isRevealed }
                            .testTag("vault_media_tile_${item.id}")
                    ) {
                        val imageMod = if (!isRevealed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            Modifier.fillMaxSize().blur(24.dp)
                        } else {
                            Modifier.fillMaxSize()
                        }

                        if (drawableRes != null) {
                            Image(
                                painter = painterResource(id = drawableRes),
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                modifier = imageMod
                            )
                        } else if (!item.imageUri.isNullOrBlank()) {
                            Image(
                                painter = rememberAsyncImagePainter(model = item.imageUri),
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                modifier = imageMod
                            )
                        }

                        if (!isRevealed) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xD91A0609)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = BloodRedPrimary
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Visibility,
                                                contentDescription = "Reveal image",
                                                tint = PureWhite,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "Tap to Unveil",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = PureWhite,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Private 18+ Vault • Blurred for discretion",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = InkCharcoal.copy(alpha = 0.72f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.VisibilityOff,
                                        contentDescription = "Tap to blur again",
                                        tint = PureWhite,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Tap to Blur",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = item.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = BloodRedPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = InkCharcoal,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = item.caption,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted
                            )
                        }
                        if (item.bundledResName == null) {
                            IconButton(onClick = { onDeleteVaultMedia(item.id) }) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Delete photo",
                                    tint = InkMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    pendingPhotoUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingPhotoUri = null },
            containerColor = PureWhite,
            title = {
                Text("Add to Sensual Vault", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Your photo will stay blurred by default behind a tap-to-reveal veil.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                    OutlinedTextField(
                        value = photoTitle,
                        onValueChange = { photoTitle = it },
                        label = { Text("Title") },
                        placeholder = { Text("e.g. Satin Lace Tease") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = photoCaption,
                        onValueChange = { photoCaption = it },
                        label = { Text("Private note") },
                        placeholder = { Text("For Master's eyes only...") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onAddVaultMedia(photoTitle, photoCaption, "My Private Photos", uri.toString())
                        pendingPhotoUri = null
                    }
                ) {
                    Text("Save Blurred", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingPhotoUri = null }) {
                    Text("Cancel", color = InkMuted)
                }
            }
        )
    }
}

private fun resolveBundledVaultDrawable(name: String?): Int? = when (name) {
    "img_sensual_silk" -> R.drawable.img_sensual_silk
    "img_sensual_blindfold" -> R.drawable.img_sensual_blindfold
    "img_sensual_boudoir" -> R.drawable.img_sensual_boudoir
    "img_sensual_candlelight" -> R.drawable.img_sensual_candlelight
    else -> null
}

@Composable
fun KinkChecklistSection(
    items: List<KinkChecklistEntity>,
    onUpdateStatus: (Long, KinkConsentStatus) -> Unit,
    onAddCustomKink: (String, String, KinkConsentStatus) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .testTag("kink_checklist_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Yes / Maybe / Hard-Limit List",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkCharcoal,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Anything marked Hard Limit is automatically excluded from all games and dares.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
            TextButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.testTag("kink_checklist_add_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add kink", tint = BloodRedPrimary)
                Text(" Add", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
            }
        }

        items.forEach { item ->
            val current = runCatching { KinkConsentStatus.valueOf(item.status) }
                .getOrDefault(KinkConsentStatus.MAYBE)

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                border = BorderStroke(1.dp, HairlineOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = InkCharcoal,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = item.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KinkConsentStatus.entries.forEach { status ->
                            val selected = current == status
                            val selectedColor = when (status) {
                                KinkConsentStatus.YES -> VerifiedEmerald
                                KinkConsentStatus.MAYBE -> WarningAmber
                                KinkConsentStatus.HARD_LIMIT -> BloodRedPrimary
                            }
                            FilterChip(
                                selected = selected,
                                onClick = { onUpdateStatus(item.id, status) },
                                label = { Text(status.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = selectedColor,
                                    selectedLabelColor = PureWhite
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("kink_${item.id}_${status.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Sensory") }
        var chosenStatus by remember { mutableStateOf(KinkConsentStatus.YES) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = PureWhite,
            title = { Text("Add to Kink Checklist", color = BloodRedPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Kink, scene, or preference") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Category") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        KinkConsentStatus.entries.forEach { status ->
                            FilterChip(
                                selected = chosenStatus == status,
                                onClick = { chosenStatus = status },
                                label = { Text(status.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BloodRedPrimary,
                                    selectedLabelColor = PureWhite
                                )
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = name.isNotBlank(),
                    onClick = {
                        onAddCustomKink(name, category, chosenStatus)
                        showAddDialog = false
                    }
                ) {
                    Text("Save", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = InkMuted)
                }
            }
        )
    }
}

@Composable
fun BratMeterAndJarSection(
    bratLevel: Int,
    safeConsequences: List<BratConsequenceItem>,
    onSetBratLevel: (Int) -> Unit,
    onConsequenceDrawn: (String) -> Unit
) {
    var sliderValue by remember(bratLevel) { mutableStateOf(bratLevel.toFloat()) }
    var drawnItem by remember { mutableStateOf<BratConsequenceItem?>(null) }

    val bratLabel = when {
        sliderValue < 25f -> "Sweet & Obedient"
        sliderValue < 55f -> "Playfully Cheeky"
        sliderValue < 80f -> "Teasing Brat"
        else -> "Maximum Trouble (Needs Taming)"
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
        border = BorderStroke(1.2.dp, BloodRedPrimary.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .testTag("brat_meter_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = BloodRedPrimary)
                    Text(
                        text = "Brat Meter & Consequence Jar",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkCharcoal,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "${sliderValue.roundToInt()}%",
                    style = MaterialTheme.typography.titleMedium,
                    color = BloodRedPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "Current vibe: $bratLabel",
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted
            )

            Slider(
                value = sliderValue,
                onValueChange = { sliderValue = it },
                onValueChangeFinished = { onSetBratLevel(sliderValue.roundToInt()) },
                valueRange = 0f..100f,
                colors = SliderDefaults.colors(
                    thumbColor = BloodRedPrimary,
                    activeTrackColor = BloodRedPrimary,
                    inactiveTrackColor = SoftBlushElevated
                )
            )

            SanctuaryPrimaryButton(
                text = "Draw from the Consequence Jar",
                icon = Icons.Filled.Shuffle,
                testTag = "brat_jar_draw_button",
                onClick = {
                    if (safeConsequences.isNotEmpty()) {
                        val picked = safeConsequences[Random.nextInt(safeConsequences.size)]
                        drawnItem = picked
                        onConsequenceDrawn(picked.title)
                    }
                }
            )

            drawnItem?.let { item ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, BloodRedPrimary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = BloodRedPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = item.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkCharcoal
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DevotionRewardsSection(
    devotionPoints: Int,
    rewards: List<DevotionRewardEntity>,
    onRedeemReward: (DevotionRewardEntity) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .testTag("devotion_rewards_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Devotion Rewards ($devotionPoints pts available)",
            style = MaterialTheme.typography.titleLarge,
            color = InkCharcoal,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Earn points from daily protocols, dares, and timers—then unlock Master treats.",
            style = MaterialTheme.typography.bodySmall,
            color = InkMuted
        )

        rewards.forEach { reward ->
            val canAfford = devotionPoints >= reward.pointsCost
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (reward.isUnlocked) VerifiedEmeraldContainer else SoftBlushSurface
                ),
                border = BorderStroke(
                    1.dp,
                    if (reward.isUnlocked) VerifiedEmerald.copy(alpha = 0.45f) else HairlineOutline
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (reward.isUnlocked) Icons.Filled.CheckCircle else Icons.Filled.CardGiftcard,
                                contentDescription = null,
                                tint = if (reward.isUnlocked) VerifiedEmerald else BloodRedPrimary
                            )
                            Text(
                                text = reward.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = InkCharcoal,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (reward.isUnlocked) VerifiedEmerald else BloodRedContainer
                        ) {
                            Text(
                                text = if (reward.isUnlocked) "Unlocked" else "${reward.pointsCost} pts",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (reward.isUnlocked) PureWhite else BloodRedPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = reward.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )

                    if (!reward.isUnlocked) {
                        SanctuaryOutlinedButton(
                            text = if (canAfford) "Redeem for ${reward.pointsCost} pts" else "Need ${reward.pointsCost - devotionPoints} more pts",
                            icon = if (canAfford) Icons.Filled.CardGiftcard else Icons.Filled.Lock,
                            enabled = canAfford,
                            testTag = "redeem_reward_${reward.id}",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onRedeemReward(reward) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RitualCalendarSection(
    rituals: List<RitualEventEntity>,
    onAddRitual: (title: String, day: String, time: String, category: String) -> Unit,
    onToggleRitual: (RitualEventEntity) -> Unit,
    onDeleteRitual: (Long) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .testTag("ritual_calendar_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Ritual & Scene Calendar",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkCharcoal,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Plan outfit nights, evening check-ins, and special play sessions.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
            TextButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.testTag("ritual_add_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add ritual", tint = BloodRedPrimary)
                Text(" Add", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
            }
        }

        rituals.forEach { ritual ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (ritual.isCompleted) VerifiedEmeraldContainer else SoftBlushSurface
                ),
                border = BorderStroke(
                    1.dp,
                    if (ritual.isCompleted) VerifiedEmerald.copy(alpha = 0.45f) else HairlineOutline
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(onClick = { onToggleRitual(ritual) }) {
                        Icon(
                            imageVector = if (ritual.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                            contentDescription = "Toggle ritual done",
                            tint = if (ritual.isCompleted) VerifiedEmerald else BloodRedPrimary
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${ritual.dayLabel} • ${ritual.timeLabel} • ${ritual.category}",
                            style = MaterialTheme.typography.labelSmall,
                            color = BloodRedPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = ritual.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = InkCharcoal,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    IconButton(onClick = { onDeleteRitual(ritual.id) }) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete ritual", tint = InkMuted)
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var day by remember { mutableStateOf("Friday") }
        var time by remember { mutableStateOf("10:00 PM") }
        var category by remember { mutableStateOf("Scene Night") }
        val dayChoices = listOf("Tonight", "Tomorrow", "Friday", "Saturday", "Sunday")

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = PureWhite,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = BloodRedPrimary)
                    Text("Schedule Ritual or Scene", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("What are you planning?") },
                        placeholder = { Text("e.g. Blindfold & Silk Tease Night") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        dayChoices.forEach { d ->
                            FilterChip(
                                selected = day == d,
                                onClick = { day = d },
                                label = { Text(d) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BloodRedPrimary,
                                    selectedLabelColor = PureWhite
                                )
                            )
                        }
                    }
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it },
                        label = { Text("Time") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Theme / Category") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = title.isNotBlank(),
                    onClick = {
                        onAddRitual(title, day, time, category)
                        showAddDialog = false
                    }
                ) {
                    Text("Save", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = InkMuted)
                }
            }
        )
    }
}
