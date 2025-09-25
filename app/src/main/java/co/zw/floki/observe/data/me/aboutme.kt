package co.zw.floki.observe.data.me

import androidx.compose.runtime.mutableStateOf
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf


@Entity(tableName = "about_me")
data class AboutMe(
    @PrimaryKey(autoGenerate = true)
    val id : Long  = 0 ,
    val about : String  ="" ,
    val tags : List<String> = emptyList()
)
val mockAboutMe = listOf(
    AboutMe(
        about = "Do not take anything at face value, most of us are lied to."
    ),
    AboutMe(
        about = "When I'm doing something boring but I have to do it, I realized that I can watch a movie while doing it."
    ),
    AboutMe(
        about = "I learn best by breaking things apart and putting them back together."
    ),
    AboutMe(
        about = "Sometimes silence says more than a thousand words."
    ),
    AboutMe(
        about = "Discomfort is often a signal that growth is happening."
    ),
    AboutMe(
        about = "I like to document my thoughts so I can track how I change over time."
    ),
    AboutMe(
        about = "Most problems are just puzzles waiting for the right perspective."
    ),
    AboutMe(
        about = "I value curiosity more than having all the answers."
    ),
    AboutMe(
        about = "Habits define who we become more than one-time actions."
    ),
    AboutMe(
        about = "The future feels less scary when I focus on building something small each day."
    )
)

@Dao
interface AboutMeDao {

    @Query("SELECT * FROM about_me")
    suspend fun get() : AboutMe?

    @Query("SELECT * FROM about_me")
    fun getAll(): Flow<List<AboutMe>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(aboutMe : AboutMe)

    @Delete
    suspend fun delete(aboutMe : AboutMe)

}

interface AboutMeRepository {
    suspend fun get() : AboutMe?
    suspend fun insert(aboutMe : AboutMe)
    suspend fun delete(aboutMe : AboutMe)
    fun getAll() : Flow<List<AboutMe>>
}

val mockAboutMeRepository  =  object : AboutMeRepository {
    private val aboutMe = mockAboutMe.toMutableList()

    override suspend fun get(): AboutMe? {
        return aboutMe.firstOrNull()
    }

    override suspend fun insert(aboutMe: AboutMe) {
        this.aboutMe.add(aboutMe)
    }

    override suspend fun delete(aboutMe: AboutMe) {
        this.aboutMe.remove(aboutMe)
    }

    override fun getAll(): Flow<List<AboutMe>> {
        return flowOf(aboutMe)
    }
}

class AboutMeRepositoryImpl(
    private val dao : AboutMeDao
) : AboutMeRepository {

    override suspend fun get() : AboutMe? {
        return dao.get()
    }

    override suspend fun insert(aboutMe : AboutMe) {
        dao.insert(aboutMe)
    }

    override suspend fun delete(aboutMe : AboutMe) {
        dao.delete(aboutMe)
    }

    override fun getAll() : Flow<List<AboutMe>> {
        return dao.getAll()
    }

}

