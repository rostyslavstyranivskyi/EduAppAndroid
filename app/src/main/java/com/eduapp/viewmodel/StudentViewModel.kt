package com.eduapp.viewmodel

import androidx.lifecycle.ViewModel
import com.eduapp.data.model.*
import com.eduapp.data.repository.MockRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine

class StudentViewModel : ViewModel() {

    // Only APPROVED courses are visible to students
    val courses: StateFlow<List<Course>> = object : StateFlow<List<Course>> {
        override val value: List<Course>
            get() = MockRepository.courses.value.filter { it.status == CourseStatus.APPROVED }

        override suspend fun collect(collector: kotlinx.coroutines.flow.FlowCollector<List<Course>>): Nothing {
            MockRepository.courses.collect { list ->
                collector.emit(list.filter { it.status == CourseStatus.APPROVED })
            }
        }

        override val replayCache: List<List<Course>>
            get() = listOf(value)
    }

    val enrollments: StateFlow<Map<String, CourseEnrollment>> = MockRepository.enrollments
    val certificates: StateFlow<List<Certificate>> = MockRepository.certificates

    fun enroll(courseId: String) = MockRepository.enrollInCourse(courseId)

    fun completeLesson(courseId: String, lessonId: String, quizScore: Int? = null) =
        MockRepository.completeLesson(courseId, lessonId, quizScore)

    fun getCourse(courseId: String): Course? =
        MockRepository.getCourse(courseId)?.takeIf { it.status == CourseStatus.APPROVED }

    fun getEnrollment(courseId: String): CourseEnrollment? = MockRepository.getEnrollment(courseId)

    fun isEnrolled(courseId: String): Boolean = MockRepository.enrollments.value.containsKey(courseId)

    fun getLesson(courseId: String, lessonId: String): Lesson? =
        getCourse(courseId)?.lessons?.find { it.id == lessonId }

    val enrolledCount: Int get() = MockRepository.enrollments.value.size
    val completedCount: Int get() =
        MockRepository.enrollments.value.values.count { enrollment ->
            val course = MockRepository.getCourse(enrollment.courseId)
            course != null && enrollment.isFinished
        }
    val certificateCount: Int get() = MockRepository.certificates.value.size
}
