package ru.performanceugc.lr3.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.map

private val Context.briefSettings by preferencesDataStore(name = "brief_settings")
private val sortByBudgetKey = booleanPreferencesKey("sort_by_budget")

@Singleton
class BriefPreferences @Inject constructor(@ApplicationContext context: Context) {
    private val dataStore = context.briefSettings
    val sortByBudget = dataStore.data.map { preferences -> preferences[sortByBudgetKey] ?: false }

    suspend fun setSortByBudget(enabled: Boolean) {
        dataStore.edit { preferences -> preferences[sortByBudgetKey] = enabled }
    }
}
