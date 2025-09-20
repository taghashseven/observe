package co.zw.floki.observe.data.habits

import androidx.compose.runtime.mutableStateOf
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDateTime

@Entity(tableName = "routines")
data class Routine (
    @PrimaryKey
    val name : String  = "",
    val description : String = "" ,
    val weight : Int = 0  ,
    val reminder : LocalDateTime? = null ,
)

val sampleRoutines = listOf(
    Routine(
        name = "Morning Workout",
        description = "30 minutes of cardio and strength training",
        weight = 5,
        reminder = LocalDateTime.now().withHour(6).withMinute(30)
    ),
    Routine(
        name = "Study Session",
        description = "2 hours of focused study on Android development",
        weight = 4,
        reminder = LocalDateTime.now().withHour(9).withMinute(0)
    ),
    Routine(
        name = "Lunch Break",
        description = "Healthy meal and relaxation",
        weight = 2,
        reminder = LocalDateTime.now().withHour(13).withMinute(0)
    ),
    Routine(
        name = "Evening Walk",
        description = "1 hour walk in the park",
        weight = 3,
        reminder = LocalDateTime.now().withHour(18).withMinute(30)
    ),
    Routine(
        name = "Reading",
        description = "Read 20 pages of a book",
        weight = 1,
        reminder = LocalDateTime.now().withHour(21).withMinute(0)
    )
)

@Dao
interface RoutineDao {

    @Query("SELECT * FROM routines")
    fun getAll() : Flow<List<Routine>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(routine : Routine)

    @Query("DELETE FROM routines WHERE name = :name")
    suspend fun delete(name : String)

}


interface RoutineRepository {

    fun getAll() : Flow<List<Routine>>

    suspend fun insert(routine : Routine) : Result<Unit>

    suspend fun delete(name : String) : Result<Unit>
}

val mockRoutineRepository = object : RoutineRepository {

    val flow = MutableStateFlow(sampleRoutines)

    override fun getAll() = flow

    override suspend fun insert(routine: Routine): Result<Unit> {
        flow.value = flow.value + routine
        return Result.success(Unit)
    }

    override suspend fun delete(name: String): Result<Unit> {
        flow.value = flow.value.filter { it.name != name }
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


    override suspend fun delete(name: String) : Result<Unit> =
        try {
            dao.delete(name)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }

}