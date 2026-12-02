package ru.performanceugc.lr3.data.room

import android.content.SharedPreferences
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import org.json.JSONException
import org.json.JSONObject

internal class BriefDatabaseSeed(private val preferences: SharedPreferences) : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        val initialBriefs = readLegacyBriefs().ifEmpty { demoBriefs() }
        for (brief in initialBriefs) {
            db.execSQL(
                """
                INSERT INTO briefs (id, title, product, goal, budgetRubles, selectedCreatorId, updatedAt)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """.trimIndent(),
                arrayOf<Any?>(
                    brief.id, brief.title, brief.product, brief.goal,
                    brief.budgetRubles, brief.selectedCreatorId, brief.updatedAt,
                ),
            )
        }
    }

    private fun readLegacyBriefs(): List<BriefEntity> {
        val values = preferences.all
        val latestId = values["latestBrief"] as? String
        return values.entries
            .filter { it.key.startsWith("brief:") }
            .mapNotNull { (key, value) ->
                val id = key.removePrefix("brief:")
                val json = (value as? String) ?: return@mapNotNull null
                readLegacyBrief(id, json, if (id == latestId) 1L else 0L)
            }
    }

    private fun readLegacyBrief(id: String, value: String, updatedAt: Long): BriefEntity? {
        if (id.isEmpty()) return null
        return try {
            val json = JSONObject(value)
            val budget = json.getInt("budget")
            if (budget <= 0) return null
            BriefEntity(
                id = id,
                title = json.getString("title"),
                product = json.getString("product"),
                goal = json.getString("goal"),
                budgetRubles = budget,
                selectedCreatorId = json.optString("creator").takeIf { !json.isNull("creator") && it.isNotBlank() },
                updatedAt = updatedAt,
            )
        } catch (_: JSONException) {
            null
        }
    }

    private fun demoBriefs() = listOf(
        BriefEntity(
            id = "demo-skincare",
            title = "Новый ритуал ухода",
            product = "Увлажняющая сыворотка",
            goal = "Показать текстуру, нанесение и результат в коротком обзоре.",
            budgetRubles = 12_000,
            selectedCreatorId = null,
            updatedAt = 4L,
        ),
        BriefEntity(
            id = "demo-breakfast",
            title = "Завтрак за 10 минут",
            product = "Овсяные хлопья",
            goal = "Снять рецепт с четырьмя ингредиентами.",
            budgetRubles = 11_000,
            selectedCreatorId = "alina",
            updatedAt = 3L,
        ),
        BriefEntity(
            id = "demo-desk",
            title = "Компактная студия",
            product = "Настольный микрофон",
            goal = "Сравнить звук до и после подключения.",
            budgetRubles = 16_000,
            selectedCreatorId = null,
            updatedAt = 2L,
        ),
        BriefEntity(
            id = "demo-flat",
            title = "Порядок в прихожей",
            product = "Органайзер для обуви",
            goal = "Показать, как освободить место у входа.",
            budgetRubles = 13_500,
            selectedCreatorId = null,
            updatedAt = 1L,
        ),
    )
}
