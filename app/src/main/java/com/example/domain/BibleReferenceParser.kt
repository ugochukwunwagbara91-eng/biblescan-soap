package com.example.domain

import com.example.data.model.BibleCatalog

data class BibleReference(
    val book: String,
    val chapter: Int,
    val verseStart: Int,
    val verseEnd: Int = verseStart,
    val extractedSnippet: String = "",
    val matchReason: String = "Exact reference"
) {
    val formatted: String
        get() = if (verseEnd > verseStart) {
            "$book $chapter:$verseStart-$verseEnd"
        } else {
            "$book $chapter:$verseStart"
        }
}

data class PageScanAnalysis(
    val detectedReferences: List<BibleReference>,
    val detectedHeading: String?,
    val detectedVerseNumbers: List<Int>,
    val rawText: String
)

object BibleReferenceParser {

    // Matches: "John 3:16", "1 Corinthians 13:4-7", "Ps. 23:1", "II Tim 1:7", "Song of Solomon 2:1"
    private val bookPattern = buildList {
        addAll(BibleCatalog.allBooks.map { it.name })
        addAll(BibleCatalog.allBooks.flatMap { it.aliases })
        add("Psalm")
        add("Song of Songs")
    }
        .distinctBy { it.lowercase() }
        .sortedByDescending { it.length }
        .joinToString("|") { Regex.escape(it).replace("\\ ", "\\s+") }

    private val explicitRefRegex = Regex(
        pattern = """\b($bookPattern)\.?\s+(\d{1,3})\s*[:.]\s*(\d{1,3})(?:\s*[-–—]\s*(\d{1,3}))?\b""",
        option = RegexOption.IGNORE_CASE
    )

    // Matches page headings like "PSALM 23", "ROMANS 8", "CHAPTER 3", "JOHN 3"
    private val headingBookChapterRegex = Regex(
        pattern = """\b($bookPattern)\.?\s+(?:chapter\s+)?(\d{1,3})\b(?!\s*[:.]\s*\d)""",
        option = RegexOption.IGNORE_CASE
    )

    // Matches standalone leading verse numbers on lines of a Bible page (e.g. "16 For God so loved...")
    private val verseLineRegex = Regex("""(?m)^\s*(\d{1,3})\s+([A-Z][a-zA-Z'"“‘].{12,})""")

    // Also catches inline verse numbers appearing after sentence punctuation inside a paragraph
    private val inlineVerseRegex = Regex("""(?<=[.!?;”"\n])\s*(\d{1,3})\s+([A-Z][a-zA-Z'"“‘][^0-9]{10,160})""")

