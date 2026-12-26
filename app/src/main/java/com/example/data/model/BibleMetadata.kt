package com.example.data.model

data class BibleBookInfo(
    val name: String,
    val testament: String, // "OT" or "NT"
    val chapters: Int,
    val category: String,
    val author: String,
    val historicalContext: String,
    val aliases: List<String> = emptyList()
)

object BibleCatalog {
    val allBooks: List<BibleBookInfo> = listOf(
        // Old Testament (39)
        BibleBookInfo("Genesis", "OT", 50, "Law (Pentateuch)", "Moses", "Reveals God's creation, covenant beginnings, and faithfulness to the patriarchs.", listOf("gen", "gn")),
        BibleBookInfo("Exodus", "OT", 40, "Law (Pentateuch)", "Moses", "Records God delivering Israel from bondage and revealing His holy presence.", listOf("exod", "ex", "exo")),
        BibleBookInfo("Leviticus", "OT", 27, "Law (Pentateuch)", "Moses", "Calls God's people to holiness, worship, and atonement.", listOf("lev", "lv")),
        BibleBookInfo("Numbers", "OT", 36, "Law (Pentateuch)", "Moses", "Traces Israel's wilderness journey and God's patient provision.", listOf("num", "nm", "nu")),
        BibleBookInfo("Deuteronomy", "OT", 34, "Law (Pentateuch)", "Moses", "Moses' farewell exhortation to love and obey God wholeheartedly.", listOf("deut", "dt")),
        BibleBookInfo("Joshua", "OT", 24, "History", "Joshua", "Spoken as Israel stepped into the Promised Land, urging bold obedience and trust.", listOf("josh", "jos")),
        BibleBookInfo("Judges", "OT", 21, "History", "Traditional: Samuel", "Shows human frailty met by God's rescuing mercy whenever His people cry out.", listOf("judg", "jdg")),
        BibleBookInfo("Ruth", "OT", 4, "History", "Unknown", "A portrait of loyal love and God's quiet providence over ordinary lives.", listOf("rth", "ru")),
        BibleBookInfo("1 Samuel", "OT", 31, "History", "Samuel / Nathan / Gad", "Follows Israel's transition from judges to kings, emphasizing a heart devoted to God.", listOf("1sam", "1sa", "1 sam", "i sam", "i samuel", "1st samuel")),
        BibleBookInfo("2 Samuel", "OT", 24, "History", "Nathan / Gad", "Chronicles David's reign, God's covenant promises, and grace after repentance.", listOf("2sam", "2sa", "2 sam", "ii sam", "ii samuel", "2nd samuel")),
        BibleBookInfo("1 Kings", "OT", 22, "History", "Traditional: Jeremiah", "Contrasts faithful devotion with divided hearts across Israel's kings.", listOf("1kgs", "1ki", "1 kings", "i kings", "1st kings")),
        BibleBookInfo("2 Kings", "OT", 25, "History", "Traditional: Jeremiah", "Traces prophetic warnings and God's sovereign faithfulness through exile.", listOf("2kgs", "2ki", "2 kings", "ii kings", "2nd kings")),
        BibleBookInfo("1 Chronicles", "OT", 29, "History", "Traditional: Ezra", "Encourages returning exiles by recalling God's enduring covenant with David.", listOf("1chr", "1ch", "1 chr", "i chr", "1st chronicles")),
        BibleBookInfo("2 Chronicles", "OT", 36, "History", "Traditional: Ezra", "Highlights worship, repentance, and God's readiness to heal humble hearts.", listOf("2chr", "2ch", "2 chr", "ii chr", "2nd chronicles")),
        BibleBookInfo("Ezra", "OT", 10, "History", "Ezra", "Celebrates the restoration of God's temple and devotion to Scripture.", listOf("ezr")),
        BibleBookInfo("Nehemiah", "OT", 13, "History", "Nehemiah", "Models prayerful leadership while rebuilding Jerusalem's walls and community.", listOf("neh", "ne")),
        BibleBookInfo("Esther", "OT", 10, "History", "Unknown", "Demonstrates God's hidden hand protecting His people for 'such a time as this.'", listOf("est", "esth")),
        BibleBookInfo("Job", "OT", 42, "Wisdom & Poetry", "Unknown", "Wrestles honestly with suffering before encountering the majestic wisdom of God.", listOf("jb")),
        BibleBookInfo("Psalms", "OT", 150, "Wisdom & Poetry", "David, Asaph, Sons of Korah, & others", "Israel's prayer and worship book giving honest voice to praise, lament, refuge, and trust.", listOf("psalm", "ps", "psa", "psm")),
        BibleBookInfo("Proverbs", "OT", 31, "Wisdom & Poetry", "Solomon & sages", "Practical, God-centered wisdom shaping daily choices, speech, and integrity.", listOf("prov", "prv", "pr")),
        BibleBookInfo("Ecclesiastes", "OT", 12, "Wisdom & Poetry", "Solomon (The Preacher)", "Examines life's fleeting pursuits and anchors lasting meaning in fearing God.", listOf("eccl", "ecc", "eccles")),
        BibleBookInfo("Song of Solomon", "OT", 8, "Wisdom & Poetry", "Solomon", "Celebrates faithful, joyful covenant love as a gift from the Creator.", listOf("song", "sos", "canticles", "song of songs")),
        BibleBookInfo("Isaiah", "OT", 66, "Major Prophet", "Isaiah", "Calls God's people to trust the Holy One and foretells the coming Servant-Saviour.", listOf("isa", "is")),
        BibleBookInfo("Jeremiah", "OT", 52, "Major Prophet", "Jeremiah", "Proclaims truth amid crisis while holding out hope for God's new covenant.", listOf("jer", "je")),
        BibleBookInfo("Lamentations", "OT", 5, "Major Prophet", "Jeremiah", "Grieves deeply over loss yet anchors hope in God's mercies, new every morning.", listOf("lam", "la")),
        BibleBookInfo("Ezekiel", "OT", 48, "Major Prophet", "Ezekiel", "Assures exiles of God's glory and promises a renewed heart and spirit.", listOf("ezek", "ezk", "ez")),
        BibleBookInfo("Daniel", "OT", 12, "Major Prophet", "Daniel", "Calls believers to courageous faithfulness under earthly kingdoms because God rules.", listOf("dan", "dn")),
        BibleBookInfo("Hosea", "OT", 14, "Minor Prophet", "Hosea", "Pictures God's relentless, redeeming love pursuing His wandering people.", listOf("hos", "ho")),
        BibleBookInfo("Joel", "OT", 3, "Minor Prophet", "Joel", "Calls for wholehearted repentance and promises the outpouring of God's Spirit.", listOf("jl")),
        BibleBookInfo("Amos", "OT", 9, "Minor Prophet", "Amos", "Summons God's people to authentic worship marked by justice and mercy.", listOf("am")),
        BibleBookInfo("Obadiah", "OT", 1, "Minor Prophet", "Obadiah", "Declares God's justice over pride and His care for His covenant people.", listOf("obad", "ob")),
        BibleBookInfo("Jonah", "OT", 4, "Minor Prophet", "Jonah", "Reveals God's boundless compassion extending even to unexpected outsiders.", listOf("jon")),
        BibleBookInfo("Micah", "OT", 7, "Minor Prophet", "Micah", "Condemns injustice and summarizes faithful living: justice, mercy, and humility.", listOf("mic", "mi")),
        BibleBookInfo("Nahum", "OT", 3, "Minor Prophet", "Nahum", "Comforts the oppressed with the assurance that the Lord is a stronghold.", listOf("nah", "na")),
        BibleBookInfo("Habakkuk", "OT", 3, "Minor Prophet", "Habakkuk", "Moves from honest questioning to steadfast joy in God regardless of circumstances.", listOf("hab")),
        BibleBookInfo("Zephaniah", "OT", 3, "Minor Prophet", "Zephaniah", "Proclaims purification and celebrates God rejoicing over His redeemed people.", listOf("zeph", "zep")),
        BibleBookInfo("Haggai", "OT", 2, "Minor Prophet", "Haggai", "Encourages discouraged builders to put God's house first with renewed courage.", listOf("hag", "hg")),
        BibleBookInfo("Zechariah", "OT", 14, "Minor Prophet", "Zechariah", "Calls for spiritual renewal and points forward to the humble, triumphant King.", listOf("zech", "zec")),
        BibleBookInfo("Malachi", "OT", 4, "Minor Prophet", "Malachi", "Invites wholehearted devotion while awaiting the promised Sun of Righteousness.", listOf("mal")),

        // New Testament (27)
        BibleBookInfo("Matthew", "NT", 28, "Gospel", "Matthew", "Presents Jesus as the promised Messiah-King teaching the life of God's Kingdom.", listOf("matt", "mat", "mt")),
        BibleBookInfo("Mark", "NT", 16, "Gospel", "Mark", "A vivid, urgent portrait of Jesus the Servant-King who came to give His life.", listOf("mk", "mrk")),
        BibleBookInfo("Luke", "NT", 24, "Gospel", "Luke", "Highlights Jesus' tender compassion for outsiders, sinners, and the weary.", listOf("lk", "luk")),
        BibleBookInfo("John", "NT", 21, "Gospel", "John", "Written so readers may believe Jesus is the Christ and have life in His name.", listOf("jn", "jhn", "st john", "st. john", "gospel of john")),
        BibleBookInfo("Acts", "NT", 28, "History", "Luke", "Chronicles the Holy Spirit empowering the early church to carry the Gospel outward.", listOf("ac", "act")),
        BibleBookInfo("Romans", "NT", 16, "Epistle (Paul)", "Paul", "Unfolds the Gospel of grace, righteousness by faith, and Spirit-empowered living.", listOf("rom", "rm", "ro")),
        BibleBookInfo("1 Corinthians", "NT", 16, "Epistle (Paul)", "Paul", "Addresses church unity and spiritual gifts, crowning all things with selfless love.", listOf("1cor", "1co", "1 cor", "i cor", "i corinthians", "1st corinthians")),
        BibleBookInfo("2 Corinthians", "NT", 13, "Epistle (Paul)", "Paul", "Shows God's comfort in affliction and His strength perfected in human weakness.", listOf("2cor", "2co", "2 cor", "ii cor", "ii corinthians", "2nd corinthians")),
        BibleBookInfo("Galatians", "NT", 6, "Epistle (Paul)", "Paul", "Defends freedom in Christ by grace and calls believers to walk in the Spirit.", listOf("gal", "ga")),
        BibleBookInfo("Ephesians", "NT", 6, "Epistle (Paul)", "Paul", "Celebrates our identity in Christ and calls the church to live worthy of grace.", listOf("eph", "ep")),
        BibleBookInfo("Philippians", "NT", 4, "Epistle (Paul)", "Paul", "Written from prison, radiating unshakable joy, peace, and contentment in Christ.", listOf("phil", "php", "ph")),
        BibleBookInfo("Colossians", "NT", 4, "Epistle (Paul)", "Paul", "Exalts Christ's supremacy over all creation and anchors daily life in gratitude.", listOf("col", "co")),
        BibleBookInfo("1 Thessalonians", "NT", 5, "Epistle (Paul)", "Paul", "Encourages young believers toward steady hope, continual prayer, and love.", listOf("1thess", "1th", "1 thess", "i thess", "1st thessalonians")),
        BibleBookInfo("2 Thessalonians", "NT", 3, "Epistle (Paul)", "Paul", "Strengthens perseverance in faith and peace amid trials.", listOf("2thess", "2th", "2 thess", "ii thess", "2nd thessalonians")),
        BibleBookInfo("1 Timothy", "NT", 6, "Epistle (Paul)", "Paul", "Equips Timothy to shepherd the church with sound doctrine and godliness.", listOf("1tim", "1ti", "1 tim", "i tim", "1st timothy")),
        BibleBookInfo("2 Timothy", "NT", 4, "Epistle (Paul)", "Paul", "Paul's final letter urging courage, endurance, and faithfulness to Scripture.", listOf("2tim", "2ti", "2 tim", "ii tim", "2nd timothy")),
        BibleBookInfo("Titus", "NT", 3, "Epistle (Paul)", "Paul", "Links sound gospel teaching with good works and gracious character.", listOf("tit", "ti")),
        BibleBookInfo("Philemon", "NT", 1, "Epistle (Paul)", "Paul", "A personal appeal for forgiveness, reconciliation, and brotherhood in Christ.", listOf("phlm", "phm")),
        BibleBookInfo("Hebrews", "NT", 13, "General Epistle", "Unknown", "Demonstrates Christ's superiority and calls believers to run the race of faith.", listOf("heb", "he")),
        BibleBookInfo("James", "NT", 5, "General Epistle", "James", "Urges living, practical faith expressed in wisdom, patience, and obedience.", listOf("jas", "jm", "jam")),
        BibleBookInfo("1 Peter", "NT", 5, "General Epistle", "Peter", "Gives living hope and humble courage to believers facing hardship.", listOf("1pet", "1pe", "1pt", "1 pet", "i peter", "1st peter")),
        BibleBookInfo("2 Peter", "NT", 3, "General Epistle", "Peter", "Calls readers to grow in grace, knowledge of Christ, and steadfast truth.", listOf("2pet", "2pe", "2pt", "2 pet", "ii peter", "2nd peter")),
        BibleBookInfo("1 John", "NT", 5, "General Epistle", "John", "Assures believers of eternal life, fellowship in the light, and God's love.", listOf("1jn", "1jh", "1 john", "i john", "1st john")),
        BibleBookInfo("2 John", "NT", 1, "General Epistle", "John", "Exhorts the church to walk together in both truth and love.", listOf("2jn", "2 john", "ii john", "2nd john")),
        BibleBookInfo("3 John", "NT", 1, "General Epistle", "John", "Commends hospitality and faithful partnership in the truth.", listOf("3jn", "3 john", "iii john", "3rd john")),
        BibleBookInfo("Jude", "NT", 1, "General Epistle", "Jude", "Urges believers to stand firm in the faith while relying on God's keeping grace.", listOf("jud", "jd")),
        BibleBookInfo("Revelation", "NT", 22, "Prophecy", "John", "Unveils Christ's ultimate victory and God's promise to make all things new.", listOf("rev", "re", "apoc"))
    )

