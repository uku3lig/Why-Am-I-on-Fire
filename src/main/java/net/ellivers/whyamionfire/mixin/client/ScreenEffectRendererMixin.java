package net.ellivers.whyamionfire.mixin.client;

import net.ellivers.whyamionfire.WhyAmIOnFire;
import net.ellivers.whyamionfire.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE;

import com.mojang.blaze3d.vertex.PoseStack;

@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectRendererMixin {

    @Unique
    private static boolean transparent;

    @Inject(method = "submitFire", cancellable = true, at = @At("HEAD"))
    private static void renderFireOverlay(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, TextureAtlasSprite sprite, CallbackInfo ci) {
        transparent = false;
        Minecraft minecraftClient = Minecraft.getInstance();
        LocalPlayer player = minecraftClient.player;
        if (player != null) {
            if (minecraftClient.gui.hud.isHidden() || player.isCreative()) ci.cancel();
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

    @ModifyArg(method = "buildFireQuad", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;buildSpriteQuad(Lcom/mojang/blaze3d/vertex/VertexConsumer;Lorg/joml/Matrix4f;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;FFFFFI)V"))
    private static int makeTransparent(int color) {
        return transparent ? ARGB.multiplyAlpha(color, 0.4f) : color;
    }
}
