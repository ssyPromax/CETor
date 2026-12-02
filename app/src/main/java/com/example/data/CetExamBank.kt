package com.example.data

import com.example.model.ExamLevel
import com.example.model.ExamPaper
import com.example.model.ListeningQuestion
import com.example.model.ListeningSection

object CetExamBank {
    val allPapers: List<ExamPaper> by lazy {
        Cet4ExamData.papers + Cet6ExamData.papers
    }

    fun papersByLevel(level: ExamLevel?): List<ExamPaper> {
        return if (level == null) allPapers else allPapers.filter { it.level == level }
    }

    fun getPaperById(paperId: String): ExamPaper? {
        return allPapers.firstOrNull { it.id == paperId }
    }

    fun findQuestionContext(
        paperId: String,
        questionId: String
    ): Triple<ExamPaper, ListeningSection, ListeningQuestion>? {
        val paper = getPaperById(paperId) ?: return null
        for (section in paper.sections) {
            val q = section.questions.firstOrNull { it.id == questionId }
            if (q != null) return Triple(paper, section, q)
        }
        return null
    }
}
