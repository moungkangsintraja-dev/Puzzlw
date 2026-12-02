package com.example.data.curated

import com.example.data.model.LiteraryAuthorInfo
import com.example.data.model.LiteraryDeviceInfo
import com.example.data.model.LiteraryMovementInfo
import com.example.data.model.LiteraryQuoteInfo
import com.example.data.model.RareWordInfo
import com.example.data.model.WritingPromptInfo
import java.util.Calendar

object LiteraryCuratedCatalog {

    val rareWords: List<RareWordInfo> = listOf(
        RareWordInfo(
            word = "Petrichor",
            phonetic = "/ˈpɛt.rɪ.kɔːr/",
            partOfSpeech = "noun",
            definition = "The earthy, pleasant scent produced when rain falls upon dry, sun-baked soil.",
            etymology = "Coined in 1964 from Greek petra ('stone') and ichor ('the ethereal fluid flowing in the veins of the gods').",
            literaryExample = "A sudden petrichor rose from the courtyard flagstones as the first autumn storm broke."
        ),
        RareWordInfo(
            word = "Vellichor",
            phonetic = "/ˈvɛl.ɪ.kɔːr/",
            partOfSpeech = "noun",
            definition = "The wistful, reverent longing stirred by the atmosphere of an old second-hand bookshop.",
            etymology = "A modern literary coinage blending vellum ('parchment') and ichor.",
            literaryExample = "Amid towering oak shelves and yellowed marginalia, vellichor settled over her like velvet dust."
        ),
        RareWordInfo(
            word = "Susurrus",
            phonetic = "/suːˈsʌr.əs/",
            partOfSpeech = "noun",
            definition = "A soft, whispering or rustling sound, as of wind through cypress leaves or hushed voices in a gallery.",
            etymology = "From Latin susurrus ('a whisper, hum, or gentle murmur').",
            literaryExample = "The midnight susurrus of turned pages echoed down the vaulted reading hall."
        ),
        RareWordInfo(
            word = "Hiraeth",
            phonetic = "/ˈhɪə.raɪθ/",
            partOfSpeech = "noun",
            definition = "A deep, homesick longing for a home, era, or sanctuary to which one cannot return—or that perhaps never existed.",
            etymology = "Welsh hiraeth, related to hir ('long') and yearning.",
            literaryExample = "Every stanza of the exile's elegy trembled with quiet hiraeth for the misty valleys of his youth."
        ),
        RareWordInfo(
            word = "Crepuscular",
            phonetic = "/krɪˈpʌs.kjʊ.lər/",
            partOfSpeech = "adjective",
            definition = "Relating to, resembling, or appearing in the dim, enchanted half-light of twilight.",
            etymology = "From Latin crepusculum ('twilight, dusk').",
            literaryExample = "In the crepuscular hush before candle-lighting, the inked lines seemed to breathe."
        ),
        RareWordInfo(
            word = "Palimpsest",
            phonetic = "/ˈpæl.ɪmp.sɛst/",
            partOfSpeech = "noun",
            definition = "A manuscript parchment from which earlier writing has been scraped away to make room for new text, yet traces of the original remain visible beneath.",
            etymology = "From Greek palimpsēstos ('scraped clean again').",
            literaryExample = "The old cathedral city was a living palimpsest of forgotten empires and whispered ballads."
        ),
        RareWordInfo(
            word = "Halcyon",
            phonetic = "/ˈhæl.si.ən/",
            partOfSpeech = "adjective",
            definition = "Denoting a period of time in the past that was idyllically serene, golden, and untroubled.",
            etymology = "From Greek halkyōn ('kingfisher'), fabled to calm the winter seas while brooding on its floating nest.",
            literaryExample = "She kept the letters tied in burgundy ribbon—relics of those halcyon October afternoons."
        )
    )

