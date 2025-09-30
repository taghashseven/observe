package co.zw.floki.observe.data.habits


import androidx.room.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.serialization.Serializable

// --- ENTITY ---
@Entity(tableName = "day_template")
@Serializable
data class DayTemplate(
    @PrimaryKey (autoGenerate = true)
    val id : Long = 0 ,
    val name: String = "",
    val routine: List<Long>  = emptyList()
)

// --- MOCK DATA ---
val mockTemplates = listOf(
    DayTemplate(name = "Upper Body", routine = listOf(1, 2, 3)),
    DayTemplate(name = "Lower Body", routine = listOf(4, 5, 6)),
    DayTemplate(name = "Full Body", routine = listOf(1, 2, 3, 4, 5, 6))
)

// --- DAO ---
@Dao
interface DayTemplateDao {

    @Query("SELECT * FROM day_template")
    fun getAll(): Flow<List<DayTemplate>>

    @Query("SELECT * FROM day_template WHERE name = :name")
    suspend fun get(name: String): DayTemplate?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(template: DayTemplate)

    @Delete
    suspend fun delete(template: DayTemplate)
}

// --- REPOSITORY INTERFACE ---
interface DayTemplateRepository {
    fun getAll(): Flow<List<DayTemplate>>
    suspend fun get(name: String): DayTemplate?
    suspend fun insert(template: DayTemplate): Result<Unit>
    suspend fun delete(template: DayTemplate): Result<Unit>
}

// --- MOCK REPOSITORY ---
val mockDayTemplateRepository = object : DayTemplateRepository {

    val templates = mockTemplates.toMutableList()

    override fun getAll(): Flow<List<DayTemplate>> {
        return flowOf(templates)
    }

    override suspend fun get(name: String): DayTemplate? {
        return templates.find { it.name == name }
    }

    override suspend fun insert(template: DayTemplate): Result<Unit> {
        return try {
            templates.removeAll { it.name == template.name }
            templates.add(template)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun delete(template: DayTemplate): Result<Unit> {
        return try {
            templates.remove(template)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

// --- REPOSITORY IMPLEMENTATION USING DAO ---
class DayTemplateRepositoryImpl(
    private val dao: DayTemplateDao
) : DayTemplateRepository {

    override fun getAll(): Flow<List<DayTemplate>> = dao.getAll()

    override suspend fun get(name: String): DayTemplate? = dao.get(name)

    override suspend fun insert(template: DayTemplate): Result<Unit> {
        return try {
            dao.insert(template)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun delete(template: DayTemplate): Result<Unit> {
        return try {
            dao.delete(template)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
