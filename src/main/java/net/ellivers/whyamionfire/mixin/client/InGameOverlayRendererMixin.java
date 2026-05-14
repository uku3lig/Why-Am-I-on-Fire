package net.ellivers.whyamionfire.mixin.client;

import net.ellivers.whyamionfire.WhyAmIOnFire;
import net.ellivers.whyamionfire.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

@Mixin(ScreenEffectRenderer.class)
public class InGameOverlayRendererMixin {

    @Unique
    private static boolean transparent;

    @Inject(method = "renderFire", cancellable = true, at = @At("HEAD"))
    private static void renderFireOverlay(PoseStack matrices, MultiBufferSource vertexConsumers, TextureAtlasSprite sprite, CallbackInfo ci) {
        transparent = false;
        Minecraft minecraftClient = Minecraft.getInstance();
        LocalPlayer player = minecraftClient.player;
        if (player != null) {
            if (minecraftClient.options.hideGui || player.isCreative()) ci.cancel();
            else if (player.hasEffect(FIRE_RESISTANCE)) {
                if (WhyAmIOnFire.manager.getConfig().partialHide.equals(ModConfig.PartialHide.NONE)) {
                    ci.cancel();
                    return;
                }
                int duration = player.getEffect(FIRE_RESISTANCE).getDuration();
                boolean holdingMilk = player.isHolding(WhyAmIOnFire::itemClearsEffects);
                if (duration <= 200 /*10 seconds*/ || holdingMilk) {
                    transparent = WhyAmIOnFire.manager.getConfig().partialHide.equals(ModConfig.PartialHide.TRANSPARENT);
                    if (!transparent && duration % 20 < 10) ci.cancel();
                } else {
                    ci.cancel();
                }
            }
        }
    }

    @Redirect(method = "renderFire", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;setColor(FFFF)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private static VertexConsumer makeTransparent(VertexConsumer instance, float red, float green, float blue, float alpha) {
        return instance.setColor(red, green, blue, transparent ? 0.4F : alpha);
    }
}
