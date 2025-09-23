package co.zw.floki.observe.data.recipe

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow


@Entity(tableName = "recipes")
data class Recipe(
    @PrimaryKey
    val name : String ,
    val ingredients : List<String> ,
    val steps : String ,  // markdown
    val nutrients : List<Nutrient>
)

class Nutrient {

}

@Dao
interface RecipeDao {

    @Query("SELECT * FROM recipes")
    fun getAll() : Flow<List<Recipe>>

    @Insert
    suspend  fun insert(recipe : Recipe)

    @Delete
    suspend fun delete(name : String)
}
