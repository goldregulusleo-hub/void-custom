package content.custom.xp

import FakeRandom
import WorldTest
import content.entity.death.NPCDeath
import content.entity.player.combat.CombatExperience
import content.entity.player.inv.item.ItemOnItems
import content.skill.slayer.slayerTask
import content.skill.slayer.slayerTaskRemaining
import content.skill.summoning.SummoningCrafting
import continueDialogue
import dialogueOption
import intEntry
import interfaceOption
import itemOnItem
import itemOnNpc
import itemOnObject
import itemOption
import npcOption
import objectOption
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource
import skillCreation
import skipDialogues
import walk
import world.gregs.voidps.engine.client.ui.open
import world.gregs.voidps.engine.data.Settings
import world.gregs.voidps.engine.data.definition.EnumDefinitions
import world.gregs.voidps.engine.data.definition.ItemDefinitions
import world.gregs.voidps.engine.data.definition.ObjectDefinitions
import world.gregs.voidps.engine.entity.character.player.skill.Skill
import world.gregs.voidps.engine.entity.character.player.skill.exp.ExperienceModifiers
import world.gregs.voidps.engine.entity.item.Item
import world.gregs.voidps.engine.entity.obj.GameObjects
import world.gregs.voidps.engine.inv.add
import world.gregs.voidps.engine.inv.equipment
import world.gregs.voidps.engine.inv.inventory
import world.gregs.voidps.network.login.protocol.visual.update.player.EquipSlot
import world.gregs.voidps.type.Tile
import world.gregs.voidps.type.setRandom
import kotlin.random.Random
import kotlin.test.assertEquals

internal class TrainingXpCompleteTest : WorldTest() {

    @BeforeEach
    fun enableTraining() {
        configure("on")
    }

    @AfterEach
    fun restorePolicy() {
        configure("default")
    }

    @ParameterizedTest
    @ValueSource(strings = ["default", "master_off", "training_off", "on"])
    fun `Mining preserves ore yield with each policy mode`(mode: String) {
        configure(mode)
        setRandom(Random(42))
        val player = createPlayer(emptyTile)
        player.levels.set(Skill.Mining, 100)
        player.inventory.add("bronze_pickaxe")
        val rocks = createObject("tin_rocks_rock_1", emptyTile.addY(1))

        player.objectOption(rocks, "Mine")
        tickIf { !player.inventory.contains("tin_ore") }

        val count = player.inventory.count("tin_ore")
        assertEquals(1, count)
        assertEquals((17.5 * 10 * count * if (mode == "on") 4 else 1).toInt(), player.experience.direct(Skill.Mining))
    }

    @ParameterizedTest
    @ValueSource(strings = ["default", "master_off", "training_off", "on"])
    fun `Cooking preserves successful inventory transformation in each mode`(mode: String) {
        configure(mode)
        val player = createPlayer(emptyTile)
        player.levels.set(Skill.Cooking, 100)
        player.inventory.add("raw_shrimps", 2)
        val fire = createObject("fire_orange", emptyTile.addY(1))

        player.itemOnObject(fire, 0)
        tick()
        player.dialogueOption(id = "dialogue_skill_creation", component = "choice1")
        tick(4)

        assertEquals(1, player.inventory.count("raw_shrimps"))
        assertEquals(1, player.inventory.count("shrimps"))
        assertEquals(300 * if (mode == "on") 6 else 1, player.experience.direct(Skill.Cooking))
    }

    @ParameterizedTest
    @ValueSource(strings = ["default", "master_off", "training_off", "on"])
    fun `Firemaking consumes one log and applies factors once in each mode`(mode: String) {
        configure(mode)
        val player = createPlayer(emptyTile)
        player.levels.set(Skill.Firemaking, 100)
        player.inventory.add("tinderbox")
        player.inventory.add("logs", 2)

        player.itemOnItem("tinderbox", "logs")
        tick(12)

        assertEquals(1, player.inventory.count("logs"))
        assertEquals(emptyTile.addX(-1), player.tile)
        assertEquals(400 * if (mode == "on") 8 else 1, player.experience.direct(Skill.Firemaking))
    }