    private val aliasMap: Map<String, BibleBookInfo> by lazy {
        buildMap {
            allBooks.forEach { info ->
                put(normalize(info.name), info)
                info.aliases.forEach { alias -> put(normalize(alias), info) }
            }
            // Extra singular/common OCR alias
            findByName("Psalms")?.let { put("psalm", it) }
            findByName("Song of Solomon")?.let { put("songofsolomon", it); put("songofsongs", it) }
        }
    }

    fun normalize(input: String): String =
        input.lowercase()
            .replace(".", "")
            .replace(Regex("\\s+"), "")
            .trim()

    fun findBook(rawName: String): BibleBookInfo? {
        val norm = normalize(rawName)
        aliasMap[norm]?.let { return it }
        // Handle leading Roman numerals normalized or I/II/III misread as l/1
        val cleaned = norm
            .replace(Regex("^iii"), "3")
            .replace(Regex("^ii"), "2")
            .replace(Regex("^i(?=[a-z])"), "1")
        return aliasMap[cleaned]
    }

    fun findByName(name: String): BibleBookInfo? =
        allBooks.firstOrNull { it.name.equals(name, ignoreCase = true) }

    val popularReferences: List<String> = listOf(
        "John 3:16",
        "Psalms 23:1",
        "Romans 8:28",
        "Proverbs 3:5-6",
        "Philippians 4:6-7",
        "Isaiah 41:10",
        "Joshua 1:9",
        "1 Corinthians 13:4-7",
        "Matthew 11:28",
        "Jeremiah 29:11",
        "Psalms 46:10",
        "Genesis 1:1"
    )
}
