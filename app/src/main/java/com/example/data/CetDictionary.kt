package com.example.data

import com.example.model.WordDefinition

object CetDictionary {
    private val entries: Map<String, WordDefinition> = listOf(
        WordDefinition(
            word = "sustainable",
            phonetic = "/səˈsteɪnəbl/",
            partOfSpeech = "adj.",
            meaningZh = "可持续的；环保且能长期维持的",
            examTag = "CET-4/6 高频",
            exampleEn = "Cities are planting micro-forests as a sustainable cooling strategy.",
            exampleZh = "城市正在种植微型森林作为一种可持续的降温策略。",
            collocations = listOf("sustainable development", "sustainable energy")
        ),
        WordDefinition(
            word = "biodiversity",
            phonetic = "/ˌbaɪəʊdaɪˈvɜːsəti/",
            partOfSpeech = "n.",
            meaningZh = "生物多样性",
            examTag = "CET-4/6 核心",
            exampleEn = "Urban pocket parks remarkably boost local biodiversity.",
            exampleZh = "城市口袋公园显著提升了当地的生物多样性。",
            collocations = listOf("protect biodiversity", "loss of biodiversity")
        ),
        WordDefinition(
            word = "mitigate",
            phonetic = "/ˈmɪtɪɡeɪt/",
            partOfSpeech = "v.",
            meaningZh = "缓和；减轻；使……不那么严重",
            examTag = "CET-6 高频",
            exampleEn = "Dense trees help mitigate extreme summer heat waves.",
            exampleZh = "茂密的树木有助于缓解极端夏季热浪。",
            collocations = listOf("mitigate climate risk", "mitigate the impact")
        ),
        WordDefinition(
            word = "emissions",
            phonetic = "/ɪˈmɪʃnz/",
            partOfSpeech = "n.",
            meaningZh = "排放物；散发（尤指温室气体）",
            examTag = "CET-4 高频",
            exampleEn = "The initiative aims to cut carbon emissions by forty percent.",
            exampleZh = "该倡议旨在将碳排放量减少40%。",
            collocations = listOf("carbon emissions", "cut emissions")
        ),
        WordDefinition(
            word = "archive",
            phonetic = "/ˈɑːkaɪv/",
            partOfSpeech = "n. / v.",
            meaningZh = "档案馆；历史档案；将……归档",
            examTag = "CET-4/6 核心",
            exampleEn = "She is digitizing old campus newspapers for the university archive.",
            exampleZh = "她正在将旧校报数字化以存入大学档案馆。",
            collocations = listOf("digital archive", "historical archives")
        ),
        WordDefinition(
            word = "internship",
            phonetic = "/ˈɪntɜːnʃɪp/",
            partOfSpeech = "n.",
            meaningZh = "实习；实习期",
            examTag = "CET-4 必考",
            exampleEn = "The summer internship requires at least twelve hours a week.",
            exampleZh = "暑期实习每周至少需要十二个小时。",
            collocations = listOf("paid internship", "apply for an internship")
        ),
        WordDefinition(
            word = "consolidation",
            phonetic = "/kənˌsɒlɪˈdeɪʃn/",
            partOfSpeech = "n.",
            meaningZh = "巩固；强化；整合",
            examTag = "CET-6 核心",
            exampleEn = "Deep sleep plays an essential role in memory consolidation.",
            exampleZh = "深度睡眠在记忆巩固中起着至关重要的作用。",
            collocations = listOf("memory consolidation", "fiscal consolidation")
        ),
        WordDefinition(
            word = "cognitive",
            phonetic = "/ˈkɒɡnətɪv/",
            partOfSpeech = "adj.",
            meaningZh = "认知的；感知的；思维过程的",
            examTag = "CET-6 高频",
            exampleEn = "Excessive screen switching increases cognitive load during lectures.",
            exampleZh = "听课时频繁切换屏幕会增加认知负荷。",
            collocations = listOf("cognitive load", "cognitive ability")
        ),
        WordDefinition(
            word = "reservoir",
            phonetic = "/ˈrezəvwɑː(r)/",
            partOfSpeech = "n.",
            meaningZh = "水库；蓄水池；储藏",
            examTag = "CET-4/6 核心",
            exampleEn = "Floating solar panels cover nearly a third of the municipal reservoir.",
            exampleZh = "水上漂浮光伏板覆盖了市政水库近三分之一的面积。",
            collocations = listOf("water reservoir", "natural reservoir")
        ),
        WordDefinition(
            word = "evaporation",
            phonetic = "/ɪˌvæpəˈreɪʃn/",
            partOfSpeech = "n.",
            meaningZh = "蒸发；水分挥发",
            examTag = "CET-4/6 核心",
            exampleEn = "Shade from the panels reduces water evaporation during dry months.",
            exampleZh = "光伏板的遮阴效果减少了干旱月份的水分蒸发。",
            collocations = listOf("reduce evaporation", "rate of evaporation")
        ),
        WordDefinition(
            word = "procrastination",
            phonetic = "/prəˌkræstɪˈneɪʃn/",
            partOfSpeech = "n.",
            meaningZh = "拖延；拖延症",
            examTag = "CET-4/6 高频",
            exampleEn = "Psychologists note that procrastination stems from emotional avoidance.",
            exampleZh = "心理学家指出，拖延源于情绪上的逃避。",
            collocations = listOf("overcome procrastination", "chronic procrastination")
        ),
        WordDefinition(
            word = "curate",
            phonetic = "/kjʊəˈreɪt/",
            partOfSpeech = "v.",
            meaningZh = "策展；精心挑选并组织",
            examTag = "CET-6 进阶",
            exampleEn = "Student volunteers helped curate an interactive ceramics exhibition.",
            exampleZh = "学生志愿者协助策划了一场互动陶瓷展。",
            collocations = listOf("curate an exhibition", "curated collection")
        ),
        WordDefinition(
            word = "commute",
            phonetic = "/kəˈmjuːt/",
            partOfSpeech = "v. / n.",
            meaningZh = "通勤；上下班往返路程",
            examTag = "CET-4 必考",
            exampleEn = "The new high-speed line has cut the daily commute in half.",
            exampleZh = "新高铁线路将每日通勤时间缩短了一半。",
            collocations = listOf("daily commute", "commute to work")
        ),
        WordDefinition(
            word = "infrastructure",
            phonetic = "/ˈɪnfrəstrʌktʃə(r)/",
            partOfSpeech = "n.",
            meaningZh = "基础设施；公共建设系统",
            examTag = "CET-4/6 高频",
            exampleEn = "Rural counties are upgrading transport infrastructure to attract visitors.",
            exampleZh = "乡村地区正在升级交通基础设施以吸引游客。",
            collocations = listOf("public infrastructure", "digital infrastructure")
        ),
        WordDefinition(
            word = "canopy",
            phonetic = "/ˈkænəpi/",
            partOfSpeech = "n.",
            meaningZh = "树冠层；遮篷；罩",
            examTag = "CET-6 核心",
            exampleEn = "A continuous tree canopy can lower street temperatures by five degrees.",
            exampleZh = "连绵的树冠层可将街道温度降低五摄氏度。",
            collocations = listOf("forest canopy", "tree canopy")
        ),
        WordDefinition(
            word = "fatigue",
            phonetic = "/fəˈtiːɡ/",
            partOfSpeech = "n.",
            meaningZh = "疲劳；厌倦；疲惫感",
            examTag = "CET-4/6 高频",
            exampleEn = "Consumers are experiencing subscription fatigue from overlapping apps.",
            exampleZh = "消费者正因功能重叠的应用而感到订阅疲劳。",
            collocations = listOf("subscription fatigue", "mental fatigue")
        ),
        WordDefinition(
            word = "biodegradable",
            phonetic = "/ˌbaɪəʊdɪˈɡreɪdəbl/",
            partOfSpeech = "adj.",
            meaningZh = "可生物降解的",
            examTag = "CET-6 高频",
            exampleEn = "Mycelium foam is a fully biodegradable alternative to polystyrene.",
            exampleZh = "菌丝体泡沫是聚苯乙烯的完全可生物降解替代品。",
            collocations = listOf("biodegradable packaging", "biodegradable material")
        ),
        WordDefinition(
            word = "subsidy",
            phonetic = "/ˈsʌbsədi/",
            partOfSpeech = "n.",
            meaningZh = "补贴；津贴；补助金",
            examTag = "CET-6 核心",
            exampleEn = "Early-stage green manufacturers often rely on government subsidies.",
            exampleZh = "初创绿色制造企业往往依赖政府补贴。",
            collocations = listOf("government subsidy", "agricultural subsidies")
        ),
        WordDefinition(
            word = "retention",
            phonetic = "/rɪˈtenʃn/",
            partOfSpeech = "n.",
            meaningZh = "记忆保持；留存；保留",
            examTag = "CET-6 核心",
            exampleEn = "Active recall markedly outperforms passive rereading for retention.",
            exampleZh = "在知识留存方面，主动回忆显著优于被动重读。",
            collocations = listOf("memory retention", "customer retention")
        ),
        WordDefinition(
            word = "manuscript",
            phonetic = "/ˈmænjuskrɪpt/",
            partOfSpeech = "n.",
            meaningZh = "手稿；原稿；古抄本",
            examTag = "CET-6 核心",
            exampleEn = "Multispectral imaging revealed faded ink beneath the medieval manuscript.",
            exampleZh = "多光谱成像技术揭示了中世纪手稿下褪色的墨迹。",
            collocations = listOf("ancient manuscript", "original manuscript")
        ),
        WordDefinition(
            word = "acidification",
            phonetic = "/əˌsɪdɪfɪˈkeɪʃn/",
            partOfSpeech = "n.",
            meaningZh = "酸化（常指海洋酸化）",
            examTag = "CET-6 进阶",
            exampleEn = "Ocean acidification weakens the calcium skeletons of coral reefs.",
            exampleZh = "海洋酸化削弱了珊瑚礁的钙质骨骼。",
            collocations = listOf("ocean acidification", "soil acidification")
        ),
        WordDefinition(
            word = "resilience",
            phonetic = "/rɪˈzɪliəns/",
            partOfSpeech = "n.",
            meaningZh = "韧性；恢复力；适应力",
            examTag = "CET-6 高频",
            exampleEn = "Marine biologists are breeding heat-tolerant corals to build resilience.",
            exampleZh = "海洋生物学家正在培育耐热珊瑚以增强生态韧性。",
            collocations = listOf("climate resilience", "build resilience")
        ),
        WordDefinition(
            word = "algorithmic",
            phonetic = "/ˌælɡəˈrɪðmɪk/",
            partOfSpeech = "adj.",
            meaningZh = "算法的；基于算法驱动的",
            examTag = "CET-6 前沿",
            exampleEn = "Algorithmic newsrooms can draft earnings summaries in seconds.",
            exampleZh = "算法新闻室可在几秒钟内起草财报摘要。",
            collocations = listOf("algorithmic bias", "algorithmic journalism")
        ),
        WordDefinition(
            word = "accountability",
            phonetic = "/əˌkaʊntəˈbɪləti/",
            partOfSpeech = "n.",
            meaningZh = "问责制；责任感；可追溯责任",
            examTag = "CET-6 高频",
            exampleEn = "Human editors remain indispensable for editorial accountability.",
            exampleZh = "人类编辑对于新闻编辑问责制而言仍然不可或缺。",
            collocations = listOf("public accountability", "editorial accountability")
        ),
        WordDefinition(
            word = "obsolescence",
            phonetic = "/ˌɒbsəˈlesns/",
            partOfSpeech = "n.",
            meaningZh = "过时；淘汰（planned obsolescence 计划性报废）",
            examTag = "CET-6 进阶",
            exampleEn = "Right-to-repair laws directly challenge planned obsolescence.",
            exampleZh = "维修权法案直接挑战了产品的计划性报废。",
            collocations = listOf("planned obsolescence", "rapid obsolescence")
        ),
        WordDefinition(
            word = "modular",
            phonetic = "/ˈmɒdjələ(r)/",
            partOfSpeech = "adj.",
            meaningZh = "模块化的；可独立拆换的",
            examTag = "CET-6 核心",
            exampleEn = "A modular smartphone lets owners swap out a worn battery in minutes.",
            exampleZh = "模块化智能手机允许用户在几分钟内更换老化电池。",
            collocations = listOf("modular design", "modular components")
        ),
        WordDefinition(
            word = "circadian",
            phonetic = "/sɜːˈkeɪdiən/",
            partOfSpeech = "adj.",
            meaningZh = "昼夜节律的；生理时钟的",
            examTag = "CET-6 进阶",
            exampleEn = "Late-night blue light disrupts the body's internal circadian clock.",
            exampleZh = "深夜蓝光会扰乱人体的内在昼夜节律时钟。",
            collocations = listOf("circadian rhythm", "circadian clock")
        ),
        WordDefinition(
            word = "metabolism",
            phonetic = "/məˈtæbəlɪzəm/",
            partOfSpeech = "n.",
            meaningZh = "新陈代谢",
            examTag = "CET-6 高频",
            exampleEn = "Irregular shift schedules gradually impair glucose metabolism.",
            exampleZh = "不规律的轮班作息会逐渐损害葡萄糖代谢。",
            collocations = listOf("boost metabolism", "glucose metabolism")
        ),
        WordDefinition(
            word = "orientation",
            phonetic = "/ˌɔːriənˈteɪʃn/",
            partOfSpeech = "n.",
            meaningZh = "方向感；定位；迎新培训",
            examTag = "CET-4/6 核心",
            exampleEn = "Speakers of absolute-direction languages maintain remarkable spatial orientation.",
            exampleZh = "使用绝对方位语言的人保持着非凡的空间方向感。",
            collocations = listOf("spatial orientation", "freshman orientation")
        ),
        WordDefinition(
            word = "indispensable",
            phonetic = "/ˌɪndɪˈspensəbl/",
            partOfSpeech = "adj.",
            meaningZh = "不可或缺的；必需的",
            examTag = "CET-6 高频",
            exampleEn = "Contextual judgment remains indispensable in investigative reporting.",
            exampleZh = "语境判断力在深度调查报道中依然不可或缺。",
            collocations = listOf("indispensable tool", "indispensable role")
        ),
        WordDefinition(
            word = "municipality",
            phonetic = "/mjuːˌnɪsɪˈpæləti/",
            partOfSpeech = "n.",
            meaningZh = "市政当局；自治市",
            examTag = "CET-6 核心",
            exampleEn = "Over forty municipalities have adopted the micro-forest initiative.",
            exampleZh = "超过四十个市政当局采纳了微型森林倡议。",
            collocations = listOf("local municipality", "municipal government")
        ),
        WordDefinition(
            word = "initiative",
            phonetic = "/ɪˈnɪʃətɪv/",
            partOfSpeech = "n.",
            meaningZh = "倡议；新方案；主动性",
            examTag = "CET-4/6 高频",
            exampleEn = "The campus initiative encourages students to bring reusable cups.",
            exampleZh = "这项校园倡议鼓励学生自带可重复使用的杯子。",
            collocations = listOf("take the initiative", "green initiative")
        ),
        WordDefinition(
            word = "exhibition",
            phonetic = "/ˌeksɪˈbɪʃn/",
            partOfSpeech = "n.",
            meaningZh = "展览；展览会；表现",
            examTag = "CET-4 必考",
            exampleEn = "The photography exhibition opens to the public next Friday.",
            exampleZh = "摄影展将于下周五向公众开放。",
            collocations = listOf("art exhibition", "hold an exhibition")
        ),
        WordDefinition(
            word = "curriculum",
            phonetic = "/kəˈrɪkjələm/",
            partOfSpeech = "n.",
            meaningZh = "课程体系；全部课程",
            examTag = "CET-4/6 高频",
            exampleEn = "Environmental engineering adds fieldwork to the core curriculum.",
            exampleZh = "环境工程专业在核心课程中增加了实地考察。",
            collocations = listOf("core curriculum", "school curriculum")
        ),
        WordDefinition(
            word = "prerequisite",
            phonetic = "/ˌpriːˈrekwəzɪt/",
            partOfSpeech = "n. / adj.",
            meaningZh = "先决条件；前提课程",
            examTag = "CET-6 核心",
            exampleEn = "Introductory chemistry is a prerequisite for the water-quality lab.",
            exampleZh = "基础化学是水质实验课的先修要求。",
            collocations = listOf("essential prerequisite", "course prerequisite")
        ),
        WordDefinition(
            word = "alternative",
            phonetic = "/ɔːlˈtɜːnətɪv/",
            partOfSpeech = "n. / adj.",
            meaningZh = "替代品；可供选择的方案",
            examTag = "CET-4 高频",
            exampleEn = "Researchers developed a low-cost alternative to plastic bubble wrap.",
            exampleZh = "研究人员开发了一种塑料气泡膜的低成本替代品。",
            collocations = listOf("viable alternative", "alternative energy")
        ),
        WordDefinition(
            word = "incentive",
            phonetic = "/ɪnˈsentɪv/",
            partOfSpeech = "n.",
            meaningZh = "激励；鼓励措施；诱因",
            examTag = "CET-6 高频",
            exampleEn = "Tax incentives motivate small shops to offer device repairs.",
            exampleZh = "税收激励促使小型商铺提供设备维修服务。",
            collocations = listOf("financial incentive", "tax incentive")
        ),
        WordDefinition(
            word = "distractor",
            phonetic = "/dɪˈstræktə(r)/",
            partOfSpeech = "n.",
            meaningZh = "干扰项；分散注意力的事物",
            examTag = "CET-6 进阶",
            exampleEn = "Watch out for distractors that repeat exact words from the audio.",
            exampleZh = "当心那些重复录音原词的干扰选项。",
            collocations = listOf("visual distractor", "exam distractor")
        ),
        WordDefinition(
            word = "hypothesis",
            phonetic = "/haɪˈpɒθəsɪs/",
            partOfSpeech = "n.",
            meaningZh = "假设；假说",
            examTag = "CET-6 高频",
            exampleEn = "Field experiments tested the linguistic relativity hypothesis.",
            exampleZh = "实地实验检验了语言相对论假说。",
            collocations = listOf("test a hypothesis", "working hypothesis")
        ),
        WordDefinition(
            word = "efficiency",
            phonetic = "/ɪˈfɪʃnsi/",
            partOfSpeech = "n.",
            meaningZh = "效率；效能",
            examTag = "CET-4 必考",
            exampleEn = "Cooler water underneath increases solar panel efficiency by ten percent.",
            exampleZh = "下方较凉的水面使太阳能电池板的效率提高了10%。",
            collocations = listOf("energy efficiency", "improve efficiency")
        ),
        WordDefinition(
            word = "overwhelming",
            phonetic = "/ˌəʊvəˈwelmɪŋ/",
            partOfSpeech = "adj.",
            meaningZh = "令人不知所措的；压倒性的",
            examTag = "CET-4/6 高频",
            exampleEn = "Breaking an overwhelming assignment into tiny steps lowers anxiety.",
            exampleZh = "把令人望而生畏的任务拆成小步骤可以缓解焦虑。",
            collocations = listOf("overwhelming majority", "feel overwhelming")
        ),
        WordDefinition(
            word = "deadline",
            phonetic = "/ˈdedlaɪn/",
            partOfSpeech = "n.",
            meaningZh = "截止日期；最后期限",
            examTag = "CET-4 必考",
            exampleEn = "Setting mini deadlines earlier in the week helps prevent last-minute panic.",
            exampleZh = "在一周早些时候设定小截止期限有助于避免最后一刻的慌乱。",
            collocations = listOf("meet a deadline", "tight deadline")
        ),
        WordDefinition(
            word = "reimbursement",
            phonetic = "/ˌriːɪmˈbɜːsmənt/",
            partOfSpeech = "n.",
            meaningZh = "报销；偿还；退款",
            examTag = "CET-6 核心",
            exampleEn = "The department provides travel reimbursement for conference presenters.",
            exampleZh = "院系为参会报告人提供差旅报销。",
            collocations = listOf("travel reimbursement", "expense reimbursement")
        ),
        WordDefinition(
            word = "transcript",
            phonetic = "/ˈtrænskrɪpt/",
            partOfSpeech = "n.",
            meaningZh = "成绩单；文字记录；听力原文",
            examTag = "CET-4/6 核心",
            exampleEn = "Review the audio transcript carefully to catch linked words.",
            exampleZh = "仔细对照听力原文，捕捉连读弱读词汇。",
            collocations = listOf("academic transcript", "audio transcript")
        )
    ).associateBy { it.word.lowercase() }

    fun normalizeWord(raw: String): String {
        return raw.trim()
            .replace(Regex("^[^a-zA-Z]+|[^a-zA-Z]+$"), "")
            .lowercase()
    }

    fun lookupLocal(rawWord: String): WordDefinition? {
        val word = normalizeWord(rawWord)
        if (word.isBlank()) return null
        entries[word]?.let { return it }

        // Basic morphological stemming for instant offline match
        val candidates = buildList {
            if (word.endsWith("ies") && word.length > 4) add(word.dropLast(3) + "y")
            if (word.endsWith("es") && word.length > 3) add(word.dropLast(2))
            if (word.endsWith("s") && word.length > 3) add(word.dropLast(1))
            if (word.endsWith("ed") && word.length > 4) {
                add(word.dropLast(2))
                add(word.dropLast(1))
            }
            if (word.endsWith("ing") && word.length > 5) {
                add(word.dropLast(3))
                add(word.dropLast(3) + "e")
            }
            if (word.endsWith("ly") && word.length > 4) add(word.dropLast(2))
        }
        return candidates.firstNotNullOfOrNull { entries[it] }
    }
}