    @Test
    fun `Burnt food receives zero XP even with training enabled`() {
        setRandom(object : FakeRandom() {
            override fun nextInt(until: Int) = until
        })
        val player = createPlayer(emptyTile)
        player.inventory.add("raw_shrimps", 2)
        val fire = createObject("fire_orange", emptyTile.addY(1))

        player.itemOnObject(fire, 0)
        tick()
        player.dialogueOption(id = "dialogue_skill_creation", component = "choice1")
        tick(4)

        assertEquals(1, player.inventory.count("burnt_shrimp"))
        assertEquals(0, player.experience.direct(Skill.Cooking))
    }

    @ParameterizedTest
    @CsvSource(
        "default, Crafting, uncut_sapphire, chisel, sapphire, 50.0, 2.0",
        "master_off, Crafting, uncut_sapphire, chisel, sapphire, 50.0, 2.0",
        "training_off, Crafting, uncut_sapphire, chisel, sapphire, 50.0, 2.0",
        "on, Crafting, uncut_sapphire, chisel, sapphire, 50.0, 2.0",
        "default, Cooking, cake, chocolate_dust, chocolate_cake, 30.0, 6.0",
        "master_off, Cooking, cake, chocolate_dust, chocolate_cake, 30.0, 6.0",
        "training_off, Cooking, cake, chocolate_dust, chocolate_cake, 30.0, 6.0",
        "on, Cooking, cake, chocolate_dust, chocolate_cake, 30.0, 6.0",
        "default, Fletching, shortbow_u, bowstring, shortbow, 5.0, 2.0",
        "master_off, Fletching, shortbow_u, bowstring, shortbow, 5.0, 2.0",
        "training_off, Fletching, shortbow_u, bowstring, shortbow, 5.0, 2.0",
        "on, Fletching, shortbow_u, bowstring, shortbow, 5.0, 2.0",
        "default, Herblore, harralander_potion_unf, red_spiders_eggs, restore_potion_3, 62.5, 3.0",
        "master_off, Herblore, harralander_potion_unf, red_spiders_eggs, restore_potion_3, 62.5, 3.0",
        "training_off, Herblore, harralander_potion_unf, red_spiders_eggs, restore_potion_3, 62.5, 3.0",
        "on, Herblore, harralander_potion_unf, red_spiders_eggs, restore_potion_3, 62.5, 3.0",
    )
    fun `Recipes pass their own origin and preserve outputs`(mode: String, skill: Skill, first: String, second: String, output: String, base: Double, factor: Double) {
        configure(mode)
        val player = createPlayer(emptyTile)
        player.levels.set(skill, 100)
        player.inventory.add(first)
        player.inventory.add(second)

        player.itemOnItem(first, second)
        tick(8)

        assertEquals(0, player.inventory.count(first))
        assertEquals(1, player.inventory.count(output))
        assertEquals((base * 10 * if (mode == "on") factor else 1.0).toInt(), player.experience.direct(skill))
    }

    @Test
    fun `Smelting consumes the original ores and grants training once`() {
        val player = createPlayer(Tile(3227, 3255))
        player.inventory.add("copper_ore")
        player.inventory.add("tin_ore")
        val furnace = GameObjects.find(Tile(3226, 3256), "furnace_lumbridge")

        player.objectOption(furnace, "Smelt")
        tick()
        player.skillCreation("Bronze bar", 1)
        tick(4)

        assertEquals(0, player.inventory.count("copper_ore"))
        assertEquals(0, player.inventory.count("tin_ore"))
        assertEquals(1, player.inventory.count("bronze_bar"))
        assertEquals(124, player.experience.direct(Skill.Smithing))
    }

    @Test
    fun `Fletching a partial batch uses actual resource count`() {
        val player = createPlayer()
        player.inventory.add("arrow_shaft", 7)
        player.inventory.add("feather", 15)

        player.itemOnItem("arrow_shaft", "feather")
        tick(3)

        assertEquals(7, player.inventory.count("headless_arrow"))
        assertEquals(8, player.inventory.count("feather"))
        assertEquals(140, player.experience.direct(Skill.Fletching))
    }

