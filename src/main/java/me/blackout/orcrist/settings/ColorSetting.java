/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.settings;

import net.minecraft.nbt.CompoundTag;

import java.awt.*;
import java.util.function.BooleanSupplier;

public class ColorSetting extends Setting<Color> {
    public ColorSetting(Builder builder) {
        super(builder.name, builder.description, builder.defaultValue);
    }

    public int channel(int index) {
        return switch (index) {
            case 0 -> value.getRed();
            case 1 -> value.getGreen();
            case 2 -> value.getBlue();
            default -> value.getAlpha();
        };
    }

    public void setChannel(int channel, int amount) {
        int[] rgba = {value.getRed(), value.getGreen(), value.getBlue(), value.getAlpha()};
        rgba[channel] = Math.max(0, Math.min(255, amount));

        value = new Color(rgba[0], rgba[1], rgba[2], rgba[3]);
    }

    @Override
    public void set(Color color) {
        if (color != null) value = color;
    }

    @Override
    public void save(CompoundTag tag) {
        tag.putInt(name, value.getRGB());
    }

    @Override
    public void load(CompoundTag tag) {
        value = new Color(tag.getIntOr(name, value.getRGB()), true);
    }

    public static class Builder {
        private String name;
        private String description;
        private Color defaultValue = new Color(255, 255, 255, 255);
        private BooleanSupplier visible = () -> true;

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder defaultValue(Color defaultValue) {
            this.defaultValue = defaultValue;
            return this;
        }

        public Builder visible(BooleanSupplier visible) {
            this.visible = visible;
            return this;
        }

        public ColorSetting build() {
            if (name.isBlank()) throw new IllegalStateException("Settings name can't be blank");

            ColorSetting setting = new ColorSetting(this);
            setting.setVisible(visible);
            return setting;
        }
    }
}