    val quotes: List<LiteraryQuoteInfo> = listOf(
        LiteraryQuoteInfo(
            quote = "A word after a word after a word is power.",
            author = "Margaret Atwood",
            work = "Spelling"
        ),
        LiteraryQuoteInfo(
            quote = "Poetry is the spontaneous overflow of powerful feelings: it takes its origin from emotion recollected in tranquility.",
            author = "William Wordsworth",
            work = "Preface to Lyrical Ballads"
        ),
        LiteraryQuoteInfo(
            quote = "Fill your paper with the breathings of your heart.",
            author = "William Wordsworth",
            work = "Letters & Notebooks"
        ),
        LiteraryQuoteInfo(
            quote = "The difference between the almost right word and the right word is really a large matter—’tis the difference between the lightning-bug and the lightning.",
            author = "Mark Twain",
            work = "Letter to George Bainton (1888)"
        ),
        LiteraryQuoteInfo(
            quote = "If there is a book that you want to read, but it hasn't been written yet, then you must write it.",
            author = "Toni Morrison",
            work = "Ohio Arts Council Address"
        ),
        LiteraryQuoteInfo(
            quote = "We write to taste life twice, in the moment and in retrospect.",
            author = "Anaïs Nin",
            work = "The Diary of Anaïs Nin"
        ),
        LiteraryQuoteInfo(
            quote = "Tell all the truth but tell it slant — Success in Circuit lies.",
            author = "Emily Dickinson",
            work = "Poem 1263"
        )
    )

    val beautifulExpressions: List<Pair<String, String>> = listOf(
        "The architecture of silence" to "Describing a stillness so structured it feels physical.",
        "Ink-stained aurora" to "Dawn breaking while an author finishes a night's manuscript.",
        "Borrowed candlelight" to "Wisdom or warmth inherited from earlier poets.",
        "A parliament of shadows" to "Dusk gathering around quiet stone cloisters.",
        "The grammar of longing" to "Unspoken gestures and pauses between characters.",
        "Velvet cadence" to "Softly rhythmic, measured prose or meter."
    )

    val literaryDevices: List<LiteraryDeviceInfo> = listOf(
        LiteraryDeviceInfo(
            name = "Metaphor",
            definition = "An implicit comparison that identifies one thing as another unrelated thing without using 'like' or 'as', revealing a hidden likeness.",
            effect = "Compresses complex emotion into a single luminous image.",
            example = "\"Hope is the thing with feathers — That perches in the soul —\"",
            sourceWork = "Emily Dickinson, Poem 314",
            writingPrompt = "Describe grief or memory as a piece of Victorian architecture without naming the emotion."
        ),
        LiteraryDeviceInfo(
            name = "Simile",
            definition = "An explicit comparison between two distinct things introduced by 'like', 'as', or 'than'.",
            effect = "Illuminates an unfamiliar sensation by anchoring it to a vivid sensory touchstone.",
            example = "\"My love is like a red, red rose / That's newly sprung in June.\"",
            sourceWork = "Robert Burns, A Red, Red Rose",
            writingPrompt = "Compare the stillness of a library before rain to three unexpected natural phenomena."
        ),
        LiteraryDeviceInfo(
            name = "Personification",
            definition = "Attributing human intentions, emotions, speech, or bodily gestures to inanimate objects, seasons, or abstract concepts.",
            effect = "Infuses landscapes and objects with moral presence and dramatic agency.",
            example = "\"Because I could not stop for Death — / He kindly stopped for me —\"",
            sourceWork = "Emily Dickinson, Poem 479",
            writingPrompt = "Write a short scene in which an antique pocket watch grows impatient with its owner."
        ),
        LiteraryDeviceInfo(
            name = "Alliteration",
            definition = "The intentional repetition of initial consonant sounds in closely adjacent stressed syllables.",
            effect = "Creates incantatory musicality, urgency, or tactile acoustic texture.",
            example = "\"Deep into that darkness peering, long I stood there wondering, fearing, / Doubting, dreaming dreams no mortal ever dared to dream before.\"",
            sourceWork = "Edgar Allan Poe, The Raven",
            writingPrompt = "Compose a four-line stanza about winter wind using soft sibilants and liquid 'l' sounds."
        ),
        LiteraryDeviceInfo(
            name = "Hyperbole",
            definition = "Deliberate, heightened exaggeration employed for dramatic intensity, lyric passion, or ironic emphasis rather than literal fact.",
            effect = "Elevates an emotional state to mythic or unforgettable scale.",
            example = "\"I will love you till a' the seas gang dry, / And the rocks melt wi' the sun.\"",
            sourceWork = "Robert Burns",
            writingPrompt = "Write an exaggerated vow made by a character who knows they are about to depart forever."
        ),
        LiteraryDeviceInfo(
            name = "Oxymoron",
            definition = "A compressed figure of speech that juxtaposes two directly contradictory terms side by side.",
            effect = "Captures paradox, ambivalent feeling, or tragic irony in two words.",
            example = "\"Parting is such sweet sorrow, / That I shall say good night till it be morrow.\"",
            sourceWork = "William Shakespeare, Romeo and Juliet",
            writingPrompt = "Build a paragraph around three oxymorons describing a bittersweet reunion."
        ),
        LiteraryDeviceInfo(
            name = "Irony",
            definition = "A contrast between expectation and reality—whether verbal (saying the opposite), situational (an inverted outcome), or dramatic (the audience knows what a character does not).",
            effect = "Deepens moral complexity, wit, and tragic resonance.",
            example = "\"Look on my Works, ye Mighty, and despair! / Nothing beside remains.\"",
            sourceWork = "Percy Bysshe Shelley, Ozymandias",
            writingPrompt = "Outline a scene where an archivist searches tirelessly for a letter already tucked inside her own coat."
        ),
        LiteraryDeviceInfo(
            name = "Symbolism",
            definition = "Using a concrete object, color, gesture, or natural motif to evoke layered abstract meanings beyond its literal surface.",
            effect = "Allows a story or poem to reverberate across multiple levels of interpretation.",
            example = "The green light at the end of Daisy's dock, embodying unreachable longing.",
            sourceWork = "F. Scott Fitzgerald, The Great Gatsby",
            writingPrompt = "Choose an ordinary heirloom (a cracked teacup, a brass key) and let its meaning shift twice across one page."
        ),
        LiteraryDeviceInfo(
            name = "Enjambment",
            definition = "In poetry, running a grammatical clause or phrase across a line break without terminal punctuation.",
            effect = "Generates forward momentum, surprise turns, and double meanings at the line's edge.",
            example = "\"April is the cruellest month, breeding / Lilacs out of the dead land, mixing / Memory and desire...\"",
            sourceWork = "T. S. Eliot, The Waste Land",
            writingPrompt = "Write an eight-line poem where every line break briefly misleads the reader until the next line resolves it."
        ),
        LiteraryDeviceInfo(
            name = "Imagery",
            definition = "Vivid, sensory-specific language appealing to sight, sound, touch, scent, taste, or motion.",
            effect = "Grounds abstract themes in lived, unforgettable physical immediacy.",
            example = "\"Season of mists and mellow fruitfulness, / Close bosom-friend of the maturing sun...\"",
            sourceWork = "John Keats, To Autumn",
            writingPrompt = "Describe a midnight study purely through scent, temperature, and sound—without mentioning sight."
        )
    )