    @Test
    fun `Spinning retains the original wool conversion`() {
        val player = createPlayer(Tile(3082, 3430))
        player.inventory.add("wool")
        val wheel = GameObjects.find(Tile(3081, 3430), "spinning_wheel_barbarian_village")

        player.itemOnObject(wheel, 0)
        tick()
        player.continueDialogue("dialogue_skill_creation", "choice1")
        tick(3)

        assertEquals(0, player.inventory.count("wool"))
        assertEquals(1, player.inventory.count("ball_of_wool"))
        assertEquals(50, player.experience.direct(Skill.Crafting))
    }

    @Test
    fun `Herb cleaning applies the decimal skill factor to each item`() {
        val player = createPlayer()
        player.levels.set(Skill.Herblore, 99)
        player.inventory.add("grimy_guam", 2)

        player.itemOption("Clean", "grimy_guam", slot = 0)
        player.itemOption("Clean", "grimy_guam", slot = 1)
        tick(2)

        assertEquals(2, player.inventory.count("clean_guam"))
        assertEquals(0, player.inventory.count("grimy_guam"))
        assertEquals(150, player.experience.direct(Skill.Herblore))
    }

    @Test
    fun `Raking preserves all three patch transitions and weeds`() {
        val tile = Tile(3058, 3310)
        val player = createPlayer(tile)
        player.inventory.add("rake")
        val patch = GameObjects.find(tile.addY(1), "farming_herb_patch_falador")

        player.objectOption(patch, "Rake")
        tick(10)

        assertEquals(3, player.inventory.count("weeds"))
        assertEquals("weeds_0", player["farming_herb_patch_falador", "empty"])
        assertEquals(480, player.experience.direct(Skill.Farming))
    }

    @Test
    fun `Catching a butterfly retains the jar transformation`() {
        val player = createPlayer()
        player.levels.set(Skill.Hunter, 15)
        player.inventory.add("butterfly_jar")
        player.equipment.set(EquipSlot.Weapon.index, "butterfly_net")
        val butterfly = createNPC("ruby_harvest", player.tile.addY(1))

        player.npcOption(butterfly, "Catch")
        tick(3)

        assertEquals(0, player.inventory.count("butterfly_jar"))
        assertEquals(1, player.inventory.count("ruby_harvest"))
        assertEquals(480, player.experience.direct(Skill.Hunter))
    }

    @Test
    fun `Agility obstacle preserves movement and stages`() {
        val player = createPlayer(Tile(2474, 3437))
        val log = GameObjects.find(Tile(2474, 3435), "gnome_log_balance")

        player.objectOption(log, "Walk-across")
        tick(10)

        assertEquals(Tile(2474, 3429), player.tile)
        assertEquals(150, player.experience.direct(Skill.Agility))
    }

    @Test
    fun `Thieving retains stall loot and applies training once`() {
        val player = createPlayer(Tile(2666, 3310))
        player.levels.set(Skill.Thieving, 15)
        val stall = GameObjects.find(Tile(2667, 3310), "bakers_stall")

        player.objectOption(stall, "Steal-from")
        tick(3)

        assertEquals(1, player.inventory.count("bread"))
        assertEquals(320, player.experience.direct(Skill.Thieving))
    }

    @Test
    fun `Runecrafting awards for each consumed essence rather than produced rune`() {
        val altarTile = Tile(2843, 4833)
        val player = createPlayer(altarTile.addY(-1))
        player.levels.set(Skill.Runecrafting, 99)
        player.inventory.add("rune_essence", 3)
        val altar = GameObjects.find(altarTile, "air_altar")

        player.objectOption(altar, "Craft-rune")
        tick()
        tickIf { player.visuals.moved }

        assertEquals(0, player.inventory.count("rune_essence"))
        assertEquals(30, player.inventory.count("air_rune"))
        assertEquals(300, player.experience.direct(Skill.Runecrafting))
    }

