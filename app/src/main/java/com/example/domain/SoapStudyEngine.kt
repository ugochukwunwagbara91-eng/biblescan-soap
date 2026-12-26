package com.example.domain

import com.example.data.model.BibleCatalog

data class SoapStudyDraft(
    val reference: String,
    val scriptureText: String,
    val observationGuide: String,
    val contextSummary: String,
    val keyWords: String,
    val godCharacter: String,
    val promiseOrCommand: String,
    val applicationGuide: String,
    val prayerGuide: String
)

private data class CuratedSoapTemplate(
    val contextSummary: String,
    val observationGuide: String,
    val keyWords: String,
    val godCharacter: String,
    val promiseOrCommand: String,
    val applicationGuide: String,
    val prayerGuide: String
)

object SoapStudyEngine {

    private val curated: Map<String, CuratedSoapTemplate> = mapOf(
        "John 3:16" to CuratedSoapTemplate(
            contextSummary = "Jesus speaks privately at night to Nicodemus, a respected Pharisee seeking to understand how a person enters God's kingdom.",
            observationGuide = "This verse reveals the very heart of the Gospel: God did not wait for humanity to earn His favor; He moved first in sacrificial love by giving His one and only Son. Notice the scope ('the world') and the simplicity of receiving eternal life ('whosoever believeth'). Belief here means trusting Christ completely with your life, not mere intellectual agreement.",
            keyWords = "Loved (self-giving agape love) • Gave (costly initiative) • Whosoever (open invitation to all) • Everlasting life (unending life with God beginning now)",
            godCharacter = "Generous, deeply loving, merciful, and committed to redeeming rather than condemning the world.",
            promiseOrCommand = "Promise: Everyone who puts genuine faith in Jesus will not perish eternally, but receives everlasting life.",
            applicationGuide = "• Pause today to receive God's love as a gift rather than trying to earn His approval through perfection.\n• Treat someone who feels overlooked or unworthy with deliberate kindness reflecting Christ's heart.\n• Share one quiet word of encouragement or hope with a friend who may need to hear they are loved.",
            prayerGuide = "Heavenly Father, thank You for loving this world so deeply that You gave Your Son Jesus for me. Help me rest in Your grace today rather than striving for approval. Let Your love overflow through my words and patience toward everyone I meet. In Jesus' name, Amen."
        ),
        "Psalms 23:1" to CuratedSoapTemplate(
            contextSummary = "King David, who spent his youth tending sheep in the hills of Judah, writes this psalm of deep trust in God's daily care.",
            observationGuide = "David compares the covenant LORD to an attentive shepherd who knows, feeds, guards, and guides every sheep personally. Saying 'my shepherd' makes God's care intimate and personal. Because the Shepherd is faithful and sufficient, David concludes 'I shall not want' — meaning he will lack nothing truly necessary for soul and life.",
            keyWords = "LORD (covenant-keeping God, Yahweh) • Shepherd (personal guide, provider, protector) • Shall not want (contentment and sufficiency in God)",
            godCharacter = "Faithful, attentive, nurturing, protective, and abundantly sufficient.",
            promiseOrCommand = "Promise: When the Lord leads your life, He supplies what your soul genuinely needs in every season.",
            applicationGuide = "• Notice one area where anxiety or scarcity thinking is creeping in today, and consciously place it under the Shepherd's care.\n• Practice gratitude by naming three ways God has already provided for you this week.\n• Slow down for five quiet minutes to listen for God's direction before rushing into your next task.",
            prayerGuide = "Lord, You are my Shepherd, and I thank You that I do not walk through today alone. Quiet my anxious heart and teach me to trust Your provision and timing. Lead me beside still waters and help me follow Your voice with peace. Amen."
        ),
        "Romans 8:28" to CuratedSoapTemplate(
            contextSummary = "The Apostle Paul comforts Roman believers enduring hardship and suffering, assuring them that nothing can derail God's redemptive plan.",
            observationGuide = "This verse does not claim that every event is good in itself; rather, it promises that God masterfully weaves 'all things' — both joys and painful detours — together for ultimate good. That good is defined in the next verse: being shaped into the likeness of Christ. The promise belongs specifically to those who love God and walk in His purpose.",
            keyWords = "All things (every circumstance, good or hard) • Work together (divine orchestration, like threads in a tapestry) • Good (Christlike maturity and eternal glory) • Purpose (God's intentional calling)",
            godCharacter = "Sovereign, wise, purposeful, and relentlessly redemptive even in human pain.",
            promiseOrCommand = "Promise: God is actively weaving every circumstance of your life toward His good and Christ-shaping purpose.",
            applicationGuide = "• Write down one difficult or confusing situation you are facing today and ask, 'How might God grow my faith or compassion through this?'\n• Release the demand to see the entire roadmap right now; focus on trusting God for the next faithful step.\n• Encourage someone walking through a hard season with gentle empathy rather than easy clichés.",
            prayerGuide = "Father, even when I cannot see how today's pieces fit together, I trust that Your hands hold them all. Shape me through both my blessings and my struggles to look more like Jesus. Give me steady hope as I walk in Your purpose. Amen."
        ),
        "Proverbs 3:5-6" to CuratedSoapTemplate(
            contextSummary = "Solomon counsels his son to anchor every decision in wholehearted trust in God rather than relying solely on human logic.",
            observationGuide = "True biblical trust involves 'all thine heart' — undivided reliance on God, not treating Him as a backup plan. To 'lean not unto thine own understanding' doesn't reject wisdom; it refuses to make limited human perception the final authority. Acknowledging God in all our ways means inviting His wisdom into ordinary decisions, relationships, and plans.",
            keyWords = "Trust (lean your full weight upon) • All thine heart (undivided devotion) • Acknowledge (know and invite God in) • Direct (make straight and clear)",
            godCharacter = "Trustworthy, all-wise, attentive, and willing to guide His children.",
            promiseOrCommand = "Command & Promise: Trust God fully and acknowledge Him in everything; He will make your path straight.",
            applicationGuide = "• Before making one key decision today, pause and pray for God's perspective before reacting.\n• Let go of over-analyzing one uncertain outcome and choose obedience in what you already know is right.\n• Invite God intentionally into your work, finances, or conversations today as a real partner.",
            prayerGuide = "Lord, I confess how quickly I lean on my own understanding and try to control everything. Today I choose to place my full weight on You. Guide my thoughts, decisions, and steps so my path honors You. Amen."
        ),
        "Philippians 4:6-7" to CuratedSoapTemplate(
            contextSummary = "Paul writes from Roman imprisonment, yet his letter overflows with joy and invites believers to trade worry for prayer.",
            observationGuide = "Notice the clear exchange: worry ('be careful for nothing') is replaced by thankful prayer ('with thanksgiving'). God does not always immediately change our circumstances, yet He promises His own peace — a deep calm beyond human explanation — to stand guard like a sentry over both our emotions ('hearts') and thoughts ('minds').",
            keyWords = "Careful (anxious, pulled apart) • Supplication (earnest, specific asking) • Thanksgiving (gratitude rooted in past faithfulness) • Keep (military term: guard like a fortress)",
            godCharacter = "Approachable, attentive, peaceful, and protective of our inner life.",
            promiseOrCommand = "Command & Promise: Bring every worry to God with gratitude, and His surpassing peace will guard your heart and mind.",
            applicationGuide = "• Turn your top three worries into specific one-sentence prayers right now.\n• Attach one genuine 'thank you' to each prayer to shift your focus toward God's faithfulness.\n• Whenever anxious thoughts return today, gently say, 'Lord, I already handed this to You.'",
            prayerGuide = "Prince of Peace, I hand You every burden that has been weighing on my mind today. Thank You that You hear even my quietest prayers. Guard my heart and mind with Your peace that passes all understanding. Amen."
        ),
        "Philippians 4:13" to CuratedSoapTemplate(
            contextSummary = "In context, Paul is testifying that he has learned contentment in both abundance and scarcity because of Christ's strength.",
            observationGuide = "This verse is often misunderstood as a promise of effortless achievement, yet in context it celebrates endurance and contentment in every circumstance. Paul's secret is relational: 'through Christ which strengtheneth me.' Christ supplies inner resilience when our own resources run dry.",
            keyWords = "All things (every season of plenty or lack) • Strengtheneth (infuses inner power continuously)",
            godCharacter = "Empowering, faithful, present, and sufficient in every condition.",
            promiseOrCommand = "Promise: Christ continually infuses believers with strength to endure and remain faithful in whatever season He places them.",
            applicationGuide = "• Face one challenging task or responsibility today relying on Christ's quiet strength instead of frustration.\n• Practice contentment by appreciating what you have today rather than envying what you lack.\n• Speak courage to someone who feels stretched thin this week.",
            prayerGuide = "Jesus, my strength runs short, but Yours never fails. Whether today brings plenty or challenge, help me walk with quiet contentment and steady courage through Your power at work in me. Amen."
        ),
        "Isaiah 41:10" to CuratedSoapTemplate(
            contextSummary = "Isaiah speaks words of tender reassurance to an exiled, fearful nation reminding them that God has not abandoned His people.",
            observationGuide = "God gives five anchors to silence fear: His presence ('I am with thee'), His relationship ('I am thy God'), His strength ('I will strengthen thee'), His assistance ('I will help thee'), and His unshakable support ('I will uphold thee'). Notice the foundation of courage isn't our bravery — it is who stands beside us.",
            keyWords = "Fear not (do not be gripped by dread) • Dismayed (anxiously looking around in panic) • Uphold (hold fast and sustain) • Right hand (hand of power and honor)",
            godCharacter = "Present, mighty, compassionate, faithful, and steadfast.",
            promiseOrCommand = "Command & Promise: Do not fear, because God is with you to strengthen, help, and hold you upright.",
            applicationGuide = "• Identify the single biggest fear hovering over your week and read this promise aloud over it.\n• Step forward courageously in one small task you've been postponing because of doubt.\n• Remind yourself during stressful moments today: 'God is holding me right now.'",
            prayerGuide = "Almighty God, thank You that I do not have to be fearless on my own because You are right beside me. Strengthen my weak places, lift my anxious eyes, and uphold me with Your righteous right hand today. Amen."
        ),
        "Isaiah 40:31" to CuratedSoapTemplate(
            contextSummary = "Speaking to weary exiles wondering if God had forgotten them, Isaiah contrasts human exhaustion with the inexhaustible Creator.",
            observationGuide = "To 'wait upon the LORD' does not mean passive laziness; it means hopeful, active expectation anchored in God — like braided cords twisted together for strength. God promises renewal across three paces of life: soaring moments (eagles), urgent sprints (running), and long ordinary days (walking without fainting).",
            keyWords = "Wait (hope eagerly, cling closely) • Renew (exchange weakness for fresh strength) • Eagles (rising smoothly on wind currents) • Walk and not faint (faithful daily endurance)",
            godCharacter = "Untiring, restorative, generous, and faithful to the weary.",
            promiseOrCommand = "Promise: Those who place their hopeful trust in the Lord will exchange their exhaustion for renewed, lasting strength.",
            applicationGuide = "• When fatigue hits today, stop pushing purely on willpower and take a brief pause to pray and breathe.\n• Honor God in the ordinary 'walking' moments — routine duties done with quiet faithfulness.\n• Notice if someone around you is running on empty and lighten their load in one practical way.",
            prayerGuide = "Creator God, You never grow tired or weary. I bring my limited energy to You today and ask for fresh renewal of soul and body. Teach me to wait upon You with steady hope and walk faithfully without fainting. Amen."
        ),
        "Joshua 1:9" to CuratedSoapTemplate(
            contextSummary = "After Moses' death, God commissions a young Joshua to lead Israel into an uncertain new chapter filled with daunting challenges.",
            observationGuide = "Three times in this chapter God tells Joshua to be strong and courageous — not because the giants ahead were small, but because God's presence was constant. The phrase 'whithersoever thou goest' assures us that courage travels with us wherever God leads.",
            keyWords = "Commanded (divine assurance, not mere advice) • Courage (steadfast inner resolve) • Dismayed (shattered or paralyzed by fear) • With thee (constant accompanying presence)",
            godCharacter = "Accompanying, encouraging, faithful, and mighty to lead.",
            promiseOrCommand = "Command & Promise: Step forward with courage without terror, for the Lord goes with you everywhere.",
            applicationGuide = "• Name one new step or hard conversation you feel hesitant about, and take the first faithful action today.\n• Replace fearful 'what if' thoughts with 'God is with me in this.'\n• Offer courage to a family member or colleague stepping into unfamiliar territory.",
            prayerGuide = "Lord, thank You for going ahead of me and walking beside me wherever today leads. Replace hesitation and fear with quiet, grounded courage rooted in Your constant presence. Amen."
        ),
        "Jeremiah 29:11" to CuratedSoapTemplate(
            contextSummary = "Jeremiah writes to Jewish exiles in Babylon, reminding them that even a 70-year season of waiting has not canceled God's faithful plans.",
            observationGuide = "While often read individually, this promise originally comforted a community enduring exile and longing for home. It reveals that God never abandons His covenant people in difficult chapters; His intentions are toward peace ('shalom' — wholeness and restoration) and a hopeful future.",
            keyWords = "Thoughts (deliberate, caring plans) • Peace (shalom: deep wholeness and well-being) • Expected end (a future anchored in hope)",
            godCharacter = "Intentional, compassionate, patient, and keeper of long-term hope.",
            promiseOrCommand = "Promise: Even in seasons of delay or exile, God holds purposeful plans of wholeness and hope for His people.",
            applicationGuide = "• Refuse to judge God's long-term faithfulness by one hard day or unanswered prayer.\n• Invest faithfully where God has placed you right now while keeping hope alive for tomorrow.\n• Pray verses 12-13 alongside this verse: seek God wholeheartedly in prayer today.",
            prayerGuide = "Faithful Father, even when this season feels like waiting, I trust Your heart toward me is good. Anchor my mind in Your peace and teach me to seek You wholeheartedly today. Amen."
        ),
        "1 Corinthians 13:4-7" to CuratedSoapTemplate(
            contextSummary = "Paul corrects a gifted but divided Corinthian church by showing that without love ('charity' / agape), even impressive gifts ring hollow.",
            observationGuide = "Notice that Paul defines love not as a passing feeling, but as active verbs: it suffers long, stays kind, lays aside envy and ego, refuses to keep score, rejoices in truth, and endures steadfastly. These verses form a living portrait of Jesus Himself.",
            keyWords = "Charity (selfless, committed agape love) • Suffereth long (patient restraint) • Vaunteth not (humble, unboastful) • Endureth (stands firm through pressure)",
            godCharacter = "Patient, kind, humble, truthful, steadfast, and eternally loving.",
            promiseOrCommand = "Call to Action: Measure every gift, word, and response by selfless, patient, truth-filled love.",
            applicationGuide = "• Read the list slowly replacing 'charity' with your own name — notice one area where God is inviting gentle growth today.\n• Choose patience and a soft answer in one moment where irritation usually wins.\n• Celebrate someone else's blessing genuinely without comparing yourself.",
            prayerGuide = "Lord Jesus, You are the living picture of patient, selfless love. Forgive me where pride or impatience takes over. Grow Your Spirit's fruit inside me so others experience kindness and truth through my life today. Amen."
        ),
        "Matthew 11:28" to CuratedSoapTemplate(
            contextSummary = "Jesus speaks to crowds exhausted by heavy religious burdens and the strains of everyday life.",
            observationGuide = "Notice the warmth of Jesus' invitation: He does not say 'fix yourself first' or 'carry more rules.' He simply says 'Come unto me.' The rest He promises is soul-rest — deep inner relief from striving, guilt, and carrying life entirely alone.",
            keyWords = "Come (personal, open invitation) • Labour & heavy laden (weary from striving and burdens) • Rest (deep refreshment and peace for the soul)",
            godCharacter = "Gentle, compassionate, humble in heart, and welcoming to the weary.",
            promiseOrCommand = "Invitation & Promise: Come to Jesus with everything weighing you down, and He will give real rest to your soul.",
            applicationGuide = "• Pause midday to physically unclench your hands and whisper, 'Jesus, I give You this weight.'\n• Stop carrying guilt or perfectionism that Christ already lifted at the cross.\n• Offer listening, unhurried grace to someone around you who looks genuinely tired.",
            prayerGuide = "Jesus, I come to You honestly carrying my weariness today. Thank You that Your heart is gentle and humble. Refresh my soul with Your rest and teach me to walk at Your unhurried pace. Amen."
        ),
        "Matthew 6:33" to CuratedSoapTemplate(
            contextSummary = "In the Sermon on the Mount, Jesus addresses everyday worries about food, clothing, and security by resetting our center of gravity.",
            observationGuide = "Jesus recognizes that we have real physical needs, yet He invites us to reorder our pursuit. Seeking God's kingdom and righteousness 'first' means aligning our priorities, honesty, and compassion with God's rule — trusting our Father to care for the rest.",
            keyWords = "Seek (actively pursue as top priority) • First (above competing anxieties) • Kingdom (God's reign and values) • Added (generously supplied by the Father)",
            godCharacter = "Generous Father, trustworthy Provider, and rightful King.",
            promiseOrCommand = "Command & Promise: Place God's kingdom and righteousness first, and He will faithfully care for your daily needs.",
            applicationGuide = "• Start one key task today by asking, 'How can I reflect God's kingdom values in this?'\n• Set down one worry about next week and focus faithfully on today's obedience.\n• Practice quiet generosity — give time, kindness, or help trusting God to supply.",
            prayerGuide = "Father, You know everything I need before I even ask. Reorder my heart today so I treasure Your kingdom first above every distraction or worry. Help me live honestly and joyfully under Your rule. Amen."
        ),
        "Psalms 46:10" to CuratedSoapTemplate(
            contextSummary = "Amid crashing seas and shaking nations, the psalmist pauses to hear God's calm, sovereign voice commanding peace.",
            observationGuide = "'Be still' literally carries the sense of 'let go,' 'cease striving,' or 'drop your hands.' It is not merely sitting quietly; it is surrendering frantic self-defense and recognizing that God Himself reigns supreme over every storm.",
            keyWords = "Be still (cease striving, relax your grip) • Know (deep personal recognition) • Exalted (lifted high above every crisis)",
            godCharacter = "Sovereign, unshakable, refuge in chaos, and ruler over all earth.",
            promiseOrCommand = "Command & Assurance: Cease anxious striving and recognize that God is firmly on His throne.",
            applicationGuide = "• Set aside 3 uninterrupted minutes without screens today simply to be still and breathe in God's presence.\n• Notice where you are trying to force an outcome, and consciously 'drop your hands' in trust.\n• Bring one restless situation to God and whisper, 'You are God, and I am not.'",
            prayerGuide = "Sovereign Lord, quiet the noise inside my mind today. Help me unclench my grip on things I cannot control and remember that You remain exalted over every circumstance. Be my refuge and peace. Amen."
        ),
        "Genesis 1:1" to CuratedSoapTemplate(
            contextSummary = "The opening sentence of Scripture introduces God before anything else exists — eternal, creative, and purposeful.",
            observationGuide = "Everything in the Bible rests on this foundation: the universe is not an accident, and we are not orphaned in chaos. God existed before time, spoke with effortless authority, and created with beauty and order. Because God is the beginning of all things, He is big enough for anything you face today.",
            keyWords = "In the beginning (origin of time and space) • God (Elohim: majestic, mighty Creator) • Created (bara: brought into being out of nothing)",
            godCharacter = "Eternal, sovereign, imaginative, mighty, and intentional Creator.",
            promiseOrCommand = "Foundational Truth: The God who spoke galaxies into existence personally knows and cares for your life.",
            applicationGuide = "• Step outside or look out a window for a moment today and thank God for one detail of His creation.\n• Bring a situation that feels 'without form and void' to the Creator who brings light out of darkness.\n• Treat yourself and others with dignity today as people bearing the Creator's image.",
            prayerGuide = "Creator God, before all things You were there, and by Your word everything holds together. Thank You that my life has purpose in Your hands. Speak light and order into my day. Amen."
        ),
        "John 14:27" to CuratedSoapTemplate(
            contextSummary = "Hours before the cross, Jesus speaks farewell comfort to anxious disciples who are about to witness His arrest.",
            observationGuide = "The peace the world offers depends on smooth circumstances, money, or safety. Jesus' peace is an enduring inheritance left directly inside His followers — steady even on the hardest nights. That is why He gently commands: 'Let not your heart be troubled.'",
            keyWords = "Peace (shalom: deep harmony with God) • Leave / Give (lasting inheritance, not temporary loan) • Troubled (agitated, shaken)",
            godCharacter = "Comforting, generous, steadfast, and giver of unshakable peace.",
            promiseOrCommand = "Promise & Command: Receive the distinct peace Christ gives, and refuse to let fear govern your heart.",
            applicationGuide = "• Notice when news, conflict, or tasks stir inner agitation today — pause and accept Christ's peace.\n• Be a peacemaker in one conversation by choosing calm tone and gentle words.\n• Read this verse again tonight before sleeping to end the day in stillness.",
            prayerGuide = "Lord Jesus, thank You for giving a peace that circumstances cannot steal. Calm every troubled corner of my heart tonight and today, and let me carry Your gentleness into my relationships. Amen."
        ),
        "Psalms 119:105" to CuratedSoapTemplate(
            contextSummary = "In the Bible's longest psalm celebrating God's Word, the writer pictures a night traveler holding a small oil lamp.",
            observationGuide = "An ancient foot lamp didn't floodlight the entire mile ahead — it illuminated just the next step or two safely. In the same way, Scripture often gives enough wisdom for today's step rather than answering every question about next year, keeping us close to God along the way.",
            keyWords = "Lamp (practical light for the immediate step) • Light (steady clarity for the path ahead) • Word (God's spoken, reliable truth)",
            godCharacter = "Guiding, truthful, patient, and faithful to illuminate our way.",
            promiseOrCommand = "Truth & Promise: God's Word reliably lights the next faithful step so you do not stumble in darkness.",
            applicationGuide = "• Ask God to illuminate just *one* right step for today rather than worrying about the whole year.\n• Keep one phrase of Scripture visible or memorized as you go through your day.\n• When unsure how to respond in a situation, check it gently against Christ's character in Scripture.",
            prayerGuide = "Father, thank You that I don't need to see the entire journey at once because Your Word lights my very next step. Guide my feet in truth and keep me close to Your voice today. Amen."
        ),
        "Ephesians 2:8-9" to CuratedSoapTemplate(
            contextSummary = "Paul celebrates how God rescues spiritually dead people entirely by grace, silencing all pride and comparison.",
            observationGuide = "Salvation is not a trophy for the morally impressive; it is a sheer gift received through open-handed faith. Even good works flow *from* grace (v. 10), never to *buy* grace. This frees believers from both crushing guilt and spiritual pride.",
            keyWords = "Grace (unearned favor and generosity) • Saved (rescued and made alive) • Faith (trusting hands receiving the gift) • Gift (free, unpayable)",
            godCharacter = "Rich in mercy, unconditionally gracious, generous, and humble-making.",
            promiseOrCommand = "Gospel Truth: Salvation is God's free gift through faith, leaving zero room for pride or earning.",
            applicationGuide = "• Release any perfectionist pressure trying to impress God today — work *from* love, not *for* love.\n• Extend grace to someone who fell short instead of keeping a ledger of mistakes.\n• Remember verse 10: you are God's workmanship, crafted for meaningful good today.",
            prayerGuide = "Gracious God, I could never earn Your rescue, yet You gave it freely through Christ. Keep my heart humble, thankful, and eager to pass Your grace along to others today. Amen."
        ),
        "2 Timothy 1:7" to CuratedSoapTemplate(
            contextSummary = "Paul encourages his younger protege Timothy, who was likely timid and facing intense opposition as a pastor.",
            observationGuide = "Timidity and paralyzing fear do not originate from God's Spirit. Instead, God actively deposits three balanced traits in every believer: quiet inner *power* (resilience), outward *love* (selfless care), and a *sound mind* (self-control and wise clarity).",
            keyWords = "Fear (timid cowardice) • Power (dunamis: Spirit-given strength) • Love (compassionate courage) • Sound mind (calm discipline and wisdom)",
            godCharacter = "Bold, steady, empowering, loving, and clear-minded.",
            promiseOrCommand = "Truth & Assurance: Reject timid fear — God's Spirit equips you with power, love, and calm clarity.",
            applicationGuide = "• Pause whenever intimidation or self-doubt appears and name the three gifts God has given you instead.\n• Make one clear, steady decision today grounded in love rather than fear of disapproval.\n• Speak calmly and thoughtfully if a tense conversation arises.",
            prayerGuide = "Lord, whenever timidity or anxious thoughts creep in, remind me of the Spirit living within me. Fill me today with quiet power, sincere love, and a calm, disciplined mind. Amen."
        ),
        "Lamentations 3:22-23" to CuratedSoapTemplate(
            contextSummary = "Sitting in the ashes of Jerusalem's destruction, Jeremiah deliberately recalls one unshakable truth about God's heart.",
            observationGuide = "Hope here is born not out of denial, but out of remembering God's loyal covenant mercies ('chesed'). Like the sunrise, God's compassion doesn't expire when you stumble yesterday — fresh mercy greets every single morning.",
            keyWords = "Mercies (steadfast covenant love) • Fail not (never run dry or break) • New every morning (freshly renewed each sunrise) • Faithfulness (rock-solid dependability)",
            godCharacter = "Compassionate, renewing, loyal, and endlessly faithful.",
            promiseOrCommand = "Promise: God's mercy never runs out; every new morning brings fresh compassion and grace.",
            applicationGuide = "• Let yesterday's regrets stay in yesterday — greet today as a fresh page of God's mercy.\n• Offer someone a clean slate today instead of rehearsing an old mistake.\n• Pause tomorrow morning and consciously say, 'Great is Your faithfulness' as the day begins.",
            prayerGuide = "Merciful Father, thank You that Your compassion does not run dry when I fall short. Great is Your faithfulness! Help me step into today grateful for fresh grace and quick to forgive others. Amen."
        ),
        "1 Peter 5:7" to CuratedSoapTemplate(
            contextSummary = "Peter exhorts believers facing hostility to humble themselves beneath God's mighty hand and offload their crushing worries.",
            observationGuide = "'Casting' implies a decisive throw — like tossing a heavy coat onto the back of a strong pack animal instead of carrying it yourself. The engine behind casting anxiety isn't stoic toughness; it is simply knowing that God personally cares about the details of your life.",
            keyWords = "Casting (decisively throwing off) • All your care (every distraction and heavy worry) • Careth (genuinely invested in your well-being)",
            godCharacter = "Tender, attentive, mighty, and personally invested in every burden you carry.",
            promiseOrCommand = "Command & Truth: Hand every worry over to God because He genuinely cares about you.",
            applicationGuide = "• Write down the single heaviest care on your mind and intentionally pray, 'Lord, I throw this onto Your shoulders.'\n• Avoid immediately picking the worry back up — redirect your mind to gratitude or serving someone.\n• Remind a burdened friend today that they are seen and cared for.",
            prayerGuide = "Loving Father, thank You that nothing worrying me is too small for Your attention. I hand You my heavy cares right now because I know You truly care for me. Guard my heart in humility and peace. Amen."
        ),
        "1 John 4:8" to CuratedSoapTemplate(
            contextSummary = "The Apostle John summarizes the nature of God and shows why authentic knowledge of God always transforms how we treat people.",
            observationGuide = "John does not merely say God *has* love as a hobby — He declares 'God IS love.' Love defines every attribute of God's justice, mercy, and holiness. Therefore, growing closer to God inevitably softens our hearts toward others.",
            keyWords = "Love (self-giving agape love) • Knoweth (relational intimacy, not mere facts) • God is love (love is His very essence)",
            godCharacter = "Inherently loving, relational, warm, holy, and self-giving.",
            promiseOrCommand = "Truth & Mirror: Knowing God personally produces tangible love toward the people around us.",
            applicationGuide = "• Show one intentional act of thoughtful love today to someone who cannot easily repay you.\n• Notice when impatience or harshness creeps into your inner thoughts and invite God's love to reshape your view.\n• Rest quietly knowing the Creator of the universe is love at His very core.",
            prayerGuide = "God of Love, teach me to know You not only in my mind, but in the warmth and mercy of my daily actions. Let Your nature overflow through me so others feel genuinely valued and loved today. Amen."
        ),
        "Galatians 5:22-23" to CuratedSoapTemplate(
            contextSummary = "After contrasting the chaos of selfish living, Paul describes the natural spiritual harvest produced by the Holy Spirit.",
            observationGuide = "Notice 'fruit' is singular — not nine separate checkboxes to manufacture by grit, but one harmonious Christlike character grown naturally as we stay connected to the Spirit. These traits blossom over time through daily abiding.",
            keyWords = "Fruit (organic growth from staying rooted in Christ) • Longsuffering (patient endurance) • Meekness (strength under gentle control) • Temperance (wise self-control)",
            godCharacter = "Life-giving, gentle, patient, faithful, joyful, and peaceful.",
            promiseOrCommand = "Observation: A Spirit-led life gradually bears unmistakable love, joy, peace, patience, and self-control.",
            applicationGuide = "• Pick one facet of the Spirit's fruit (e.g., patience, gentleness, or self-control) to practice intentionally in one relationship today.\n• Instead of straining harder, ask the Spirit to produce that fruit inside you.\n• Notice and celebrate small signs of spiritual growth in yourself and others.",
            prayerGuide = "Holy Spirit, I cannot manufacture Christlike character by willpower alone. Keep me rooted in Jesus today so Your fruit — especially patience, kindness, and peace — grows naturally in my life. Amen."
        )
    )

