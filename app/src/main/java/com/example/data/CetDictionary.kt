package com.example.data

import android.content.Context
import android.util.Log
import com.example.model.WordDefinition

/**
 * 100% offline English-Chinese dictionary deployed locally in app assets (`assets/dict/`).
 * Supports instant exact lookup, rich English morphological lemmatization (irregular verbs,
 * plurals, verb tenses, comparatives, adverbs, hyphenated words), and bilingual offline search.
 */
object CetDictionary {
    private const val TAG = "CetDictionary"
    private val DICT_ASSETS = listOf(
        "dict/cet_dict_a_f.tsv",
        "dict/cet_dict_g_m.tsv",
        "dict/cet_dict_n_s.tsv",
        "dict/cet_dict_t_z.tsv"
    )

    @Volatile
    private var entries: Map<String, WordDefinition> = emptyMap()

    @Volatile
    private var orderedEntries: List<WordDefinition> = emptyList()

    @Volatile
    private var isLoaded: Boolean = false

    private val extraEntries: Map<String, WordDefinition> = listOf(
        WordDefinition("dissolve", "/dɪˈzɒlv/", "v.", "溶解；分解；解散", "CET-4/6 高频", collocations = listOf("dissolve fibers", "dissolve in water")),
        WordDefinition("built-in", "/ˌbɪltˈɪn/", "adj.", "内置的；固有的；嵌入式的", "CET-4/6 核心", collocations = listOf("built-in dictionary", "built-in sensor")),
        WordDefinition("self-paced", "/ˌselfˈpeɪst/", "adj.", "自定进度的；自主节奏的", "CET-6 核心", collocations = listOf("self-paced learning", "self-paced practice")),
        WordDefinition("bacterial", "/bækˈtɪəriəl/", "adj.", "细菌的；由细菌引起的", "CET-6 核心", collocations = listOf("bacterial growth", "bacterial colony")),
        WordDefinition("acoustically", "/əˈkuːstɪkli/", "adv.", "在声学上；从音效来看", "CET-6 核心", collocations = listOf("acoustically brighter")),
        WordDefinition("dynamically", "/daɪˈnæmɪkli/", "adv.", "动态地；充满活力地", "CET-6 核心", collocations = listOf("adjust dynamically")),
        WordDefinition("ironically", "/aɪˈrɒnɪkli/", "adv.", "具有讽刺意味的是；出乎意料地", "CET-6 高频", collocations = listOf("ironically enough")),
        WordDefinition("randomized", "/ˈrændəmaɪzd/", "adj.", "随机化的；随机编码的", "CET-6 核心", collocations = listOf("randomized trial", "randomized codes")),
        WordDefinition("refundable", "/rɪˈfʌndəbl/", "adj.", "可退款的；可退还的", "CET-4/6 核心", collocations = listOf("refundable deposit", "refundable ticket"))
    ).associateBy { it.word.lowercase() }

    private val irregularForms: Map<String, String> = mapOf(
        "am" to "be", "is" to "be", "are" to "be", "was" to "be", "were" to "be", "been" to "be", "being" to "be",
        "has" to "have", "had" to "have", "having" to "have",
        "does" to "do", "did" to "do", "done" to "do", "doing" to "do",
        "went" to "go", "gone" to "go", "going" to "go",
        "came" to "come", "coming" to "come",
        "took" to "take", "taken" to "take", "taking" to "take",
        "made" to "make", "making" to "make",
        "gave" to "give", "given" to "give", "giving" to "give",
        "got" to "get", "gotten" to "get", "getting" to "get",
        "found" to "find", "finding" to "find",
        "built" to "build", "building" to "build",
        "began" to "begin", "begun" to "begin", "beginning" to "begin",
        "broke" to "break", "broken" to "break",
        "brought" to "bring",
        "bought" to "buy",
        "caught" to "catch",
        "chose" to "choose", "chosen" to "choose",
        "cut" to "cut", "cutting" to "cut",
        "drank" to "drink", "drunk" to "drink",
        "drove" to "drive", "driven" to "drive",
        "dug" to "dig", "digging" to "dig",
        "ate" to "eat", "eaten" to "eat",
        "fell" to "fall", "fallen" to "fall",
        "fed" to "feed",
        "felt" to "feel",
        "fought" to "fight",
        "flew" to "fly", "flown" to "fly",
        "forgot" to "forget", "forgotten" to "forget",
        "froze" to "freeze", "frozen" to "freeze",
        "grew" to "grow", "grown" to "grow",
        "heard" to "hear",
        "held" to "hold",
        "hid" to "hide", "hidden" to "hide",
        "kept" to "keep",
        "knew" to "know", "known" to "know",
        "led" to "lead",
        "left" to "leave",
        "lent" to "lend",
        "lost" to "lose",
        "meant" to "mean",
        "met" to "meet",
        "paid" to "pay",
        "put" to "put", "putting" to "put",
        "ran" to "run", "running" to "run",
        "rose" to "rise", "risen" to "rise",
        "said" to "say",
        "saw" to "see", "seen" to "see",
        "sold" to "sell",
        "sent" to "send",
        "set" to "set", "setting" to "set",
        "shook" to "shake", "shaken" to "shake",
        "slept" to "sleep",
        "spoke" to "speak", "spoken" to "speak",
        "spent" to "spend",
        "stood" to "stand",
        "struck" to "strike",
        "swept" to "sweep",
        "taught" to "teach",
        "told" to "tell",
        "thought" to "think",
        "threw" to "throw", "thrown" to "throw",
        "tore" to "tear", "torn" to "tear",
        "understood" to "understand",
        "withdrew" to "withdraw", "withdrawn" to "withdraw",
        "wore" to "wear", "worn" to "wear",
        "won" to "win", "winning" to "win",
        "wrote" to "write", "written" to "write",
        "children" to "child", "men" to "man", "women" to "woman",
        "feet" to "foot", "mice" to "mouse", "leaves" to "leaf",
        "lives" to "life", "shelves" to "shelf", "phenomena" to "phenomenon",
        "better" to "good", "best" to "good", "worse" to "bad", "worst" to "bad",
        "more" to "much", "most" to "much", "less" to "little", "least" to "little",
        "elderly" to "elder", "sunken" to "sink"
    )