    @Test
    fun `Burying consumes a bone and grants training once`() {
        val player = createPlayer()
        player.inventory.add("bones", 2)

        player.itemOption("Bury", "bones")
        tick(2)

        assertEquals(1, player.inventory.count("bones"))
        assertEquals(90, player.experience.direct(Skill.Prayer))
    }

    @Test
    fun `Summoning infusion retains materials and pouch output`() {
        val player = createPlayer()
        player.levels.set(Skill.Summoning, 99)
        val pouch = ItemDefinitions.get("spirit_wolf_pouch")
        val index = EnumDefinitions.get("summoning_pouch_ids_1").getKey(pouch.id)
        player.inventory.add("gold_charm")
        player.inventory.add("spirit_shards", 7)
        player.inventory.add("pouch")
        player.inventory.add("wolf_bones")

        scripts.filterIsInstance<SummoningCrafting>().single().infusePouches(player, index, 1)

        assertEquals(1, player.inventory.count("spirit_wolf_pouch"))
        assertEquals(0, player.inventory.count("gold_charm"))
        assertEquals(0, player.inventory.count("spirit_shards"))
        assertEquals(0, player.inventory.count("pouch"))
        assertEquals(0, player.inventory.count("wolf_bones"))
        assertEquals(96, player.experience.direct(Skill.Summoning))
    }

    @Test
    fun `Construction flatpack preserves material consumption`() {
        val tile = Tile(2953, 3224)
        val player = createPlayer(tile)
        player.inventory.add("hammer")
        player.inventory.add("saw")
        player.inventory.add("plank", 2)
        player.inventory.add("bronze_nails", 2)
        val bench = createObject("wooden_workbench", tile.addY(1))

        player.objectOption(bench, "Work-at")
        tick(2)
        player.interfaceOption("flatpack_creation", "armchairs", "Select")
        player.interfaceOption("furniture_creation", "items", "Build", item = Item("crude_wooden_chair"), slot = 0)

        assertEquals(1, player.inventory.count("crude_wooden_chair_flatpack"))
        assertEquals(0, player.inventory.count("plank"))
        assertEquals(0, player.inventory.count("bronze_nails"))
        assertEquals(1_160, player.experience.direct(Skill.Construction))
    }

    @Test
    fun `Bake Pie classifies each skill independently and preserves the batch`() {
        configure("on", "custom.xp.skill.magic" to "2.0")
        val player = createPlayer()
        player.levels.set(Skill.Magic, 65)
        player.levels.set(Skill.Cooking, 34)
        player.open("lunar_spellbook")
        player.inventory.add("astral_rune", 2)
        player.inventory.add("fire_rune", 10)
        player.inventory.add("water_rune", 8)
        player.inventory.add("raw_garden_pie", 2)

        player.interfaceOption("lunar_spellbook", "bake_pie", "Cast")
        tick(10)

        assertEquals(2, player.inventory.count("garden_pie"))
        assertEquals(0, player.inventory.count("raw_garden_pie"))
        assertEquals(0, player.inventory.count("astral_rune"))
        assertEquals(4_800, player.experience.direct(Skill.Magic))
        assertEquals(16_560, player.experience.direct(Skill.Cooking))
    }

    @Test
    fun `Utility teleport consumes runes and grants classified Magic XP`() {
        val player = createPlayer(emptyTile)
        player.levels.set(Skill.Magic, 99)
        player.inventory.add("law_rune")
        player.inventory.add("air_rune", 3)
        player.inventory.add("fire_rune")

        player.interfaceOption("modern_spellbook", "varrock_teleport", "Cast")
        tickIf { player.tile == emptyTile }

        assertEquals(0, player.inventory.count("law_rune"))
        assertEquals(0, player.inventory.count("air_rune"))
        assertEquals(0, player.inventory.count("fire_rune"))
        assertEquals(700, player.experience.direct(Skill.Magic))
    }

    @Test
    fun `Wine grants training at fermentation and cannot repeat its reward`() {
        val player = createPlayer()
        player.levels.set(Skill.Cooking, 35)
        player.inventory.add("grapes")
        player.inventory.add("jug_of_water")

        player.itemOnItem("grapes", "jug_of_water")
        tick(2)
        assertEquals(0, player.experience.direct(Skill.Cooking))
        tick(20)

        assertEquals(1, player.inventory.count("jug_of_wine"))
        assertEquals(12_000, player.experience.direct(Skill.Cooking))
        tick(20)
        assertEquals(12_000, player.experience.direct(Skill.Cooking))
    }

