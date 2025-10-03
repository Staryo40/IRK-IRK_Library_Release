package irk.staryo.irkl_repository.utils

import android.content.Context
import irk.staryo.irkl_repository.models.mata_kuliah.MataKuliahIRK
import kotlinx.serialization.json.Json
import java.io.File
import irk.staryo.irkl_repository.R

object MataKuliahHandler {
    val defaultPath = R.raw.matkul

    fun loadFromRawResource(context: Context, rawResId: Int = defaultPath): List<MataKuliahIRK> {
        val inputStream = context.resources.openRawResource(rawResId)
        val jsonString = inputStream.bufferedReader().use { it.readText() }
        val json = Json { ignoreUnknownKeys = true }
        return json.decodeFromString(jsonString)
    }

    fun loadFromJson(path: String): List<MataKuliahIRK> {
        val jsonString = File(path).readText(Charsets.UTF_8)
        val json = Json { ignoreUnknownKeys = true }
        return json.decodeFromString(jsonString)
    }
}