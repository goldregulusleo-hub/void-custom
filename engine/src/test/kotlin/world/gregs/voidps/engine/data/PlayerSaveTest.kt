package world.gregs.voidps.engine.data

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import world.gregs.voidps.engine.data.exchange.ExchangeOffer
import world.gregs.voidps.engine.entity.character.player.Player
import world.gregs.voidps.engine.entity.character.player.chat.clan.ClanRank
import world.gregs.voidps.engine.entity.character.player.skill.Skill
import world.gregs.voidps.engine.entity.character.player.skill.exp.ExperienceModifiers
import world.gregs.voidps.engine.entity.character.player.skill.exp.XpOrigin
import java.io.File
import kotlin.test.assertEquals

internal class PlayerSaveTest {

    @Test
    fun `Training award survives a file round trip without reapplying its modifier`(@TempDir directory: File) {
        val player = Player(accountName = "synthetic_training")
        player.experience.player = player
        val previousRate = Settings["world.experienceRate", 1.0]
        Settings.load(mapOf("world.experienceRate" to "1.0"))
        ExperienceModifiers.register("test_training_round_trip") { _, _, origin, base ->
            if (origin == XpOrigin.TRAINING) base * 3.0 else base
        }
        try {
            player.experience.add(Skill.Herblore, 62.5, XpOrigin.TRAINING)
            val file = directory.resolve("synthetic_training.toml")
            player.copy().save(file)

            val restored = PlayerSave.load(file).toPlayer()

            assertEquals(1_875, restored.experience.direct(Skill.Herblore))
            restored.experience.player = restored
            restored.experience.add(Skill.Herblore, 62.5, XpOrigin.TRAINING)
            assertEquals(3_750, restored.experience.direct(Skill.Herblore))
        } finally {
            ExperienceModifiers.unregister("test_training_round_trip")
            Settings.load(mapOf("world.experienceRate" to previousRate.toString()))
        }
    }

    @Test
    fun `Snapshot doesn't share the player's friends`() {
        val player = Player(accountName = "name")
        player.friends["first"] = ClanRank.Friend

        val save = player.copy()
        player.friends["second"] = ClanRank.Friend

        assertEquals(mapOf("first" to ClanRank.Friend), save.friends, "Snapshot changed after the player edited their friends list")
    }

    @Test
    fun `Snapshot doesn't share the player's exchange offers`() {
        val player = Player(accountName = "name")
        player.offers[0] = ExchangeOffer(id = 1, item = "coins", amount = 10, price = 5)

        val save = player.copy()
        player.offers[0].completed = 7

        assertEquals(0, save.offers[0].completed, "Snapshot changed after the player's offer progressed")
    }
}
