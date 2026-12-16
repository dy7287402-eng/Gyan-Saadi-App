package com.example.data.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.remote.SavedNoteRemote
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

object PdfExporter {

    private const val PAGE_WIDTH = 595   // A4 at 72 dpi
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 44f
    private const val CONTENT_WIDTH = (PAGE_WIDTH - MARGIN * 2).toInt()

    fun exportNotesToUri(
        context: Context,
        notes: List<SavedNoteRemote>,
        studentName: String,
        classNumber: Int,
        targetUri: Uri
    ): Boolean {
        return try {
            context.contentResolver.openOutputStream(targetUri)?.use { out ->
                writeNotesPdf(notes, studentName, classNumber, out)
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    fun exportNotesToShareableUri(
        context: Context,
        notes: List<SavedNoteRemote>,
        studentName: String,
        classNumber: Int
    ): Uri? {
        return try {
            val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val file = File(dir, "GyanSaathi_Class${classNumber}_Notes.pdf")
            FileOutputStream(file).use { out ->
                writeNotesPdf(notes, studentName, classNumber, out)
            }
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun writeNotesPdf(
        notes: List<SavedNoteRemote>,
        studentName: String,
        classNumber: Int,
        output: OutputStream
    ) {
        val doc = PdfDocument()
        var pageNum = 1
        var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
        var page = doc.startPage(pageInfo)
        var canvas = page.canvas

        val headerPaint = Paint().apply {
            color = Color.rgb(30, 58, 138) // Royal Indigo
            style = Paint.Style.FILL
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(254, 243, 199)
            textSize = 11f
        }
        val sectionTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(30, 58, 138)
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(17, 24, 39)
            textSize = 11.5f
        }
        val mutedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(75, 85, 99)
            textSize = 10.5f
        }
        val dividerPaint = Paint().apply {
            color = Color.rgb(217, 119, 6)
            strokeWidth = 1.5f
        }

        // Draw first-page banner
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 78f, headerPaint)
        canvas.drawText("DK Gyan Saathi AI Classes — Digital Library", MARGIN, 34f, titlePaint)
        canvas.drawText("Student: $studentName  |  Bihar Board Class $classNumber Revision Notes", MARGIN, 56f, subtitlePaint)

        var y = 104f

        fun newPage() {
            doc.finishPage(page)
            pageNum++
            pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
            page = doc.startPage(pageInfo)
            canvas = page.canvas
            y = MARGIN + 10f
        }

        fun drawWrapped(text: String, paint: TextPaint, extraSpace: Float = 8f) {
            val layout = StaticLayout.Builder
                .obtain(text, 0, text.length, paint, CONTENT_WIDTH)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(3f, 1.15f)
                .build()
            if (y + layout.height > PAGE_HEIGHT - MARGIN) {
                newPage()
            }
            canvas.save()
            canvas.translate(MARGIN, y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height + extraSpace
        }

        if (notes.isEmpty()) {
            drawWrapped(
                "कोई सहेजा गया नोट नहीं मिला। कक्षा से किसी अध्याय को Digital Library में सहेजें।\nNo saved notes yet.",
                bodyPaint
            )
        } else {
            notes.forEachIndexed { index, note ->
                if (y > PAGE_HEIGHT - 130f) newPage()
                drawWrapped("${index + 1}. [${note.subjectName}] ${note.titleHi}", sectionTitlePaint, 3f)
                drawWrapped(note.titleEn, mutedPaint, 6f)
                drawWrapped(note.contentHi, bodyPaint, 5f)
                drawWrapped(note.contentEn, mutedPaint, 10f)
                canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, dividerPaint)
                y += 14f
            }
        }

        doc.finishPage(page)
        doc.writeTo(output)
        doc.close()
    }
}
