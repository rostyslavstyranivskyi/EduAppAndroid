package com.eduapp.viewmodel

import androidx.lifecycle.ViewModel
import com.eduapp.data.model.*
import com.eduapp.data.model.CourseStatus
import com.eduapp.data.repository.MockRepository
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

class TeacherViewModel : ViewModel() {

    val courses: StateFlow<List<Course>> = MockRepository.courses

    fun createCourse(title: String, description: String, category: String, coverEmoji: String) {
        MockRepository.addCourse(
            Course(
                title = title,
                description = description,
                category = category,
                authorName = "Викладач",
                coverEmoji = coverEmoji,
                lessons = emptyList(),
                status = CourseStatus.PENDING   // requires admin approval
            )
        )
    }

    fun updateCourse(course: Course) = MockRepository.updateCourse(course)

    fun deleteCourse(courseId: String) = MockRepository.deleteCourse(courseId)

    fun getCourse(courseId: String): Course? = MockRepository.getCourse(courseId)

    fun addLesson(courseId: String, title: String, content: String, durationMinutes: Int, quiz: Quiz?) {
        val course = MockRepository.getCourse(courseId) ?: return
        val lesson = Lesson(title = title, content = content, durationMinutes = durationMinutes, quiz = quiz)
        MockRepository.updateCourse(course.copy(lessons = course.lessons + lesson))
    }

    fun updateLesson(courseId: String, updatedLesson: Lesson) {
        val course = MockRepository.getCourse(courseId) ?: return
        MockRepository.updateCourse(
            course.copy(lessons = course.lessons.map { if (it.id == updatedLesson.id) updatedLesson else it })
        )
    }

    fun deleteLesson(courseId: String, lessonId: String) {
        val course = MockRepository.getCourse(courseId) ?: return
        MockRepository.updateCourse(course.copy(lessons = course.lessons.filter { it.id != lessonId }))
    }

    val totalCourses: Int get() = MockRepository.courses.value.size
    val totalLessons: Int get() = MockRepository.courses.value.sumOf { it.lessons.size }
}