    val writingPrompts: List<WritingPromptInfo> = listOf(
        WritingPromptInfo(
            title = "The Marginalia Confession",
            category = "Essays",
            prompt = "While cataloging a donor's library, a scholar discovers handwritten margin notes replying to one another across forty years—and recognizes the final signature."
        ),
        WritingPromptInfo(
            title = "Sonnet at Low Tide",
            category = "Poems",
            prompt = "Compose a poem in iambic or free cadence observing a ruined coastal lighthouse just as fog swallows the horizon."
        ),
        WritingPromptInfo(
            title = "The Unsent Postscript",
            category = "Short Stories",
            prompt = "Begin a story with the final sentence of an unsent letter found inside a rented piano bench."
        ),
        WritingPromptInfo(
            title = "Cartography of Quiet Rooms",
            category = "Journals",
            prompt = "Write a reflective page mapping the three rooms where you felt most wholly yourself, focusing on light and texture."
        )
    )

    val literaryMovements: List<LiteraryMovementInfo> = listOf(
        LiteraryMovementInfo(
            name = "Classical Literature",
            period = "c. 800 BCE – 500 CE",
            hallmarks = listOf("Epic & tragic grandeur", "Harmony, proportion & rhetoric", "Fate vs. moral agency", "Pastoral & lyric forms"),
            overview = "Rooted in ancient Greece and Rome, Classical literature established the foundational architecture of Western poetics—epic invocation, dramatic catharsis, lyric meter, and civic rhetoric.",
            keyAuthors = listOf("Homer", "Sappho", "Sophocles", "Virgil", "Ovid", "Horace"),
            essentialReading = listOf("The Odyssey — Homer", "Antigone — Sophocles", "Metamorphoses — Ovid", "Poetics — Aristotle")
        ),
        LiteraryMovementInfo(
            name = "Romanticism",
            period = "c. 1785 – 1837",
            hallmarks = listOf("Sublime power of nature", "Sovereign imagination & emotion", "Rebellion against industrial rationalism", "Folklore & medievalism"),
            overview = "A passionate revolt against Enlightenment rigidness, Romanticism elevated personal intuition, untamed landscapes, mythic wonder, and the musicality of ordinary speech.",
            keyAuthors = listOf("William Wordsworth", "Samuel Taylor Coleridge", "John Keats", "Percy Bysshe Shelley", "Mary Shelley", "Lord Byron"),
            essentialReading = listOf("Lyrical Ballads — Wordsworth & Coleridge", "Odes — John Keats", "Frankenstein — Mary Shelley")
        ),
        LiteraryMovementInfo(
            name = "Gothic Literature",
            period = "c. 1764 – late 19th Century",
            hallmarks = listOf("Atmospheric ruins & ancestral curses", "Psychological dread & doubles", "Sublime terror vs. rational inquiry", "Haunted interiors"),
            overview = "Born alongside Romanticism, the Gothic explores the shadowed corridors of memory, madness, and repression through decaying abbeys, stormy moors, and unreliable narrators.",
            keyAuthors = listOf("Mary Shelley", "Edgar Allan Poe", "Emily Brontë", "Bram Stoker", "Robert Louis Stevenson"),
            essentialReading = listOf("Wuthering Heights — Emily Brontë", "The Fall of the House of Usher — Poe", "Dracula — Bram Stoker")
        ),
        LiteraryMovementInfo(
            name = "Victorian Literature",
            period = "1837 – 1901",
            hallmarks = listOf("Social realism & moral conscience", "Serialized sprawling novels", "Tension between faith, science & empire", "Dramatic monologue in verse"),
            overview = "Set against rapid industrialization and social upheaval, Victorian writers forged towering psychological novels and sharp-eyed poetry probing class, duty, and private doubt.",
            keyAuthors = listOf("Charles Dickens", "Charlotte Brontë", "George Eliot", "Alfred, Lord Tennyson", "Robert Browning", "Thomas Hardy"),
            essentialReading = listOf("Jane Eyre — Charlotte Brontë", "Middlemarch — George Eliot", "Great Expectations — Dickens", "In Memoriam — Tennyson")
        ),
        LiteraryMovementInfo(
            name = "Modernism",
            period = "c. 1900 – 1945",
            hallmarks = listOf("Stream of consciousness", "Fragmented chronology & perspective", "Urban alienation & mythic allusion", "Rejection of Victorian certainty"),
            overview = "Shattered by global war and rapid modernity, Modernists reinvented form itself—'making it new' through interior monologue, imagist compression, and polyphonic collage.",
            keyAuthors = listOf("Virginia Woolf", "James Joyce", "T. S. Eliot", "W. B. Yeats", "Ezra Pound", "Katherine Mansfield"),
            essentialReading = listOf("To the Lighthouse — Virginia Woolf", "The Waste Land — T. S. Eliot", "Dubliners — James Joyce")
        ),
        LiteraryMovementInfo(
            name = "Postmodernism",
            period = "c. 1945 – Present",
            hallmarks = listOf("Metafiction & self-reflexivity", "Pastiche & intertextuality", "Playful irony & unreliable histories", "Dissolving high/low boundaries"),
            overview = "Postmodernism delights in exposing the seams of storytelling itself—weaving labyrinthine plots, historical revision, and linguistic playfulness.",
            keyAuthors = listOf("Jorge Luis Borges", "Italo Calvino", "Toni Morrison", "Margaret Atwood", "Gabriel García Márquez", "Salman Rushdie"),
            essentialReading = listOf("If on a winter's night a traveler — Italo Calvino", "Beloved — Toni Morrison", "Ficciones — Borges")
        )
    )

