package com.eduapp.data.repository

import com.eduapp.data.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.*

object MockRepository {

    private fun buildSeedCourses() = mutableListOf(
        Course(
            id = "c1",
            title = "Основи Kotlin",
            description = "Повний вступний курс до мови програмування Kotlin. Вивчіть синтаксис, ООП та функціональне програмування.",
            category = "Програмування",
            authorName = "Олена Коваль",
            coverEmoji = "🚀",
            status = CourseStatus.APPROVED,
            lessons = listOf(
                Lesson(
                    id = "c1l1", title = "Змінні та типи даних", durationMinutes = 15,
                    content = """
## Змінні в Kotlin

У Kotlin є два ключових слова для оголошення змінних:
- **val** — незмінна (аналог `final` у Java)
- **var** — змінна

### Приклад:
```kotlin
val name: String = "Kotlin"
var age: Int = 5
```

### Основні типи:
- Int, Long, Float, Double
- String, Char, Boolean
- List, Map, Set
                    """.trimIndent(),
                    quiz = Quiz(
                        id = "q_c1l1", title = "Тест: Змінні",
                        questions = listOf(
                            QuizQuestion(text = "Яке ключове слово для незмінної змінної?", options = listOf("var", "val", "let", "const"), correctIndex = 1),
                            QuizQuestion(text = "Що означає ? після типу в Kotlin?", options = listOf("Обов'язковий параметр", "Nullable тип", "Дженерик", "Лямбда"), correctIndex = 1),
                            QuizQuestion(text = "Який тип у Kotlin для цілих чисел?", options = listOf("Integer", "int", "Int", "Number"), correctIndex = 2)
                        )
                    )
                ),
                Lesson(
                    id = "c1l2", title = "Функції та лямбди", durationMinutes = 20,
                    content = """
## Функції в Kotlin

```kotlin
fun greet(name: String): String {
    return "Привіт, ${'$'}name!"
}
fun square(x: Int) = x * x
val doubled = listOf(1, 2, 3).map { it * 2 }
```
                    """.trimIndent(),
                    quiz = Quiz(
                        id = "q_c1l2", title = "Тест: Функції",
                        questions = listOf(
                            QuizQuestion(text = "Яке слово оголошує функцію в Kotlin?", options = listOf("function", "func", "fun", "def"), correctIndex = 2),
                            QuizQuestion(text = "Що таке лямбда?", options = listOf("Клас", "Анонімна функція", "Змінна", "Пакет"), correctIndex = 1),
                            QuizQuestion(text = "`it` у лямбді позначає:", options = listOf("Індекс", "Тип", "Неявний параметр", "Ключове слово"), correctIndex = 2)
                        )
                    )
                ),
                Lesson(
                    id = "c1l3", title = "Класи та об'єкти", durationMinutes = 25,
                    content = """
## Класи в Kotlin

```kotlin
data class User(val name: String, val age: Int)

sealed class Result {
    data class Success(val data: String) : Result()
    data class Error(val message: String) : Result()
}

object Database {
    fun connect() { /* ... */ }
}
```
                    """.trimIndent(),
                    quiz = Quiz(
                        id = "q_c1l3", title = "Тест: Класи",
                        questions = listOf(
                            QuizQuestion(text = "Що генерує data class автоматично?", options = listOf("Лямбди", "equals/hashCode/toString", "Інтерфейси", "Потоки"), correctIndex = 1),
                            QuizQuestion(text = "Object у Kotlin — це:", options = listOf("Інстанція класу", "Синглтон", "Масив", "Функція"), correctIndex = 1),
                            QuizQuestion(text = "Sealed class використовується для:", options = listOf("Шифрування", "Обмеженої ієрархії типів", "Потоків", "Тестів"), correctIndex = 1)
                        )
                    )
                )
            )
        ),
        Course(
            id = "c2",
            title = "Jetpack Compose UI",
            description = "Сучасний декларативний UI для Android. Composable-функції, стан, анімації та navigation.",
            category = "Android",
            authorName = "Максим Бондар",
            coverEmoji = "🎨",
            status = CourseStatus.APPROVED,
            lessons = listOf(
                Lesson(
                    id = "c2l1", title = "Перший Composable", durationMinutes = 20,
                    content = """
## Jetpack Compose

```kotlin
@Composable
fun Greeting(name: String) {
    Text(
        text = "Привіт, ${'$'}name!",
        modifier = Modifier.padding(16.dp).fillMaxWidth()
    )
}
```
                    """.trimIndent(),
                    quiz = Quiz(
                        id = "q_c2l1", title = "Тест: Composable",
                        questions = listOf(
                            QuizQuestion(text = "Яка анотація позначає Composable-функцію?", options = listOf("@Component", "@Composable", "@UI", "@View"), correctIndex = 1),
                            QuizQuestion(text = "Modifier використовується для:", options = listOf("Зберігання стану", "Навігації", "Зміни зовнішнього вигляду", "Тестування"), correctIndex = 2),
                            QuizQuestion(text = "Compose є:", options = listOf("Imperative UI", "Declarative UI", "XML-based UI", "WebView"), correctIndex = 1)
                        )
                    )
                ),
                Lesson(
                    id = "c2l2", title = "Стан та remember", durationMinutes = 18,
                    content = """
## Управління станом

```kotlin
@Composable
fun Counter() {
    var count by remember { mutableStateOf(0) }
    Button(onClick = { count++ }) {
        Text("Count: ${'$'}count")
    }
}
```

- `remember` — між рекомпозиціями
- `rememberSaveable` — виживає після повороту
                    """.trimIndent(),
                    quiz = Quiz(
                        id = "q_c2l2", title = "Тест: Стан",
                        questions = listOf(
                            QuizQuestion(text = "Що таке `remember`?", options = listOf("Збереження на диск", "Між рекомпозиціями", "Анотація", "Навігація"), correctIndex = 1),
                            QuizQuestion(text = "rememberSaveable відрізняється тим, що:", options = listOf("Швидший", "Виживає після повороту", "Не потребує типу", "Використовує БД"), correctIndex = 1),
                            QuizQuestion(text = "collectAsState() конвертує:", options = listOf("List у Map", "Flow у State", "String у Int", "ViewModel у Activity"), correctIndex = 1)
                        )
                    )
                )
            )
        ),
        Course(
            id = "c3",
            title = "Основи UX/UI Дизайну",
            description = "Принципи створення зручних і красивих інтерфейсів. Від wireframes до готового дизайну.",
            category = "Дизайн",
            authorName = "Олена Коваль",
            coverEmoji = "✏️",
            status = CourseStatus.APPROVED,
            lessons = listOf(
                Lesson(
                    id = "c3l1", title = "Принципи UX", durationMinutes = 15,
                    content = """
## Що таке UX?

### Ключові принципи:
1. **Зручність** — інтуїтивний інтерфейс
2. **Консистентність** — однакові елементи → однакова поведінка
3. **Зворотній зв'язок** — система реагує на дії

### Закони UX:
- **Закон Хіка** — більше варіантів → важче вибрати
- **Принцип Парето** — 20% функцій використовуються 80% часу
                    """.trimIndent(),
                    quiz = Quiz(
                        id = "q_c3l1", title = "Тест: UX принципи",
                        questions = listOf(
                            QuizQuestion(text = "UX розшифровується як:", options = listOf("User eXpert", "User eXperience", "UI eXtra", "Unified eXchange"), correctIndex = 1),
                            QuizQuestion(text = "Закон Хіка говорить про:", options = listOf("Розмір кнопок", "Складність вибору зі збільшенням варіантів", "Кольори", "Шрифти"), correctIndex = 1),
                            QuizQuestion(text = "Принцип Парето в UX:", options = listOf("50/50", "80% функцій, 20% часу", "20% функцій, 80% часу", "100% функцій"), correctIndex = 2)
                        )
                    )
                ),
                Lesson(
                    id = "c3l2", title = "Колір та типографіка", durationMinutes = 20,
                    content = """
## Теорія кольору

### Правило 60-30-10:
- 60% — домінантний колір (фон)
- 30% — вторинний (елементи)
- 10% — акцентний (CTA)

## Типографіка
- H1: 32-48sp | Тіло: 14-16sp | Підпис: 12sp
- Максимум 2-3 шрифти в проєкті
                    """.trimIndent(),
                    quiz = Quiz(
                        id = "q_c3l2", title = "Тест: Колір і типографіка",
                        questions = listOf(
                            QuizQuestion(text = "Правило 60-30-10 стосується:", options = listOf("Шрифтів", "Кольорів", "Відступів", "Анімацій"), correctIndex = 1),
                            QuizQuestion(text = "Рекомендований розмір тіла тексту:", options = listOf("8-10sp", "14-16sp", "24-32sp", "40sp"), correctIndex = 1),
                            QuizQuestion(text = "Скільки шрифтів рекомендується в дизайні?", options = listOf("1", "2-3", "5-6", "Необмежено"), correctIndex = 1)
                        )
                    )
                )
            )
        ),
        // Seed pending course for demo
        Course(
            id = "c4",
            title = "Python для початківців",
            description = "Перший крок у світ Python. Змінні, функції, робота з файлами та основи ООП.",
            category = "Програмування",
            authorName = "Дмитро Іваненко",
            coverEmoji = "🐍",
            status = CourseStatus.PENDING,
            lessons = listOf(
                Lesson(
                    id = "c4l1", title = "Hello, World!", durationMinutes = 10,
                    content = "## Python\n\nПростий та потужний.\n\n```python\nprint('Hello, World!')\n```",
                    quiz = null
                )
            )
        )
    )