    @Test
    fun `Cancelling a recipe batch cannot award the unfinished products`() {
        val player = createPlayer(emptyTile)
        player.levels.set(Skill.Cooking, 50)
        player.inventory.add("cake", 3)
        player.inventory.add("chocolate_dust", 3)

        player.itemOnItem("cake", "chocolate_dust")
        tick()
        player["skill_creation_amount"] = 3
        player.intEntry(0)
        tick(2)
        player.walk(emptyTile.addY(3))
        tick(10)

        val produced = player.inventory.count("chocolate_cake")
        assertEquals(1, produced)
        assertEquals(2, player.inventory.count("cake"))
        assertEquals(2, player.inventory.count("chocolate_dust"))
        assertEquals(1_800, player.experience.direct(Skill.Cooking))
    }

    @Test
    fun `Insufficient crafting level preserves resources and gives no XP`() {
        val player = createPlayer()
        player.inventory.add("uncut_diamond")
        player.inventory.add("chisel")

        player.itemOnItem("uncut_diamond", "chisel")
        tick(5)

        assertEquals(1, player.inventory.count("uncut_diamond"))
        assertEquals(0, player.inventory.count("diamond"))
        assertEquals(0, player.experience.direct(Skill.Crafting))
    }

    @Test
    fun `Unknown minigame recipe keeps its original cooking reward`() {
        val player = createPlayer()
        player.inventory.add("winter_sqirk", 5)
        player.inventory.add("beer_glass")
        player.inventory.add("pestle_and_mortar")

        player.itemOnItem("winter_sqirk", "beer_glass")
        tick(5)

        assertEquals(0, player.inventory.count("winter_sqirk"))
        assertEquals(1, player.inventory.count("winter_sqirkjuice"))
        assertEquals(50, player.experience.direct(Skill.Cooking))
    }

    @Test
    fun `Training does not multiply combat or assigned Slayer kills`() {
        val player = createPlayer()
        val npc = createNPC("lesser_demon", player.tile.addY(1))
        scripts.filterIsInstance<CombatExperience>().single().grant(player, npc, Skill.Attack, 25.0)
        player.slayerTask = "lesser_demons"
        player.slayerTaskRemaining = 2

        scripts.filterIsInstance<NPCDeath>().single().slay(player, npc)

        assertEquals(250, player.experience.direct(Skill.Attack))
        assertEquals(790, player.experience.direct(Skill.Slayer))
        assertEquals(1, player.slayerTaskRemaining)
    }

    @Test
    fun `Training does not multiply a selected lamp reward`() {
        val player = createPlayer()
        player.levels.set(Skill.Magic, 6)
        player.inventory.add("antique_lamp_gunnars_ground")

        player.itemOption("Rub", "antique_lamp_gunnars_ground")
        player.interfaceOption("skill_stat_advance", "magic", "Select", optionIndex = 0)
        player.interfaceOption("skill_stat_advance", "confirm", "Confirm")

        assertEquals(0, player.inventory.count("antique_lamp_gunnars_ground"))
        assertEquals(2_000, player.experience.direct(Skill.Magic))
    }

    @Test
    fun `Training does not multiply the Sheep Shearer completion reward`() {
        val player = createPlayer(Tile(3188, 3273))
        val fred = createNPC("fred_the_farmer_lumbridge", Tile(3189, 3273))
        player["sheep_shearer_miniquest"] = "started"
        player["sheep_shearer_black_balls_of_wool"] = 1
        player.inventory.add("ball_of_black_wool")

        player.itemOnNpc(fred, 0)
        tick()
        player.skipDialogues()
        tick()

        assertEquals("completed", player["sheep_shearer_miniquest", "unstarted"])
        assertEquals(2_000, player.inventory.count("coins"))
        assertEquals(1_500, player.experience.direct(Skill.Crafting))
    }

