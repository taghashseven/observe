package co.zw.floki.observe.data.product

import android.media.Image
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.internal.OpDescriptor

@Entity(tableName = "things")
data class Thing (
    @PrimaryKey(autoGenerate = true)
    val id : Long = 0 ,
    val name : String  = "",
    val value : Float  =0f,
    val description : String  = "",
    val images : List<String> = emptyList()
)

val mockThings = listOf(
    Thing(
        id = 1,
        name = "Coffee Mug",
        value = 15.99f,
        description = "A ceramic mug for morning coffee",
        images = listOf("mug_image_1.jpg", "mug_image_2.jpg")
    ),
    Thing(
        id = 2,
        name = "Desk Lamp",
        value = 45.50f,
        description = "LED desk lamp with adjustable brightness",
        images = listOf("lamp_image_1.jpg")
    ),
    Thing(
        id = 3,
        name = "Notebook",
        value = 8.75f,
        description = "Leather-bound notebook for ideas and sketches",
        images = listOf("notebook_image_1.jpg", "notebook_image_2.jpg", "notebook_image_3.jpg")
    ),
    Thing(
        id = 4,
        name = "Plant",
        value = 22.00f,
        description = "Indoor succulent plant for desk decoration",
        images = listOf("plant_image_1.jpg")
    ),
    Thing(
        id = 5,
        name = "Water Bottle",
        value = 25.99f,
        description = "Stainless steel insulated water bottle",
        images = listOf("bottle_image_1.jpg", "bottle_image_2.jpg")
    ),
    Thing(
        id = 6,
        name = "Headphones",
        value = 129.99f,
        description = "Wireless noise-cancelling headphones",
        images = listOf("headphones_image_1.jpg")
    ),
    Thing(
        id = 7,
        name = "Book",
        value = 12.50f,
        description = "Favorite novel for leisure reading",
        images = listOf("book_image_1.jpg")
    ),
    Thing(
        id = 8,
        name = "Watch",
        value = 89.99f,
        description = "Analog wristwatch with leather strap",
        images = listOf("watch_image_1.jpg", "watch_image_2.jpg")
    ),
    Thing(
        id = 9,
        name = "Keyboard",
        value = 75.00f,
        description = "Mechanical keyboard for comfortable typing",
        images = listOf("keyboard_image_1.jpg")
    ),
    Thing(
        id = 10,
        name = "Backpack",
        value = 65.25f,
        description = "Durable backpack for daily commute",
        images = listOf("backpack_image_1.jpg", "backpack_image_2.jpg", "backpack_image_3.jpg")
    )
)

@Dao
interface ThingDao {

    @Query("SELECT * FROM things")
    fun getAll() : Flow<List<Thing>>

    @Query("SELECT * FROM things WHERE id = :id")
    suspend fun get(id : Long) : Thing?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(thing : Thing)

    @Delete
    suspend fun delete(thing : Thing)

}

interface ThingRepository {
    fun getAll() : Flow<List<Thing>>
    suspend fun get(id : Long) : Thing?
    suspend fun insert(thing : Thing) : Result<Long>
    suspend fun delete(thing : Thing) : Result<Unit>
}

val mockThingsRepository = object : ThingRepository {

    val things = mockThings.toMutableList()

    override fun getAll(): Flow<List<Thing>> {
        return flowOf(things)
    }

    override suspend fun get(id: Long): Thing? {
        return things.find { it.id == id }
    }

    override suspend fun insert(thing: Thing): Result<Long> {
        try {
            things.add(thing)
            return Result.success(thing.id)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    override suspend fun delete(thing: Thing): Result<Unit> {
        try {
            things.remove(thing)
            return Result.success(Unit)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

}

class ThingRepositoryImpl(
    private val dao : ThingDao
) : ThingRepository{

    override fun getAll(): Flow<List<Thing>> {
        return dao.getAll()
    }

    override suspend fun get(id: Long): Thing? {
        return dao.get(id)
    }

    override suspend fun insert(thing: Thing): Result<Long> {
        return try {
            dao.insert(thing)
            Result.success(thing.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun delete(thing: Thing): Result<Unit> {
        return try {
            dao.delete(thing)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}

