package io.github.mhsutton07.itemhighlighter.mixin;

import io.github.mhsutton07.itemhighlighter.ItemHighlighterClient;
import io.github.mhsutton07.itemhighlighter.config.HighlighterConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin to override the glowing state of entities, specifically to highlight dropped items.
 */
@Environment(EnvType.CLIENT)
@Mixin(Entity.class)
public class EntityGlowMixin {

    /**
     * Injects into the isGlowing method to force dropped items to glow if they are within range.
     *
     * @param cir The callback info returnable for the boolean glowing state.
     */
    @Inject(method = "isGlowing", at = @At("RETURN"), cancellable = true)
    private void onIsGlowing(CallbackInfoReturnable<Boolean> cir) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.world == null) {
            return;
        }

        Object currentEntity = this;
        if (currentEntity instanceof ItemEntity itemEntity) {
            HighlighterConfig config = ItemHighlighterClient.getConfig();

            if (config.enabled && config.useGlow) {
                double distanceSq = itemEntity.squaredDistanceTo(client.player);
                double radiusSq = config.radius * config.radius;

                if (distanceSq <= radiusSq) {
                    cir.setReturnValue(true);
                }
            }
        }
    }
}
