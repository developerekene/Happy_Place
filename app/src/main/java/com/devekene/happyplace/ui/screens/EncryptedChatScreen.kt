package com.devekene.happyplace.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.rememberAsyncImagePainter
import com.devekene.happyplace.data.local.ChatMediaType
import com.devekene.happyplace.data.local.DecryptedMessage
import com.devekene.happyplace.data.local.SafewordLevel
import com.devekene.happyplace.ui.components.VelvetAtmosphericBackground
import com.devekene.happyplace.ui.theme.BloodRedContainer
import com.devekene.happyplace.ui.theme.BloodRedPrimary
import com.devekene.happyplace.ui.theme.HairlineOutline
import com.devekene.happyplace.ui.theme.InkCharcoal
import com.devekene.happyplace.ui.theme.InkMuted
import com.devekene.happyplace.ui.theme.PureWhite
import com.devekene.happyplace.ui.theme.SoftBlushSurface
import kotlinx.coroutines.delay
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EncryptedChatScreen(
    threadTitle: String,
    isGroup: Boolean,
    isMasterSender: Boolean = false,
    currentMood: String,
    safewordLevel: SafewordLevel,
    messages: List<DecryptedMessage>,
    onSendMessage: (String) -> Unit,
    onSendVoiceMessage: (audioPath: String, durationSeconds: Int) -> Unit,
    onSendPhotoMessage: (photoUri: String, caption: String, isViewOnce: Boolean, includeWatermark: Boolean) -> Unit,
    onMarkMessageViewed: (Long) -> Unit,
    onSetSafeword: (SafewordLevel) -> Unit,
    onQuickHide: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var draft by remember { mutableStateOf("") }
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    // Voice recording state
    var isRecording by remember { mutableStateOf(false) }
    var recordSeconds by remember { mutableIntStateOf(0) }
    var activeRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var activeAudioFile by remember { mutableStateOf<File?>(null) }
    var audioStatusNote by remember { mutableStateOf<String?>(null) }

    // Voice playback state
    var playingMessageId by remember { mutableStateOf<Long?>(null) }
    var activePlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    // Photo / View-Once compose & preview state
    var pendingPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var photoCaption by remember { mutableStateOf("") }
    var photoViewOnce by remember { mutableStateOf(true) }
    var photoWatermark by remember { mutableStateOf(true) }
    var inspectingPhotoMsg by remember { mutableStateOf<DecryptedMessage?>(null) }

    val startVoiceRecording: () -> Unit = {
        runCatching {
            val dir = File(context.cacheDir, "voice_whispers").apply { mkdirs() }
            val outFile = File(dir, "whisper_${System.currentTimeMillis()}.m4a")
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(outFile.absolutePath)
                prepare()
                start()
            }
            activeRecorder = recorder
            activeAudioFile = outFile
            recordSeconds = 0
            isRecording = true
            audioStatusNote = null
        }.onFailure {
            audioStatusNote = "Microphone unavailable on this device right now."
            isRecording = false
        }
    }

    val stopVoiceRecordingAndSend: () -> Unit = {
        val duration = recordSeconds.coerceAtLeast(1)
        val outPath = activeAudioFile?.absolutePath
        runCatching {
            activeRecorder?.stop()
            activeRecorder?.release()
        }
        activeRecorder = null
        isRecording = false
        if (!outPath.isNullOrBlank()) {
            onSendVoiceMessage(outPath, duration)
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceRecording()
        } else {
            audioStatusNote = "Microphone permission is needed to record voice whispers."
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingPhotoUri = uri
            photoCaption = ""
            photoViewOnce = true
            photoWatermark = true
        }
    }

    LaunchedEffect(isRecording) {
        while (isRecording) {
            delay(1000L)
            recordSeconds += 1
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { activeRecorder?.release() }
            runCatching { activePlayer?.release() }
        }
    }

    val quickPrompts = if (isMasterSender) {
        listOf(
            "Good girl. Report your headspace.",
            "Well done. Take a slow breath and kneel.",
            "Show me tonight's outfit pick."
        )
    } else {
        listOf(
            "Checking in, Master",
            "I completed my daily protocol",
            "Feeling $currentMood right now"
        )
    }

    VelvetAtmosphericBackground(
        modifier = Modifier
            .fillMaxSize()
            .testTag("encrypted_chat_screen")
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite),
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("chat_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = InkCharcoal
                            )
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = threadTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = InkCharcoal,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = BloodRedPrimary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = when {
                                        isMasterSender -> "Master Private Line"
                                        isGroup -> "Private chat"
                                        else -> "Mood: $currentMood"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BloodRedPrimary
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onQuickHide,
                            modifier = Modifier.testTag("chat_quick_hide_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VisibilityOff,
                                contentDescription = "Quick hide screen",
                                tint = BloodRedPrimary
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                // One-Tap Safeword Bar for submissives; live safety status banner for Master
                if (!isMasterSender) {
                    SafewordControlBar(
                        currentLevel = safewordLevel,
                        onSelectLevel = onSetSafeword,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SoftBlushSurface,
                        border = BorderStroke(1.dp, HairlineOutline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Submissive Safety Status: ${safewordLevel.label} • Replying as Master",
                            style = MaterialTheme.typography.labelMedium,
                            color = BloodRedPrimary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                if (!audioStatusNote.isNullOrBlank()) {
                    Text(
                        text = audioStatusNote!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = BloodRedPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        val isMine = if (isMasterSender) !msg.isFromMe else msg.isFromMe
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (isMine) BloodRedContainer else SoftBlushSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isMine) BloodRedPrimary.copy(alpha = 0.4f) else HairlineOutline
                                ),
                                modifier = Modifier.widthIn(max = 310.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (!isMine) {
                                        Text(
                                            text = msg.senderHandle,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = BloodRedPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    when (msg.mediaType) {
                                        ChatMediaType.VOICE -> {
                                            val isPlayingThis = playingMessageId == msg.id
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier
                                                    .clickable {
                                                        if (isPlayingThis) {
                                                            runCatching { activePlayer?.stop(); activePlayer?.release() }
                                                            activePlayer = null
                                                            playingMessageId = null
                                                        } else if (!msg.mediaUri.isNullOrBlank()) {
                                                            runCatching {
                                                                activePlayer?.release()
                                                                val mp = MediaPlayer().apply {
                                                                    setDataSource(msg.mediaUri)
                                                                    prepare()
                                                                    setOnCompletionListener {
                                                                        playingMessageId = null
                                                                    }
                                                                    start()
                                                                }
                                                                activePlayer = mp
                                                                playingMessageId = msg.id
                                                            }.onFailure {
                                                                audioStatusNote = "Audio preview saved (${msg.audioDurationSec}s)."
                                                            }
                                                        }
                                                    }
                                                    .testTag("chat_voice_bubble_${msg.id}")
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = BloodRedPrimary
                                                ) {
                                                    Icon(
                                                        imageVector = if (isPlayingThis) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                                        contentDescription = if (isPlayingThis) "Stop voice note" else "Play voice note",
                                                        tint = PureWhite,
                                                        modifier = Modifier.padding(8.dp)
                                                    )
                                                }
                                                Column {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Filled.GraphicEq,
                                                            contentDescription = null,
                                                            tint = BloodRedPrimary,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Text(
                                                            text = "Voice Whisper • ${msg.audioDurationSec}s",
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = InkCharcoal,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                    Text(
                                                        text = if (isPlayingThis) "Playing..." else "Tap to listen",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = InkMuted
                                                    )
                                                }
                                            }
                                        }

                                        ChatMediaType.PHOTO -> {
                                            if (msg.isViewOnce && msg.isViewed) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.VisibilityOff,
                                                        contentDescription = null,
                                                        tint = InkMuted,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Text(
                                                        text = "View-once photo expired",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = InkMuted,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                            } else {
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = Color(0xFF21070A),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable { inspectingPhotoMsg = msg }
                                                        .testTag("chat_photo_bubble_${msg.id}")
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(12.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Filled.Visibility,
                                                            contentDescription = "Reveal photo",
                                                            tint = PureWhite
                                                        )
                                                        Column {
                                                            Text(
                                                                text = if (msg.isViewOnce) "View-Once Naughty Photo" else "Private Photo",
                                                                style = MaterialTheme.typography.labelLarge,
                                                                color = PureWhite,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                            Text(
                                                                text = if (msg.isViewOnce) "Tap to reveal once • Disappears after closing" else "Tap to unveil",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = PureWhite.copy(alpha = 0.8f)
                                                            )
                                                        }
                                                    }
                                                }
                                                if (msg.plainText.isNotBlank()) {
                                                    Text(
                                                        text = msg.plainText,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = InkCharcoal
                                                    )
                                                }
                                            }
                                        }

                                        ChatMediaType.TEXT -> {
                                            Text(
                                                text = msg.plainText,
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = InkCharcoal
                                            )
                                        }
                                    }

                                    Text(
                                        text = timeFormatter.format(Date(msg.timestamp)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkMuted
                                    )
                                }
                            }
                        }
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(quickPrompts) { prompt ->
                        SuggestionChip(
                            onClick = { draft = prompt },
                            label = { Text(prompt, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }

                // Composer Row: Photo Picker (View-Once), Voice Recorder, Text Field, Send
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.testTag("chat_attach_photo_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddPhotoAlternate,
                            contentDescription = "Send private or view-once photo",
                            tint = BloodRedPrimary
                        )
                    }

                    IconButton(
                        onClick = {
                            if (isRecording) {
                                stopVoiceRecordingAndSend()
                            } else {
                                val hasMic = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasMic) {
                                    startVoiceRecording()
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        modifier = Modifier.testTag("chat_voice_record_button")
                    ) {
                        Icon(
                            imageVector = if (isRecording) Icons.Filled.Stop else Icons.Filled.Mic,
                            contentDescription = if (isRecording) "Stop and send voice whisper" else "Record voice whisper",
                            tint = BloodRedPrimary
                        )
                    }

                    if (isRecording) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = BloodRedContainer,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 6.dp)
                        ) {
                            Text(
                                text = "Recording whisper... ${recordSeconds}s (tap stop to send)",
                                style = MaterialTheme.typography.labelLarge,
                                color = BloodRedPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)
                            )
                        }
                    } else {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            placeholder = { Text(if (isMasterSender) "Message submissive…" else "Message Master…") },
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BloodRedPrimary,
                                unfocusedBorderColor = HairlineOutline,
                                focusedContainerColor = PureWhite,
                                unfocusedContainerColor = PureWhite
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_message_input")
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))
                    FilledIconButton(
                        onClick = {
                            if (isRecording) {
                                stopVoiceRecordingAndSend()
                            } else if (draft.isNotBlank()) {
                                onSendMessage(draft)
                                draft = ""
                            }
                        },
                        enabled = isRecording || draft.isNotBlank(),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = BloodRedPrimary,
                            contentColor = PureWhite
                        ),
                        modifier = Modifier
                            .size(50.dp)
                            .testTag("chat_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send message"
                        )
                    }
                }
            }
        }
    }

    // Compose View-Once / Watermarked Photo Dialog
    pendingPhotoUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingPhotoUri = null },
            containerColor = PureWhite,
            title = {
                Text(
                    text = if (isMasterSender) "Send Private Photo to Submissive" else "Send Private Photo to Master",
                    color = BloodRedPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Image(
                        painter = rememberAsyncImagePainter(model = uri),
                        contentDescription = "Selected photo preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    OutlinedTextField(
                        value = photoCaption,
                        onValueChange = { photoCaption = it },
                        label = { Text("Teasing caption (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("View-Once Disappearing Photo", style = MaterialTheme.typography.labelLarge, color = InkCharcoal)
                            Text("Expires immediately after viewing", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        }
                        Switch(
                            checked = photoViewOnce,
                            onCheckedChange = { photoViewOnce = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = BloodRedPrimary)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Add Subtle Privacy Watermark", style = MaterialTheme.typography.labelLarge, color = InkCharcoal)
                            Text("Stamps your private handle over the photo", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        }
                        Switch(
                            checked = photoWatermark,
                            onCheckedChange = { photoWatermark = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = BloodRedPrimary)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSendPhotoMessage(uri.toString(), photoCaption, photoViewOnce, photoWatermark)
                        pendingPhotoUri = null
                    }
                ) {
                    Text("Send Photo", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingPhotoUri = null }) {
                    Text("Cancel", color = InkMuted)
                }
            }
        )
    }

    // Reveal Photo / View-Once Modal
    inspectingPhotoMsg?.let { msg ->
        AlertDialog(
            onDismissRequest = {
                if (msg.isViewOnce) onMarkMessageViewed(msg.id)
                inspectingPhotoMsg = null
            },
            containerColor = PureWhite,
            title = {
                Text(
                    text = if (msg.isViewOnce) "View-Once Photo" else "Private Photo",
                    color = BloodRedPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(14.dp))
                    ) {
                        if (!msg.mediaUri.isNullOrBlank()) {
                            Image(
                                painter = rememberAsyncImagePainter(model = msg.mediaUri),
                                contentDescription = "Revealed private photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        if (!msg.watermarkText.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = msg.watermarkText,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite.copy(alpha = 0.72f),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    if (msg.isViewOnce) {
                        Text(
                            text = "Closing this preview will permanently expire the photo.",
                            style = MaterialTheme.typography.labelSmall,
                            color = BloodRedPrimary
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (msg.isViewOnce) onMarkMessageViewed(msg.id)
                        inspectingPhotoMsg = null
                    }
                ) {
                    Text("Close", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
