package co.zw.floki.observe.util

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import java.time.LocalTime


val Context.dataStore by preferencesDataStore(name = "settings")

val ALARM_KEY = stringPreferencesKey("alarm")


suspend fun saveAlarmTime(context: Context, time: LocalTime) {
    context.dataStore.edit { prefs ->
        prefs[ALARM_KEY] = time.toString() // saves like "07:30"
    }
}

fun getAlarmTime(context: Context): Flow<LocalTime?> {
    return context.dataStore.data.map { prefs ->
        prefs[ALARM_KEY]?.let { LocalTime.parse(it) }
    }
}

fun getAlarmTimeBlocking(context: Context): LocalTime? {
    return runBlocking {
        val prefs = context.dataStore.data.first()
        prefs[ALARM_KEY]?.let { LocalTime.parse(it) }
    }
}