    private val _courses = MutableStateFlow(buildSeedCourses().toList())
    val courses: StateFlow<List<Course>> = _courses.asStateFlow()

    private val _enrollments = MutableStateFlow<Map<String, CourseEnrollment>>(emptyMap())
    val enrollments: StateFlow<Map<String, CourseEnrollment>> = _enrollments.asStateFlow()

    private val _certificates = MutableStateFlow<List<Certificate>>(emptyList())
    val certificates: StateFlow<List<Certificate>> = _certificates.asStateFlow()

    // ── Reset (logout) ────────────────────────────────────────────────────────
    fun reset() {
//        _courses.value = buildSeedCourses().toList()
//        _enrollments.value = emptyMap()
//        _certificates.value = emptyList()
    }

    // ── Course ────────────────────────────────────────────────────────────────
    fun addCourse(course: Course) { _courses.value = _courses.value + course }

    fun updateCourse(course: Course) {
        _courses.value = _courses.value.map { if (it.id == course.id) course else it }
    }

    fun deleteCourse(courseId: String) {
        _courses.value = _courses.value.filter { it.id != courseId }
    }

    fun getCourse(courseId: String): Course? = _courses.value.find { it.id == courseId }

    // ── Admin ─────────────────────────────────────────────────────────────────
    fun approveCourse(courseId: String, comment: String = "") {
        val course = getCourse(courseId) ?: return
        updateCourse(course.copy(status = CourseStatus.APPROVED, adminComment = comment))
    }

