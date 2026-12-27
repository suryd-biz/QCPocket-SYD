package com.syd.qcpocket.data.repository

import android.content.Context
import com.syd.qcpocket.data.model.RksMasterDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class RksRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    @Volatile
    private var cachedDb: RksMasterDatabase? = null

    suspend fun loadDatabase(): RksMasterDatabase = withContext(Dispatchers.IO) {
        cachedDb?.let { return@withContext it }
        val raw = context.assets.open("rks_sr_ntt_master_db.json")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        val parsed = json.decodeFromString<RksMasterDatabase>(raw)
        cachedDb = parsed
        parsed
    }
}
