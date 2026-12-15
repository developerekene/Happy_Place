package com.devekene.happyplace.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.devekene.happyplace.R
import com.devekene.happyplace.ui.components.SanctuaryOutlinedButton
import com.devekene.happyplace.ui.components.SanctuaryPrimaryButton
import com.devekene.happyplace.ui.components.StepProgressPill
import com.devekene.happyplace.ui.components.VelvetAtmosphericBackground
import com.devekene.happyplace.store.AgreementPdfUiState
import com.devekene.happyplace.ui.theme.BloodRedPrimary
import com.devekene.happyplace.ui.theme.CrimsonAlert
import com.devekene.happyplace.ui.theme.CrimsonAlertContainer
import com.devekene.happyplace.ui.theme.HairlineOutline
import com.devekene.happyplace.ui.theme.InkCharcoal
import com.devekene.happyplace.ui.theme.InkMuted
import com.devekene.happyplace.ui.theme.PureWhite
import com.devekene.happyplace.ui.theme.SoftBlushElevated
import com.devekene.happyplace.ui.theme.SoftBlushSurface
import com.devekene.happyplace.ui.theme.VerifiedEmerald
import com.devekene.happyplace.ui.theme.VerifiedEmeraldContainer

@Composable
fun AgreementScreen(
    pdfUiState: AgreementPdfUiState,
    onDownloadPdf: (
        initials: String,
        strokes: List<List<Pair<Float, Float>>>,
        padWidth: Float,
        padHeight: Float
    ) -> Unit,
    onAgreementSigned: (initials: String, signaturePayload: String) -> Unit
) {
    val context = LocalContext.current
    var doc1Accepted by remember { mutableStateOf(false) }
    var doc2Accepted by remember { mutableStateOf(false) }
    var doc3Accepted by remember { mutableStateOf(false) }
    var initials by remember { mutableStateOf("") }

    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var padSize by remember { mutableStateOf(IntSize.Zero) }
    var viewerStatus by remember { mutableStateOf<String?>(null) }

    val totalPoints = strokes.sumOf { it.size } + currentStroke.size
    val canSign = doc1Accepted && doc2Accepted && doc3Accepted &&
        initials.trim().length >= 2 && totalPoints >= 5

    VelvetAtmosphericBackground(
        modifier = Modifier
            .fillMaxSize()
            .testTag("agreement_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                StepProgressPill(
                    stepText = "Disclosure Agreement • One-Time Step",
                    icon = Icons.Filled.Gavel
                )

                Text(
                    text = stringResource(id = R.string.agreement_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = InkCharcoal
                )

                Text(
                    text = stringResource(id = R.string.agreement_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted
                )

                AgreementDocumentCard(
                    title = stringResource(id = R.string.agreement_doc_1_title),
                    body = stringResource(id = R.string.agreement_doc_1_body),
                    checked = doc1Accepted,
                    onCheckedChange = { doc1Accepted = it },
                    checkboxTag = "agreement_doc_1_check"
                )

                AgreementDocumentCard(
                    title = stringResource(id = R.string.agreement_doc_2_title),
                    body = stringResource(id = R.string.agreement_doc_2_body),
                    checked = doc2Accepted,
                    onCheckedChange = { doc2Accepted = it },
                    checkboxTag = "agreement_doc_2_check"
                )

                AgreementDocumentCard(
                    title = stringResource(id = R.string.agreement_doc_3_title),
                    body = stringResource(id = R.string.agreement_doc_3_body),
                    checked = doc3Accepted,
                    onCheckedChange = { doc3Accepted = it },
                    checkboxTag = "agreement_doc_3_check"
                )

                OutlinedTextField(
                    value = initials,
                    onValueChange = { if (it.length <= 6) initials = it.uppercase() },
                    label = { Text(stringResource(id = R.string.agreement_initials_label)) },
                    placeholder = { Text("e.g. A.V.") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BloodRedPrimary,
                        unfocusedBorderColor = HairlineOutline,
                        focusedLabelColor = BloodRedPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("agreement_initials_input")
                )

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                    border = BorderStroke(1.dp, HairlineOutline)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Draw,
                                    contentDescription = null,
                                    tint = BloodRedPrimary
                                )
                                Text(
                                    text = stringResource(id = R.string.agreement_signature_label),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkCharcoal
                                )
                            }
                            TextButton(
                                onClick = {
                                    strokes.clear()
                                    currentStroke = emptyList()
                                },
                                modifier = Modifier.testTag("agreement_clear_signature_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "Clear signature",
                                    tint = BloodRedPrimary
                                )
                                Text(
                                    text = stringResource(id = R.string.agreement_clear_signature),
                                    color = BloodRedPrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(PureWhite)
                                .onSizeChanged { padSize = it }
                                .testTag("agreement_signature_pad")
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragStart = { offset ->
                                            currentStroke = listOf(offset)
                                        },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            currentStroke = currentStroke + change.position
                                        },
                                        onDragEnd = {
                                            if (currentStroke.isNotEmpty()) {
                                                strokes.add(currentStroke)
                                                currentStroke = emptyList()
                                            }
                                        },
                                        onDragCancel = {
                                            if (currentStroke.isNotEmpty()) {
                                                strokes.add(currentStroke)
                                                currentStroke = emptyList()
                                            }
                                        }
                                    )
                                }
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawLine(
                                    color = HairlineOutline,
                                    start = Offset(24f, size.height - 32f),
                                    end = Offset(size.width - 24f, size.height - 32f),
                                    strokeWidth = 2f
                                )
                                val allStrokes = strokes + listOf(currentStroke)
                                allStrokes.forEach { pts ->
                                    if (pts.size > 1) {
                                        val path = Path().apply {
                                            moveTo(pts.first().x, pts.first().y)
                                            for (i in 1 until pts.size) {
                                                lineTo(pts[i].x, pts[i].y)
                                            }
                                        }
                                        drawPath(
                                            path = path,
                                            color = BloodRedPrimary,
                                            style = Stroke(
                                                width = 5f,
                                                cap = StrokeCap.Round,
                                                join = StrokeJoin.Round
                                            )
                                        )
                                    }
                                }
                            }

                            if (totalPoints == 0) {
                                Text(
                                    text = "Sign here with your finger",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkMuted.copy(alpha = 0.7f),
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }
                        }
                    }
                }

                // Download Signed PDF section
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                    border = BorderStroke(1.dp, HairlineOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Save Signed Disclosure PDF",
                            style = MaterialTheme.typography.titleMedium,
                            color = BloodRedPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Download a signed PDF copy of this disclosure agreement directly to your phone's Downloads folder.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted
                        )

                        if (pdfUiState.isGenerating) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = BloodRedPrimary,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.height(22.dp)
                                )
                                Text(
                                    text = "Generating signed PDF document…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkCharcoal
                                )
                            }
                        }

                        pdfUiState.errorMessage?.let { err ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = CrimsonAlertContainer)
                            ) {
                                Text(
                                    text = err,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CrimsonAlert,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        pdfUiState.downloadedPdf?.let { pdf ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = VerifiedEmeraldContainer),
                                border = BorderStroke(1.dp, VerifiedEmerald.copy(alpha = 0.35f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "PDF Downloaded",
                                            tint = VerifiedEmerald
                                        )
                                        Text(
                                            text = "PDF Saved to Device",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = VerifiedEmerald,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = pdf.displayPath,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkCharcoal
                                    )
                                    TextButton(
                                        onClick = {
                                            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                                                setDataAndType(pdf.uri, "application/pdf")
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            runCatching {
                                                context.startActivity(viewIntent)
                                            }.onFailure {
                                                viewerStatus = "PDF saved at ${pdf.displayPath}. Install a PDF viewer app to open directly."
                                            }
                                        },
                                        modifier = Modifier.testTag("agreement_open_pdf_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.OpenInNew,
                                            contentDescription = null,
                                            tint = VerifiedEmerald
                                        )
                                        Text(
                                            text = " Open Downloaded PDF",
                                            color = VerifiedEmerald,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    viewerStatus?.let { note ->
                                        Text(
                                            text = note,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkMuted
                                        )
                                    }
                                }
                            }
                        }

                        SanctuaryOutlinedButton(
                            text = if (pdfUiState.downloadedPdf != null) {
                                "Re-Download Signed PDF"
                            } else {
                                "Download Signed PDF to Phone"
                            },
                            enabled = canSign && !pdfUiState.isGenerating,
                            icon = Icons.Filled.Download,
                            testTag = "agreement_download_pdf_button",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                val mappedStrokes = (strokes + listOf(currentStroke))
                                    .filter { it.size > 1 }
                                    .map { stroke -> stroke.map { it.x to it.y } }
                                onDownloadPdf(
                                    initials,
                                    mappedStrokes,
                                    padSize.width.toFloat().coerceAtLeast(300f),
                                    padSize.height.toFloat().coerceAtLeast(150f)
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                SanctuaryPrimaryButton(
                    text = stringResource(id = R.string.agreement_sign_cta),
                    enabled = canSign,
                    icon = Icons.Filled.Verified,
                    testTag = "agreement_submit_button",
                    onClick = {
                        val summary = "pts=$totalPoints;strokes=${strokes.size}"
                        onAgreementSigned(initials, summary)
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun AgreementDocumentCard(
    title: String,
    body: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    checkboxTag: String
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (checked) SoftBlushElevated else SoftBlushSurface
        ),
        border = BorderStroke(
            1.dp,
            if (checked) BloodRedPrimary.copy(alpha = 0.65f) else HairlineOutline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = BloodRedPrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Checkbox(
                    checked = checked,
                    onCheckedChange = onCheckedChange,
                    colors = CheckboxDefaults.colors(
                        checkedColor = BloodRedPrimary,
                        checkmarkColor = PureWhite,
                        uncheckedColor = HairlineOutline
                    ),
                    modifier = Modifier.testTag(checkboxTag)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted
            )
        }
    }
}
