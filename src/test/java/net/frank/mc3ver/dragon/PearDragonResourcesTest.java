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
        assertSize("textures/entity/pear_dragon_grown_dye.png", 128, 64);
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
    void dragonHasANameAndOwnerMessageInBothLanguages() throws IOException {
        for (String lang : List.of("de_de", "en_us")) {
            assertTrue(json("lang/" + lang + ".json").has("entity.mc3ver.pear_dragon"), lang);
            assertTrue(json("lang/" + lang + ".json").has("message.mc3ver.pear_dragon_owned"), lang);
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

    // Gefärbt werden nur Details: das Overlay liegt auf vorhandenen Pixeln und lässt den Großteil frei
    @Test
    void dyeOnlyCoversDetails() throws IOException {
        BufferedImage grown = read("textures/entity/pear_dragon_grown.png");
        BufferedImage dye = read("textures/entity/pear_dragon_grown_dye.png");
        int body = 0;
        int dyed = 0;
        for (int x = 0; x < grown.getWidth(); x++) {
            for (int y = 0; y < grown.getHeight(); y++) {
                boolean onBody = grown.getRGB(x, y) >>> 24 != 0;
                boolean onDye = dye.getRGB(x, y) >>> 24 != 0;
                assertTrue(onBody || !onDye, "Farbe neben dem Drachen: " + x + "," + y);
                body += onBody ? 1 : 0;
                dyed += onDye ? 1 : 0;
            }
        }
        assertTrue(dyed > 0 && dyed < body / 4, dyed + " von " + body + " Pixeln gefärbt");
    }

    private static BufferedImage read(String path) throws IOException {
        try (InputStream in = open(path)) {
            return ImageIO.read(in);
        }
    }

    private static void assertSize(String path, int width, int height) throws IOException {
        BufferedImage image = read(path);
        assertEquals(width, image.getWidth(), path);
        assertEquals(height, image.getHeight(), path);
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
