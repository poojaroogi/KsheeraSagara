package com.ksheerasagara.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class BackupManager(private val context: Context) {
    fun export(payload: BackupPayload): File {
        val dir = File(context.getExternalFilesDir(null), "backups").apply { mkdirs() }
        val file = File(dir, "ksheera-backup-${payload.exportedAt}.json")
        file.writeText(payload.toJson().toString(2))
        return file
    }

    fun latestBackup(): BackupPayload? {
        val dir = File(context.getExternalFilesDir(null), "backups")
        val file = dir.listFiles()?.filter { it.extension == "json" }?.maxByOrNull { it.lastModified() } ?: return null
        return JSONObject(file.readText()).toBackupPayload()
    }
}

private fun BackupPayload.toJson(): JSONObject = JSONObject()
    .put("settings", settings.toJson())
    .put("cows", JSONArray(cows.map { it.toJson() }))
    .put("incomes", JSONArray(incomes.map { it.toJson() }))
    .put("expenses", JSONArray(expenses.map { it.toJson() }))
    .put("reminders", JSONArray(reminders.map { it.toJson() }))
    .put("exportedAt", exportedAt)

private fun FarmSettingsEntity.toJson(): JSONObject = JSONObject()
    .put("id", id).put("farmName", farmName).put("location", location)
    .put("defaultPricePerLiter", defaultPricePerLiter).put("setupComplete", setupComplete)
    .put("darkTheme", darkTheme).put("languageCode", languageCode)

private fun CowEntity.toJson(): JSONObject = JSONObject()
    .put("id", id).put("name", name).put("breed", breed).put("ageYears", ageYears)
    .put("type", type.name).put("purchasePrice", purchasePrice).put("purchaseDate", purchaseDate)
    .put("isActive", isActive).put("createdAt", createdAt)

private fun IncomeEntity.toJson(): JSONObject = JSONObject()
    .put("id", id).put("cowId", cowId).put("date", date)
    .put("morningQuantity", morningQuantity).put("eveningQuantity", eveningQuantity)
    .put("fatPercentage", fatPercentage).put("pricePerLiter", pricePerLiter).put("createdAt", createdAt)

private fun ExpenseEntity.toJson(): JSONObject = JSONObject()
    .put("id", id).put("cowId", cowId).put("date", date).put("category", category.name)
    .put("description", description).put("amount", amount).put("createdAt", createdAt)

private fun ReminderEntity.toJson(): JSONObject = JSONObject()
    .put("id", id).put("title", title).put("hour", hour).put("minute", minute).put("enabled", enabled)

private fun JSONObject.toBackupPayload(): BackupPayload = BackupPayload(
    settings = getJSONObject("settings").toSettings(),
    cows = getJSONArray("cows").mapObjects { it.toCow() },
    incomes = getJSONArray("incomes").mapObjects { it.toIncome() },
    expenses = getJSONArray("expenses").mapObjects { it.toExpense() },
    reminders = getJSONArray("reminders").mapObjects { it.toReminder() },
    exportedAt = optLong("exportedAt", System.currentTimeMillis())
)

private fun JSONObject.toSettings() = FarmSettingsEntity(
    id = optInt("id", 1),
    farmName = optString("farmName"),
    location = optString("location"),
    defaultPricePerLiter = optDouble("defaultPricePerLiter", 50.0),
    setupComplete = optBoolean("setupComplete"),
    darkTheme = optBoolean("darkTheme"),
    languageCode = optString("languageCode", "en")
)

private fun JSONObject.toCow() = CowEntity(
    id = optLong("id"),
    name = optString("name"),
    breed = optString("breed"),
    ageYears = optInt("ageYears"),
    type = CattleType.valueOf(optString("type", CattleType.COW.name)),
    purchasePrice = optDouble("purchasePrice"),
    purchaseDate = optLong("purchaseDate"),
    isActive = optBoolean("isActive", true),
    createdAt = optLong("createdAt", System.currentTimeMillis())
)

private fun JSONObject.toIncome() = IncomeEntity(
    id = optLong("id"),
    cowId = optLong("cowId"),
    date = optLong("date"),
    morningQuantity = optDouble("morningQuantity"),
    eveningQuantity = optDouble("eveningQuantity"),
    fatPercentage = optDouble("fatPercentage"),
    pricePerLiter = optDouble("pricePerLiter"),
    createdAt = optLong("createdAt", System.currentTimeMillis())
)

private fun JSONObject.toExpense() = ExpenseEntity(
    id = optLong("id"),
    cowId = if (isNull("cowId")) null else optLong("cowId"),
    date = optLong("date"),
    category = ExpenseCategory.valueOf(optString("category", ExpenseCategory.OTHER.name)),
    description = optString("description"),
    amount = optDouble("amount"),
    createdAt = optLong("createdAt", System.currentTimeMillis())
)

private fun JSONObject.toReminder() = ReminderEntity(
    id = optLong("id"),
    title = optString("title"),
    hour = optInt("hour"),
    minute = optInt("minute"),
    enabled = optBoolean("enabled", true)
)

private inline fun <T> JSONArray.mapObjects(transform: (JSONObject) -> T): List<T> =
    (0 until length()).map { transform(getJSONObject(it)) }
