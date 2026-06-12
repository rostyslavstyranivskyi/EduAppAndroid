package com.eduapp.ui

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.eduapp.data.model.UserRole
import com.eduapp.data.repository.MockRepository
import com.eduapp.ui.screens.admin.AdminDashboard
import com.eduapp.ui.screens.role.RoleSelectScreen
import com.eduapp.ui.screens.student.*
import com.eduapp.ui.screens.teacher.*
import com.eduapp.viewmodel.AdminViewModel
import com.eduapp.viewmodel.StudentViewModel
import com.eduapp.viewmodel.TeacherViewModel

@Composable
fun EduNavHost() {
    var sessionKey by remember { mutableIntStateOf(0) }

    key(sessionKey) {
        val navController = rememberNavController()
        val teacherViewModel: TeacherViewModel = viewModel()
        val studentViewModel: StudentViewModel = viewModel()
        val adminViewModel: AdminViewModel = viewModel()

        NavHost(navController = navController, startDestination = Screen.RoleSelect.route) {

            // ── Role Select ───────────────────────────────────────────────────
            composable(Screen.RoleSelect.route) {
                RoleSelectScreen { role ->
                    when (role) {
                        UserRole.TEACHER -> navController.navigate(Screen.TeacherDashboard.route) {
                            popUpTo(Screen.RoleSelect.route) { inclusive = true }
                        }
                        UserRole.STUDENT -> navController.navigate(Screen.StudentDashboard.route) {
                            popUpTo(Screen.RoleSelect.route) { inclusive = true }
                        }
                        UserRole.ADMIN   -> navController.navigate(Screen.AdminDashboard.route) {
                            popUpTo(Screen.RoleSelect.route) { inclusive = true }
                        }
                    }
                }
            }

            // ── Admin Flow ────────────────────────────────────────────────────
            composable(Screen.AdminDashboard.route) {
                AdminDashboard(
                    viewModel = adminViewModel,
                    onRoleSwitch = {
                        MockRepository.reset()
                        sessionKey++
                    },
                    onCourseClick = { /* detail view optional */ }
                )
            }

            // ── Teacher Flow ──────────────────────────────────────────────────
            composable(Screen.TeacherDashboard.route) {
                TeacherDashboard(
                    viewModel = teacherViewModel,
                    onCreateCourse = { navController.navigate(Screen.CreateCourse.route) },
                    onCourseClick = { id -> navController.navigate(Screen.TeacherCourseDetail.createRoute(id)) },
                    onRoleSwitch = {
                        MockRepository.reset()
                        sessionKey++
                    }
                )
            }

            composable(Screen.CreateCourse.route) {
                CreateCourseScreen(
                    viewModel = teacherViewModel,
                    onBack = { navController.popBackStack() },
                    onCreated = { navController.popBackStack() }
                )
            }

            composable(
                Screen.EditCourse.route,
                arguments = listOf(navArgument("courseId") { type = NavType.StringType })
            ) { back ->
                val courseId = back.arguments?.getString("courseId") ?: return@composable
                EditCourseScreen(
                    courseId = courseId,
                    viewModel = teacherViewModel,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }

            composable(
                Screen.TeacherCourseDetail.route,
                arguments = listOf(navArgument("courseId") { type = NavType.StringType })
            ) { back ->
                val courseId = back.arguments?.getString("courseId") ?: return@composable
                TeacherCourseDetailScreen(
                    courseId = courseId,
                    viewModel = teacherViewModel,
                    onBack = { navController.popBackStack() },
                    onAddLesson = { navController.navigate(Screen.CreateLesson.createRoute(courseId)) },
                    onEditCourse = { navController.navigate(Screen.EditCourse.createRoute(courseId)) },
                    onEditLesson = { lessonId -> navController.navigate(Screen.EditLesson.createRoute(courseId, lessonId)) },
                    onDeleteCourse = { navController.popBackStack() }
                )
            }

            composable(
                Screen.CreateLesson.route,
                arguments = listOf(navArgument("courseId") { type = NavType.StringType })
            ) { back ->
                val courseId = back.arguments?.getString("courseId") ?: return@composable
                CreateLessonScreen(
                    courseId = courseId,
                    viewModel = teacherViewModel,
                    onBack = { navController.popBackStack() },
                    onCreated = { navController.popBackStack() }
                )
            }

            composable(
                Screen.EditLesson.route,
                arguments = listOf(
                    navArgument("courseId") { type = NavType.StringType },
                    navArgument("lessonId") { type = NavType.StringType }
                )
            ) { back ->
                val courseId = back.arguments?.getString("courseId") ?: return@composable
                val lessonId = back.arguments?.getString("lessonId") ?: return@composable
                EditLessonScreen(
                    courseId = courseId,
                    lessonId = lessonId,
                    viewModel = teacherViewModel,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }

            // ── Student Flow ──────────────────────────────────────────────────
            composable(Screen.StudentDashboard.route) {
                StudentDashboard(
                    viewModel = studentViewModel,
                    onCatalog = { navController.navigate(Screen.CourseCatalog.route) },
                    onCourseClick = { id -> navController.navigate(Screen.CourseDetail.createRoute(id)) },
                    onProgress = { navController.navigate(Screen.StudentProgress.route) },
                    onCertificates = { navController.navigate(Screen.Certificates.route) },
                    onRoleSwitch = {
                        MockRepository.reset()
                        sessionKey++
                    }
                )
            }

            composable(Screen.CourseCatalog.route) {
                CourseCatalogScreen(
                    viewModel = studentViewModel,
                    onBack = { navController.popBackStack() },
                    onCourseClick = { id -> navController.navigate(Screen.CourseDetail.createRoute(id)) }
                )
            }

            composable(
                Screen.CourseDetail.route,
                arguments = listOf(navArgument("courseId") { type = NavType.StringType })
            ) { back ->
                val courseId = back.arguments?.getString("courseId") ?: return@composable
                CourseDetailScreen(
                    courseId = courseId,
                    viewModel = studentViewModel,
                    onBack = { navController.popBackStack() },
                    onLessonClick = { lessonId ->
                        navController.navigate(Screen.LessonDetail.createRoute(courseId, lessonId))
                    }
                )
            }

            composable(
                Screen.LessonDetail.route,
                arguments = listOf(
                    navArgument("courseId") { type = NavType.StringType },
                    navArgument("lessonId") { type = NavType.StringType }
                )
            ) { back ->
                val courseId = back.arguments?.getString("courseId") ?: return@composable
                val lessonId = back.arguments?.getString("lessonId") ?: return@composable
                LessonDetailScreen(
                    courseId = courseId,
                    lessonId = lessonId,
                    viewModel = studentViewModel,
                    onBack = { navController.popBackStack() },
                    onStartQuiz = { navController.navigate(Screen.QuizScreen.createRoute(courseId, lessonId)) },
                    onComplete = { navController.popBackStack() }
                )
            }

            composable(
                Screen.QuizScreen.route,
                arguments = listOf(
                    navArgument("courseId") { type = NavType.StringType },
                    navArgument("lessonId") { type = NavType.StringType }
                )
            ) { back ->
                val courseId = back.arguments?.getString("courseId") ?: return@composable
                val lessonId = back.arguments?.getString("lessonId") ?: return@composable
                QuizScreen(
                    courseId = courseId,
                    lessonId = lessonId,
                    viewModel = studentViewModel,
                    onBack = { navController.popBackStack() },
                    onFinished = { score, passed ->
                        navController.navigate(Screen.QuizResult.createRoute(courseId, lessonId, score, passed)) {
                            popUpTo(Screen.QuizScreen.createRoute(courseId, lessonId)) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                Screen.QuizResult.route,
                arguments = listOf(
                    navArgument("courseId") { type = NavType.StringType },
                    navArgument("lessonId") { type = NavType.StringType },
                    navArgument("score") { type = NavType.IntType },
                    navArgument("passed") { type = NavType.BoolType }
                )
            ) { back ->
                val courseId = back.arguments?.getString("courseId") ?: return@composable
                val lessonId = back.arguments?.getString("lessonId") ?: return@composable
                val score = back.arguments?.getInt("score") ?: 0
                val passed = back.arguments?.getBoolean("passed") ?: false
                QuizResultScreen(
                    score = score,
                    passed = passed,
                    onFinish = {
                        navController.popBackStack(Screen.CourseDetail.createRoute(courseId), inclusive = false)
                    },
                    onRetry = {
                        navController.navigate(Screen.QuizScreen.createRoute(courseId, lessonId)) {
                            popUpTo(Screen.QuizResult.createRoute(courseId, lessonId, score, passed)) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.StudentProgress.route) {
                StudentProgressScreen(
                    viewModel = studentViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Certificates.route) {
                CertificatesScreen(
                    viewModel = studentViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
