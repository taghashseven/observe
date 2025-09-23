package co.zw.floki.observe.data.roadMap

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
@Entity(tableName = "courses")
data class Course(
    @PrimaryKey(autoGenerate = true)
    val id: Long,
    val title: String,
    val description: String = "",
    val notes: String = "", // markdown
)


val courseListMock = listOf(
    Course(
        id = 1,
        title = "Introduction to Programming",
        description = "Learn the fundamentals of programming using Kotlin. Topics include variables, loops, conditionals, and functions.",
        notes = "Focus on small exercises to practice each concept. Recommended duration: 1 week."
    ),
    Course(
        id = 2,
        title = "Object-Oriented Programming",
        description = "Understand classes, objects, inheritance, and polymorphism in Kotlin. Build small projects to apply OOP principles.",
        notes = "Practice designing classes and relationships between objects. Recommended duration: 2 weeks."
    ),
    Course(
        id = 3,
        title = "Data Structures and Algorithms",
        description = "Learn about arrays, lists, stacks, queues, trees, and basic sorting/searching algorithms. Understand how to choose the right data structure.",
        notes = "Implement data structures in Kotlin and solve algorithmic problems. Recommended duration: 3 weeks."
    )
)


val introProgrammingNodes = listOf(
    RoadmapNode(
        id = 1,
        title = "Welcome and Setup",
        description = "Install Kotlin, Android Studio, and setup your first project.",
        notes = "Ensure your environment is ready for coding exercises.",
        weight = 1,
        tags = listOf("Setup", "Kotlin"),
        course = courseListMock[0],
        estimatedTime = 30,
        dateStated = LocalDate.now().minusDays(14),
        dateCompleted = LocalDate.now().minusDays(13)
    ),
    RoadmapNode(
        id = 2,
        title = "Variables and Data Types",
        description = "Learn about variables, constants, and basic data types in Kotlin.",
        notes = "Practice declaring variables and using different types.",
        weight = 1,
        tags = listOf("Kotlin", "Basics"),
        course = courseListMock[0],
        estimatedTime = 45,
        dateStated = LocalDate.now().minusDays(13),
        dateCompleted = LocalDate.now().minusDays(12)
    ),
    RoadmapNode(
        id = 3,
        title = "Operators and Expressions",
        description = "Understand arithmetic, logical, and comparison operators.",
        notes = "Try combining operators in small programs.",
        weight = 1,
        tags = listOf("Kotlin", "Expressions"),
        course = courseListMock[0],
        estimatedTime = 30,
        dateStated = LocalDate.now().minusDays(12),
        dateCompleted = LocalDate.now().minusDays(11)
    ),
    RoadmapNode(
        id = 4,
        title = "Conditional Statements",
        description = "Learn `if`, `else if`, `else`, and `when` statements.",
        notes = "Practice branching logic using small exercises.",
        weight = 1,
        tags = listOf("Control Flow"),
        course = courseListMock[0],
        estimatedTime = 45,
        dateStated = LocalDate.now().minusDays(11),
        dateCompleted = LocalDate.now().minusDays(10)
    ),
    RoadmapNode(
        id = 5,
        title = "Loops",
        description = "Understand `for` and `while` loops, and when to use them.",
        notes = "Write programs that iterate over ranges and collections.",
        weight = 2,
        tags = listOf("Control Flow", "Loops"),
        course = courseListMock[0],
        estimatedTime = 60,
        dateStated = LocalDate.now().minusDays(10),
        dateCompleted = LocalDate.now().minusDays(9)
    ),
    RoadmapNode(
        id = 6,
        title = "Functions",
        description = "Learn how to define and call functions in Kotlin.",
        notes = "Focus on parameters, return types, and scope.",
        weight = 2,
        tags = listOf("Functions"),
        course = courseListMock[0],
        estimatedTime = 60,
        dateStated = LocalDate.now().minusDays(9),
        dateCompleted = LocalDate.now().minusDays(8)
    ),
    RoadmapNode(
        id = 7,
        title = "Collections: Lists and Arrays",
        description = "Learn about lists, arrays, and their operations.",
        notes = "Practice iterating and manipulating collections.",
        weight = 2,
        tags = listOf("Collections"),
        course = courseListMock[0],
        estimatedTime = 75,
        dateStated = LocalDate.now().minusDays(8),
        dateCompleted = LocalDate.now().minusDays(7)
    ),
    RoadmapNode(
        id = 8,
        title = "Mutable vs Immutable Collections",
        description = "Understand the difference between mutable and immutable types.",
        notes = "Practice modifying mutable collections safely.",
        weight = 2,
        tags = listOf("Collections", "Advanced"),
        course = courseListMock[0],
        estimatedTime = 60,
        dateStated = LocalDate.now().minusDays(7),
        dateCompleted = LocalDate.now().minusDays(6)
    ),
    RoadmapNode(
        id = 9,
        title = "Introduction to Classes",
        description = "Learn the basics of object-oriented programming: classes and objects.",
        notes = "Create simple classes with properties and methods.",
        weight = 3,
        tags = listOf("OOP"),
        course = courseListMock[0],
        estimatedTime = 90,
        dateStated = LocalDate.now().minusDays(6),
        dateCompleted = LocalDate.now().minusDays(5)
    ),
    RoadmapNode(
        id = 10,
        title = "Constructors and Initialization",
        description = "Understand primary and secondary constructors in Kotlin.",
        notes = "Practice initializing objects correctly.",
        weight = 3,
        tags = listOf("OOP", "Constructors"),
        course = courseListMock[0],
        estimatedTime = 60,
        dateStated = LocalDate.now().minusDays(5),
        dateCompleted = LocalDate.now().minusDays(4)
    ),
    RoadmapNode(
        id = 11,
        title = "Properties and Methods",
        description = "Learn about properties, visibility modifiers, and methods.",
        notes = "Practice defining proper getters and setters.",
        weight = 3,
        tags = listOf("OOP", "Properties"),
        course = courseListMock[0],
        estimatedTime = 75,
        dateStated = LocalDate.now().minusDays(4),
        dateCompleted = null
    ),
    RoadmapNode(
        id = 12,
        title = "Encapsulation",
        description = "Understand encapsulation and why it’s important.",
        notes = "Practice restricting access using visibility modifiers.",
        weight = 2,
        tags = listOf("OOP", "Encapsulation"),
        course = courseListMock[0],
        estimatedTime = 60,
        dateStated = LocalDate.now().minusDays(3),
        dateCompleted = null
    ),
    RoadmapNode(
        id = 13,
        title = "Inheritance Basics",
        description = "Learn how to extend classes and override methods.",
        notes = "Practice creating subclass hierarchies.",
        weight = 3,
        tags = listOf("OOP", "Inheritance"),
        course = courseListMock[0],
        estimatedTime = 90,
        dateStated = LocalDate.now().minusDays(2),
        dateCompleted = null
    ),
    RoadmapNode(
        id = 14,
        title = "Interfaces and Abstract Classes",
        description = "Understand how to use interfaces and abstract classes.",
        notes = "Implement small examples using interfaces.",
        weight = 3,
        tags = listOf("OOP", "Interfaces"),
        course = courseListMock[0],
        estimatedTime = 75,
        dateStated = LocalDate.now().minusDays(1),
        dateCompleted = null
    ),
    RoadmapNode(
        id = 15,
        title = "Final Project: Simple Calculator",
        description = "Apply everything learned to build a small calculator app in Kotlin.",
        notes = "Combine variables, functions, loops, and classes in a single project.",
        weight = 4,
        tags = listOf("Project", "Kotlin"),
        course = courseListMock[0],
        estimatedTime = 120,
        dateStated = LocalDate.now(),
        dateCompleted = null
    )
)



