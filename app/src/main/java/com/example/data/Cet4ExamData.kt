package com.example.data

import com.example.model.ExamLevel
import com.example.model.ExamPaper
import com.example.model.ListeningQuestion
import com.example.model.ListeningSection
import com.example.model.QuestionOption
import com.example.model.SectionKind
import com.example.model.TranscriptLine

internal object Cet4ExamData {
    val papers: List<ExamPaper> = listOf(
        ExamPaper(
            id = "cet4_2024_06_1",
            level = ExamLevel.CET4,
            year = 2024,
            month = 6,
            setNumber = 1,
            title = "2024年6月 四级听力真题（第一套）",
            subtitle = "微型森林生态 · 校园档案实习 · 睡眠与记忆巩固",
            totalDurationMin = 25,
            difficultyLabel = "标准难度",
            topics = listOf("城市生态", "校园实习", "睡眠科学"),
            sections = listOf(
                ListeningSection(
                    id = "sec_a",
                    title = "Section A 新闻报道",
                    subtitle = "News Report · Urban Micro-Forests",
                    kind = SectionKind.NEWS_REPORT,
                    instructionsEn = "Questions 1 and 2 are based on the news report you have just heard.",
                    durationMs = 34_000L,
                    transcript = listOf(
                        TranscriptLine(
                            id = "c4_2406_a1",
                            speaker = "News Anchor",
                            textEn = "More than forty municipalities across Europe have launched a sustainable micro-forest initiative to cool densely packed neighborhoods.",
                            textZh = "欧洲已有超过四十个市政当局启动了可持续微型森林倡议，以缓解人口密集社区的高温问题。",
                            startMs = 0L,
                            endMs = 9_000L,
                            evidenceForQuestionId = "q1"
                        ),
                        TranscriptLine(
                            id = "c4_2406_a2",
                            speaker = "News Anchor",
                            textEn = "Each plot is no larger than a tennis court, yet volunteers plant over six hundred native trees tightly together.",
                            textZh = "每块绿地面积不超过一个网球场，但志愿者会将六百多棵本土树木紧密种植在一起。",
                            startMs = 9_000L,
                            endMs = 17_000L
                        ),
                        TranscriptLine(
                            id = "c4_2406_a3",
                            speaker = "News Anchor",
                            textEn = "Surprisingly, these miniature woodlands grow ten times faster than conventional parks and remarkably boost local biodiversity while helping cut carbon emissions.",
                            textZh = "令人惊讶的是，这些微型林地的生长速度是传统公园的十倍，在助力减少碳排放的同时显著提升了当地生物多样性。",
                            startMs = 17_000L,
                            endMs = 26_500L,
                            evidenceForQuestionId = "q2"
                        ),
                        TranscriptLine(
                            id = "c4_2406_a4",
                            speaker = "News Anchor",
                            textEn = "City planners say the biggest advantage is that unused parking lots can be transformed within a single weekend.",
                            textZh = "城市规划师表示，最大的优势在于闲置停车场在一个周末内就能完成改造。",
                            startMs = 26_500L,
                            endMs = 34_000L
                        )
                    ),
                    questions = listOf(
                        ListeningQuestion(
                            id = "q1",
                            number = 1,
                            sectionId = "sec_a",
                            sectionTitle = "Section A 新闻报道",
                            promptEn = "What is the main purpose of the micro-forest initiative launched by European cities?",
                            promptZh = "欧洲城市启动微型森林倡议的主要目的是什么？",
                            options = listOf(
                                QuestionOption("A", "To build new public tennis courts for residents.", "为居民修建新的公共网球场。"),
                                QuestionOption("B", "To lower temperatures in crowded urban districts.", "降低拥挤城市社区的温度。"),
                                QuestionOption("C", "To expand parking spaces near shopping malls.", "扩大购物中心附近的停车空间。"),
                                QuestionOption("D", "To replace traditional botanical gardens.", "取代传统的植物园。")
                            ),
                            correctOption = "B",
                            officialExplanationZh = "新闻首句明确指出启动该倡议是为了 cool densely packed neighborhoods（给密集社区降温），与选项 B 的 lower temperatures in crowded urban districts 构成同义替换。",
                            keyVocabulary = listOf("municipality", "sustainable", "initiative"),
                            evidenceLineId = "c4_2406_a1"
                        ),
                        ListeningQuestion(
                            id = "q2",
                            number = 2,
                            sectionId = "sec_a",
                            sectionTitle = "Section A 新闻报道",
                            promptEn = "What does the report say about the growth of these miniature woodlands?",
                            promptZh = "报道对这些微型林地的生长情况说了什么？",
                            options = listOf(
                                QuestionOption("A", "They require rare imported tree species.", "它们需要珍稀的进口树种。"),
                                QuestionOption("B", "They take decades to show environmental benefits.", "它们需要数十年才能显现环境效益。"),
                                QuestionOption("C", "They mature far more rapidly than ordinary parks.", "它们比普通公园成熟得快得多。"),
                                QuestionOption("D", "They cost much more than large municipal parks.", "它们的成本远高于大型市政公园。")
                            ),
                            correctOption = "C",
                            officialExplanationZh = "原文提到 grow ten times faster than conventional parks，对应选项 C 中的 mature far more rapidly than ordinary parks。",
                            keyVocabulary = listOf("biodiversity", "emissions"),
                            evidenceLineId = "c4_2406_a3"
                        )
                    )
                ),
                ListeningSection(
                    id = "sec_b",
                    title = "Section B 长对话",
                    subtitle = "Long Conversation · Library Archive Internship",
                    kind = SectionKind.LONG_CONVERSATION,
                    instructionsEn = "Questions 3 and 4 are based on the conversation you have just heard.",
                    durationMs = 36_000L,
                    transcript = listOf(
                        TranscriptLine(
                            id = "c4_2406_b1",
                            speaker = "Man",
                            textEn = "Hey Clara, I heard you landed a summer internship at the university library. Are you mostly shelving books?",
                            textZh = "嗨 Clara，听说你拿到了校图书馆的暑期实习。你平时主要是在整理书架吗？",
                            startMs = 0L,
                            endMs = 8_500L
                        ),
                        TranscriptLine(
                            id = "c4_2406_b2",
                            speaker = "Woman",
                            textEn = "Actually, I'm working in the digital archive division. We scan campus newspapers from the 1960s and tag key historical events.",
                            textZh = "其实我在数字档案部门工作。我们扫描上世纪60年代的校报，并标注关键历史事件。",
                            startMs = 8_500L,
                            endMs = 18_000L,
                            evidenceForQuestionId = "q3"
                        ),
                        TranscriptLine(
                            id = "c4_2406_b3",
                            speaker = "Man",
                            textEn = "That sounds fascinating! Does it leave you enough time to prepare for your autumn graduate entrance exams?",
                            textZh = "听起来太有意思了！那你还有足够的时间准备秋季研究生入学考试吗？",
                            startMs = 18_000L,
                            endMs = 26_000L
                        ),
                        TranscriptLine(
                            id = "c4_2406_b4",
                            speaker = "Woman",
                            textEn = "Yes, my supervisor lets me arrange flexible shifts as long as I finish twelve hours before Friday's deadline.",
                            textZh = "有的，主管允许我灵活排班，只要在周五截止前完成12小时工作量即可。",
                            startMs = 26_000L,
                            endMs = 36_000L,
                            evidenceForQuestionId = "q4"
                        )
                    ),
                    questions = listOf(
                        ListeningQuestion(
                            id = "q3",
                            number = 3,
                            sectionId = "sec_b",
                            sectionTitle = "Section B 长对话",
                            promptEn = "What is the woman mainly responsible for during her internship?",
                            promptZh = "女士在实习期间主要负责什么工作？",
                            options = listOf(
                                QuestionOption("A", "Organizing newly purchased textbooks on shelves.", "把新购教材整理上架。"),
                                QuestionOption("B", "Digitizing and indexing historic campus newspapers.", "将历史校报数字化并建立索引。"),
                                QuestionOption("C", "Managing student study room reservations.", "管理学生自习室预约。"),
                                QuestionOption("D", "Writing weekly columns for the school paper.", "为校报撰写每周专栏。")
                            ),
                            correctOption = "B",
                            officialExplanationZh = "女士用 Actually 转折否定了 shelving books，随后说明 scan campus newspapers ... and tag key historical events，与 B 项同义。",
                            keyVocabulary = listOf("internship", "archive"),
                            evidenceLineId = "c4_2406_b2"
                        ),
                        ListeningQuestion(
                            id = "q4",
                            number = 4,
                            sectionId = "sec_b",
                            sectionTitle = "Section B 长对话",
                            promptEn = "Why can the woman still spare time for her exam preparation?",
                            promptZh = "为什么女士仍有时间备考？",
                            options = listOf(
                                QuestionOption("A", "Her supervisor permits a flexible weekly schedule.", "她的主管允许灵活安排每周班次。"),
                                QuestionOption("B", "She only works during winter vacations.", "她只在寒假期间工作。"),
                                QuestionOption("C", "Her exam has been postponed until next spring.", "她的考试推迟到了明年春天。"),
                                QuestionOption("D", "She shares the twelve-hour workload with a partner.", "她和搭档分担了十二小时的工作量。")
                            ),
                            correctOption = "A",
                            officialExplanationZh = "女士提到 supervisor lets me arrange flexible shifts，直接对应 A 项的 flexible weekly schedule。",
                            keyVocabulary = listOf("deadline"),
                            evidenceLineId = "c4_2406_b4"
                        )
                    )
                ),
                ListeningSection(
                    id = "sec_c",
                    title = "Section C 听力篇章",
                    subtitle = "Passage · Sleep & Memory Consolidation",
                    kind = SectionKind.PASSAGE,
                    instructionsEn = "Questions 5 and 6 are based on the passage you have just heard.",
                    durationMs = 35_000L,
                    transcript = listOf(
                        TranscriptLine(
                            id = "c4_2406_c1",
                            speaker = "Narrator",
                            textEn = "Many college students stay awake all night cramming before finals, believing extra reading hours guarantee better grades.",
                            textZh = "许多大学生在期末前通宵突击复习，以为多看几个小时书就能保证拿到好成绩。",
                            startMs = 0L,
                            endMs = 9_000L
                        ),
                        TranscriptLine(
                            id = "c4_2406_c2",
                            speaker = "Narrator",
                            textEn = "However, neuroscience studies reveal that deep slow-wave sleep is essential for memory consolidation, transferring fragile facts into long-term storage.",
                            textZh = "然而，神经科学研究表明，深度慢波睡眠对记忆巩固至关重要，它能把易遗忘的知识转入长期储存。",
                            startMs = 9_000L,
                            endMs = 19_000L,
                            evidenceForQuestionId = "q5"
                        ),
                        TranscriptLine(
                            id = "c4_2406_c3",
                            speaker = "Narrator",
                            textEn = "Participants who slept seven hours after learning new vocabulary recalled thirty percent more words than sleep-deprived peers.",
                            textZh = "学完新单词后睡足七小时的受试者，比缺觉同伴多记住了30%的词汇。",
                            startMs = 19_000L,
                            endMs = 27_500L
                        ),
                        TranscriptLine(
                            id = "c4_2406_c4",
                            speaker = "Narrator",
                            textEn = "Researchers therefore advise reviewing key transcripts twenty minutes before bedtime rather than pulling an all-nighter.",
                            textZh = "因此研究人员建议在睡前二十分钟复习关键资料，而不是通宵熬夜。",
                            startMs = 27_500L,
                            endMs = 35_000L,
                            evidenceForQuestionId = "q6"
                        )
                    ),
                    questions = listOf(
                        ListeningQuestion(
                            id = "q5",
                            number = 5,
                            sectionId = "sec_c",
                            sectionTitle = "Section C 听力篇章",
                            promptEn = "According to neuroscience studies, what crucial role does deep sleep play?",
                            promptZh = "根据神经科学研究，深度睡眠起到了什么关键作用？",
                            options = listOf(
                                QuestionOption("A", "It eliminates the need for daytime review.", "它消除了白天复习的必要。"),
                                QuestionOption("B", "It converts newly learned facts into lasting memories.", "它将新学知识转化为长期记忆。"),
                                QuestionOption("C", "It speeds up reading comprehension during exams.", "它能加快考试时的阅读理解速度。"),
                                QuestionOption("D", "It doubles the amount of vocabulary one can read.", "它使人能阅读的词汇量翻倍。")
                            ),
                            correctOption = "B",
                            officialExplanationZh = "转折词 However 后指出 deep slow-wave sleep 负责 memory consolidation, transferring fragile facts into long-term storage，与 B 项一致。",
                            keyVocabulary = listOf("consolidation"),
                            evidenceLineId = "c4_2406_c2"
                        ),
                        ListeningQuestion(
                            id = "q6",
                            number = 6,
                            sectionId = "sec_c",
                            sectionTitle = "Section C 听力篇章",
                            promptEn = "What study strategy do researchers recommend at the end of the passage?",
                            promptZh = "文章结尾研究人员推荐了什么学习策略？",
                            options = listOf(
                                QuestionOption("A", "Studying in groups until midnight.", "小组学习到午夜。"),
                                QuestionOption("B", "Listening to loud music while memorizing.", "背单词时听大声音乐。"),
                                QuestionOption("C", "Going over core material briefly right before sleeping.", "睡前简短回顾核心材料。"),
                                QuestionOption("D", "Taking multiple short naps during lectures.", "在课堂上多次小睡。")
                            ),
                            correctOption = "C",
                            officialExplanationZh = "结尾 therefore 引出建议：reviewing key transcripts twenty minutes before bedtime，对应选项 C。",
                            keyVocabulary = listOf("transcript"),
                            evidenceLineId = "c4_2406_c4"
                        )
                    )
                )
            )
        ),
        ExamPaper(
            id = "cet4_2023_12_1",
            level = ExamLevel.CET4,
            year = 2023,
            month = 12,
            setNumber = 1,
            title = "2023年12月 四级听力真题（第一套）",
            subtitle = "水上漂浮光伏 · 博物馆志愿策展 · 拖延症心理学",
            totalDurationMin = 25,
            difficultyLabel = "高频真题",
            topics = listOf("清洁能源", "文化展览", "心理健康"),
            sections = listOf(
                ListeningSection(
                    id = "sec_a",
                    title = "Section A 新闻报道",
                    subtitle = "News Report · Floating Solar Farms",
                    kind = SectionKind.NEWS_REPORT,
                    instructionsEn = "Questions 1 and 2 are based on the news report you have just heard.",
                    durationMs = 32_000L,
                    transcript = listOf(
                        TranscriptLine(
                            id = "c4_2312_a1",
                            speaker = "News Anchor",
                            textEn = "Engineers have unveiled one of Asia's largest floating solar farms on a municipal reservoir without clearing any farmland.",
                            textZh = "工程师在一座市政水库上启用了亚洲最大的水上漂浮光伏电站之一，且未占用任何农田。",
                            startMs = 0L,
                            endMs = 9_500L,
                            evidenceForQuestionId = "q1"
                        ),
                        TranscriptLine(
                            id = "c4_2312_a2",
                            speaker = "News Anchor",
                            textEn = "Because cool water sits directly beneath the panels, their electricity generation efficiency rises by roughly ten percent compared with rooftop systems.",
                            textZh = "由于光伏板下方紧邻凉爽水面，其发电效率比屋顶系统高出约10%。",
                            startMs = 9_500L,
                            endMs = 20_000L,
                            evidenceForQuestionId = "q2"
                        ),
                        TranscriptLine(
                            id = "c4_2312_a3",
                            speaker = "News Anchor",
                            textEn = "In addition, the shade cast by the panels cuts water evaporation during dry summer months, helping preserve precious drinking supplies.",
                            textZh = "此外，光伏板形成的阴影减少了夏季干旱月份的水分蒸发，有助于保护宝贵的饮用水源。",
                            startMs = 20_000L,
                            endMs = 32_000L
                        )
                    ),
                    questions = listOf(
                        ListeningQuestion(
                            id = "q1",
                            number = 1,
                            sectionId = "sec_a",
                            sectionTitle = "Section A 新闻报道",
                            promptEn = "Where has the new floating solar farm been installed?",
                            promptZh = "新的水上漂浮光伏电站建在哪里？",
                            options = listOf(
                                QuestionOption("A", "On a city water reservoir.", "在一座城市水库上。"),
                                QuestionOption("B", "Across unused mountain farmland.", "在闲置的山地农田上。"),
                                QuestionOption("C", "Along an offshore fishing harbor.", "在近海渔港沿岸。"),
                                QuestionOption("D", "On the roofs of factory warehouses.", "在工厂仓库的屋顶上。")
                            ),
                            correctOption = "A",
                            officialExplanationZh = "首句指出 on a municipal reservoir without clearing any farmland，A 项正确；B、D 为原词干扰项。",
                            keyVocabulary = listOf("reservoir"),
                            evidenceLineId = "c4_2312_a1"
                        ),
                        ListeningQuestion(
                            id = "q2",
                            number = 2,
                            sectionId = "sec_a",
                            sectionTitle = "Section A 新闻报道",
                            promptEn = "Why are the floating panels more efficient than rooftop installations?",
                            promptZh = "为什么漂浮光伏板比屋顶装置效率更高？",
                            options = listOf(
                                QuestionOption("A", "They receive longer hours of winter sunlight.", "它们在冬季获得更长的日照时间。"),
                                QuestionOption("B", "The water underneath keeps them cooler.", "下方的水体为其降温。"),
                                QuestionOption("C", "They automatically rotate to follow the sun.", "它们能自动旋转追踪太阳。"),
                                QuestionOption("D", "They require zero maintenance throughout the year.", "它们全年零维护。")
                            ),
                            correctOption = "B",
                            officialExplanationZh = "原文因果句 Because cool water sits directly beneath the panels 解释了效率提升10%的原因。",
                            keyVocabulary = listOf("efficiency", "evaporation"),
                            evidenceLineId = "c4_2312_a2"
                        )
                    )
                ),
                ListeningSection(
                    id = "sec_b",
                    title = "Section B 长对话",
                    subtitle = "Long Conversation · Museum Docent Volunteer",
                    kind = SectionKind.LONG_CONVERSATION,
                    instructionsEn = "Questions 3 and 4 are based on the conversation you have just heard.",
                    durationMs = 34_000L,
                    transcript = listOf(
                        TranscriptLine(
                            id = "c4_2312_b1",
                            speaker = "Woman",
                            textEn = "Daniel, you've been spending every Saturday at the city museum lately. Are you taking an art history course?",
                            textZh = "Daniel，你最近每个周六都在市博物馆度过。你是在修艺术史课吗？",
                            startMs = 0L,
                            endMs = 8_500L
                        ),
                        TranscriptLine(
                            id = "c4_2312_b2",
                            speaker = "Man",
                            textEn = "No, I joined a student team helping curate an interactive exhibition on ancient maritime trade.",
                            textZh = "不是，我加入了一个学生团队，协助策划一场关于古代海上贸易的互动展览。",
                            startMs = 8_500L,
                            endMs = 17_000L,
                            evidenceForQuestionId = "q3"
                        ),
                        TranscriptLine(
                            id = "c4_2312_b3",
                            speaker = "Woman",
                            textEn = "What's been the trickiest part of designing the gallery displays?",
                            textZh = "设计展厅陈列时最棘手的部分是什么？",
                            startMs = 17_000L,
                            endMs = 23_500L
                        ),
                        TranscriptLine(
                            id = "c4_2312_b4",
                            speaker = "Man",
                            textEn = "Translating dense academic labels into concise audio stories that elementary school visitors can enjoy.",
                            textZh = "把晦涩的学术展签转化为小学生游客也能乐在其中的简短语音故事。",
                            startMs = 23_500L,
                            endMs = 34_000L,
                            evidenceForQuestionId = "q4"
                        )
                    ),
                    questions = listOf(
                        ListeningQuestion(
                            id = "q3",
                            number = 3,
                            sectionId = "sec_b",
                            sectionTitle = "Section B 长对话",
                            promptEn = "Why has the man been visiting the city museum on Saturdays?",
                            promptZh = "男士最近为何周六常去市博物馆？",
                            options = listOf(
                                QuestionOption("A", "To complete an art history term paper.", "完成艺术史学期论文。"),
                                QuestionOption("B", "To assist in preparing a maritime trade exhibition.", "协助筹备一场海上贸易展览。"),
                                QuestionOption("C", "To photograph antique porcelain for a magazine.", "为杂志拍摄古瓷器照片。"),
                                QuestionOption("D", "To apply for a paid security guard position.", "申请带薪保安职位。")
                            ),
                            correctOption = "B",
                            officialExplanationZh = "男士否定修课猜测，明确说 helping curate an interactive exhibition on ancient maritime trade。",
                            keyVocabulary = listOf("curate", "exhibition"),
                            evidenceLineId = "c4_2312_b2"
                        ),
                        ListeningQuestion(
                            id = "q4",
                            number = 4,
                            sectionId = "sec_b",
                            sectionTitle = "Section B 长对话",
                            promptEn = "What does the man find most challenging about his museum work?",
                            promptZh = "男士觉得博物馆工作中最具挑战性的是什么？",
                            options = listOf(
                                QuestionOption("A", "Raising funds for lighting equipment.", "为照明设备筹集资金。"),
                                QuestionOption("B", "Simplifying scholarly descriptions for young visitors.", "为年轻游客简化专业学术解说。"),
                                QuestionOption("C", "Scheduling weekend volunteer shifts.", "安排周末志愿者排班。"),
                                QuestionOption("D", "Restoring fragile wooden ship models.", "修复脆弱的木质船模。")
                            ),
                            correctOption = "B",
                            officialExplanationZh = "女士问 trickiest part，男士回答 Translating dense academic labels into concise audio stories that elementary school visitors can enjoy。",
                            keyVocabulary = listOf("exhibition"),
                            evidenceLineId = "c4_2312_b4"
                        )
                    )
                ),
                ListeningSection(
                    id = "sec_c",
                    title = "Section C 听力篇章",
                    subtitle = "Passage · Psychology of Procrastination",
                    kind = SectionKind.PASSAGE,
                    instructionsEn = "Questions 5 and 6 are based on the passage you have just heard.",
                    durationMs = 33_000L,
                    transcript = listOf(
                        TranscriptLine(
                            id = "c4_2312_c1",
                            speaker = "Narrator",
                            textEn = "Most people assume procrastination is merely a sign of poor time management or laziness.",
                            textZh = "大多数人以为拖延只是时间管理不善或懒惰的表现。",
                            startMs = 0L,
                            endMs = 8_500L
                        ),
                        TranscriptLine(
                            id = "c4_2312_c2",
                            speaker = "Narrator",
                            textEn = "In reality, behavioral psychologists argue that procrastination is primarily a way of coping with negative emotions like fear of failure.",
                            textZh = "实际上，行为心理学家认为拖延主要是一种应对负面情绪（如害怕失败）的方式。",
                            startMs = 8_500L,
                            endMs = 19_500L,
                            evidenceForQuestionId = "q5"
                        ),
                        TranscriptLine(
                            id = "c4_2312_c3",
                            speaker = "Narrator",
                            textEn = "When a project feels overwhelming, breaking the opening step into a tiny five-minute action lowers emotional resistance immediately.",
                            textZh = "当一项任务令人望而生畏时，把第一步拆解为五分钟微行动能立刻降低情绪阻力。",
                            startMs = 19_500L,
                            endMs = 33_000L,
                            evidenceForQuestionId = "q6"
                        )
                    ),
                    questions = listOf(
                        ListeningQuestion(
                            id = "q5",
                            number = 5,
                            sectionId = "sec_c",
                            sectionTitle = "Section C 听力篇章",
                            promptEn = "What do behavioral psychologists identify as the real root of procrastination?",
                            promptZh = "行为心理学家认为拖延的真正根源是什么？",
                            options = listOf(
                                QuestionOption("A", "Lack of digital calendar apps.", "缺少电子日历应用。"),
                                QuestionOption("B", "An attempt to avoid uncomfortable feelings.", "试图回避令人不适的负面情绪。"),
                                QuestionOption("C", "Excessive confidence in one's memory.", "对自身记忆力过度自信。"),
                                QuestionOption("D", "Insufficient physical exercise.", "缺乏体育锻炼。")
                            ),
                            correctOption = "B",
                            officialExplanationZh = "In reality 转折点出核心观点：coping with negative emotions like fear of failure，与选项 B 同义。",
                            keyVocabulary = listOf("procrastination"),
                            evidenceLineId = "c4_2312_c2"
                        ),
                        ListeningQuestion(
                            id = "q6",
                            number = 6,
                            sectionId = "sec_c",
                            sectionTitle = "Section C 听力篇章",
                            promptEn = "How can someone reduce resistance to an intimidating assignment?",
                            promptZh = "如何降低面对艰巨任务时的抗拒心理？",
                            options = listOf(
                                QuestionOption("A", "By starting with a very brief five-minute step.", "从一个极短的五分钟步骤开始。"),
                                QuestionOption("B", "By waiting until the night before the deadline.", "等到截止日期前一晚再动工。"),
                                QuestionOption("C", "By asking a colleague to finish the introduction.", "请同事帮忙写完引言。"),
                                QuestionOption("D", "By switching to an unrelated hobby for a week.", "转而从事无关爱好一周。")
                            ),
                            correctOption = "A",
                            officialExplanationZh = "末句给出方法：breaking the opening step into a tiny five-minute action，直接对应 A 项。",
                            keyVocabulary = listOf("overwhelming"),
                            evidenceLineId = "c4_2312_c3"
                        )
                    )
                )
            )
        ),
        ExamPaper(
            id = "cet4_2023_06_2",
            level = ExamLevel.CET4,
            year = 2023,
            month = 6,
            setNumber = 2,
            title = "2023年6月 四级听力真题（第二套）",
            subtitle = "高铁网络与区域旅游 · 转专业咨询 · 城市行道树降温",
            totalDurationMin = 25,
            difficultyLabel = "经典巩固",
            topics = listOf("交通基建", "学业规划", "城市绿化"),
            sections = listOf(
                ListeningSection(
                    id = "sec_a",
                    title = "Section A 新闻报道",
                    subtitle = "News Report · High-Speed Rail & Regional Tourism",
                    kind = SectionKind.NEWS_REPORT,
                    instructionsEn = "Questions 1 and 2 are based on the news report you have just heard.",
                    durationMs = 31_000L,
                    transcript = listOf(
                        TranscriptLine(
                            id = "c4_2306_a1",
                            speaker = "News Anchor",
                            textEn = "A newly opened high-speed rail corridor has trimmed the daily commute between three coastal towns from two hours to just thirty-eight minutes.",
                            textZh = "一条新开通的高铁走廊将三座沿海城镇之间的日常通勤时间从两小时缩短至仅38分钟。",
                            startMs = 0L,
                            endMs = 10_500L,
                            evidenceForQuestionId = "q1"
                        ),
                        TranscriptLine(
                            id = "c4_2306_a2",
                            speaker = "News Anchor",
                            textEn = "Local hotels report a sharp surge in weekend bookings as city families discover historic fishing villages once considered too remote.",
                            textZh = "当地酒店报告周末预订量激增，因为城市家庭开始探访以往被认为过于偏远的历史渔村。",
                            startMs = 10_500L,
                            endMs = 21_000L,
                            evidenceForQuestionId = "q2"
                        ),
                        TranscriptLine(
                            id = "c4_2306_a3",
                            speaker = "News Anchor",
                            textEn = "Officials plan to invest additional funds in shuttle bus infrastructure connecting rail stations directly to mountain trails.",
                            textZh = "官方计划追加资金建设接驳巴士基础设施，将高铁站直接连通至山间步道。",
                            startMs = 21_000L,
                            endMs = 31_000L
                        )
                    ),
                    questions = listOf(
                        ListeningQuestion(
                            id = "q1",
                            number = 1,
                            sectionId = "sec_a",
                            sectionTitle = "Section A 新闻报道",
                            promptEn = "How long does the journey between the coastal towns take on the new rail line?",
                            promptZh = "乘坐新高铁在沿海城镇间出行需要多久？",
                            options = listOf(
                                QuestionOption("A", "About two hours.", "大约两小时。"),
                                QuestionOption("B", "Thirty-eight minutes.", "三十八分钟。"),
                                QuestionOption("C", "Fifty-five minutes.", "五十五分钟。"),
                                QuestionOption("D", "Over three hours.", "超过三小时。")
                            ),
                            correctOption = "B",
                            officialExplanationZh = "原文明确给出对比数字：from two hours to just thirty-eight minutes，A 项是过去的旧耗时干扰项。",
                            keyVocabulary = listOf("commute"),
                            evidenceLineId = "c4_2306_a1"
                        ),
                        ListeningQuestion(
                            id = "q2",
                            number = 2,
                            sectionId = "sec_a",
                            sectionTitle = "Section A 新闻报道",
                            promptEn = "What impact has the rail corridor had on local hospitality businesses?",
                            promptZh = "高铁走廊对当地酒店业产生了什么影响？",
                            options = listOf(
                                QuestionOption("A", "Weekend hotel reservations have risen dramatically.", "周末酒店预订量大幅上升。"),
                                QuestionOption("B", "Many fishing hotels had to close for renovation.", "许多渔村酒店不得不停业翻修。"),
                                QuestionOption("C", "Ticket prices doubled during holiday seasons.", "节假日期间票价翻倍。"),
                                QuestionOption("D", "Business travelers replaced family tourists.", "商务旅客取代了家庭游客。")
                            ),
                            correctOption = "A",
                            officialExplanationZh = "原文提到 Local hotels report a sharp surge in weekend bookings，对应选项 A 的 risen dramatically。",
                            keyVocabulary = listOf("infrastructure"),
                            evidenceLineId = "c4_2306_a2"
                        )
                    )
                ),
                ListeningSection(
                    id = "sec_b",
                    title = "Section B 长对话",
                    subtitle = "Long Conversation · Switching Academic Majors",
                    kind = SectionKind.LONG_CONVERSATION,
                    instructionsEn = "Questions 3 and 4 are based on the conversation you have just heard.",
                    durationMs = 33_000L,
                    transcript = listOf(
                        TranscriptLine(
                            id = "c4_2306_b1",
                            speaker = "Man",
                            textEn = "Professor Lin, I'm considering transferring from business administration to environmental engineering next semester.",
                            textZh = "林教授，我正考虑下学期从工商管理转专业到环境工程。",
                            startMs = 0L,
                            endMs = 9_000L
                        ),
                        TranscriptLine(
                            id = "c4_2306_b2",
                            speaker = "Woman",
                            textEn = "That's an exciting move, Leo. Have you checked whether you've completed the chemistry and calculus prerequisite courses?",
                            textZh = "这是个令人兴奋的决定，Leo。你查过是否已经修完化学和微积分先修课了吗？",
                            startMs = 9_000L,
                            endMs = 17_500L,
                            evidenceForQuestionId = "q3"
                        ),
                        TranscriptLine(
                            id = "c4_2306_b3",
                            speaker = "Man",
                            textEn = "I passed calculus last year, so I only need to take introductory chemistry over the summer session.",
                            textZh = "我去年通过了微积分，所以只需要在暑期学期修完基础化学就行。",
                            startMs = 17_500L,
                            endMs = 25_000L
                        ),
                        TranscriptLine(
                            id = "c4_2306_b4",
                            speaker = "Woman",
                            textEn = "Great. Submit your updated transcript to the engineering office by May fifteenth, and they will pair you with a lab advisor.",
                            textZh = "太好了。在5月15日前把最新成绩单交到工程院系办公室，他们会为你配对一位实验室导师。",
                            startMs = 25_000L,
                            endMs = 33_000L,
                            evidenceForQuestionId = "q4"
                        )
                    ),
                    questions = listOf(
                        ListeningQuestion(
                            id = "q3",
                            number = 3,
                            sectionId = "sec_b",
                            sectionTitle = "Section B 长对话",
                            promptEn = "Which prerequisite course does the man still need to complete?",
                            promptZh = "男士还需要修完哪门先修课程？",
                            options = listOf(
                                QuestionOption("A", "Calculus.", "微积分。"),
                                QuestionOption("B", "Introductory chemistry.", "基础化学。"),
                                QuestionOption("C", "Business statistics.", "商业统计学。"),
                                QuestionOption("D", "Civil drafting.", "土木制图。")
                            ),
                            correctOption = "B",
                            officialExplanationZh = "男士说微积分去年已过（passed calculus），只需要暑期补修 introductory chemistry。",
                            keyVocabulary = listOf("prerequisite", "curriculum"),
                            evidenceLineId = "c4_2306_b2"
                        ),
                        ListeningQuestion(
                            id = "q4",
                            number = 4,
                            sectionId = "sec_b",
                            sectionTitle = "Section B 长对话",
                            promptEn = "What does the professor advise the man to do before May fifteenth?",
                            promptZh = "教授建议男士在5月15日前做什么？",
                            options = listOf(
                                QuestionOption("A", "Attend a summer fieldwork camp.", "参加暑期野外实习营。"),
                                QuestionOption("B", "Hand in his latest academic transcript.", "提交最新的学业成绩单。"),
                                QuestionOption("C", "Apply for a tuition scholarship.", "申请学费奖学金。"),
                                QuestionOption("D", "Interview two laboratory assistants.", "面试两位实验室助理。")
                            ),
                            correctOption = "B",
                            officialExplanationZh = "末句教授明确指示 Submit your updated transcript to the engineering office by May fifteenth。",
                            keyVocabulary = listOf("transcript"),
                            evidenceLineId = "c4_2306_b4"
                        )
                    )
                ),
                ListeningSection(
                    id = "sec_c",
                    title = "Section C 听力篇章",
                    subtitle = "Passage · Street Trees & Urban Cooling",
                    kind = SectionKind.PASSAGE,
                    instructionsEn = "Questions 5 and 6 are based on the passage you have just heard.",
                    durationMs = 31_000L,
                    transcript = listOf(
                        TranscriptLine(
                            id = "c4_2306_c1",
                            speaker = "Narrator",
                            textEn = "Dark asphalt roads absorb intense sunlight all day, trapping heat inside city centers well past sunset.",
                            textZh = "深色沥青路面全天吸收强烈阳光，在日落后很久仍将热量锁在市中心。",
                            startMs = 0L,
                            endMs = 9_000L
                        ),
                        TranscriptLine(
                            id = "c4_2306_c2",
                            speaker = "Narrator",
                            textEn = "Climate researchers found that neighborhoods with at least forty percent tree canopy cover stay up to five degrees cooler during heat waves.",
                            textZh = "气候研究人员发现，树冠覆盖率达到至少40%的社区在热浪期间气温可低至多五摄氏度。",
                            startMs = 9_000L,
                            endMs = 20_500L,
                            evidenceForQuestionId = "q5"
                        ),
                        TranscriptLine(
                            id = "c4_2306_c3",
                            speaker = "Narrator",
                            textEn = "Beyond casting shade, leaves release moisture into dry air, acting as natural air conditioners that reduce household electricity bills.",
                            textZh = "除了遮阴外，树叶还会向干燥空气释放水分，宛如天然空调，从而降低家庭电费支出。",
                            startMs = 20_500L,
                            endMs = 31_000L,
                            evidenceForQuestionId = "q6"
                        )
                    ),
                    questions = listOf(
                        ListeningQuestion(
                            id = "q5",
                            number = 5,
                            sectionId = "sec_c",
                            sectionTitle = "Section C 听力篇章",
                            promptEn = "What happens when a district reaches forty percent tree canopy coverage?",
                            promptZh = "当一个社区的树冠覆盖率达到40%时会怎样？",
                            options = listOf(
                                QuestionOption("A", "Road repair costs drop by forty percent.", "道路维修费用下降40%。"),
                                QuestionOption("B", "Local temperatures during heat waves drop notably.", "热浪期间当地气温显著降低。"),
                                QuestionOption("C", "Nighttime traffic noise disappears completely.", "夜间交通噪音完全消失。"),
                                QuestionOption("D", "Rainfall doubles across surrounding suburbs.", "周边郊区降水量翻倍。")
                            ),
                            correctOption = "B",
                            officialExplanationZh = "原文明确提到 stay up to five degrees cooler during heat waves，对应 B 项。",
                            keyVocabulary = listOf("canopy", "mitigate"),
                            evidenceLineId = "c4_2306_c2"
                        ),
                        ListeningQuestion(
                            id = "q6",
                            number = 6,
                            sectionId = "sec_c",
                            sectionTitle = "Section C 听力篇章",
                            promptEn = "What extra economic benefit of street trees is mentioned at the end?",
                            promptZh = "文章结尾提到了行道树的哪项额外经济效益？",
                            options = listOf(
                                QuestionOption("A", "Higher timber sales for local councils.", "为地方议会带来更高的木材销售额。"),
                                QuestionOption("B", "Lower home electricity expenses.", "更低的家庭电费支出。"),
                                QuestionOption("C", "Cheaper public water bills.", "更便宜的公共水费。"),
                                QuestionOption("D", "Increased tourist ticket revenue.", "增加旅游门票收入。")
                            ),
                            correctOption = "B",
                            officialExplanationZh = "末尾指出 reduce household electricity bills，对应选项 B 的 lower home electricity expenses。",
                            keyVocabulary = listOf("canopy"),
                            evidenceLineId = "c4_2306_c3"
                        )
                    )
                )
            )
        )
    )
}
