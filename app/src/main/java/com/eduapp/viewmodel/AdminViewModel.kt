package com.eduapp.viewmodel

import androidx.lifecycle.ViewModel
import com.eduapp.data.model.*
import com.eduapp.data.repository.MockRepository
import kotlinx.coroutines.flow.StateFlow

class AdminViewModel : ViewModel() {

    val courses: StateFlow<List<Course>> = MockRepository.courses

    val pendingCourses get() = MockRepository.courses.value.filter { it.status == CourseStatus.PENDING }
    val approvedCourses get() = MockRepository.courses.value.filter { it.status == CourseStatus.APPROVED }
    val rejectedCourses get() = MockRepository.courses.value.filter { it.status == CourseStatus.REJECTED }

    fun approveCourse(courseId: String, comment: String = "") =
        MockRepository.approveCourse(courseId, comment)

    fun rejectCourse(courseId: String, comment: String = "") =
        MockRepository.rejectCourse(courseId, comment)

    fun getCourse(courseId: String): Course? = MockRepository.getCourse(courseId)
}
