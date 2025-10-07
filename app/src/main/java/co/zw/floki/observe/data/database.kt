package co.zw.floki.observe.data


import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.TypeConverter
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import co.zw.floki.observe.data.habits.DayTemplate
import co.zw.floki.observe.data.habits.DayTemplateDao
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
import java.time.LocalTime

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


    @TypeConverter
    fun fromRoutineList(value: List<Routine>?): String {
        return value?.let { json.encodeToString(it) } ?: "[]"
    }

    @TypeConverter
    fun toRoutineList(value: String): List<Routine> {
        return if (value.isBlank()) {
            emptyList()
        } else {
            json.decodeFromString(value)
        }
    }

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
    fun fromLongList(value: List<Long>?): String? = json.encodeToString(value ?: emptyList())

    @TypeConverter
    fun toLongList(value: String?): List<Long> = value?.let { json.decodeFromString(it) } ?: emptyList()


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

    @TypeConverter
    fun fromLocalTime (value : LocalTime?) : String? = value?.toString()

    @TypeConverter
    fun toLocalTime (value : String?) : LocalTime? = value?.let { LocalTime.parse(it) }
}


@Database(
    entities = [
        Thing::class ,
        RoutineDay::class,
        RoadmapNode::class,
        AboutMe::class ,
        DayTemplate::class,
        Course::class,
        Routine::class],
    version = 9 ,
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
    abstract fun dayTemplateDao(): DayTemplateDao

    companion object {
        const val DATABASE_NAME = "observe.db"
    }
}

val MIGRATION = object : Migration(8, 9) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // Add new column with default value
        database.execSQL("ALTER TABLE routines ADD COLUMN duration INTEGER NOT NULL DEFAULT 0")
    }
}
