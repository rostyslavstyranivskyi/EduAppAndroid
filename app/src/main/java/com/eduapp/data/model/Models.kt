package com.eduapp.data.model

import java.util.UUID

// ── Roles ────────────────────────────────────────────────────────────────────
enum class UserRole { TEACHER, STUDENT, ADMIN }

// ── Course Approval Status ────────────────────────────────────────────────────
enum class CourseStatus { PENDING, APPROVED, REJECTED }

// ── Quiz / Test ───────────────────────────────────────────────────────────────
data class QuizQuestion(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val options: List<String>,
    val correctIndex: Int
)

data class Quiz(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val questions: List<QuizQuestion>,
    val passingScore: Int = 70   // percent
)

// ── Lesson ────────────────────────────────────────────────────────────────────
data class Lesson(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val content: String,          // Markdown-like plain text
    val durationMinutes: Int,
    val quiz: Quiz? = null
)

// ── Course ────────────────────────────────────────────────────────────────────
data class Course(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val category: String,
    val authorName: String,
    val lessons: List<Lesson>,
    val coverEmoji: String = "📚",
    val status: CourseStatus = CourseStatus.PENDING,
    val adminComment: String = ""
)

// ── Student Progress ──────────────────────────────────────────────────────────
data class LessonProgress(
    val lessonId: String,
    val completed: Boolean = false,
    val quizScore: Int? = null    // null = not attempted
)

data class CourseEnrollment(
    val courseId: String,
    val lessonProgress: Map<String, LessonProgress> = emptyMap(),
    val certificateIssued: Boolean = false
) {
    val completedLessons: Int get() = lessonProgress.values.count { it.completed }
    fun progressPercent(totalLessons: Int): Int =
        if (totalLessons == 0) 0 else (completedLessons * 100 / totalLessons)
    val isFinished: Boolean get() =
        lessonProgress.isNotEmpty() && lessonProgress.values.all { it.completed }
}

// ── Certificate ───────────────────────────────────────────────────────────────
data class Certificate(
    val id: String = UUID.randomUUID().toString(),
    val courseId: String,
    val courseTitle: String,
    val studentName: String,
    val issuedDate: String       // formatted string for MVP
)
