package io.github.mhsutton07.itemhighlighter;

import io.github.mhsutton07.itemhighlighter.config.HighlighterConfig;
import io.github.mhsutton07.itemhighlighter.render.ItemHighlightRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main client entrypoint for the Item Highlighter mod.
 *
 * <p>Handles initialization of configuration, rendering systems, and input handling for the client.
 */
public class ItemHighlighterClient implements ClientModInitializer {

    /** The mod ID for Item Highlighter. */
    public static final String MOD_ID = "item_highlighter";

    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static HighlighterConfig config;
    private static KeyBinding toggleKey;

    /**
     * Initializes the client-side mod components.
     *
     * <p>Loads configuration, registers the item highlight renderer, and sets up keybindings and
     * tick events.
     */
    @Override
    public void onInitializeClient() {
        // 1. Load config
        config = HighlighterConfig.load();

        // 2. Register renderer
        ItemHighlightRenderer.create(config);

        // 3. Register keybinding
        toggleKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.item_highlighter.toggle",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_H,
                        "key.categories.item_highlighter"
                )
        );

        // 4. Register tick event for input handling
        ClientTickEvents.END_CLIENT_TICK.register(this::handleInput);

        LOGGER.info("Item Highlighter Client initialized.");
    }

    /**
     * Handles input processing for the mod's keybindings each client tick.
     * Toggles the mod on/off when Left Alt + H is pressed.
     *
     * @param client the current Minecraft client instance
     */
    private void handleInput(MinecraftClient client) {
        while (toggleKey.wasPressed()) {
            boolean isAltPressed = InputUtil.isKeyPressed(
                    client.getWindow().getHandle(),
                    GLFW.GLFW_KEY_LEFT_ALT
            );

            if (isAltPressed) {
                config.enabled = !config.enabled;
                config.save();
                LOGGER.info("Item highlighting toggled: {}", config.enabled ? "ENABLED" : "DISABLED");
            }
        }
    }

    /**
     * Gets the current mod configuration.
     *
     * @return the active {@link HighlighterConfig} instance
     */
    public static HighlighterConfig getConfig() {
        return config;
    }
}
