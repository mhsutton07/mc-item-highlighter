package io.github.mhsutton07.itemhighlighter.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Configuration system for the Item Highlighter mod.
 * Manages settings for highlighting dropped items and handles JSON persistence.
 */
public class HighlighterConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("ItemHighlighter/Config");
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("item_highlighter.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public boolean enabled = true;
    public float radius = 32.0f;
    public int color = 0xFFFF00;
    public float alpha = 0.8f;
    public boolean useGlow = true;
    public boolean useBox = true;
    public float lineWidth = 2.0f;

    /**
     * Loads the configuration from the disk.
     * If the file does not exist, a default configuration is created and saved.
     *
     * @return The loaded HighlighterConfig instance or a default instance if loading fails.
     */
    public static HighlighterConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try (var reader = Files.newBufferedReader(CONFIG_PATH)) {
                HighlighterConfig config = GSON.fromJson(reader, HighlighterConfig.class);
                if (config != null) {
                    return config;
                }
            } catch (IOException | com.google.gson.JsonSyntaxException e) {
                LOGGER.error("Failed to load configuration from {}: {}", CONFIG_PATH, e.getMessage());
            }
        }

        HighlighterConfig defaultConfig = new HighlighterConfig();
        defaultConfig.save();
        return defaultConfig;
    }

    /**
     * Saves the current configuration state to the defined config path in JSON format.
     */
    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            String json = GSON.toJson(this);
            Files.writeString(CONFIG_PATH, json);
        } catch (IOException e) {
            LOGGER.error("Failed to save configuration to {}: {}", CONFIG_PATH, e.getMessage());
        }
    }

    /**
     * Extracts the red channel from the stored color integer.
     *
     * @return The red component as a float in the range [0.0, 1.0].
     */
    public float getRed() {
        return (float) (this.color >> 16 & 0xFF) / 255.0f;
    }

    /**
     * Extracts the green channel from the stored color integer.
     *
     * @return The green component as a float in the range [0.0, 1.0].
     */
    public float getGreen() {
        return (float) (this.color >> 8 & 0xFF) / 255.0f;
    }

    /**
     * Extracts the blue channel from the stored color integer.
     *
     * @return The blue component as a float in the range [0.0, 1.0].
     */
    public float getBlue() {
        return (float) (this.color & 0xFF) / 255.0f;
    }
}
