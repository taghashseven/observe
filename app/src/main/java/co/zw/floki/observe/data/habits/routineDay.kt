package co.zw.floki.observe.data.habits

import android.util.Log
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import co.zw.floki.observe.util.LocalDateSerializer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.serialization.Required
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.LocalDateTime

@Entity(tableName = "routines_day")
@Serializable
data class RoutineDay(
    @PrimaryKey
    @Serializable(with = LocalDateSerializer::class)
    val date : LocalDate = LocalDate.now() ,
    val routine: List<Routine> = emptyList()  ,
    val routineDone : List<String> = emptyList() ,
)


// Multiple days example
val sampleRoutineDays = listOf(
    RoutineDay(
        date = LocalDate.of(2025, 9, 21),
        routine = listOf(
            Routine(
                name = "Reading",
                description = "Read 20 pages of a book",
                weight = 2,
            ),
            Routine(
                name = "Meditation",
                description = "15 minutes of mindfulness",
                weight = 1,
            )
        ),
        routineDone = listOf("Reading")
    )
)

@Dao
interface RoutineDayDao {

    // get all
    @Query("SELECT * FROM routines_day")
    fun getAll() : Flow<List<RoutineDay>>

    //insert
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(routineDay : RoutineDay)


    //delete
    @Delete
    suspend fun delete(routineDay : RoutineDay)

    @Query("SELECT * FROM routines_day WHERE date = :date")
    suspend fun getDay(date : LocalDate) : RoutineDay?

}

interface RoutineDayRepository {

    fun getAll() : Flow<List<RoutineDay>>

    suspend fun insert(routineDay: RoutineDay) : Result<Unit>
    suspend fun delete(routineDay: RoutineDay) : Result<Unit>

    suspend fun getDay(date : LocalDate) : RoutineDay?


}

val mockRoutineDayRepository = object : RoutineDayRepository {

    val flow = MutableStateFlow(sampleRoutineDays)


    override fun getAll(): Flow<List<RoutineDay>> {
      return   flow
    }

    override suspend fun insert(routineDay: RoutineDay): Result<Unit> {
       flow.value = flow.value + routineDay
        return Result.success(Unit)
    }

    override suspend fun delete(routineDay: RoutineDay): Result<Unit> {
        flow.value = flow.value.filter { it.date != routineDay.date }
        return Result.success(Unit)
    }

    override suspend fun getDay(date: LocalDate): RoutineDay? {
        return flow.value.find { it.date == date }
    }


}

class RoutineDayRepositoryImpl(
    private val dao: RoutineDayDao
) : RoutineDayRepository {

    val flow : Flow<RoutineDay> = MutableStateFlow(RoutineDay())


    override fun getAll(): Flow<List<RoutineDay>> = dao.getAll()


    override suspend fun insert(routineDay: RoutineDay) =
        try {
            dao.insert(routineDay)
            Result.success(Unit)
        } catch (e: Exception) {
            Log.d("RoutineDayRepositoryImpl", "error : $e")
            Result.failure(e)
        }

    override suspend fun delete(routineDay: RoutineDay) =
        try {
            dao.delete(routineDay)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }


    override suspend fun getDay(date: LocalDate): RoutineDay? = dao.getDay(date)

}
