package com.dongian.app

import com.dongian.app.domain.model.MentalModel
import com.dongian.app.domain.model.PhilosophyItem
import com.dongian.app.domain.model.SimplificationDrill
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ContentAssetsIntegrityTest {

    private val json = Json { ignoreUnknownKeys = false }

    private fun assetFile(name: String): File {
        val candidates = listOf(
            File("src/main/assets/$name"),
            File("app/src/main/assets/$name")
        )
        return candidates.firstOrNull { it.exists() }
            ?: error("Could not locate asset file $name from ${File(".").absolutePath}")
    }

    @Test
    fun mentalModelsJsonIsValidAndComplete() {
        val models = json.decodeFromString<List<MentalModel>>(assetFile("mental_models.json").readText())
        assertEquals(10, models.size)
        assertEquals(models.size, models.map { it.id }.distinct().size)
        models.forEach { m ->
            assertTrue("Empty title for ${m.id}", m.title.isNotBlank())
            assertTrue("Empty shortDesc for ${m.id}", m.shortDesc.isNotBlank())
            assertTrue("Empty example for ${m.id}", m.everydayExample.isNotBlank())
            assertTrue("Empty quickQuestion for ${m.id}", m.quickQuestion.isNotBlank())
        }
    }

    @Test
    fun drillsJsonIsValidAndReferencesExistingMentalModels() {
        val models = json.decodeFromString<List<MentalModel>>(assetFile("mental_models.json").readText())
        val validModelIds = models.map { it.id }.toSet()

        val drills = json.decodeFromString<List<SimplificationDrill>>(assetFile("drills.json").readText())
        assertTrue("Expected at least 30 drills", drills.size >= 30)
        assertEquals(drills.size, drills.map { it.id }.distinct().size)

        drills.forEach { d ->
            assertTrue("Empty title for ${d.id}", d.title.isNotBlank())
            assertTrue("Empty scenario for ${d.id}", d.messyScenario.isNotBlank())
            assertTrue("Invalid mentalModelId ${d.mentalModelId} in ${d.id}", d.mentalModelId in validModelIds)
            assertTrue("Drill ${d.id} needs at least 3 statements", d.statements.size >= 3)
            assertTrue("Drill ${d.id} must have at least 1 fact", d.statements.any { it.isFact })
            assertTrue("Drill ${d.id} must have at least 1 non-fact", d.statements.any { !it.isFact })
            assertTrue("Empty essence for ${d.id}", d.simpleEssence.isNotBlank())
            assertTrue("Empty takeaway for ${d.id}", d.oneLineTakeaway.isNotBlank())
        }
    }

    @Test
    fun philosophiesJsonIsValidAndComplete() {
        val items = json.decodeFromString<List<PhilosophyItem>>(assetFile("philosophies.json").readText())
        assertTrue("Expected at least 30 stories", items.size >= 30)
        assertEquals(items.size, items.map { it.id }.distinct().size)

        items.forEach { p ->
            assertTrue("Empty title for ${p.id}", p.title.isNotBlank())
            assertTrue("Empty tag for ${p.id}", p.tag.isNotBlank())
            assertTrue("Empty story for ${p.id}", p.story.isNotBlank())
            assertTrue("Empty takeaway for ${p.id}", p.takeaway.isNotBlank())
            assertTrue("Empty tryToday for ${p.id}", p.tryToday.isNotBlank())
        }
    }
}
