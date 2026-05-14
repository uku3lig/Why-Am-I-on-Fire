package net.ellivers.whyamionfire.config;

import net.uku3lig.ukulib.config.option.StringTranslatable;

import java.io.Serializable;

public class ModConfig implements Serializable {
    public PartialHide partialHide = PartialHide.FLASH;
    public boolean extinguishMobs = true;

    public enum PartialHide implements StringTranslatable {
        FLASH("flash", "whyamionfire.midnightconfig.enum.PartialHide.FLASH"),
        TRANSPARENT("transparent", "whyamionfire.midnightconfig.enum.PartialHide.TRANSPARENT"),
        NONE("none", "whyamionfire.midnightconfig.enum.PartialHide.NONE");

        private final String name;
        private final String translationKey;

        PartialHide(String name, String translationKey) {
            this.name = name;
            this.translationKey = translationKey;
        }

        @Override
        public String getName() {
            return this.name;
        }

        @Override
        public String getTranslationKey() {
            return this.translationKey;
        }
    }
}
