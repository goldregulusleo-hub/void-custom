package world.gregs.voidps.engine.data.definition

import io.mockk.every
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import world.gregs.voidps.engine.data.config.ItemOnItemDefinition
import world.gregs.voidps.engine.data.snapshot.SnapshotFormat
import world.gregs.voidps.engine.entity.character.player.skill.Skill
import world.gregs.voidps.engine.entity.character.player.skill.exp.XpOrigin
import world.gregs.voidps.engine.entity.item.Item
import java.nio.file.Path
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

internal class RecipeXpOriginTest {
    @TempDir
    lateinit var directory: Path

    @BeforeEach
    fun setup() {
        mockkObject(ItemDefinitions)
        every { ItemDefinitions.contains(any<String>()) } returns true
    }

    @AfterEach
    fun cleanup() {
        unmockkObject(ItemDefinitions)
    }

    @Test
    fun `Explicit recipe origin does not leak into the following recipe`() {
        val file = directory.resolve("recipes.toml").toFile()
        file.writeText(
            """
            [classified]
            skill = "herblore"
            xp = 25.0
            xp_origin = "training"
            remove = ["first", "second"]
            add = ["output"]

            [unclassified]
            skill = "cooking"
            xp = 5.0
            remove = ["third", "fourth"]
            add = ["other"]
            """.trimIndent(),
        )
        val definitions = ItemOnItemDefinitions().load(listOf(file.path))

        assertEquals(XpOrigin.TRAINING, definitions.get(Item("first"), Item("second")).single().xpOrigin)
        assertEquals(XpOrigin.UNKNOWN, definitions.get(Item("third"), Item("fourth")).single().xpOrigin)
    }

    @Test
    fun `Every recipe origin survives the definition snapshot codec`() {
        val definitions = XpOrigin.entries.associate { origin ->
            origin.name to listOf(ItemOnItemDefinition(skill = Skill.Herblore, xp = 25.0, xpOrigin = origin))
        }

        val bytes = SnapshotFormat.encodeToByteArray(ItemOnItemStateSerializer, definitions)
        val restored = SnapshotFormat.decodeFromByteArray(ItemOnItemStateSerializer, bytes)

        assertEquals(definitions, restored)
    }

    @Test
    fun `Invalid recipe origin is rejected instead of guessed`() {
        val file = directory.resolve("recipes.toml").toFile()
        file.writeText("[invalid]\nxp_origin = \"invalid\"\n")

        assertFailsWith<IllegalArgumentException> {
            ItemOnItemDefinitions().load(listOf(file.path))
        }
    }
}
