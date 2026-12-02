package com.example.data.export

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.data.model.HeadingLevel
import com.example.data.model.ListStyleType
import com.example.data.model.LiteraryDocument
import com.example.data.model.RichTextCodec
import com.example.data.model.TextAlignMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object DocumentExporter {

    suspend fun exportTxt(context: Context, uri: Uri, doc: LiteraryDocument): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val content = buildString {
                    if (doc.title.isNotBlank()) {
                        appendLine(doc.title)
                        appendLine("=".repeat(doc.title.length.coerceAtMost(60)))
                        appendLine()
                    }
                    appendLine("Category: ${doc.category} | Words: ${doc.wordCount}")
                    if (doc.tags.isNotEmpty()) {
                        appendLine("Tags: ${doc.tags.joinToString(", ")}")
                    }
                    appendLine()
                    append(doc.content)
                }
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(content.toByteArray(Charsets.UTF_8))
                } ?: error("Unable to open output stream for TXT export.")
            }
        }

    suspend fun exportPdf(context: Context, uri: Uri, doc: LiteraryDocument): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val pageWidth = 595 // A4 in points
                val pageHeight = 842
                val margin = 56f
                val contentWidth = (pageWidth - margin * 2).toInt()

                val pdf = PdfDocument()
                var pageNumber = 1
                var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                var page = pdf.startPage(pageInfo)
                var canvas = page.canvas
                var y = margin

                val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(38, 26, 20)
                    textSize = 22f
                    typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                }
                val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(110, 88, 74)
                    textSize = 10f
                    typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
                }
                val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(32, 24, 20)
                    textSize = 12.5f
                    typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
                }
                val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(140, 120, 105)
                    textSize = 9f
                    textAlign = Paint.Align.CENTER
                    typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
                }

                fun drawFooter(c: android.graphics.Canvas, pNum: Int) {
                    c.drawText("Sintraverse • Page $pNum", pageWidth / 2f, pageHeight - 28f, footerPaint)
                }

                fun nextPage() {
                    drawFooter(canvas, pageNumber)
                    pdf.finishPage(page)
                    pageNumber++
                    pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                    page = pdf.startPage(pageInfo)
                    canvas = page.canvas
                    y = margin
                }

                // Title
                val safeTitle = doc.title.ifBlank { "Untitled Manuscript" }
                val titleLayout = StaticLayout.Builder
                    .obtain(safeTitle, 0, safeTitle.length, titlePaint, contentWidth)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .build()
                canvas.save()
                canvas.translate(margin, y)
                titleLayout.draw(canvas)
                canvas.restore()
                y += titleLayout.height + 8f

                // Metadata line
                val metaLine = "${doc.category}  •  ${doc.wordCount} words"
                canvas.drawText(metaLine, margin, y + 10f, metaPaint)
                y += 26f

                // Rule divider
                val linePaint = Paint().apply {
                    color = Color.rgb(198, 164, 102)
                    strokeWidth = 1f
                }
                canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
                y += 18f

                val rich = RichTextCodec.decode(doc.richDataJson)
                val paragraphs = doc.content.split("\n")
                paragraphs.forEachIndexed { idx, rawPara ->
                    val paraMeta = rich.paragraphs.find { it.paragraphIndex == idx }
                    val displayPara = when (paraMeta?.listType) {
                        ListStyleType.BULLET -> "•  $rawPara"
                        ListStyleType.NUMBERED -> "${idx + 1}.  $rawPara"
                        else -> rawPara
                    }.ifEmpty { " " }

                    val paint = TextPaint(bodyPaint).apply {
                        when (paraMeta?.heading) {
                            HeadingLevel.H1 -> {
                                textSize = 18f
                                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                            }
                            HeadingLevel.H2 -> {
                                textSize = 15.5f
                                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                            }
                            HeadingLevel.H3 -> {
                                textSize = 13.5f
                                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
                            }
                            else -> {
                                textSize = 12f
                                typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
                            }
                        }
                    }

                    val indentPx = (paraMeta?.indentLevel ?: 0) * 18
                    val availWidth = (contentWidth - indentPx).coerceAtLeast(120)
                    val alignment = when (paraMeta?.alignment) {
                        TextAlignMode.CENTER -> Layout.Alignment.ALIGN_CENTER
                        TextAlignMode.RIGHT -> Layout.Alignment.ALIGN_OPPOSITE
                        else -> Layout.Alignment.ALIGN_NORMAL
                    }

                    val layout = StaticLayout.Builder
                        .obtain(displayPara, 0, displayPara.length, paint, availWidth)
                        .setAlignment(alignment)
                        .setLineSpacing(4f, 1.25f)
                        .build()

                    if (y + layout.height > pageHeight - margin - 20f) {
                        nextPage()
                    }
                    canvas.save()
                    canvas.translate(margin + indentPx, y)
                    layout.draw(canvas)
                    canvas.restore()
                    y += layout.height + 8f
                }

                drawFooter(canvas, pageNumber)
                pdf.finishPage(page)

                context.contentResolver.openOutputStream(uri)?.use { out ->
                    pdf.writeTo(out)
                } ?: error("Unable to open output stream for PDF export.")
                pdf.close()
            }
        }

    suspend fun exportDocx(context: Context, uri: Uri, doc: LiteraryDocument): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val docxBytes = buildDocxPackage(doc)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(docxBytes)
                } ?: error("Unable to open output stream for DOCX export.")
            }
        }

    private fun escapeXml(input: String): String {
        return input
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
    }

    private fun buildDocxPackage(doc: LiteraryDocument): ByteArray {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zip ->
            val contentTypes = """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
                  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
                  <Default Extension="xml" ContentType="application/xml"/>
                  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
                </Types>
            """.trimIndent()

            val rels = """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
                </Relationships>
            """.trimIndent()

            val rich = RichTextCodec.decode(doc.richDataJson)
            val paragraphsXml = StringBuilder()

            // Title paragraph
            val title = escapeXml(doc.title.ifBlank { "Untitled Manuscript" })
            paragraphsXml.append(
                """
                <w:p>
                  <w:pPr><w:spacing w:after="160"/></w:pPr>
                  <w:r>
                    <w:rPr><w:b/><w:sz w:val="36"/><w:rFonts w:ascii="Georgia" w:hAnsi="Georgia"/></w:rPr>
                    <w:t>$title</w:t>
                  </w:r>
                </w:p>
                """.trimIndent()
            )

            // Subtitle metadata
            val subtitle = escapeXml("${doc.category} • ${doc.wordCount} words")
            paragraphsXml.append(
                """
                <w:p>
                  <w:pPr><w:spacing w:after="240"/></w:pPr>
                  <w:r>
                    <w:rPr><w:i/><w:color w:val="6B584A"/><w:sz w:val="20"/></w:rPr>
                    <w:t>$subtitle</w:t>
                  </w:r>
                </w:p>
                """.trimIndent()
            )

            val lines = doc.content.split("\n")
            var charOffset = 0
            lines.forEachIndexed { idx, line ->
                val lineStart = charOffset
                val lineEnd = charOffset + line.length
                val meta = rich.paragraphs.find { it.paragraphIndex == idx }

                val jc = when (meta?.alignment) {
                    TextAlignMode.CENTER -> "center"
                    TextAlignMode.RIGHT -> "right"
                    TextAlignMode.JUSTIFY -> "both"
                    else -> "left"
                }
                val indentTwips = (meta?.indentLevel ?: 0) * 720
                val szVal = when (meta?.heading) {
                    HeadingLevel.H1 -> 32
                    HeadingLevel.H2 -> 28
                    HeadingLevel.H3 -> 24
                    else -> 22
                }
                val isHeadingBold = meta?.heading != null && meta.heading != HeadingLevel.BODY

                val prefix = when (meta?.listType) {
                    ListStyleType.BULLET -> "• "
                    ListStyleType.NUMBERED -> "${idx + 1}. "
                    else -> ""
                }

                // Build runs split by active span boundaries in this line
                val boundaries = sortedSetOf(lineStart, lineEnd)
                rich.spans.forEach { sp ->
                    if (sp.end > lineStart && sp.start < lineEnd) {
                        boundaries.add(sp.start.coerceIn(lineStart, lineEnd))
                        boundaries.add(sp.end.coerceIn(lineStart, lineEnd))
                    }
                }

                val runsXml = StringBuilder()
                if (prefix.isNotEmpty()) {
                    runsXml.append(
                        """<w:r><w:rPr><w:sz w:val="$szVal"/></w:rPr><w:t xml:space="preserve">${escapeXml(prefix)}</w:t></w:r>"""
                    )
                }

                val pts = boundaries.toList()
                if (line.isEmpty()) {
                    runsXml.append("""<w:r><w:t></w:t></w:r>""")
                } else {
                    for (b in 0 until pts.size - 1) {
                        val segStart = pts[b]
                        val segEnd = pts[b + 1]
                        if (segEnd <= segStart) continue
                        val segment = line.substring(segStart - lineStart, segEnd - lineStart)
                        val activeSpans = rich.spans.filter { it.start <= segStart && it.end >= segEnd }
                        val bold = isHeadingBold || activeSpans.any { it.bold }
                        val italic = activeSpans.any { it.italic }
                        val underline = activeSpans.any { it.underline }
                        val fgHex = activeSpans.lastOrNull { it.textColorHex != null }?.textColorHex?.removePrefix("#")?.take(6)

                        val rPr = buildString {
                            append("<w:rPr>")
                            append("""<w:rFonts w:ascii="Georgia" w:hAnsi="Georgia"/>""")
                            append("""<w:sz w:val="$szVal"/>""")
                            if (bold) append("<w:b/>")
                            if (italic) append("<w:i/>")
                            if (underline) append("""<w:u w:val="single"/>""")
                            if (fgHex != null && fgHex.length == 6) append("""<w:color w:val="$fgHex"/>""")
                            append("</w:rPr>")
                        }
                        runsXml.append(
                            """<w:r>$rPr<w:t xml:space="preserve">${escapeXml(segment)}</w:t></w:r>"""
                        )
                    }
                }

                paragraphsXml.append(
                    """
                    <w:p>
                      <w:pPr>
                        <w:jc w:val="$jc"/>
                        ${if (indentTwips > 0) """<w:ind w:left="$indentTwips"/>""" else ""}
                        <w:spacing w:after="140" w:line="300" w:lineRule="auto"/>
                      </w:pPr>
                      $runsXml
                    </w:p>
                    """.trimIndent()
                )
                charOffset = lineEnd + 1
            }

            val documentXml = """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
                  <w:body>
                    $paragraphsXml
                    <w:sectPr>
                      <w:pgSz w:w="12240" w:h="15840"/>
                      <w:pgMar w:top="1440" w:right="1440" w:bottom="1440" w:left="1440"/>
                    </w:sectPr>
                  </w:body>
                </w:document>
            """.trimIndent()

            fun writeEntry(name: String, content: String) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(content.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }

            writeEntry("[Content_Types].xml", contentTypes)
            writeEntry("_rels/.rels", rels)
            writeEntry("word/document.xml", documentXml)
        }
        return baos.toByteArray()
    }
}
