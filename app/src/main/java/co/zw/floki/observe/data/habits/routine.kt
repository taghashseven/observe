package co.zw.floki.observe.data.habits

import androidx.compose.runtime.mutableStateOf
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import co.zw.floki.observe.util.LocalDateTimeSerializer
import co.zw.floki.observe.util.LocalTImeSerializer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.serialization.Required
import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.time.LocalTime

@Entity(tableName = "routines")
@Serializable
data class Routine (
    @PrimaryKey(autoGenerate = true)
    val id : Long = 0 ,
    val name : String  = "",
    val description : String = "" ,
    val weight : Int = 0  ,
    @Serializable(with = LocalTImeSerializer::class)
    val reminder : LocalTime? = null ,
    val duration : Int = 0 , // in minutes .
)

val sampleRoutines = listOf(
    Routine(
        name = "Brush teeth",
        description = "Brush teeth in the morning",
        weight = 1
    ),
    Routine(
        name = "Breakfast",
        description = "Morning meal to start the day",
        weight = 1
    ),
    Routine(
        name = "Break",
        description = "Short rest during the day",
        weight = 1
    ),
    Routine(
        name = "Lunch",
        description = "Afternoon meal",
        weight = 1
    ),
    Routine(
        name = "Dinner",
        description = "Evening meal",
        weight = 1
    ),
    Routine(
        name = "Wash face",
        description = "Wash face to refresh",
        weight = 1
    ),
    Routine(
        name = "Take a bath",
        description = "Full body wash",
        weight = 1
    ),
    Routine(
        name = "Study",
        description = "Spend time learning or revising",
        weight = 2
    ),
    Routine(
        name = "Exercise",
        description = "Workout or physical activity",
        weight = 2
    )
)


@Dao
interface RoutineDao {

    @Query("SELECT * FROM routines")
    fun getAll() : Flow<List<Routine>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(routine : Routine)

    @Delete
    suspend fun delete(routine : Routine)

}


interface RoutineRepository {

    fun getAll() : Flow<List<Routine>>
    suspend fun insert(routine : Routine) : Result<Unit>
    suspend fun delete(routine : Routine) : Result<Unit>
}

val mockRoutineRepository = object : RoutineRepository {

    val flow = MutableStateFlow(sampleRoutines)

    override fun getAll() = flow

    override suspend fun insert(routine: Routine): Result<Unit> {
        flow.value = flow.value + routine
        return Result.success(Unit)
    }

    override suspend fun delete(routine: Routine): Result<Unit> {
        flow.value = flow.value.filter { it != routine }
        return Result.success(Unit)
    }

}

class RoutineRepositoryImpl (
    private val dao : RoutineDao
) : RoutineRepository {
    override fun getAll(): Flow<List<Routine>> = dao.getAll()

    override suspend fun insert(routine: Routine): Result<Unit> =
        try {
            dao.insert(routine)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }

    override suspend fun delete(routine: Routine) : Result<Unit> =
        try {
            dao.delete(routine)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }

}