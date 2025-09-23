package co.zw.floki.observe

import android.app.Application
import androidx.room.Room
import co.zw.floki.observe.data.habits.AppDatabase
import kotlinx.coroutines.coroutineScope

class App : Application() {

    companion object {
        lateinit var database: AppDatabase
            private set
    }

    override fun onCreate() {



        super.onCreate()

        // Initialize Room database
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration() // Optional: handle version upgrades safely
            .build()

        // if the routine table is empty, insert sample data

    }
}
