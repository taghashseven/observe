package co.zw.floki.observe.data


import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.TypeConverter
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import co.zw.floki.observe.data.habits.Routine
import co.zw.floki.observe.data.habits.RoutineDao
import co.zw.floki.observe.data.habits.RoutineDay
import co.zw.floki.observe.data.habits.RoutineDayDao
import co.zw.floki.observe.data.me.AboutMe
import co.zw.floki.observe.data.me.AboutMeDao
import co.zw.floki.observe.data.product.Thing
import co.zw.floki.observe.data.product.ThingDao
import co.zw.floki.observe.data.roadMap.Course
import co.zw.floki.observe.data.roadMap.CourseDao
import co.zw.floki.observe.data.roadMap.Node
import co.zw.floki.observe.data.roadMap.RoadmapNode
import co.zw.floki.observe.data.roadMap.RoadmapNodeDao
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.time.LocalDateTime

object Converters {

    private val json = Json { ignoreUnknownKeys = true }

    // LocalDateTime
    @TypeConverter
    fun fromLocalDateTime(value: LocalDateTime?): String? = value?.toString()

    @TypeConverter
    fun toLocalDateTime(value: String?): LocalDateTime? = value?.let { LocalDateTime.parse(it) }

    // LocalDate
    @TypeConverter
    fun fromLocalDate(value: LocalDate?): String? = value?.toString()

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? = value?.let { LocalDate.parse(it) }

    // List<Routine>
    @TypeConverter
    fun fromRoutineList(list: List<Routine>?): String? =
        list?.joinToString(separator = ";") { routine ->
            "${routine.name},${routine.description},${routine.weight},${routine.reminder}"
        }

    @TypeConverter
    fun toRoutineList(value: String?): List<Routine> =
        value?.split(";")?.mapNotNull { entry ->
            val parts = entry.split(",")
            if (parts.size < 4) return@mapNotNull null
            Routine(
                name = parts[0],
                description = parts[1],
                weight = parts[2].toInt(),
                reminder = parts[3].takeIf { it.isNotEmpty() }?.let { LocalDateTime.parse(it) }
            )
        } ?: emptyList()

    // List<Boolean>
    @TypeConverter
    fun fromBooleanList(value: List<Boolean>?): String? = json.encodeToString(value ?: emptyList())

    @TypeConverter
    fun toBooleanList(value: String?): List<Boolean> = value?.let { json.decodeFromString(it) } ?: emptyList()


    @TypeConverter
    fun toStringList(value : List<String>) : String {
        return json.encodeToString(value)
    }

    @TypeConverter
    fun fromStringList(value : String) : List<String> {
        return json.decodeFromString(value)
    }

    // for a course


    @TypeConverter
    fun fromCourse(course: Course?): String? = course?.let { json.encodeToString(it) }

    @TypeConverter
    fun toCourse(value: String?): Course? = value?.let { json.decodeFromString(it) }

    // for node
    @TypeConverter
    fun fromNodeList(children: MutableList<Node>?): String =
        json.encodeToString(children ?: mutableListOf())

    @TypeConverter
    fun toNodeList(value: String?): MutableList<Node> =
        value?.let { json.decodeFromString(it) } ?: mutableListOf()
}


@Database(
    entities = [
        Thing::class ,
        RoutineDay::class,
        RoadmapNode::class,
        AboutMe::class ,
        Course::class,
        Routine::class],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun routineDayDao(): RoutineDayDao
    abstract fun routineDao(): RoutineDao
    abstract fun roadmapNodeDao(): RoadmapNodeDao
    abstract fun courseDao(): CourseDao
    abstract fun thingDao(): ThingDao
    abstract fun aboutMeDao(): AboutMeDao


    companion object {
        const val DATABASE_NAME = "observe.db"
    }
}


val MIGRATION = object : Migration(3, 4) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // Drop the specific table
        database.execSQL("DROP TABLE IF EXISTS about_me")

        // Recreate the table with the new schema
        database.execSQL("""
            CREATE TABLE IF NOT EXISTS about_me (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                about TEXT NOT NULL,
                tags TEXT NOT NULL
            )
        """.trimIndent())
    }
}
