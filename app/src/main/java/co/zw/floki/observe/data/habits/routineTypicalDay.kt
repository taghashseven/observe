package co.zw.floki.observe.data.habits

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "routine_typical_day")
data class RoutineTypicalDay(
    @PrimaryKey
    val name : String ,
    val description : String ,
    // points to the routine name ,
    // how then do i make sure that its points to something tha is in the routine table
    val routines : List<String>    // points to the routine name ,
)


@Dao
interface RoutineTypicalDayDao {
    @Query("Select * from routine_typical_day")
    fun getAll() : Flow<List<RoutineTypicalDay>>

    @Insert
    fun insert(routineTypicalDay: RoutineTypicalDay)

    @Query("Delete from routine_typical_day where name = :name")
    fun delete(name : String)

}

interface RoutineTypicalDayRepository {
    fun getAll() : Flow<List<RoutineTypicalDay>>
    fun insert(routineTypicalDay: RoutineTypicalDay) : Result<Unit>
    fun delete(name : String) : Result<Unit>
}


class RoutineTypicalDayRepositoryImpl(
    private val dao : RoutineTypicalDayDao
) : RoutineTypicalDayRepository {

    override fun getAll(): Flow<List<RoutineTypicalDay>> {
        return dao.getAll()
    }

    override fun insert(routineTypicalDay: RoutineTypicalDay) : Result<Unit> {
        try {
            dao.insert(routineTypicalDay)
            return Result.success(Unit)
        } catch (e : Exception) {
            return Result.failure(e)
        }
    }

    override fun delete(name: String) : Result<Unit> {
        try {
            dao.delete(name)
            return Result.success(Unit)
        } catch (e : Exception) {
            return Result.failure(e)
        }
    }

}