package net.ellivers.whyamionfire;

import net.ellivers.whyamionfire.config.ModConfig;
import net.fabricmc.api.ModInitializer;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.consume.ClearAllEffectsConsumeEffect;
import net.uku3lig.ukulib.config.ConfigManager;

public class WhyAmIOnFire implements ModInitializer {
    public static final ConfigManager<ModConfig> manager = ConfigManager.createDefault(ModConfig.class, "why-am-i-on-fire");

    public static boolean itemClearsEffects(ItemStack item) {
        ConsumableComponent component = item.getComponents().get(DataComponentTypes.CONSUMABLE);
        if (component == null) return false;
        return component.onConsumeEffects().contains(ClearAllEffectsConsumeEffect.INSTANCE);
    }

    @Override
    public void onInitialize() {
    }
}
