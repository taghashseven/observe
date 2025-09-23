package co.zw.floki.observe.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

/**
 *  the data i will be asked randomly at what error point intime of how am feeling and it will be tracking that
 */

@Entity(tableName = "emotion_state")
data class emotionalState (
    @PrimaryKey
    val time : LocalDateTime ,
    val emotionState : Int , // its from 1 to 10
)


@Dao
interface emotionalStateDao {
    @Query("SELECT * FROM emotion_state")
    fun getAll() : Flow<List<emotionalState>>

    @Insert
    fun insert(emotionalState: emotionalState)

    @Delete
    fun delete(emotionalState: emotionalState)

}

interface emotionalStateRepository {
    fun getAll() : Flow<List<emotionalState>>
    fun insert(emotionalState: emotionalState) : Result<Unit>
    fun delete(emotionalState: emotionalState) : Result<Unit>
}

class emotionalStateRepositoryImpl(
    private val dao : emotionalStateDao
) : emotionalStateRepository {
    override fun getAll(): Flow<List<emotionalState>> {
        return dao.getAll()
    }

    override fun insert(emotionalState: emotionalState): Result<Unit> {
        try {
            dao.insert(emotionalState)
            return Result.success(Unit)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    override fun delete(emotionalState: emotionalState): Result<Unit> {
        try {
            dao.delete(emotionalState)
            return Result.success(Unit)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

}


//
