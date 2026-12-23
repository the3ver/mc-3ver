package net.frank.mc3ver.dragon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

class PearDragonResourcesTest {

    @Test
    void texturesHaveTheSizeTheModelExpects() throws IOException {
        assertSize("textures/entity/pear_dragon.png", 64, 64);
        assertSize("textures/entity/pear_dragon_grown.png", 128, 64);
        assertSize("textures/item/pear_dragon_spawn_egg.png", 16, 16);
    }

    @Test
    void everySoundHasASubtitleInBothLanguages() throws IOException {
        JsonObject sounds = json("sounds.json");
        for (String name : List.of("ambient", "hurt", "death", "eat")) {
            JsonObject sound = sounds.getAsJsonObject("entity.pear_dragon." + name);
            assertNotNull(sound, "sounds.json: entity.pear_dragon." + name);
            String subtitle = sound.get("subtitle").getAsString();
            for (String lang : List.of("de_de", "en_us")) {
                assertTrue(json("lang/" + lang + ".json").has(subtitle), lang + ": " + subtitle);
            }
        }
    }

    @Test
    void dragonHasANameInBothLanguages() throws IOException {
        for (String lang : List.of("de_de", "en_us")) {
            assertTrue(json("lang/" + lang + ".json").has("entity.mc3ver.pear_dragon"), lang);
        }
    }

    @Test
    void dragonIsAllowedToWearASaddle() throws IOException {
        try (InputStream in = PearDragonResourcesTest.class.getResourceAsStream(
                "/data/minecraft/tags/entity_type/can_equip_saddle.json")) {
            assertNotNull(in);
            assertTrue(new String(in.readAllBytes(), StandardCharsets.UTF_8).contains("\"mc3ver:pear_dragon\""));
        }
    }

    private static void assertSize(String path, int width, int height) throws IOException {
        try (InputStream in = open(path)) {
            BufferedImage image = ImageIO.read(in);
            assertEquals(width, image.getWidth(), path);
            assertEquals(height, image.getHeight(), path);
        }
    }

    private static JsonObject json(String path) throws IOException {
        try (InputStreamReader in = new InputStreamReader(open(path), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(in).getAsJsonObject();
        }
    }

    private static InputStream open(String path) {
        InputStream in = PearDragonResourcesTest.class.getResourceAsStream("/assets/mc3ver/" + path);
        assertNotNull(in, path);
        return in;
    }
}
