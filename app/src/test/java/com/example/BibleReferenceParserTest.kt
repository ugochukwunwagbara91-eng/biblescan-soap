package com.example

import com.example.domain.BibleReferenceParser
import com.example.domain.SoapStudyEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BibleReferenceParserTest {

    @Test
    fun parsesExplicitSingleAndRangeReferences() {
        val john = BibleReferenceParser.parseSingleReference("John 3:16")
        assertNotNull(john)
        assertEquals("John", john?.book)
        assertEquals(3, john?.chapter)
        assertEquals(16, john?.verseStart)

        val psalm = BibleReferenceParser.parseSingleReference("Psalm 23:1")
        assertNotNull(psalm)
        assertEquals("Psalms 23:1", psalm?.formatted)

        val cor = BibleReferenceParser.parseSingleReference("1 Corinthians 13:4-7")
        assertNotNull(cor)
        assertEquals("1 Corinthians 13:4-7", cor?.formatted)
    }

    @Test
    fun analyzesOcrPageWithMultipleReferences() {
        val ocr = """
            PROMISES OF HOPE
            Romans 8:28 And we know that all things work together for good
            Also see Philippians 4:6-7 for peace in prayer.
        """.trimIndent()
        val result = BibleReferenceParser.analyzeOcrText(ocr)
        assertTrue(result.detectedReferences.any { it.formatted == "Romans 8:28" })
        assertTrue(result.detectedReferences.any { it.formatted == "Philippians 4:6-7" })
    }

    @Test
    fun detectsBookChapterHeadingAndVerseNumbers() {
        val ocr = """
            PSALM 23
            1 The LORD is my shepherd; I shall not want.
            2 He maketh me to lie down in green pastures.
        """.trimIndent()
        val result = BibleReferenceParser.analyzeOcrText(ocr)
        assertEquals("Psalms 23", result.detectedHeading)
        assertTrue(result.detectedReferences.any { it.formatted == "Psalms 23:1" })
        assertTrue(result.detectedReferences.any { it.formatted == "Psalms 23:2" })
    }

    @Test
    fun generatesCuratedAndFallbackSoapStudies() {
        val curated = SoapStudyEngine.generate(
            reference = "John 3:16",
            book = "John",
            chapter = 3,
            scriptureText = "For God so loved the world, that he gave his only begotten Son..."
        )
        assertTrue(curated.contextSummary.contains("Nicodemus"))
        assertTrue(curated.prayerGuide.isNotBlank())

        val fallback = SoapStudyEngine.generate(
            reference = "Psalms 100:5",
            book = "Psalms",
            chapter = 100,
            scriptureText = "For the LORD is good; his mercy is everlasting; and his truth endureth to all generations."
        )
        assertTrue(fallback.keyWords.contains("Mercy", ignoreCase = true))
        assertTrue(fallback.observationGuide.contains("Psalms 100:5"))
    }
}
