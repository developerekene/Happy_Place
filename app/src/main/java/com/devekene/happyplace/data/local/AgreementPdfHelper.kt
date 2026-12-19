package com.devekene.happyplace.data.local

import android.content.ContentValues
import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PdfDownloadResult(
    val uri: Uri,
    val displayPath: String,
    val fileName: String
)

object AgreementPdfHelper {

    fun generateAndSaveSignedAgreementPdf(
        context: Context,
        initials: String,
        signatureHash: String,
        signedAtMillis: Long,
        strokes: List<List<Pair<Float, Float>>>,
        padWidth: Float,
        padHeight: Float
    ): Result<PdfDownloadResult> {
        return runCatching {
            val fileName = "HappyPlace_Disclosure_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date(signedAtMillis))}.pdf"
            val localDir = File(context.filesDir, "downloads").apply { mkdirs() }
            val localFile = File(localDir, fileName)

            val nativePdfRendered = runCatching {
                val document = PdfDocument()
                try {
                    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 in points
                    val page = document.startPage(pageInfo)
                    val canvas = page.canvas

                    val bgPaint = Paint().apply { color = Color.WHITE }
                    canvas.drawRect(0f, 0f, 595f, 842f, bgPaint)

                    val bloodRed = Color.rgb(139, 0, 0)
                    val inkDark = Color.rgb(26, 11, 14)
                    val inkMuted = Color.rgb(94, 67, 72)

                    val headerBarPaint = Paint().apply { color = bloodRed }
                    canvas.drawRect(0f, 0f, 595f, 84f, headerBarPaint)

                    val titlePaint = Paint().apply {
                        color = Color.WHITE
                        textSize = 20f
                        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                        isAntiAlias = true
                    }
                    canvas.drawText("HAPPY PLACE — SIGNED DISCLOSURE AGREEMENT", 36f, 44f, titlePaint)

                    val subHeaderPaint = Paint().apply {
                        color = Color.rgb(252, 232, 234)
                        textSize = 11f
                        isAntiAlias = true
                    }
                    canvas.drawText("18+ Consent-First Private Community • Package: com.devekene.happyplace", 36f, 66f, subHeaderPaint)

                    val sectionPaint = Paint().apply {
                        color = bloodRed
                        textSize = 13.5f
                        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        isAntiAlias = true
                    }
                    val bodyPaint = Paint().apply {
                        color = inkDark
                        textSize = 10.5f
                        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                        isAntiAlias = true
                    }
                    val mutedPaint = Paint().apply {
                        color = inkMuted
                        textSize = 9.5f
                        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
                        isAntiAlias = true
                    }

                    var y = 120f
                    val clauses = listOf(
                        "1. 18+ BDSM & Master–Submissive Disclosure" to listOf(
                            "Happy Place is explicitly an adult-only (18+) BDSM application where",
                            "consenting submissives access their Dom as Master and focus on their",
                            "personal wants, desires, kinks, boundaries, and development."
                        ),
                        "2. Safety, SSC / RACK & Aftercare Commitment" to listOf(
                            "All protocols and exploration uphold Safe, Sane, and Consensual (SSC) and",
                            "Risk-Aware Consensual Kink (RACK), honoring hard limits and aftercare."
                        ),
                        "3. Strict Anonymity & Progress-Only Privacy" to listOf(
                            "Other submissives never view your profile or identity—only anonymized",
                            "progress milestones. Unauthorized screenshots or off-platform disclosures",
                            "of Master communications or memories are strictly prohibited."
                        )
                    )

                    clauses.forEach { (heading, lines) ->
                        canvas.drawText(heading, 36f, y, sectionPaint)
                        y += 18f
                        lines.forEach { line ->
                            canvas.drawText(line, 44f, y, bodyPaint)
                            y += 15f
                        }
                        y += 12f
                    }

                    val boxBorderPaint = Paint().apply {
                        color = Color.rgb(226, 204, 208)
                        style = Paint.Style.STROKE
                        strokeWidth = 1.5f
                    }
                    val boxFillPaint = Paint().apply {
                        color = Color.rgb(250, 246, 247)
                        style = Paint.Style.FILL
                    }

                    val metaTop = y + 6f
                    canvas.drawRect(36f, metaTop, 559f, metaTop + 92f, boxFillPaint)
                    canvas.drawRect(36f, metaTop, 559f, metaTop + 92f, boxBorderPaint)

                    val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm:ss z", Locale.getDefault())
                        .format(Date(signedAtMillis))
                    canvas.drawText("SIGNATORY DETAILS & INTEGRITY SEAL", 50f, metaTop + 22f, sectionPaint)
                    canvas.drawText("Legal Initials: ${initials.uppercase()}", 50f, metaTop + 42f, bodyPaint)
                    canvas.drawText("Signed Timestamp: $dateStr", 50f, metaTop + 58f, bodyPaint)
                    canvas.drawText("SHA-256 Digest: ${signatureHash.take(44)}…", 50f, metaTop + 76f, mutedPaint)

                    val sigTop = metaTop + 114f
                    val sigBottom = sigTop + 135f
                    canvas.drawRect(36f, sigTop, 559f, sigBottom, boxFillPaint)
                    canvas.drawRect(36f, sigTop, 559f, sigBottom, boxBorderPaint)
                    canvas.drawText("DIGITAL SIGNATURE", 50f, sigTop + 20f, sectionPaint)

                    val baselinePaint = Paint().apply {
                        color = Color.rgb(180, 150, 155)
                        strokeWidth = 1f
                    }
                    canvas.drawLine(56f, sigBottom - 22f, 539f, sigBottom - 22f, baselinePaint)

                    if (strokes.isNotEmpty() && padWidth > 0f && padHeight > 0f) {
                        val targetW = 480f
                        val targetH = 85f
                        val scale = minOf(targetW / padWidth, targetH / padHeight)
                        val offsetX = 56f
                        val offsetY = sigTop + 26f
                        val sigPaint = Paint().apply {
                            color = bloodRed
                            style = Paint.Style.STROKE
                            strokeWidth = 2.8f
                            strokeCap = Paint.Cap.ROUND
                            strokeJoin = Paint.Join.ROUND
                            isAntiAlias = true
                        }
                        strokes.forEach { pts ->
                            if (pts.size > 1) {
                                val path = Path()
                                path.moveTo(offsetX + pts.first().first * scale, offsetY + pts.first().second * scale)
                                for (i in 1 until pts.size) {
                                    path.lineTo(offsetX + pts[i].first * scale, offsetY + pts[i].second * scale)
                                }
                                canvas.drawPath(path, sigPaint)
                            }
                        }
                    }

                    canvas.drawText(
                        "Generated locally on device by Happy Place • Keep this receipt for your records.",
                        36f,
                        806f,
                        mutedPaint
                    )

                    document.finishPage(page)
                    FileOutputStream(localFile).use { out ->
                        document.writeTo(out)
                    }
                } finally {
                    runCatching { document.close() }
                }
            }.isSuccess

            if (!nativePdfRendered || !localFile.exists() || localFile.length() == 0L) {
                writeMinimalValidPdf(
                    targetFile = localFile,
                    initials = initials,
                    signatureHash = signatureHash,
                    signedAtMillis = signedAtMillis
                )
            }

            val fileProviderUri = runCatching {
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    localFile
                )
            }.getOrElse { Uri.fromFile(localFile) }

            val savedDisplayPath = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                runCatching {
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                        put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                        put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/HappyPlace")
                        put(MediaStore.Downloads.IS_PENDING, 1)
                    }
                    val resolver = context.contentResolver
                    val mediaUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    if (mediaUri != null) {
                        resolver.openOutputStream(mediaUri)?.use { out ->
                            localFile.inputStream().use { input -> input.copyTo(out) }
                        }
                        values.clear()
                        values.put(MediaStore.Downloads.IS_PENDING, 0)
                        resolver.update(mediaUri, values, null, null)
                        "Downloads/HappyPlace/$fileName"
                    } else {
                        "App Downloads/$fileName"
                    }
                }.getOrElse {
                    "App Downloads/$fileName"
                }
            } else {
                "App Downloads/$fileName"
            }

            PdfDownloadResult(
                uri = fileProviderUri,
                displayPath = savedDisplayPath,
                fileName = fileName
            )
        }
    }

    private fun writeMinimalValidPdf(
        targetFile: File,
        initials: String,
        signatureHash: String,
        signedAtMillis: Long
    ) {
        val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date(signedAtMillis))
        val safeInitials = initials.uppercase().replace("(", "").replace(")", "")
        val streamContent = buildString {
            appendLine("BT")
            appendLine("/F1 14 Tf")
            appendLine("50 760 Td")
            appendLine("(HAPPY PLACE - SIGNED DISCLOSURE AGREEMENT) Tj")
            appendLine("0 -24 Td")
            appendLine("/F1 11 Tf")
            appendLine("(Legal Initials: $safeInitials) Tj")
            appendLine("0 -18 Td")
            appendLine("(Signed At: $dateStr) Tj")
            appendLine("0 -18 Td")
            appendLine("(SHA-256 Digest: ${signatureHash.take(40)}) Tj")
            appendLine("ET")
        }
        val streamBytes = streamContent.toByteArray(Charsets.US_ASCII)
        val pdfText = buildString {
            append("%PDF-1.4\n")
            append("1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n")
            append("2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n")
            append("3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >> endobj\n")
            append("4 0 obj << /Length ${streamBytes.size} >>\nstream\n")
            append(streamContent)
            append("endstream endobj\n")
            append("5 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\n")
            append("trailer << /Root 1 0 R >>\n%%EOF\n")
        }
        targetFile.writeBytes(pdfText.toByteArray(Charsets.US_ASCII))
    }
}
