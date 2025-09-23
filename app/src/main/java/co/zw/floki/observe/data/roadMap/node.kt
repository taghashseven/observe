package co.zw.floki.observe.data.roadMap

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.time.LocalDate

open class Node {
    var children: MutableList<Node> = mutableListOf()
}

@Entity(tableName = "roadmap_nodes")
data class RoadmapNode(
    @PrimaryKey(autoGenerate = true)
    val id: Long,
    val title: String,
    val description: String = "",
    val notes: String = "", // markdown
    val weight: Int = 1,
    val tags: List<String> = emptyList()  ,
    val course: Course? = null ,
    val estimatedTime: Int = 0 , // in minutes
    val dateStated: LocalDate? = null ,
    val dateCompleted: LocalDate? = null ,
) : Node ( )



val mockRoadmapNodeList = listOf(
    RoadmapNode(
        id = 1,
        title = "Introduction to Programming",
        description = "Learn the basics of programming concepts.",
        notes = "Focus on variables, loops, and functions.",
        weight = 1,
        tags = listOf("Programming", "Basics"),
        course = Course(1, "CS101", "Introductory programming course"),
        estimatedTime = 60,
        dateStated = LocalDate.now().minusDays(10),
        dateCompleted = LocalDate.now().minusDays(5)
    ),
    RoadmapNode(
        id = 2,
        title = "Object-Oriented Programming",
        description = "Understand classes, objects, and inheritance.",
        notes = "Implement small OOP projects.",
        weight = 2,
        tags = listOf("OOP", "Intermediate"),
        course = Course(1, "CS101", "Introductory programming course"),
        estimatedTime = 90,
        dateStated = LocalDate.now().minusDays(4),
        dateCompleted = null
    ),
    RoadmapNode(
        id = 3,
        title = "Data Structures",
        description = "Learn arrays, lists, stacks, and queues.",
        notes = "Focus on implementing basic algorithms.",
        weight = 2,
        tags = listOf("Data Structures"),
        course = Course(2, "CS102", "Intermediate programming course"),
        estimatedTime = 120,
        dateStated = null,
        dateCompleted = null
    ),
    RoadmapNode(
        id = 4,
        title = "Algorithms Basics",
        description = "Learn sorting and searching algorithms.",
        notes = "Implement bubble sort, merge sort, and binary search.",
        weight = 3,
        tags = listOf("Algorithms"),
        course = Course(2, "CS102", "Intermediate programming course"),
        estimatedTime = 120,
        dateStated = LocalDate.now().minusDays(2),
        dateCompleted = null
    ),
    RoadmapNode(
        id = 5,
        title = "Version Control with Git",
        description = "Learn git basics and repository management.",
        notes = "Practice creating branches and commits.",
        weight = 1,
        tags = listOf("Git", "Tools"),
        course = Course(3, "Tools101", "Developer tools course"),
        estimatedTime = 45,
        dateStated = LocalDate.now().minusDays(7),
        dateCompleted = LocalDate.now().minusDays(3)
    ),
    RoadmapNode(
        id = 6,
        title = "Introduction to Databases",
        description = "Learn SQL basics and relational database design.",
        notes = "Practice queries and joins.",
        weight = 2,
        tags = listOf("Database", "SQL"),
        course = Course(4, "DB101", "Database fundamentals"),
        estimatedTime = 90,
        dateStated = null,
        dateCompleted = null
    ),
    RoadmapNode(
        id = 7,
        title = "RESTful APIs",
        description = "Learn how to design and consume REST APIs.",
        notes = "Build a simple CRUD API.",
        weight = 3,
        tags = listOf("API", "Backend"),
        course = Course(5, "Backend101", "Backend development"),
        estimatedTime = 120,
        dateStated = LocalDate.now().minusDays(1),
        dateCompleted = null
    ),
    RoadmapNode(
        id = 8,
        title = "Front-end Basics",
        description = "Learn HTML, CSS, and JavaScript basics.",
        notes = "Create simple interactive pages.",
        weight = 2,
        tags = listOf("Frontend", "Web"),
        course = Course(6, "Web101", "Web development course"),
        estimatedTime = 90,
        dateStated = LocalDate.now().minusDays(5),
        dateCompleted = LocalDate.now().minusDays(2)
    ),
    RoadmapNode(
        id = 9,
        title = "Mobile Development Introduction",
        description = "Learn basics of Android development with Kotlin.",
        notes = "Create a simple Android app.",
        weight = 3,
        tags = listOf("Mobile", "Android"),
        course = Course(7, "Mobile101", "Mobile app development"),
        estimatedTime = 120,
        dateStated = null,
        dateCompleted = null
    ),
    RoadmapNode(
        id = 10,
        title = "Testing and Debugging",
        description = "Learn unit testing and debugging techniques.",
        notes = "Write tests for your code.",
        weight = 1,
        tags = listOf("Testing", "Quality"),
        course = Course(8, "QA101", "Quality assurance course"),
        estimatedTime = 60,
        dateStated = LocalDate.now(),
        dateCompleted = null
    )
)


@Dao
interface RoadmapNodeDao {
    @Query("SELECT * FROM roadmap_nodes")
    fun getAll() : Flow<List<RoadmapNode>>

    @Insert
    suspend fun  insert(roadmapNode: RoadmapNode)

    @Delete
    suspend  fun delete(roadmapNode: RoadmapNode)
}

interface RoadmapNodeRepository {
    fun getAll() : Flow<List<RoadmapNode>>
    suspend fun insert(roadmapNode: RoadmapNode) : Result<Unit>
    suspend fun delete(roadmapNode: RoadmapNode) : Result<Unit>
}

val mockRoadmapNodeRepository = object : RoadmapNodeRepository {
    private val roadmapNodeList = mockRoadmapNodeList.toMutableList()

    override fun getAll(): Flow<List<RoadmapNode>> {
        return flow {
            emit(roadmapNodeList)
        }
    }

    override suspend fun insert(roadmapNode: RoadmapNode): Result<Unit> {
        roadmapNodeList.add(roadmapNode)
        return Result.success(Unit)
    }

    override suspend fun delete(roadmapNode: RoadmapNode): Result<Unit> {
        roadmapNodeList.remove(roadmapNode)
        return Result.success(Unit)
    }
}

class RoadmapNodeRepositoryImpl(
    private val dao : RoadmapNodeDao
) : RoadmapNodeRepository{

    override fun getAll(): Flow<List<RoadmapNode>> {
        return dao.getAll()
    }

    override suspend fun insert(roadmapNode: RoadmapNode): Result<Unit> {
        try {
            dao.insert(roadmapNode)
            return Result.success(Unit)
        } catch (e : Exception) {
            return Result.failure(e)
        }
    }

    override suspend fun delete(roadmapNode: RoadmapNode): Result<Unit> {
        try {
            dao.delete(roadmapNode)
            return Result.success(Unit)
        } catch (e : Exception) {
            return Result.failure(e)
        }
    }

}
