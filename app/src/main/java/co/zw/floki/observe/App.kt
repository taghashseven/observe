package co.zw.floki.observe

import android.app.Application
import androidx.room.Room
import co.zw.floki.observe.data.AppDatabase
import co.zw.floki.observe.data.MIGRATION
import co.zw.floki.observe.data.habits.DailyAlarmScheduler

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
            .addMigrations(MIGRATION)
            .build()
        // if the routine table is empty, insert sample data


        // setup alarm system
        DailyAlarmScheduler.scheduleAlarm(this)
    }
}