    val literaryHistoryEras: List<Pair<String, String>> = listOf(
        "Old & Middle English (450–1500)" to "Alliterative heroic epics (Beowulf) evolving through Norman French influence into Chaucer's vivid Canterbury Tales.",
        "The English Renaissance (1500–1660)" to "Humanist flowering of Shakespearean drama, sonnet sequences, Metaphysical wit (Donne), and Milton's Paradise Lost.",
        "Restoration & Enlightenment (1660–1785)" to "Augustan satire (Pope, Swift), rise of the English novel (Defoe, Austen precursors), and Samuel Johnson's monumental Dictionary.",
        "Romantic & Victorian Ages (1785–1901)" to "Lyric revolution of nature and feeling followed by monumental social novels and dramatic verse.",
        "Modern & Contemporary Eras (1901–Now)" to "Experimental consciousness, postcolonial voices, and global English literatures reshaping canon and form."
    )

    val authorsAndPoets: List<LiteraryAuthorInfo> = listOf(
        LiteraryAuthorInfo(
            name = "John Keats",
            lifespan = "1795–1821",
            movement = "English Romanticism",
            biographyNote = "Master of lush sensory imagery and 'Negative Capability'—the capacity to dwell in mystery without irritable reaching after fact.",
            notableWorks = listOf("Ode to a Nightingale", "To Autumn", "Ode on a Grecian Urn"),
            signatureQuote = "Beauty is truth, truth beauty,—that is all / Ye know on earth, and all ye need to know."
        ),
        LiteraryAuthorInfo(
            name = "Virginia Woolf",
            lifespan = "1882–1941",
            movement = "Modernism",
            biographyNote = "Pioneered luminous stream-of-consciousness prose capturing the fleeting 'luminous halo' of subjective time and memory.",
            notableWorks = listOf("Mrs Dalloway", "To the Lighthouse", "A Room of One's Own"),
            signatureQuote = "Lock up your libraries if you like; but there is no gate, no lock, no bolt that you can set upon the freedom of my mind."
        ),
        LiteraryAuthorInfo(
            name = "Emily Dickinson",
            lifespan = "1830–1886",
            movement = "American Lyric / Proto-Modernist",
            biographyNote = "Wrote nearly 1,800 compressed, slant-rhymed poems marked by dashes, startling metaphors, and fearless metaphysics.",
            notableWorks = listOf("Hope is the thing with feathers", "Because I could not stop for Death", "I dwell in Possibility"),
            signatureQuote = "I dwell in Possibility — / A fairer House than Prose —"
        ),
        LiteraryAuthorInfo(
            name = "William Shakespeare",
            lifespan = "1564–1616",
            movement = "English Renaissance",
            biographyNote = "Coined or popularized over 1,700 English words while fusing blank verse drama with unmatched psychological depth.",
            notableWorks = listOf("Hamlet", "Macbeth", "The Tempest", "Sonnets"),
            signatureQuote = "We are such stuff as dreams are made on, and our little life is rounded with a sleep."
        ),
        LiteraryAuthorInfo(
            name = "Edgar Allan Poe",
            lifespan = "1809–1849",
            movement = "American Gothic",
            biographyNote = "Architect of the psychological horror tale, modern detective fiction, and musical theories of poetic unity.",
            notableWorks = listOf("The Raven", "The Tell-Tale Heart", "Annabel Lee"),
            signatureQuote = "All that we see or seem is but a dream within a dream."
        )
    )

    val literaryTerminology: List<Pair<String, String>> = listOf(
        "Iambic Pentameter" to "A line of ten syllables arranged in five pairs of unstressed-then-stressed beats (da-DUM da-DUM).",
        "Caesura" to "A deliberate rhythmic pause near the middle of a poetic line, often marked by punctuation.",
        "Volta" to "The rhetorical 'turn' in a sonnet where the argument shifts perspective, typically at line 9 or the final couplet.",
        "Bildungsroman" to "A coming-of-age novel tracing the moral, psychological, and spiritual maturation of its protagonist.",
        "Epistolary" to "A narrative composed entirely or largely through letters, diary entries, or archival documents.",
        "Ekphrasis" to "Vivid literary description of or meditation upon a visual work of art (such as Keats's Grecian Urn).",
        "Anaphora" to "Repetition of a word or phrase at the opening of successive clauses or poetic lines for rhythmic emphasis.",
        "Foreshadowing" to "Subtle early clues or motifs planted in a narrative to anticipate later turns without spoiling surprise."
    )

    fun wordOfTheDay(): RareWordInfo {
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return rareWords[day % rareWords.size]
    }

    fun quoteOfTheDay(): LiteraryQuoteInfo {
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return quotes[day % quotes.size]
    }
}
