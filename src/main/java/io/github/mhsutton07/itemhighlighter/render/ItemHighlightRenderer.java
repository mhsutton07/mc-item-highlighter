package io.github.mhsutton07.itemhighlighter.render;

import io.github.mhsutton07.itemhighlighter.config.HighlighterConfig;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Handles the rendering of highlight boxes around dropped items in the world.
 *
 * <p>Listens to {@link WorldRenderEvents#AFTER_ENTITIES} to draw custom box outlines
 * after the engine has rendered all entities.
 */
public class ItemHighlightRenderer {

    private static final Logger LOGGER = LoggerFactory.getLogger(ItemHighlightRenderer.class);
    private final HighlighterConfig config;

    /**
     * Constructs a new renderer backed by the given config.
     *
     * @param config the mod configuration used to determine highlight appearance and radius
     */
    private ItemHighlightRenderer(HighlighterConfig config) {
        this.config = config;
    }

    /**
     * Creates and registers a new {@code ItemHighlightRenderer} instance.
     *
     * @param config the mod configuration
     * @return the registered renderer instance
     */
    public static ItemHighlightRenderer create(HighlighterConfig config) {
        ItemHighlightRenderer renderer = new ItemHighlightRenderer(config);
        renderer.register();
        return renderer;
    }

    /**
     * Subscribes this renderer to the world render event.
     */
    private void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(this::onAfterEntities);
    }

    /**
     * Render callback invoked after entities have been drawn.
     * Draws colored box outlines around all {@link ItemEntity} instances within the
     * configured radius.
     *
     * @param context the world render context for this frame
     */
    private void onAfterEntities(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.world == null) {
            return;
        }

        if (!config.enabled || !config.useBox) {
            return;
        }

        List<ItemEntity> items = client.world.getEntitiesByClass(
                ItemEntity.class,
                client.player.getBoundingBox().expand(config.radius),
                entity -> true
        );

        if (items.isEmpty()) {
            return;
        }

        Vec3d cameraPos = context.camera().getPos();
        MatrixStack matrices = context.matrixStack();
        VertexConsumer vertexConsumer = context.consumers().getBuffer(RenderLayer.getLines());

        matrices.push();
        // Translate so that world-space coordinates become camera-relative.
        matrices.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

        float red = config.getRed();
        float green = config.getGreen();
        float blue = config.getBlue();
        float alpha = config.alpha;

        for (ItemEntity item : items) {
            Box worldBox = item.getBoundingBox().expand(0.05);
            WorldRenderer.drawBox(
                    matrices,
                    vertexConsumer,
                    worldBox,
                    red, green, blue, alpha
            );
        }

        matrices.pop();
    }
}
