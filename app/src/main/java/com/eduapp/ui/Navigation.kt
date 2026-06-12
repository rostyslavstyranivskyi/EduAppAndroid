package com.eduapp.ui

sealed class Screen(val route: String) {
    object RoleSelect       : Screen("role_select")

    // Admin
    object AdminDashboard   : Screen("admin_dashboard")

    // Teacher
    object TeacherDashboard : Screen("teacher_dashboard")
    object CreateCourse     : Screen("create_course")
    object EditCourse       : Screen("edit_course/{courseId}") {
        fun createRoute(courseId: String) = "edit_course/$courseId"
    }
    object TeacherCourseDetail : Screen("teacher_course/{courseId}") {
        fun createRoute(courseId: String) = "teacher_course/$courseId"
    }
    object CreateLesson     : Screen("create_lesson/{courseId}") {
        fun createRoute(courseId: String) = "create_lesson/$courseId"
    }
    object EditLesson       : Screen("edit_lesson/{courseId}/{lessonId}") {
        fun createRoute(courseId: String, lessonId: String) = "edit_lesson/$courseId/$lessonId"
    }

    // Student
    object StudentDashboard : Screen("student_dashboard")
    object CourseCatalog    : Screen("course_catalog")
    object CourseDetail     : Screen("course_detail/{courseId}") {
        fun createRoute(courseId: String) = "course_detail/$courseId"
    }
    object LessonDetail     : Screen("lesson_detail/{courseId}/{lessonId}") {
        fun createRoute(courseId: String, lessonId: String) = "lesson_detail/$courseId/$lessonId"
    }
    object QuizScreen       : Screen("quiz/{courseId}/{lessonId}") {
        fun createRoute(courseId: String, lessonId: String) = "quiz/$courseId/$lessonId"
    }
    object QuizResult       : Screen("quiz_result/{courseId}/{lessonId}/{score}/{passed}") {
        fun createRoute(courseId: String, lessonId: String, score: Int, passed: Boolean) =
            "quiz_result/$courseId/$lessonId/$score/$passed"
    }
    object StudentProgress  : Screen("student_progress")
    object Certificates     : Screen("certificates")
}