    @Test
    fun `Each decimal training award truncates at the original boundary`() {
        configure("on", "custom.xp.source.training.factor" to "1.5", "custom.xp.skill.herblore" to "0.33")
        val player = createPlayer()
        player.levels.set(Skill.Herblore, 99)
        player.inventory.add("grimy_guam", 2)

        player.itemOption("Clean", "grimy_guam", slot = 0)
        player.itemOption("Clean", "grimy_guam", slot = 1)
        tick(2)

        assertEquals(2, player.inventory.count("clean_guam"))
        assertEquals(24, player.experience.direct(Skill.Herblore))
    }

    @Test
    fun `Recipe training composes once with official bonus and world rate`() {
        val previousRate = Settings["world.experienceRate", 1.0]
        Settings.load(mapOf("world.experienceRate" to "2.0"))
        try {
            val player = createPlayer()
            player.levels.set(Skill.Herblore, 99)
            player.experience.multiplier = 2.0
            player.inventory.add("harralander_potion_unf")
            player.inventory.add("red_spiders_eggs")

            player.itemOnItem("harralander_potion_unf", "red_spiders_eggs")
            tick(5)

            assertEquals(1, player.inventory.count("restore_potion_3"))
            assertEquals(7_500, player.experience.direct(Skill.Herblore))
        } finally {
            Settings.load(mapOf("world.experienceRate" to previousRate.toString()))
        }
    }

    @Test
    fun `Missing recipe tool prevents consumption and XP`() {
        val player = createPlayer()
        player.levels.set(Skill.Crafting, 99)
        player.inventory.add("uncut_sapphire")
        val recipes = scripts.filterIsInstance<ItemOnItems>().single()
        val recipe = recipes.itemOnItemDefs.get(Item("uncut_sapphire"), Item("chisel")).single()

        recipes.useItemOnItem(player, recipe.skill, recipe, 1, 0)
        tick(5)

        assertEquals(1, player.inventory.count("uncut_sapphire"))
        assertEquals(0, player.inventory.count("sapphire"))
        assertEquals(0, player.experience.direct(Skill.Crafting))
    }

    @Test
    fun `Failed hunter action preserves the jar and gives no XP`() {
        setRandom(object : FakeRandom() {
            override fun nextInt(until: Int) = until - 1
        })
        val player = createPlayer()
        player.levels.set(Skill.Hunter, 15)
        player.inventory.add("butterfly_jar")
        player.equipment.set(EquipSlot.Weapon.index, "butterfly_net")
        val butterfly = createNPC("ruby_harvest", player.tile.addY(1))

        player.npcOption(butterfly, "Catch")
        tick(3)

        assertEquals(1, player.inventory.count("butterfly_jar"))
        assertEquals(0, player.inventory.count("ruby_harvest"))
        assertEquals(0, player.experience.direct(Skill.Hunter))
    }

    @Test
    fun `Fixed dummy training is distinguished from combat damage XP`() {
        val player = createPlayer(emptyTile)
        val dummy = createObject(ObjectDefinitions.get(23921).stringId, emptyTile.addY(1))

        player.objectOption(dummy, "Attack")
        tick(2)

        assertEquals(100, player.experience.direct(Skill.Attack))
    }

    private fun configure(mode: String, vararg overrides: Pair<String, String>) {
        val settings = Settings()
        if (mode != "default") {
            settings.load(
                mapOf(
                    "custom.xp.enabled" to (mode != "master_off").toString(),
                    "custom.xp.source.training.enabled" to (mode != "training_off").toString(),
                    "custom.xp.source.training.factor" to "2.0",
                    "custom.xp.skill.mining" to "2.0",
                    "custom.xp.skill.cooking" to "3.0",
                    "custom.xp.skill.firemaking" to "4.0",
                    "custom.xp.skill.herblore" to "1.5",
                ),
            )
        }
        settings.load(mapOf(*overrides))
        ExperienceModifiers.unregister("custom_xp_policy")
        ExperienceModifiers.register("custom_xp_policy", CustomXpPolicy(CustomXpConfig(settings) {}.load()))
    }
}