    fun parseSingleReference(input: String): BibleReference? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null
        val match = explicitRefRegex.find(trimmed) ?: return null
        return matchToReference(match, trimmed, "Manual input")
    }

    fun analyzeOcrText(rawText: String): PageScanAnalysis {
        if (rawText.isBlank()) {
            return PageScanAnalysis(emptyList(), null, emptyList(), rawText)
        }

        val normalizedText = rawText
            .replace("\u2013", "-")
            .replace("\u2014", "-")
            .replace("\u00A0", " ")

        val results = mutableListOf<BibleReference>()
        val seenKeys = mutableSetOf<String>()

        // 1. Explicit full references (e.g. "John 3:16", "1 Corinthians 13:4-7")
        explicitRefRegex.findAll(normalizedText).forEach { match ->
            val ref = matchToReference(match, normalizedText, "Detected reference")
            if (ref != null && seenKeys.add(ref.formatted.lowercase())) {
                results.add(ref)
            }
        }

        // 2. Detect book + chapter heading (e.g. top of a Bible page: "PSALM 23" or "JOHN 3")
        var headingBook: String? = null
        var headingChapter: Int? = null
        var headingLabel: String? = null

        val headingLines = normalizedText.lines().take(8).joinToString("\n")
        val headingMatch = headingBookChapterRegex.find(headingLines)
            ?: headingBookChapterRegex.find(normalizedText)

        if (headingMatch != null) {
            val rawBook = headingMatch.groupValues[1]
            val chapterNum = headingMatch.groupValues[2].toIntOrNull()
            val bookInfo = BibleCatalog.findBook(rawBook)
            if (bookInfo != null && chapterNum != null && chapterNum in 1..bookInfo.chapters) {
                headingBook = bookInfo.name
                headingChapter = chapterNum
                headingLabel = "${bookInfo.name} $chapterNum"
            }
        } else {
            // Look for just a book name in the top lines + "CHAPTER X"
            val chapterOnlyMatch = Regex("""\bCHAPTER\s+(\d{1,3})\b""", RegexOption.IGNORE_CASE).find(normalizedText)
            if (chapterOnlyMatch != null) {
                val chapterNum = chapterOnlyMatch.groupValues[1].toIntOrNull()
                val bookCandidate = BibleCatalog.allBooks.firstOrNull { book ->
                    Regex("""\b${Regex.escape(book.name)}\b""", RegexOption.IGNORE_CASE).containsMatchIn(headingLines)
                }
                if (bookCandidate != null && chapterNum != null && chapterNum in 1..bookCandidate.chapters) {
                    headingBook = bookCandidate.name
                    headingChapter = chapterNum
                    headingLabel = "${bookCandidate.name} $chapterNum"
                }
            }
        }

        // 3. Extract visible verse numbers and associate them with detected heading
        val verseNumbersFound = linkedMapOf<Int, String>()
        verseLineRegex.findAll(normalizedText).forEach { match ->
            val vNum = match.groupValues[1].toIntOrNull()
            val snippet = match.groupValues[2].trim().take(240)
            if (vNum != null && vNum in 1..176 && !verseNumbersFound.containsKey(vNum)) {
                verseNumbersFound[vNum] = snippet
            }
        }
        inlineVerseRegex.findAll(normalizedText).forEach { match ->
            val vNum = match.groupValues[1].toIntOrNull()
            val snippet = match.groupValues[2].trim().take(240)
            if (vNum != null && vNum in 1..176 && !verseNumbersFound.containsKey(vNum)) {
                verseNumbersFound[vNum] = snippet
            }
        }

        if (headingBook != null && headingChapter != null) {
            if (verseNumbersFound.isNotEmpty()) {
                verseNumbersFound.entries.take(12).forEach { (verseNum, snippet) ->
                    val ref = BibleReference(
                        book = headingBook,
                        chapter = headingChapter,
                        verseStart = verseNum,
                        verseEnd = verseNum,
                        extractedSnippet = snippet,
                        matchReason = "From page heading $headingLabel"
                    )
                    if (seenKeys.add(ref.formatted.lowercase())) {
                        results.add(ref)
                    }
                }
            } else if (results.isEmpty()) {
                // Heading only — offer verse 1 of that chapter
                results.add(
                    BibleReference(
                        book = headingBook,
                        chapter = headingChapter,
                        verseStart = 1,
                        verseEnd = 1,
                        extractedSnippet = extractCleanSnippet(normalizedText),
                        matchReason = "Detected chapter heading"
                    )
                )
            }
        }

        return PageScanAnalysis(
            detectedReferences = results,
            detectedHeading = headingLabel,
            detectedVerseNumbers = verseNumbersFound.keys.sorted(),
            rawText = rawText
        )
    }

    private fun matchToReference(
        match: MatchResult,
        fullText: String,
        reason: String
    ): BibleReference? {
        val rawBook = match.groupValues[1].replace(".", "").trim()
        val bookInfo = BibleCatalog.findBook(rawBook) ?: return null
        val chapter = match.groupValues[2].toIntOrNull() ?: return null
        val verseStart = match.groupValues[3].toIntOrNull() ?: return null
        val rawEnd = match.groupValues.getOrNull(4)?.takeIf { it.isNotBlank() }?.toIntOrNull()
        val verseEnd = if (rawEnd != null && rawEnd >= verseStart && rawEnd <= 176) rawEnd else verseStart

        if (chapter !in 1..bookInfo.chapters || verseStart !in 1..176) return null

        val afterStart = match.range.last + 1
        val snippet = if (afterStart < fullText.length) {
            fullText.substring(afterStart, (afterStart + 240).coerceAtMost(fullText.length))
                .replace(Regex("^\\s*[-:,.)\"]+\\s*"), "")
                .lineSequence()
                .take(4)
                .joinToString(" ")
                .trim()
        } else {
            ""
        }

        return BibleReference(
            book = bookInfo.name,
            chapter = chapter,
            verseStart = verseStart,
            verseEnd = verseEnd,
            extractedSnippet = snippet,
            matchReason = reason
        )
    }

    private fun extractCleanSnippet(text: String): String {
        return text.lines()
            .map { it.trim() }
            .filter { it.length > 15 }
            .take(3)
            .joinToString(" ")
            .take(220)
    }
}
