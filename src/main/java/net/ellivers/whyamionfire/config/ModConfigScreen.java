package net.ellivers.whyamionfire.config;

import net.ellivers.whyamionfire.WhyAmIOnFire;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.uku3lig.ukulib.config.option.CyclingOption;
import net.uku3lig.ukulib.config.option.WidgetCreator;
import net.uku3lig.ukulib.config.screen.AbstractConfigScreen;

public class ModConfigScreen extends AbstractConfigScreen<ModConfig> {
    public ModConfigScreen(Screen parent) {
        super("whyamionfire.midnightconfig.title", parent, WhyAmIOnFire.manager);
    }

    @Override
    protected WidgetCreator[] getWidgets(ModConfig config) {
        return new WidgetCreator[] {
                CyclingOption.ofTranslatableEnum("whyamionfire.midnightconfig.partialHide", ModConfig.PartialHide.class, config.partialHide, v -> config.partialHide = v, OptionInstance.cachedConstantTooltip(Component.translatable("whyamionfire.midnightconfig.partialHide.tooltip"))),
                CyclingOption.ofBoolean("whyamionfire.midnightconfig.extinguishMobs", config.extinguishMobs, v -> config.extinguishMobs = v, OptionInstance.cachedConstantTooltip(Component.translatable("whyamionfire.midnightconfig.extinguishMobs.tooltip")))
        };
    }
}