    fun ensureLoaded(context: Context) {
        if (isLoaded && entries.isNotEmpty()) return
        synchronized(this) {
            if (isLoaded && entries.isNotEmpty()) return
            val map = LinkedHashMap<String, WordDefinition>(4096)
            val assets = context.applicationContext.assets
            for (path in DICT_ASSETS) {
                try {
                    assets.open(path).bufferedReader(Charsets.UTF_8).useLines { lines ->
                        lines.forEach { rawLine ->
                            val line = rawLine.trim()
                            if (line.isEmpty() || line.startsWith("#")) return@forEach
                            val parts = line.split('\t')
                            if (parts.size >= 5) {
                                val word = parts[0].trim()
                                val key = word.lowercase()
                                val collocations = if (parts.size >= 6 && parts[5].isNotBlank()) {
                                    parts[5].split('|').map { it.trim() }.filter { it.isNotEmpty() }
                                } else {
                                    emptyList()
                                }
                                map[key] = WordDefinition(
                                    word = word,
                                    phonetic = parts[1].trim(),
                                    partOfSpeech = parts[2].trim(),
                                    meaningZh = parts[3].trim(),
                                    examTag = parts[4].trim(),
                                    collocations = collocations
                                )
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to load dictionary shard: $path", e)
                }
            }
            for ((k, v) in extraEntries) {
                map.putIfAbsent(k, v)
            }
            entries = map
            orderedEntries = map.values.sortedBy { it.word.lowercase() }
            isLoaded = true
        }
    }

    val totalEntries: Int
        get() = entries.size

    fun normalizeWord(raw: String): String {
        return raw.trim()
            .replace(Regex("^[^a-zA-Z]+|[^a-zA-Z]+$"), "")
            .lowercase()
    }

    /**
     * 100% offline lookup with exact match, irregular form resolution,
     * morphological lemmatization, and hyphenated compound fallback.
     */
    fun lookupLocal(rawWord: String): WordDefinition? {
        val cleaned = rawWord.trim()
            .replace(Regex("^[^a-zA-Z]+|[^a-zA-Z]+$"), "")
            .lowercase()
        if (cleaned.isBlank()) return null

        // 1. Direct exact hit (including hyphenated words like built-in, hands-on, self-paced)
        entries[cleaned]?.let { return it }
        extraEntries[cleaned]?.let { return it }

        // Strip apostrophe possessive like bird's / newspaper's
        val base = cleaned.removeSuffix("'s").removeSuffix("’s")
        if (base != cleaned) {
            entries[base]?.let { return it.copy(matchedFrom = cleaned) }
        }

        // 2. Irregular verbs / irregular plurals / irregular comparatives
        irregularForms[base]?.let { root ->
            entries[root]?.let { return it.copy(matchedFrom = cleaned) }
        }

        // 3. Morphological suffix candidates
        val candidates = buildCandidates(base)
        for (cand in candidates) {
            entries[cand]?.let { return it.copy(matchedFrom = cleaned) }
            extraEntries[cand]?.let { return it.copy(matchedFrom = cleaned) }
            irregularForms[cand]?.let { root ->
                entries[root]?.let { return it.copy(matchedFrom = cleaned) }
            }
        }

        // 4. Hyphenated compound fallback (e.g., "micro-forest" -> try last/main part or first part)
        if (base.contains('-')) {
            val parts = base.split('-').filter { it.length >= 3 }
            for (part in parts.asReversed()) {
                lookupSingleToken(part)?.let { return it.copy(matchedFrom = cleaned) }
            }
        }

        return null
    }

    /**
     * Offline English & Chinese dictionary search for VocabScreen.
     */
    fun searchOffline(query: String, limit: Int = 25): List<WordDefinition> {
        val q = query.trim().lowercase()
        if (q.isBlank()) return emptyList()

        val exact = mutableListOf<WordDefinition>()
        val prefix = mutableListOf<WordDefinition>()
        val contains = mutableListOf<WordDefinition>()

        for (def in orderedEntries) {
            val w = def.word.lowercase()
            when {
                w == q -> exact += def
                w.startsWith(q) -> prefix += def
                w.contains(q) || def.meaningZh.lowercase().contains(q) -> contains += def
            }
            if (exact.size + prefix.size >= limit && contains.size >= limit) break
        }
        return (exact + prefix + contains).take(limit)
    }

    private fun lookupSingleToken(token: String): WordDefinition? {
        entries[token]?.let { return it }
        irregularForms[token]?.let { root -> entries[root]?.let { return it } }
        for (cand in buildCandidates(token)) {
            entries[cand]?.let { return it }
        }
        return null
    }

    private fun buildCandidates(word: String): List<String> = buildList {
        if (word.endsWith("ies") && word.length > 4) add(word.dropLast(3) + "y")
        if (word.endsWith("ves") && word.length > 4) {
            add(word.dropLast(3) + "f")
            add(word.dropLast(3) + "fe")
        }
        if (word.endsWith("es") && word.length > 3) add(word.dropLast(2))
        if (word.endsWith("s") && word.length > 3) add(word.dropLast(1))

        if (word.endsWith("ied") && word.length > 4) add(word.dropLast(3) + "y")
        if (word.endsWith("ed") && word.length > 4) {
            val stem = word.dropLast(2)
            add(stem)
            add(word.dropLast(1)) // e.g., adopted/used -> use
            if (stem.length >= 3 && stem[stem.length - 1] == stem[stem.length - 2]) {
                add(stem.dropLast(1)) // e.g., dropped -> drop
            }
        }
        if (word.endsWith("ying") && word.length > 5) add(word.dropLast(4) + "ie")
        if (word.endsWith("ing") && word.length > 5) {
            val stem = word.dropLast(3)
            add(stem)
            add(stem + "e")
            if (stem.length >= 3 && stem[stem.length - 1] == stem[stem.length - 2]) {
                add(stem.dropLast(1)) // e.g., running/planning -> plan
            }
        }
        if (word.endsWith("ally") && word.length > 5) {
            add(word.dropLast(4)) // acoustically -> acoustic
            add(word.dropLast(2)) // nationally -> national
        }
        if (word.endsWith("ily") && word.length > 4) add(word.dropLast(3) + "y")
        if (word.endsWith("ly") && word.length > 4) {
            add(word.dropLast(2))
            add(word.dropLast(2) + "e")
        }
        if (word.endsWith("ier") && word.length > 4) add(word.dropLast(3) + "y")
        if (word.endsWith("iest") && word.length > 5) add(word.dropLast(4) + "y")
        if (word.endsWith("er") && word.length > 4) {
            val stem = word.dropLast(2)
            add(stem)
            add(word.dropLast(1))
            if (stem.length >= 3 && stem[stem.length - 1] == stem[stem.length - 2]) {
                add(stem.dropLast(1))
            }
        }
        if (word.endsWith("est") && word.length > 5) {
            add(word.dropLast(3))
            add(word.dropLast(2))
        }
        if (word.endsWith("ness") && word.length > 6) {
            val stem = word.dropLast(4)
            add(stem)
            if (stem.endsWith("i")) add(stem.dropLast(1) + "y")
        }
        if (word.endsWith("ment") && word.length > 6) add(word.dropLast(4))
        if (word.endsWith("able") && word.length > 6) {
            add(word.dropLast(4))
            add(word.dropLast(4) + "e")
        }
        if (word.endsWith("ible") && word.length > 6) add(word.dropLast(4) + "e")
        if (word.endsWith("ation") && word.length > 7) {
            add(word.dropLast(5) + "e")
            add(word.dropLast(5))
        }
        if (word.endsWith("al") && word.length > 5) {
            add(word.dropLast(2))
            add(word.dropLast(2) + "e")
        }
        if (word.endsWith("less") && word.length > 6) add(word.dropLast(4))
        if (word.endsWith("ful") && word.length > 5) add(word.dropLast(3))
        if (word.startsWith("re") && word.length > 5) add(word.drop(2))
        if (word.startsWith("un") && word.length > 5) add(word.drop(2))
        if (word.startsWith("non") && word.length > 6) add(word.drop(3))
    }
}