@Dao
interface CourseDao {
    @Query("SELECT * FROM courses")
    fun getAll() : Flow<List<Course>>

    @Insert
    suspend fun  insert(course: Course)

    @Delete
    suspend  fun delete(course: Course)
}

interface CourseRepository {
    fun getAll() : Flow<List<Course>>
    suspend fun insert(course: Course) : Result<Unit>
    suspend fun delete(course: Course) : Result<Unit>
}

val mockCourseRepository = object : CourseRepository {
    private val courses = courseListMock.toMutableList()

    override fun getAll(): Flow<List<Course>> {
        return flowOf(courses)
    }

    override suspend fun insert(course: Course): Result<Unit> {
        courses.add(course)
        return Result.success(Unit)
    }

    override suspend fun delete(course: Course): Result<Unit> {
        courses.remove(course)
        return Result.success(Unit)
    }
}

class CourseRepositoryImpl(
    private val dao : CourseDao
) : CourseRepository{

    override fun getAll(): Flow<List<Course>> {
        return dao.getAll()
    }

    override suspend fun insert(course: Course): Result<Unit> {
        try {
            dao.insert(course)
            return Result.success(Unit)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    override suspend fun delete(course: Course): Result<Unit> {
        try {
            dao.delete(course)
            return Result.success(Unit)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }
}