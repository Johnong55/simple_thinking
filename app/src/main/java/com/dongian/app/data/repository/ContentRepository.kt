package com.dongian.app.data.repository

import android.content.Context
import com.dongian.app.domain.DailyContentSelector
import com.dongian.app.domain.model.MentalModel
import com.dongian.app.domain.model.PhilosophyItem
import com.dongian.app.domain.model.SimplificationDrill
import kotlinx.serialization.json.Json
import java.time.LocalDate

interface ContentRepository {
    fun getMentalModels(): List<MentalModel>
    fun getDrills(): List<SimplificationDrill>
    fun getPhilosophies(): List<PhilosophyItem>
    fun getMentalModelById(id: String): MentalModel?
    fun getDrillForDate(date: LocalDate, offset: Int = 0): SimplificationDrill?
    fun getPhilosophyForDate(date: LocalDate, offset: Int = 0): PhilosophyItem?
}

class AssetContentRepository(
    private val context: Context,
    private val json: Json = Json { ignoreUnknownKeys = true }
) : ContentRepository {

    private val mentalModelsCache: List<MentalModel> by lazy {
        val raw = context.assets.open("mental_models.json").bufferedReader().use { it.readText() }
        json.decodeFromString(raw)
    }

    private val drillsCache: List<SimplificationDrill> by lazy {
        val raw = context.assets.open("drills.json").bufferedReader().use { it.readText() }
        json.decodeFromString(raw)
    }

    private val philosophiesCache: List<PhilosophyItem> by lazy {
        val raw = context.assets.open("philosophies.json").bufferedReader().use { it.readText() }
        json.decodeFromString(raw)
    }

    override fun getMentalModels(): List<MentalModel> = mentalModelsCache

    override fun getDrills(): List<SimplificationDrill> = drillsCache

    override fun getPhilosophies(): List<PhilosophyItem> = philosophiesCache

    override fun getMentalModelById(id: String): MentalModel? =
        mentalModelsCache.firstOrNull { it.id == id }

    override fun getDrillForDate(date: LocalDate, offset: Int): SimplificationDrill? {
        val list = drillsCache
        val idx = DailyContentSelector.indexForDate(date, list.size, offset)
        return list.getOrNull(idx)
    }

    override fun getPhilosophyForDate(date: LocalDate, offset: Int): PhilosophyItem? {
        val list = philosophiesCache
        val idx = DailyContentSelector.indexForDate(date, list.size, offset)
        return list.getOrNull(idx)
    }
}
