package co.zw.floki.observe.data.habits


import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.TypeConverter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.time.TimedValue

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
    fun fromRoutineList(value: List<Routine>?): String? = json.encodeToString(value ?: emptyList())

    @TypeConverter
    fun toRoutineList(value: String?): List<Routine> = value?.let { json.decodeFromString(it) } ?: emptyList()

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
}


@Database(
    entities = [RoutineDay::class , Routine::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun routineDayDao(): RoutineDayDao
    abstract fun routineDao(): RoutineDao


    companion object {
        const val DATABASE_NAME = "observe.db"
    }
}