    private data class KeywordInsight(val term: String, val meaning: String, val theme: String)

    private val lexicon = listOf(
        KeywordInsight("love", "self-giving, committed care modeled by Christ", "God's steadfast love"),
        KeywordInsight("charity", "agape love expressed in patience, kindness, and humility", "Christlike love"),
        KeywordInsight("grace", "God's unearned favor and rescuing generosity", "transforming grace"),
        KeywordInsight("faith", "wholehearted trust and reliance upon God", "living faith"),
        KeywordInsight("peace", "shalom — deep harmony and steadiness from God", "unshakable peace"),
        KeywordInsight("mercy", "compassionate kindness withholding what we deserve", "compassionate mercy"),
        KeywordInsight("mercies", "renewed covenant compassions that never fail", "enduring mercy"),
        KeywordInsight("fear", "reverent awe of God, or anxious dread He invites us to release", "courage over fear"),
        KeywordInsight("hope", "confident expectation anchored in God's promises", "living hope"),
        KeywordInsight("joy", "deep gladness rooted in God regardless of circumstance", "abiding joy"),
        KeywordInsight("strength", "God-supplied resilience when human energy runs short", "renewed strength"),
        KeywordInsight("shepherd", "one who personally feeds, leads, and protects", "personal guidance"),
        KeywordInsight("light", "truth, clarity, and God's guiding presence in darkness", "divine guidance"),
        KeywordInsight("word", "God's trustworthy revelation and living wisdom", "Scripture's guidance"),
        KeywordInsight("heart", "the center of desires, thoughts, and devotion", "inner renewal"),
        KeywordInsight("pray", "open, trusting communion with our attentive Father", "prayerful dependence"),
        KeywordInsight("forgive", "releasing debt and offense as God forgave us", "healing forgiveness"),
        KeywordInsight("trust", "leaning your full weight onto God's faithfulness", "active trust"),
        KeywordInsight("refuge", "a secure shelter in trouble and vulnerability", "divine protection"),
        KeywordInsight("righteous", "aligned with God's goodness, integrity, and justice", "faithful living"),
        KeywordInsight("spirit", "the empowering, comforting presence of God within", "Spirit-led life"),
        KeywordInsight("truth", "unshakeable reality anchored in God's character", "walking in truth"),
        KeywordInsight("life", "abundant, eternal fellowship with God", "new life"),
        KeywordInsight("saved", "rescued from darkness into God's family", "redemption"),
        KeywordInsight("comfort", "tender consolation God shares so we can comfort others", "God's comfort"),
        KeywordInsight("wisdom", "skillful, God-honoring judgment for daily choices", "godly wisdom"),
        KeywordInsight("rest", "soul-level relief from anxious striving", "Sabbath rest"),
        KeywordInsight("humble", "lowly posture that welcomes God's exalting grace", "humility"),
        KeywordInsight("wait", "eager, hopeful endurance trusting God's timing", "patient hope"),
        KeywordInsight("abide", "remaining closely connected to Christ like branch to vine", "close fellowship"),
        KeywordInsight("bless", "speaking or granting deep spiritual good", "gratitude & praise"),
        KeywordInsight("help", "God's timely intervention and faithful support", "present help"),
        KeywordInsight("glory", "the radiant weight, goodness, and honor of God", "worship")
    )