    fun rejectCourse(courseId: String, comment: String = "") {
        val course = getCourse(courseId) ?: return
        updateCourse(course.copy(status = CourseStatus.REJECTED, adminComment = comment))
    }

    // ── Student ───────────────────────────────────────────────────────────────
    fun enrollInCourse(courseId: String) {
        if (_enrollments.value.containsKey(courseId)) return
        val course = getCourse(courseId) ?: return
        if (course.status != CourseStatus.APPROVED) return   // cannot enroll in unapproved
        val progress = course.lessons.associate { it.id to LessonProgress(lessonId = it.id) }
        _enrollments.value = _enrollments.value + (courseId to CourseEnrollment(courseId, progress))
    }

    fun completeLesson(courseId: String, lessonId: String, quizScore: Int? = null) {
        val enrollment = _enrollments.value[courseId] ?: return
        val updated = enrollment.lessonProgress.toMutableMap()
        updated[lessonId] = LessonProgress(lessonId, completed = true, quizScore = quizScore)
        val updatedEnrollment = enrollment.copy(lessonProgress = updated)
        _enrollments.value = _enrollments.value + (courseId to updatedEnrollment)
        checkAndIssueCertificate(courseId, updatedEnrollment)
    }

    private fun checkAndIssueCertificate(courseId: String, enrollment: CourseEnrollment) {
        if (!enrollment.isFinished || enrollment.certificateIssued) return
        val course = getCourse(courseId) ?: return
        val cert = Certificate(
            courseId = courseId,
            courseTitle = course.title,
            studentName = "Студент",
            issuedDate = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
        )
        _certificates.value = _certificates.value + cert
        _enrollments.value = _enrollments.value + (courseId to enrollment.copy(certificateIssued = true))
    }

    fun getEnrollment(courseId: String): CourseEnrollment? = _enrollments.value[courseId]
}
