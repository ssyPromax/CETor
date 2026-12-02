package com.example.data

import com.example.model.ExamLevel
import com.example.model.ExamPaper
import com.example.model.ListeningQuestion
import com.example.model.ListeningSection
import com.example.model.QuestionOption
import com.example.model.SectionKind
import com.example.model.TranscriptLine

internal object Cet6ExamData {
    val papers: List<ExamPaper> = listOf(
        ExamPaper(
            id = "cet6_2024_06_1",
            level = ExamLevel.CET6,
            year = 2024,
            month = 6,
            setNumber = 1,
            title = "2024年6月 六级听力真题（第一套）",
            subtitle = "订阅疲劳经济学 · 菌丝体环保包装 · 多模态学习认知负荷",
            totalDurationMin = 30,
            difficultyLabel = "六级标准",
            topics = listOf("行为经济", "生物材料", "认知科学"),
            sections = listOf(
                ListeningSection(
                    id = "sec_a",
                    title = "Section A 长对话",
                    subtitle = "Long Conversation · Subscription Fatigue",
                    kind = SectionKind.LONG_CONVERSATION,
                    instructionsEn = "Questions 1 and 2 are based on the conversation you have just heard.",
                    durationMs = 36_000L,
                    transcript = listOf(
                        TranscriptLine(
                            id = "c6_2406_a1",
                            speaker = "Man",
                            textEn = "Did you see the behavioral economics survey showing that average households now juggle nine separate digital subscriptions?",
                            textZh = "你看到那份行为经济学调查了吗？普通家庭现在平均要应付九项不同的数字订阅服务。",
                            startMs = 0L,
                            endMs = 9_500L
                        ),
                        TranscriptLine(
                            id = "c6_2406_a2",
                            speaker = "Woman",
                            textEn = "No wonder subscription fatigue is surging. People rarely cancel immediately because small monthly charges slip past routine budget checks.",
                            textZh = "难怪订阅疲劳愈演愈烈。人们很少立刻取消，因为小额月费很容易在日常预算核对中被忽略。",
                            startMs = 9_500L,
                            endMs = 19_000L,
                            evidenceForQuestionId = "q1"
                        ),
                        TranscriptLine(
                            id = "c6_2406_a3",
                            speaker = "Man",
                            textEn = "Exactly. And when platforms make the cancellation flow hidden behind five menus, consumers eventually abandon the brand altogether.",
                            textZh = "没错。当平台把取消流程藏在五层菜单后面时，消费者最终会彻底抛弃这个品牌。",
                            startMs = 19_000L,
                            endMs = 28_000L
                        ),
                        TranscriptLine(
                            id = "c6_2406_a4",
                            speaker = "Woman",
                            textEn = "Interestingly, companies that introduce one-click pause options actually see higher long-term customer retention.",
                            textZh = "有趣的是，推出一键暂停订阅选项的公司反而获得了更高的长期客户留存率。",
                            startMs = 28_000L,
                            endMs = 36_000L,
                            evidenceForQuestionId = "q2"
                        )
                    ),
                    questions = listOf(
                        ListeningQuestion(
                            id = "q1",
                            number = 1,
                            sectionId = "sec_a",
                            sectionTitle = "Section A 长对话",
                            promptEn = "Why do consumers often delay cancelling unused subscriptions?",
                            promptZh = "为什么消费者经常延迟取消不用的订阅服务？",
                            options = listOf(
                                QuestionOption("A", "Modest recurring fees easily go unnoticed.", "小额周期扣费很容易被忽视。"),
                                QuestionOption("B", "Annual contracts forbid early cancellation.", "年度合同禁止提前取消。"),
                                QuestionOption("C", "Most apps offer generous cash refunds.", "大多数应用提供丰厚的现金退款。"),
                                QuestionOption("D", "Users expect prices to drop next quarter.", "用户预期下季度会降价。")
                            ),
                            correctOption = "A",
                            officialExplanationZh = "女士解释 because small monthly charges slip past routine budget checks，与 A 项 modest recurring fees easily go unnoticed 完美同义替换。",
                            keyVocabulary = listOf("fatigue"),
                            evidenceLineId = "c6_2406_a2"
                        ),
                        ListeningQuestion(
                            id = "q2",
                            number = 2,
                            sectionId = "sec_a",
                            sectionTitle = "Section A 长对话",
                            promptEn = "What surprising result did companies offering a one-click pause option experience?",
                            promptZh = "提供一键暂停选项的公司获得了什么意想不到的结果？",
                            options = listOf(
                                QuestionOption("A", "Immediate collapse in quarterly profits.", "季度利润瞬间暴跌。"),
                                QuestionOption("B", "Stronger customer loyalty over the long run.", "更强的长期客户留存度。"),
                                QuestionOption("C", "Higher technical support call volumes.", "客服电话量上升。"),
                                QuestionOption("D", "Faster growth in advertising revenue.", "广告收入更快增长。")
                            ),
                            correctOption = "B",
                            officialExplanationZh = "末句 Interestingly 提示考点：higher long-term customer retention，对应 B 项 stronger customer loyalty over the long run。",
                            keyVocabulary = listOf("retention"),
                            evidenceLineId = "c6_2406_a4"
                        )
                    )
                ),
                ListeningSection(
                    id = "sec_b",
                    title = "Section B 听力篇章",
                    subtitle = "Passage · Mycelium Biodegradable Packaging",
                    kind = SectionKind.PASSAGE,
                    instructionsEn = "Questions 3 and 4 are based on the passage you have just heard.",
                    durationMs = 34_000L,
                    transcript = listOf(
                        TranscriptLine(
                            id = "c6_2406_b1",
                            speaker = "Narrator",
                            textEn = "Molded plastic foam protects fragile electronics in transit, yet it persists in landfills for centuries.",
                            textZh = "模压塑料泡沫在运输中保护易碎电子产品，却会在垃圾填埋场中存留数个世纪。",
                            startMs = 0L,
                            endMs = 8_500L
                        ),
                        TranscriptLine(
                            id = "c6_2406_b2",
                            speaker = "Narrator",
                            textEn = "To solve this, materials scientists are growing biodegradable packaging from mycelium—the root network of fungi—fed on agricultural crop waste.",
                            textZh = "为解决这一问题，材料科学家正利用农业作物废料培育菌丝体（真菌的根系网络），以生产可生物降解包装。",
                            startMs = 8_500L,
                            endMs = 19_000L,
                            evidenceForQuestionId = "q3"
                        ),
                        TranscriptLine(
                            id = "c6_2406_b3",
                            speaker = "Narrator",
                            textEn = "Once discarded in garden soil, the material breaks down completely within forty-five days. Its main hurdle right now is scaling factory output without government subsidies.",
                            textZh = "弃置在花园土壤中后，这种材料在45天内即可完全分解。它目前的主要障碍是在没有政府补贴的情况下扩大工厂产能。",
                            startMs = 19_000L,
                            endMs = 34_000L,
                            evidenceForQuestionId = "q4"
                        )
                    ),
                    questions = listOf(
                        ListeningQuestion(
                            id = "q3",
                            number = 3,
                            sectionId = "sec_b",
                            sectionTitle = "Section B 听力篇章",
                            promptEn = "What raw input is used to nourish the mycelium packaging material?",
                            promptZh = "培育菌丝体包装材料使用了什么原料作为养分？",
                            options = listOf(
                                QuestionOption("A", "Recycled ocean plastic pellets.", "回收的海洋塑料颗粒。"),
                                QuestionOption("B", "Leftover agricultural crop waste.", "农业作物残余废料。"),
                                QuestionOption("C", "Refined petroleum chemicals.", "精炼石油化学品。"),
                                QuestionOption("D", "Synthetic wood fibers.", "合成木质纤维。")
                            ),
                            correctOption = "B",
                            officialExplanationZh = "原文提到 fed on agricultural crop waste，直接对应 B 项。",
                            keyVocabulary = listOf("biodegradable", "alternative"),
                            evidenceLineId = "c6_2406_b2"
                        ),
                        ListeningQuestion(
                            id = "q4",
                            number = 4,
                            sectionId = "sec_b",
                            sectionTitle = "Section B 听力篇章",
                            promptEn = "What is currently the primary obstacle facing mycelium packaging makers?",
                            promptZh = "菌丝体包装制造商目前面临的主要障碍是什么？",
                            options = listOf(
                                QuestionOption("A", "It takes several years to decompose in soil.", "在土壤中需要数年才能分解。"),
                                QuestionOption("B", "It cannot cushion heavy electronic devices.", "无法缓冲重型电子设备。"),
                                QuestionOption("C", "Expanding mass production independently of public subsidies.", "脱离公共补贴扩大规模化生产。"),
                                QuestionOption("D", "Shortage of farmland to harvest fungal spores.", "缺乏采收真菌孢子的农田。")
                            ),
                            correctOption = "C",
                            officialExplanationZh = "末句点明 main hurdle：scaling factory output without government subsidies，与 C 项一致。",
                            keyVocabulary = listOf("subsidy"),
                            evidenceLineId = "c6_2406_b3"
                        )
                    )
                ),
                ListeningSection(
                    id = "sec_c",
                    title = "Section C 讲座/讲话",
                    subtitle = "Lecture · Cognitive Load in Multimodal Learning",
                    kind = SectionKind.LECTURE,
                    instructionsEn = "Questions 5 and 6 are based on the recording you have just heard.",
                    durationMs = 35_000L,
                    transcript = listOf(
                        TranscriptLine(
                            id = "c6_2406_c1",
                            speaker = "Lecturer",
                            textEn = "Good afternoon. Today we examine why adding decorative animations to online lectures often harms rather than helps comprehension.",
                            textZh = "下午好。今天我们探讨为什么在网课中加入装饰性动画往往有害于理解，而非有帮助。",
                            startMs = 0L,
                            endMs = 10_000L
                        ),
                        TranscriptLine(
                            id = "c6_2406_c2",
                            speaker = "Lecturer",
                            textEn = "Human working memory processes visual and verbal streams separately, yet both channels have strict limits. Cluttered slides overload cognitive capacity.",
                            textZh = "人类工作记忆分别处理视觉和言语信息流，但两个通道都有严格上限。杂乱的幻灯片会让认知容量超载。",
                            startMs = 10_000L,
                            endMs = 21_500L,
                            evidenceForQuestionId = "q5"
                        ),
                        TranscriptLine(
                            id = "c6_2406_c3",
                            speaker = "Lecturer",
                            textEn = "In contrast, pairing clean diagrams with concise spoken explanations frees mental resources for active recall and deeper conceptual transfer.",
                            textZh = "相反，将简洁图示与精炼口头讲解相结合，能够释放心智资源，促进主动回忆和更深层的概念迁移。",
                            startMs = 21_500L,
                            endMs = 35_000L,
                            evidenceForQuestionId = "q6"
                        )
                    ),
                    questions = listOf(
                        ListeningQuestion(
                            id = "q5",
                            number = 5,
                            sectionId = "sec_c",
                            sectionTitle = "Section C 讲座/讲话",
                            promptEn = "Why can overly decorated lecture slides hinder student comprehension?",
                            promptZh = "为什么过度装饰的课件幻灯片会妨碍学生理解？",
                            options = listOf(
                                QuestionOption("A", "They strain the limited capacity of working memory.", "它们过度消耗有限的工作记忆容量。"),
                                QuestionOption("B", "They slow down campus wireless internet speeds.", "它们拖慢校园无线网速。"),
                                QuestionOption("C", "They force instructors to speak too slowly.", "它们迫使讲师语速过慢。"),
                                QuestionOption("D", "They discourage students from taking handwritten notes.", "它们打消学生手写笔记的积极性。")
                            ),
                            correctOption = "A",
                            officialExplanationZh = "讲座指出 working memory ... have strict limits. Cluttered slides overload cognitive capacity，对应 A 项。",
                            keyVocabulary = listOf("cognitive"),
                            evidenceLineId = "c6_2406_c2"
                        ),
                        ListeningQuestion(
                            id = "q6",
                            number = 6,
                            sectionId = "sec_c",
                            sectionTitle = "Section C 讲座/讲话",
                            promptEn = "What instructional design does the speaker endorse?",
                            promptZh = "主讲人赞同哪种教学设计？",
                            options = listOf(
                                QuestionOption("A", "Displaying full written scripts alongside silent videos.", "在无声视频旁展示完整文字稿。"),
                                QuestionOption("B", "Combining simple visuals with focused spoken commentary.", "将简洁图示与凝练口头解说相结合。"),
                                QuestionOption("C", "Repeating identical bullet points across ten slides.", "在十页幻灯片里重复相同要点。"),
                                QuestionOption("D", "Removing all charts from science courses.", "从理科课程中移除所有图表。")
                            ),
                            correctOption = "B",
                            officialExplanationZh = "In contrast 引出正向建议：pairing clean diagrams with concise spoken explanations，与 B 项完全吻合。",
                            keyVocabulary = listOf("retention"),
                            evidenceLineId = "c6_2406_c3"
                        )
                    )
                )
            )
        ),
        ExamPaper(
            id = "cet6_2023_12_1",
            level = ExamLevel.CET6,
            year = 2023,
            month = 12,
            setNumber = 1,
            title = "2023年12月 六级听力真题（第一套）",
            subtitle = "古手稿多光谱修复 · 珊瑚抗酸韧性 · 算法新闻与问责",
            totalDurationMin = 30,
            difficultyLabel = "高频真题",
            topics = listOf("文化遗产", "海洋生态", "媒介伦理"),
            sections = listOf(
                ListeningSection(
                    id = "sec_a",
                    title = "Section A 长对话",
                    subtitle = "Long Conversation · Restoring Ancient Manuscripts",
                    kind = SectionKind.LONG_CONVERSATION,
                    instructionsEn = "Questions 1 and 2 are based on the conversation you have just heard.",
                    durationMs = 34_000L,
                    transcript = listOf(
                        TranscriptLine(
                            id = "c6_2312_a1",
                            speaker = "Woman",
                            textEn = "I read your lab's paper on decoding charred medieval manuscripts without physically unrolling them. How does that even work?",
                            textZh = "我读了你们实验室关于无需物理展开即可破译碳化中世纪手稿的论文。这到底是怎么做到的？",
                            startMs = 0L,
                            endMs = 9_500L
                        ),
                        TranscriptLine(
                            id = "c6_2312_a2",
                            speaker = "Man",
                            textEn = "We capture high-resolution X-ray scans of the fragile scroll, then train pattern-recognition software to detect tiny iron traces left by ancient ink.",
                            textZh = "我们对脆弱卷轴进行高分辨率X光扫描，然后训练模式识别软件检测古代墨水留下的微量铁元素痕迹。",
                            startMs = 9_500L,
                            endMs = 20_500L,
                            evidenceForQuestionId = "q1"
                        ),
                        TranscriptLine(
                            id = "c6_2312_a3",
                            speaker = "Woman",
                            textEn = "Does the software translate the entire text automatically?",
                            textZh = "软件会自动翻译整篇文本吗？",
                            startMs = 20_500L,
                            endMs = 25_000L
                        ),
                        TranscriptLine(
                            id = "c6_2312_a4",
                            speaker = "Man",
                            textEn = "Not at all. Historians remain indispensable for verifying damaged characters and interpreting historical context.",
                            textZh = "远非如此。历史学家在核实残缺字迹和解读历史语境方面仍然不可或缺。",
                            startMs = 25_000L,
                            endMs = 34_000L,
                            evidenceForQuestionId = "q2"
                        )
                    ),
                    questions = listOf(
                        ListeningQuestion(
                            id = "q1",
                            number = 1,
                            sectionId = "sec_a",
                            sectionTitle = "Section A 长对话",
                            promptEn = "How does the man's lab reveal writing inside fragile scrolls?",
                            promptZh = "男士的实验室如何还原脆弱卷轴内的文字？",
                            options = listOf(
                                QuestionOption("A", "By soaking parchment in mild chemical solutions.", "将羊皮纸浸泡在温和化学溶液中。"),
                                QuestionOption("B", "By using X-ray scans and software to trace ink minerals.", "通过X光扫描和软件追踪墨水矿物痕迹。"),
                                QuestionOption("C", "By carefully unrolling each layer under warm steam.", "在热蒸汽下小心展开每一层。"),
                                QuestionOption("D", "By interviewing local museum collectors.", "采访当地博物馆收藏家。")
                            ),
                            correctOption = "B",
                            officialExplanationZh = "男士说明高分辨率 X-ray scans 结合软件 detect tiny iron traces left by ancient ink，对应 B 项。",
                            keyVocabulary = listOf("manuscript"),
                            evidenceLineId = "c6_2312_a2"
                        ),
                        ListeningQuestion(
                            id = "q2",
                            number = 2,
                            sectionId = "sec_a",
                            sectionTitle = "Section A 长对话",
                            promptEn = "What does the man emphasize about the role of historians?",
                            promptZh = "男士强调了历史学家的什么作用？",
                            options = listOf(
                                QuestionOption("A", "They will soon be replaced by automated translators.", "他们很快会被自动翻译取代。"),
                                QuestionOption("B", "They are still vital for verifying text and context.", "他们在核验文字与语境方面依然至关重要。"),
                                QuestionOption("C", "They mainly operate the X-ray hardware.", "他们主要负责操作X光硬件。"),
                                QuestionOption("D", "They oppose sharing scans publicly online.", "他们反对在网上公开扫描件。")
                            ),
                            correctOption = "B",
                            officialExplanationZh = "男士明确说 Historians remain indispensable for verifying damaged characters and interpreting historical context。",
                            keyVocabulary = listOf("indispensable"),
                            evidenceLineId = "c6_2312_a4"
                        )
                    )
                ),
                ListeningSection(
                    id = "sec_b",
                    title = "Section B 听力篇章",
                    subtitle = "Passage · Ocean Acidification & Coral Resilience",
                    kind = SectionKind.PASSAGE,
                    instructionsEn = "Questions 3 and 4 are based on the passage you have just heard.",
                    durationMs = 33_000L,
                    transcript = listOf(
                        TranscriptLine(
                            id = "c6_2312_b1",
                            speaker = "Narrator",
                            textEn = "As seawater absorbs rising atmospheric carbon dioxide, ocean acidification gradually weakens the calcium skeletons that coral reefs rely on.",
                            textZh = "随着海水吸收日益增多的二氧化碳，海洋酸化逐渐削弱了珊瑚礁赖以生存的钙质骨骼。",
                            startMs = 0L,
                            endMs = 10_500L,
                            evidenceForQuestionId = "q3"
                        ),
                        TranscriptLine(
                            id = "c6_2312_b2",
                            speaker = "Narrator",
                            textEn = "Yet biologists surveying warm lagoons discovered select coral colonies thriving despite harsher water chemistry.",
                            textZh = "然而，考察温暖泻湖的生物学家发现，部分珊瑚群落在更严酷的水质条件下依然繁茂生长。",
                            startMs = 10_500L,
                            endMs = 21_000L
                        ),
                        TranscriptLine(
                            id = "c6_2312_b3",
                            speaker = "Narrator",
                            textEn = "By cross-breeding these resilient strains in coastal nurseries, conservation teams hope to restore damaged reefs, though cutting global emissions remains essential.",
                            textZh = "通过在沿海培育基地杂交这些高韧性品种，保护团队希望修复受损珊瑚礁，但减少全球排放依然是根本前提。",
                            startMs = 21_000L,
                            endMs = 33_000L,
                            evidenceForQuestionId = "q4"
                        )
                    ),
                    questions = listOf(
                        ListeningQuestion(
                            id = "q3",
                            number = 3,
                            sectionId = "sec_b",
                            sectionTitle = "Section B 听力篇章",
                            promptEn = "How does ocean acidification threaten coral reefs?",
                            promptZh = "海洋酸化如何威胁珊瑚礁？",
                            options = listOf(
                                QuestionOption("A", "It blocks sunlight from reaching shallow lagoons.", "它阻挡阳光照进浅水泻湖。"),
                                QuestionOption("B", "It undermines the structural calcium skeletons of corals.", "它削弱珊瑚的钙质结构骨骼。"),
                                QuestionOption("C", "It drives away all tropical fishing vessels.", "它赶走了所有热带渔船。"),
                                QuestionOption("D", "It freezes coastal nurseries in winter.", "它在冬季冻住沿海培育基地。")
                            ),
                            correctOption = "B",
                            officialExplanationZh = "首句明确指出 weakens the calcium skeletons that coral reefs rely on，与 B 项同义。",
                            keyVocabulary = listOf("acidification", "resilience"),
                            evidenceLineId = "c6_2312_b1"
                        ),
                        ListeningQuestion(
                            id = "q4",
                            number = 4,
                            sectionId = "sec_b",
                            sectionTitle = "Section B 听力篇章",
                            promptEn = "What caution do conservation teams note alongside coral breeding?",
                            promptZh = "保护团队在珊瑚培育之外还提醒了什么？",
                            options = listOf(
                                QuestionOption("A", "Nursery corals cannot survive in warm water.", "培育珊瑚无法在温水中存活。"),
                                QuestionOption("B", "Reducing worldwide carbon emissions is still crucial.", "减少全球碳排放仍然至关重要。"),
                                QuestionOption("C", "Tourists should collect coral samples.", "游客应收集珊瑚样本。"),
                                QuestionOption("D", "Ocean chemistry will reverse itself naturally.", "海洋化学成分会自然逆转。")
                            ),
                            correctOption = "B",
                            officialExplanationZh = "末句让步从句 though cutting global emissions remains essential 点明最终结论。",
                            keyVocabulary = listOf("emissions", "resilience"),
                            evidenceLineId = "c6_2312_b3"
                        )
                    )
                ),
                ListeningSection(
                    id = "sec_c",
                    title = "Section C 讲座/讲话",
                    subtitle = "Lecture · Algorithmic Journalism & Accountability",
                    kind = SectionKind.LECTURE,
                    instructionsEn = "Questions 5 and 6 are based on the recording you have just heard.",
                    durationMs = 34_000L,
                    transcript = listOf(
                        TranscriptLine(
                            id = "c6_2312_c1",
                            speaker = "Lecturer",
                            textEn = "Over the past decade, algorithmic journalism has reshaped routine reporting—from quarterly earnings briefs to local weather alerts.",
                            textZh = "过去十年间，算法新闻重塑了常规报道——从季度财报简讯到地方天气预警皆是如此。",
                            startMs = 0L,
                            endMs = 10_000L,
                            evidenceForQuestionId = "q5"
                        ),
                        TranscriptLine(
                            id = "c6_2312_c2",
                            speaker = "Lecturer",
                            textEn = "Automation frees reporters from repetitive data entry, allowing newsrooms to allocate more months to investigative stories.",
                            textZh = "自动化把记者从重复的数据录入中解放出来，使新闻编辑部能把更多时间投入到深度调查报道中。",
                            startMs = 10_000L,
                            endMs = 21_500L
                        ),
                        TranscriptLine(
                            id = "c6_2312_c3",
                            speaker = "Lecturer",
                            textEn = "Nevertheless, transparent editorial accountability requires clear labeling whenever automated tools draft or summarize public news.",
                            textZh = "尽管如此，透明的新闻编辑问责制要求，只要自动化工具起草或摘要公共新闻，就必须进行清晰标注。",
                            startMs = 21_500L,
                            endMs = 34_000L,
                            evidenceForQuestionId = "q6"
                        )
                    ),
                    questions = listOf(
                        ListeningQuestion(
                            id = "q5",
                            number = 5,
                            sectionId = "sec_c",
                            sectionTitle = "Section C 讲座/讲话",
                            promptEn = "Which type of news content is commonly handled by algorithmic tools?",
                            promptZh = "算法工具通常处理哪类新闻内容？",
                            options = listOf(
                                QuestionOption("A", "Routine data-driven summaries like earnings briefs.", "数据驱动的常规摘要，如财报简讯。"),
                                QuestionOption("B", "Undercover interviews with anonymous whistleblowers.", "对匿名举报人的暗访。"),
                                QuestionOption("C", "Hand-drawn political cartoons.", "手绘政治漫画。"),
                                QuestionOption("D", "Live televised debates.", "现场电视辩论。")
                            ),
                            correctOption = "A",
                            officialExplanationZh = "首句点明 routine reporting—from quarterly earnings briefs to local weather alerts，对应 A 项。",
                            keyVocabulary = listOf("algorithmic"),
                            evidenceLineId = "c6_2312_c1"
                        ),
                        ListeningQuestion(
                            id = "q6",
                            number = 6,
                            sectionId = "sec_c",
                            sectionTitle = "Section C 讲座/讲话",
                            promptEn = "What does the speaker say is necessary to maintain editorial accountability?",
                            promptZh = "主讲人认为维护新闻编辑问责制需要什么？",
                            options = listOf(
                                QuestionOption("A", "Banning all digital data tables from newspapers.", "禁止报纸使用任何数字数据表。"),
                                QuestionOption("B", "Clearly disclosing when automation helped draft a story.", "清晰披露自动化工具参与起草报道的情况。"),
                                QuestionOption("C", "Replacing senior editors with software engineers.", "用软件工程师取代资深编辑。"),
                                QuestionOption("D", "Charging readers extra for weather alerts.", "对天气预警向读者额外收费。")
                            ),
                            correctOption = "B",
                            officialExplanationZh = "Nevertheless 转折后强调 requires clear labeling whenever automated tools draft or summarize public news，与 B 项一致。",
                            keyVocabulary = listOf("accountability"),
                            evidenceLineId = "c6_2312_c3"
                        )
                    )
                )
            )
        ),
        ExamPaper(
            id = "cet6_2023_06_1",
            level = ExamLevel.CET6,
            year = 2023,
            month = 6,
            setNumber = 1,
            title = "2023年6月 六级听力真题（第一套）",
            subtitle = "模块化手机维修权 · 昼夜节律与轮班健康 · 语言与空间认知",
            totalDurationMin = 30,
            difficultyLabel = "进阶冲刺",
            topics = listOf("循环经济", "生物钟健康", "语言认知"),
            sections = listOf(
                ListeningSection(
                    id = "sec_a",
                    title = "Section A 长对话",
                    subtitle = "Long Conversation · Modular Smartphones & Repairability",
                    kind = SectionKind.LONG_CONVERSATION,
                    instructionsEn = "Questions 1 and 2 are based on the conversation you have just heard.",
                    durationMs = 33_000L,
                    transcript = listOf(
                        TranscriptLine(
                            id = "c6_2306_a1",
                            speaker = "Man",
                            textEn = "Is that a brand-new phone? I thought your battery died last week.",
                            textZh = "这是你新买的手机吗？我记得你上周电池坏了。",
                            startMs = 0L,
                            endMs = 7_500L
                        ),
                        TranscriptLine(
                            id = "c6_2306_a2",
                            speaker = "Woman",
                            textEn = "Same phone! It has a modular frame, so I ordered a replacement battery online and swapped it in five minutes with a tiny screwdriver.",
                            textZh = "还是同一部！它采用模块化机身，所以我网购了一块替换电池，用小螺丝刀五分钟就换好了。",
                            startMs = 7_500L,
                            endMs = 18_500L,
                            evidenceForQuestionId = "q1"
                        ),
                        TranscriptLine(
                            id = "c6_2306_a3",
                            speaker = "Man",
                            textEn = "That directly challenges planned obsolescence. Why don't more manufacturers adopt modular designs?",
                            textZh = "这直接挑战了计划性报废。为什么没有更多厂商采用模块化设计呢？",
                            startMs = 18_500L,
                            endMs = 25_500L
                        ),
                        TranscriptLine(
                            id = "c6_2306_a4",
                            speaker = "Woman",
                            textEn = "They worry thicker waterproof seals look less sleek, though new repair tax incentives are slowly changing industry habits.",
                            textZh = "他们担心较厚的防水密封件不够轻薄美观，不过新的维修税收激励政策正在慢慢改变行业习惯。",
                            startMs = 25_500L,
                            endMs = 33_000L,
                            evidenceForQuestionId = "q2"
                        )
                    ),
                    questions = listOf(
                        ListeningQuestion(
                            id = "q1",
                            number = 1,
                            sectionId = "sec_a",
                            sectionTitle = "Section A 长对话",
                            promptEn = "How did the woman resolve her phone's battery problem?",
                            promptZh = "女士如何解决了手机电池问题？",
                            options = listOf(
                                QuestionOption("A", "She bought the latest flagship model.", "她买了最新旗舰机。"),
                                QuestionOption("B", "She replaced the battery herself in minutes.", "她在几分钟内自己更换了电池。"),
                                QuestionOption("C", "She mailed the device back to the factory.", "她把手机寄回了原厂。"),
                                QuestionOption("D", "She switched to using a tablet instead.", "她改用平板电脑。")
                            ),
                            correctOption = "B",
                            officialExplanationZh = "女士表示 swapped it in five minutes with a tiny screwdriver，对应 B 项。",
                            keyVocabulary = listOf("modular", "obsolescence"),
                            evidenceLineId = "c6_2306_a2"
                        ),
                        ListeningQuestion(
                            id = "q2",
                            number = 2,
                            sectionId = "sec_a",
                            sectionTitle = "Section A 长对话",
                            promptEn = "What is gradually encouraging electronics makers toward repairable designs?",
                            promptZh = "是什么正在逐步促使电子厂商转向可维修设计？",
                            options = listOf(
                                QuestionOption("A", "Lower screen glass costs.", "屏幕玻璃成本下降。"),
                                QuestionOption("B", "Tax incentives supporting device repairs.", "支持设备维修的税收激励政策。"),
                                QuestionOption("C", "Shorter warranty periods.", "更短的质保期。"),
                                QuestionOption("D", "Declining demand for smartphones.", "智能手机需求下滑。")
                            ),
                            correctOption = "B",
                            officialExplanationZh = "末句 though new repair tax incentives are slowly changing industry habits 给出答案。",
                            keyVocabulary = listOf("incentive"),
                            evidenceLineId = "c6_2306_a4"
                        )
                    )
                ),
                ListeningSection(
                    id = "sec_b",
                    title = "Section B 听力篇章",
                    subtitle = "Passage · Circadian Rhythms & Shift Work",
                    kind = SectionKind.PASSAGE,
                    instructionsEn = "Questions 3 and 4 are based on the passage you have just heard.",
                    durationMs = 32_000L,
                    transcript = listOf(
                        TranscriptLine(
                            id = "c6_2306_b1",
                            speaker = "Narrator",
                            textEn = "Nearly every organ in the human body follows an internal circadian rhythm synchronized primarily by morning sunlight.",
                            textZh = "人体几乎每个器官都遵循内在昼夜节律，主要由清晨阳光进行校准同步。",
                            startMs = 0L,
                            endMs = 9_500L
                        ),
                        TranscriptLine(
                            id = "c6_2306_b2",
                            speaker = "Narrator",
                            textEn = "When overnight nurses or factory operators eat heavy meals at three in the morning, their digestive clocks clash with brain signals, gradually impairing glucose metabolism.",
                            textZh = "当夜班护士或工厂操作员在凌晨三点吃大餐时，消化系统生物钟会与大脑信号冲突，逐渐损害葡萄糖代谢。",
                            startMs = 9_500L,
                            endMs = 21_500L,
                            evidenceForQuestionId = "q3"
                        ),
                        TranscriptLine(
                            id = "c6_2306_b3",
                            speaker = "Narrator",
                            textEn = "Clinical trials show that shifting main meals into daytime hours significantly protects metabolic health even when night shifts cannot be avoided.",
                            textZh = "临床试验表明，即使夜班不可避免，将正餐安排在白天时段也能显著保护代谢健康。",
                            startMs = 21_500L,
                            endMs = 32_000L,
                            evidenceForQuestionId = "q4"
                        )
                    ),
                    questions = listOf(
                        ListeningQuestion(
                            id = "q3",
                            number = 3,
                            sectionId = "sec_b",
                            sectionTitle = "Section B 听力篇章",
                            promptEn = "What health risk is linked to eating large meals during overnight shifts?",
                            promptZh = "在夜班期间吃大餐与哪种健康风险相关？",
                            options = listOf(
                                QuestionOption("A", "Weakened glucose metabolism over time.", "长期下来葡萄糖代谢受损。"),
                                QuestionOption("B", "Immediate loss of hearing sensitivity.", "听力敏感度立即下降。"),
                                QuestionOption("C", "Faster muscle recovery after exercise.", "运动后肌肉恢复加快。"),
                                QuestionOption("D", "Reduced sensitivity to morning daylight.", "对晨光敏感度降低。")
                            ),
                            correctOption = "A",
                            officialExplanationZh = "原文明确提到 gradually impairing glucose metabolism，与 A 项同义。",
                            keyVocabulary = listOf("circadian", "metabolism"),
                            evidenceLineId = "c6_2306_b2"
                        ),
                        ListeningQuestion(
                            id = "q4",
                            number = 4,
                            sectionId = "sec_b",
                            sectionTitle = "Section B 听力篇章",
                            promptEn = "What practical measure helps night-shift workers protect their metabolism?",
                            promptZh = "什么实用措施有助于夜班工作者保护新陈代谢？",
                            options = listOf(
                                QuestionOption("A", "Drinking double espresso before midnight.", "午夜前喝双倍浓缩咖啡。"),
                                QuestionOption("B", "Scheduling primary meals during daylight hours.", "将正餐安排在白天时段。"),
                                QuestionOption("C", "Working bright-lit twelve-hour shifts.", "在强光下连续工作十二小时。"),
                                QuestionOption("D", "Skipping breakfast on weekends.", "周末不吃早餐。")
                            ),
                            correctOption = "B",
                            officialExplanationZh = "末句给出临床建议：shifting main meals into daytime hours，对应 B 项。",
                            keyVocabulary = listOf("metabolism"),
                            evidenceLineId = "c6_2306_b3"
                        )
                    )
                ),
                ListeningSection(
                    id = "sec_c",
                    title = "Section C 讲座/讲话",
                    subtitle = "Lecture · Language & Spatial Cognition",
                    kind = SectionKind.LECTURE,
                    instructionsEn = "Questions 5 and 6 are based on the recording you have just heard.",
                    durationMs = 33_000L,
                    transcript = listOf(
                        TranscriptLine(
                            id = "c6_2306_c1",
                            speaker = "Lecturer",
                            textEn = "Does the language we speak subtly shape how we perceive space? Field experiments testing this hypothesis offer compelling clues.",
                            textZh = "我们所说的语言会潜移默化地塑造我们感知空间的方式吗？检验这一假说的实地实验提供了令人信服的线索。",
                            startMs = 0L,
                            endMs = 10_000L
                        ),
                        TranscriptLine(
                            id = "c6_2306_c2",
                            speaker = "Lecturer",
                            textEn = "In an indigenous Australian community, speakers rarely say left or right; instead, they describe objects using cardinal directions like north and southwest.",
                            textZh = "在一个澳大利亚原住民社区中，人们很少说“左”或“右”；相反，他们用“北”“西南”等绝对方位来描述物体。",
                            startMs = 10_000L,
                            endMs = 22_000L,
                            evidenceForQuestionId = "q5"
                        ),
                        TranscriptLine(
                            id = "c6_2306_c3",
                            speaker = "Lecturer",
                            textEn = "Because every daily sentence requires compass awareness, even five-year-old children in that community demonstrate extraordinary spatial orientation indoors.",
                            textZh = "由于日常每句话都需要方位意识，该社区甚至五岁孩童在室内都展现出非凡的空间方向感。",
                            startMs = 22_000L,
                            endMs = 33_000L,
                            evidenceForQuestionId = "q6"
                        )
                    ),
                    questions = listOf(
                        ListeningQuestion(
                            id = "q5",
                            number = 5,
                            sectionId = "sec_c",
                            sectionTitle = "Section C 讲座/讲话",
                            promptEn = "How do speakers in the Australian community typically describe locations?",
                            promptZh = "该澳大利亚社区的居民通常如何描述位置？",
                            options = listOf(
                                QuestionOption("A", "By using relative words like left and right.", "使用“左”“右”等相对词。"),
                                QuestionOption("B", "By referring to fixed compass directions.", "借助固定的指南针方位。"),
                                QuestionOption("C", "By counting footsteps from the nearest river.", "从最近的河流起数步数。"),
                                QuestionOption("D", "By pointing without speaking directional nouns.", "只用手势指而不说方位词。")
                            ),
                            correctOption = "B",
                            officialExplanationZh = "instead 转折引出答案：using cardinal directions like north and southwest，对应 B 项 fixed compass directions。",
                            keyVocabulary = listOf("hypothesis"),
                            evidenceLineId = "c6_2306_c2"
                        ),
                        ListeningQuestion(
                            id = "q6",
                            number = 6,
                            sectionId = "sec_c",
                            sectionTitle = "Section C 讲座/讲话",
                            promptEn = "What remarkable skill do young children in that community develop?",
                            promptZh = "该社区的年幼孩童培养出了什么非凡技能？",
                            options = listOf(
                                QuestionOption("A", "Fluent mastery of three foreign alphabets.", "流利掌握三种外语字母表。"),
                                QuestionOption("B", "Accurate directional awareness even inside buildings.", "即便在室内也具备精准的方向感。"),
                                QuestionOption("C", "Drawing detailed nautical maps from memory.", "凭记忆绘制精细航海图。"),
                                QuestionOption("D", "Predicting seasonal ocean currents.", "预测季节性洋流。")
                            ),
                            correctOption = "B",
                            officialExplanationZh = "末句指出 even five-year-old children ... demonstrate extraordinary spatial orientation indoors，对应 B 项。",
                            keyVocabulary = listOf("orientation"),
                            evidenceLineId = "c6_2306_c3"
                        )
                    )
                )
            )
        )
    )
}
