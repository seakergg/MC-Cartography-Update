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
        assertTrue(language.contains("\"gui.cartography.map_book.add_other_hand\""));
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
        assertTrue(language.contains("\"gui.cartography.inventory.sort_main\""));
        assertTrue(language.contains("\"gui.cartography.inventory.sort_hotbar\""));
        assertTrue(language.contains("\"gui.cartography.map_book.import_map\""));
        assertTrue(language.contains("\"message.cartography.inventory.sorted_main\""));
        assertTrue(language.contains("\"message.cartography.inventory.sorted_hotbar\""));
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