    fun generate(reference: String, book: String, chapter: Int, scriptureText: String): SoapStudyDraft {
        val exactMatch = curated[reference]
        if (exactMatch != null) {
            return SoapStudyDraft(
                reference = reference,
                scriptureText = scriptureText,
                observationGuide = exactMatch.observationGuide,
                contextSummary = exactMatch.contextSummary,
                keyWords = exactMatch.keyWords,
                godCharacter = exactMatch.godCharacter,
                promiseOrCommand = exactMatch.promiseOrCommand,
                applicationGuide = exactMatch.applicationGuide,
                prayerGuide = exactMatch.prayerGuide
            )
        }

        // Check if single verse belongs to a curated range (e.g., Proverbs 3:5 matches Proverbs 3:5-6)
        val rangeMatch = curated.entries.firstOrNull { (key, _) ->
            key.startsWith("$book $chapter:") && key.contains("-") &&
                reference.startsWith("$book $chapter:") &&
                isVerseInsideKey(reference, key)
        }
        if (rangeMatch != null) {
            val t = rangeMatch.value
            return SoapStudyDraft(
                reference = reference,
                scriptureText = scriptureText,
                observationGuide = t.observationGuide,
                contextSummary = t.contextSummary,
                keyWords = t.keyWords,
                godCharacter = t.godCharacter,
                promiseOrCommand = t.promiseOrCommand,
                applicationGuide = t.applicationGuide,
                prayerGuide = t.prayerGuide
            )
        }

        // Smart offline template built from canonical book metadata + detected lexical themes
        val bookInfo = BibleCatalog.findByName(book)
        val lowerText = scriptureText.lowercase()
        val matchedKeywords = lexicon.filter { Regex("""\b${Regex.escape(it.term)}\b""").containsMatchIn(lowerText) }
            .take(4)

        val primaryTheme = matchedKeywords.firstOrNull()?.theme ?: when (bookInfo?.category) {
            "Wisdom & Poetry" -> "honest worship and wisdom"
            "Gospel" -> "Christ's life and teaching"
            "Epistle (Paul)", "General Epistle" -> "grace-shaped daily living"
            "Major Prophet", "Minor Prophet" -> "God's faithfulness and call to renewal"
            else -> "God's covenant faithfulness"
        }

        val keywordsText = if (matchedKeywords.isNotEmpty()) {
            matchedKeywords.joinToString(" • ") { kw ->
                "${kw.term.replaceFirstChar { it.uppercase() }} (${kw.meaning})"
            }
        } else {
            val words = scriptureText.split(Regex("[^a-zA-Z']+"))
                .filter { it.length >= 6 }
                .distinctBy { it.lowercase() }
                .take(3)
            if (words.isNotEmpty()) {
                words.joinToString(" • ") { w -> "$w (reflect on how this shapes the meaning of the verse)" }
            } else {
                "Read the verse slowly twice and circle the word that stands out most to your heart."
            }
        }

        val contextSummary = if (bookInfo != null) {
            "Written in ${bookInfo.name} (${bookInfo.category}, ${bookInfo.author}). ${bookInfo.historicalContext}"
        } else {
            "Reflect on who is speaking, who first heard these words, and how the surrounding chapter supports them."
        }

        val godCharacter = when {
            lowerText.contains("merc") || lowerText.contains("forgiv") -> "Compassionate, slow to anger, and eager to restore."
            lowerText.contains("love") || lowerText.contains("charity") -> "Deeply loving, self-giving, and faithful in covenant care."
            lowerText.contains("strength") || lowerText.contains("power") || lowerText.contains("refuge") -> "Mighty, protective, and steady in times of weakness."
            lowerText.contains("peace") || lowerText.contains("rest") -> "Calm, attentive, and source of unshakable peace."
            lowerText.contains("light") || lowerText.contains("truth") || lowerText.contains("wisdom") -> "All-wise, truthful, and willing to guide His people clearly."
            lowerText.contains("joy") || lowerText.contains("rejoice") || lowerText.contains("praise") -> "Worthy of praise, generous, and giver of lasting joy."
            else -> "Faithful, holy, personal, and actively involved in the lives of His people."
        }

        val promiseOrCommand = when {
            lowerText.contains("shall") || lowerText.contains("will ") ->
                "Notice the promise or assurance inside this verse: anchor your confidence in what God faithfully commits to do."
            lowerText.contains("be ") || lowerText.contains("let ") || lowerText.contains("love one another") || lowerText.contains("trust") ->
                "Look for the gentle invitation or command: what posture of heart is God calling you to choose today?"
            else ->
                "Ask whether this verse offers a promise to trust, a truth to celebrate, or a step of obedience to practice."
        }

        val observationGuide = buildString {
            append("This passage in $reference centers on $primaryTheme. ")
            if (matchedKeywords.isNotEmpty()) {
                append("Pay close attention to words like ${matchedKeywords.joinToString(", ") { "'${it.term}'" }}, which carry deep spiritual weight in Scripture. ")
            }
            append("Read the surrounding verses slowly and ask: What does this reveal about God's heart, and what human need or attitude is being addressed here?")
        }

        val applicationGuide = buildString {
            append("• Re-read $reference once this morning and once before bed so the truth sinks deeper than a quick glance.\n")
            append("• Identify one mindset, conversation, or decision today where $primaryTheme should guide your response.\n")
            append("• Turn one insight from this verse into a concrete kindness or honest step of obedience before the day ends.")
        }

        val prayerGuide = "Lord, thank You for speaking to me through $reference. Open my eyes to see Your character clearly and shape my heart around $primaryTheme. Give me grace to live out this truth today in my thoughts, words, and actions. In Jesus' name, Amen."

        return SoapStudyDraft(
            reference = reference,
            scriptureText = scriptureText,
            observationGuide = observationGuide,
            contextSummary = contextSummary,
            keyWords = keywordsText,
            godCharacter = godCharacter,
            promiseOrCommand = promiseOrCommand,
            applicationGuide = applicationGuide,
            prayerGuide = prayerGuide
        )
    }

    private fun isVerseInsideKey(singleRef: String, rangeKey: String): Boolean {
        val singleVerse = singleRef.substringAfter(":").toIntOrNull() ?: return false
        val rangePart = rangeKey.substringAfter(":")
        val start = rangePart.substringBefore("-").toIntOrNull() ?: return false
        val end = rangePart.substringAfter("-").toIntOrNull() ?: return false
        return singleVerse in start..end
    }
}
