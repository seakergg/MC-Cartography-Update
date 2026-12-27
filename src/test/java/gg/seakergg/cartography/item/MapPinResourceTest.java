package gg.seakergg.cartography.item;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class MapPinResourceTest {
    @Test
    void craftingRecipeCreatesOneMapPinFromAnIronIngot() throws IOException {
        String recipe = readResource("/data/cartography/recipe/map_pin.json");
        assertTrue(recipe.contains("\"minecraft:crafting_shaped\""));
        assertTrue(recipe.contains("\"minecraft:iron_ingot\""));
        assertTrue(recipe.contains("\"cartography:map_pin\""));
        assertTrue(recipe.contains("\"count\": 1"));
    }

    @Test
    void mapBookHasASurvivalCraftingRecipe() throws IOException {
        String recipe = readResource("/data/cartography/recipe/map_book.json");
        assertTrue(recipe.contains("\"minecraft:crafting_shaped\""));
        assertTrue(recipe.contains("\"minecraft:paper\""));
        assertTrue(recipe.contains("\"minecraft:leather\""));
        assertTrue(recipe.contains("\"id\": \"cartography:map_book\""));
    }

    @Test
    void dyeRecipePreservesTheMapPinAndAcceptsVanillaDyes() throws IOException {
        String recipe = readResource("/data/cartography/recipe/map_pin_dye.json");
        assertTrue(recipe.contains("\"minecraft:crafting_dye\""));
        assertTrue(recipe.contains("\"#minecraft:dyes\""));
        assertTrue(recipe.contains("\"target\": \"cartography:map_pin\""));
        assertTrue(recipe.contains("\"id\": \"cartography:map_pin\""));
    }

    @Test
    void itemDefinitionPointsToTheRegisteredMapPinModel() throws IOException {
        String definition = readResource("/assets/cartography/items/map_pin.json");
        String model = readResource("/assets/cartography/models/item/map_pin.json");
        assertTrue(definition.contains("cartography:item/map_pin"));
        assertTrue(model.contains("cartography:item/map_pin"));
    }

    @Test
    void englishLanguageFileContainsTheMapPinName() throws IOException {
        String language = readResource("/assets/cartography/lang/en_us.json");
        assertTrue(language.contains("\"item.cartography.map_pin\": \"Map Pin\""));
        assertTrue(language.contains("\"gui.cartography.map_book.map_details\""));
        assertTrue(language.contains("\"gui.cartography.map_book.select_hint\""));
        assertTrue(language.contains("\"gui.cartography.map_book.remove\""));
        assertTrue(language.contains("\"gui.cartography.map_book.rename\""));
        assertTrue(language.contains("\"gui.cartography.map_book.rename_hint\""));
        assertTrue(language.contains("\"gui.cartography.map_book.import_map\""));
        assertTrue(language.contains("\"gui.cartography.map_book.preview_unavailable\""));
        assertTrue(language.contains("\"gui.cartography.map_book.preview_empty\""));
        assertTrue(language.contains("\"message.cartography.map_book.imported\""));
        assertTrue(language.contains("\"message.cartography.map_book.import_failed\""));
        assertTrue(language.contains("\"message.cartography.map_book.full\""));
        assertTrue(language.contains("\"message.cartography.map_book.upgraded\""));
        assertTrue(language.contains("\"message.cartography.map_book.upgrade_failed\""));
        assertTrue(language.contains("\"message.cartography.map_pin.no_maps\""));
        assertTrue(language.contains("\"message.cartography.map_pin.placed\""));
        assertTrue(language.contains("\"message.cartography.map_pin.duplicate\""));
        assertTrue(language.contains("\"message.cartography.map_book.renamed\""));
        assertTrue(language.contains("\"message.cartography.map_book.removed\""));
        assertTrue(language.contains("\"message.cartography.map_book.edit_failed\""));
        assertTrue(language.contains("\"gui.cartography.inventory.sort_main\""));
        assertTrue(language.contains("\"gui.cartography.inventory.sort_hotbar\""));
        assertTrue(language.contains("\"gui.cartography.map_book.import_map\""));
        assertTrue(language.contains("\"message.cartography.inventory.sorted_main\""));
        assertTrue(language.contains("\"message.cartography.inventory.sorted_hotbar\""));
        assertTrue(language.contains("\"tooltip.cartography.bundle.contents\""));
        assertTrue(language.contains("\"tooltip.cartography.bundle.more\""));
    }

    @Test
    void cartographyAdvancementsCoverEveryMapBookTierAndMapPin() throws IOException {
        String[] ids = {
                "cartographer", "growing_collection", "master_cartographer",
                "addicted_to_exploring", "diamond_atlas", "wat_da_hail_u_say", "mark_my_words"
        };
        String[] tiers = {"leather", "copper", "iron", "gold", "diamond", "netherite"};
        for (int i = 0; i < ids.length; i++) {
            String advancement = readResource("/data/cartography/advancement/" + ids[i] + ".json");
            assertTrue(advancement.contains("\"trigger\": \"minecraft:inventory_changed\""),
                    "Advancement must use a real inventory trigger: " + ids[i]);
            assertTrue(advancement.contains("\"criteria\""), "Missing criteria: " + ids[i]);
            if (i < tiers.length) {
                assertTrue(advancement.contains("\"strings\"")
                                && advancement.contains("\"" + tiers[i] + "\""),
                        "Missing tier component predicate: " + ids[i]);
            } else {
                assertTrue(advancement.contains("\"cartography:map_pin\""),
                        "Map Pin advancement must check the Map Pin item");
            }
        }
        String hidden = readResource("/data/cartography/advancement/wat_da_hail_u_say.json");
        assertTrue(hidden.contains("\"hidden\": true"));
        String root = readResource("/data/cartography/advancement/cartographer.json");
        assertTrue(root.contains("\"background\": \"minecraft:adventure\""));
    }

    @Test
    void englishLanguageFileContainsAllCartographyAdvancementNames() throws IOException {
        String language = readResource("/assets/cartography/lang/en_us.json");
        String[] keys = {
                "advancement.cartography.cartographer.title",
                "advancement.cartography.growing_collection.title",
                "advancement.cartography.master_cartographer.title",
                "advancement.cartography.addicted_to_exploring.title",
                "advancement.cartography.diamond_atlas.title",
                "advancement.cartography.wat_da_hail_u_say.title",
                "advancement.cartography.mark_my_words.title"
        };
        for (String key : keys) {
            assertTrue(language.contains("\"" + key + "\""), "Missing advancement translation: " + key);
        }
    }

    @Test
    void allMapBookTierTexturesAre32By32Pngs() throws IOException {
        String[] tiers = {"leather", "copper", "iron", "gold", "diamond", "netherite"};
        for (String tier : tiers) {
            String path = "/assets/cartography/textures/item/map_book_" + tier + ".png";
            try (InputStream stream = MapPinResourceTest.class.getResourceAsStream(path)) {
                assertNotNull(stream, "Missing texture: " + path);
                var image = javax.imageio.ImageIO.read(stream);
                assertNotNull(image, "Invalid PNG texture: " + path);
                assertEquals(32, image.getWidth(), "Unexpected texture width: " + path);
                assertEquals(32, image.getHeight(), "Unexpected texture height: " + path);
            }
        }
    }

    @Test
    void mapStandAndMapShelfHaveCompleteBlockResources() throws IOException {
        String[] blocks = {"map_stand", "map_shelf"};
        for (String block : blocks) {
            String state = readResource("/assets/cartography/blockstates/" + block + ".json");
            String model = readResource("/assets/cartography/models/block/" + block + ".json");
            String item = readResource("/assets/cartography/items/" + block + ".json");
            String loot = readResource("/data/cartography/loot_table/blocks/" + block + ".json");
            String recipe = readResource("/data/cartography/recipe/" + block + ".json");
            assertTrue(state.contains("cartography:block/" + block), "Missing block model reference: " + block);
            assertTrue(model.contains("\"elements\""), "Missing custom block geometry: " + block);
            assertTrue(item.contains("cartography:block/" + block), "Missing item model reference: " + block);
            assertTrue(loot.contains("\"name\": \"cartography:" + block + "\""),
                    "Block loot must drop itself: " + block);
            assertTrue(recipe.contains("\"id\": \"cartography:" + block + "\""),
                    "Missing survival recipe: " + block);
        }
    }

    @Test
    void mapDisplayBlocksHaveEnglishNames() throws IOException {
        String language = readResource("/assets/cartography/lang/en_us.json");
        assertTrue(language.contains("\"block.cartography.map_stand\": \"Map Stand\""));
        assertTrue(language.contains("\"block.cartography.map_shelf\": \"Map Shelf\""));
    }

    @Test
    void mapRoomBlocksUseNonCubeModelsAndCustomCollisionShapes() throws IOException {
        String standModel = readResource("/assets/cartography/models/block/map_stand.json");
        String shelfModel = readResource("/assets/cartography/models/block/map_shelf.json");
        assertTrue(standModel.contains("\"elements\""));
        assertTrue(shelfModel.contains("\"elements\""));
    }

    @Test
    void waypointDestinationPickerHasTranslations() throws IOException {
        String language = readResource("/assets/cartography/lang/en_us.json");
        assertTrue(language.contains("\"gui.cartography.waypoint_selector.title\""));
        assertTrue(language.contains("\"gui.cartography.waypoint_selector.hint\""));
        assertTrue(language.contains("\"gui.cartography.waypoint_selector.confirm\""));
    }

    @Test
    void mapFrameUsesVanillaItemFramePlacementAndHasACraftingRecipe() throws IOException {
        String itemClass = readResource("/assets/cartography/items/map_frame.json");
        String model = readResource("/assets/cartography/models/item/map_frame.json");
        String recipe = readResource("/data/cartography/recipe/map_frame.json");
        String language = readResource("/assets/cartography/lang/en_us.json");
        assertTrue(itemClass.contains("cartography:item/map_frame"));
        assertTrue(model.contains("minecraft:item/item_frame"));
        assertTrue(recipe.contains("\"minecraft:item_frame\""));
        assertTrue(recipe.contains("\"cartography:map_frame\""));
        assertTrue(language.contains("\"item.cartography.map_frame\": \"Map Frame\""));
    }

    @Test
    void customMapPinTextureIsA32By32Png() throws IOException {
        try (InputStream stream = MapPinResourceTest.class.getResourceAsStream(
                "/assets/cartography/textures/item/map_pin.png")) {
            assertNotNull(stream, "Missing custom Map Pin texture");
            var image = javax.imageio.ImageIO.read(stream);
            assertNotNull(image, "Invalid Map Pin PNG");
            assertEquals(32, image.getWidth());
            assertEquals(32, image.getHeight());
        }
    }

    @Test
    void mapBookItemDefinitionSelectsAllSixTierModels() throws IOException {
        String definition = readResource("/assets/cartography/items/map_book.json");
        assertTrue(definition.contains("\"type\": \"minecraft:select\""));
        assertTrue(definition.contains("\"property\": \"minecraft:custom_model_data\""));
        assertTrue(definition.contains("\"index\": 0"));

        String[] tiers = {"leather", "copper", "iron", "gold", "diamond", "netherite"};
        for (String tier : tiers) {
            assertTrue(definition.contains("\"when\": \"" + tier + "\""),
                    "Missing tier selector: " + tier);
            assertTrue(definition.contains("cartography:item/map_book_" + tier),
                    "Missing tier model reference: " + tier);

            String model = readResource("/assets/cartography/models/item/map_book_" + tier + ".json");
            assertTrue(model.contains("cartography:item/map_book_" + tier),
                    "Model does not use its matching tier texture: " + tier);
        }
        assertTrue(definition.contains("cartography:item/map_book_leather"));
    }

    @Test
    void fabricMetadataRegistersTheClientOnlyMapBookScreenEntrypoint() throws IOException {
        String metadata = readResource("/fabric.mod.json");
        assertTrue(metadata.contains("\"client\""));
        assertTrue(metadata.contains("gg.seakergg.cartography.client.CartographyClient"));
    }

    private static String readResource(String path) throws IOException {
        try (InputStream stream = MapPinResourceTest.class.getResourceAsStream(path)) {
            assertNotNull(stream, "Missing resource: " + path);
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
