package net.ellivers.whyamionfire;

import net.ellivers.whyamionfire.config.ModConfig;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ClearAllStatusEffectsConsumeEffect;
import net.uku3lig.ukulib.config.ConfigManager;

public class WhyAmIOnFire implements ModInitializer {
    public static final ConfigManager<ModConfig> manager = ConfigManager.createDefault(ModConfig.class, "why-am-i-on-fire");

    public static boolean itemClearsEffects(ItemStack item) {
        Consumable component = item.getComponents().get(DataComponents.CONSUMABLE);
        if (component == null) return false;
        return component.onConsumeEffects().contains(ClearAllStatusEffectsConsumeEffect.INSTANCE);
    }

    @Override
    public void onInitialize() {
    }
}
