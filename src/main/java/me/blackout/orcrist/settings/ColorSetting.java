/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.settings;

import net.minecraft.nbt.CompoundTag;

import java.awt.*;

public class ColorSetting extends Setting<Color> {
    public ColorSetting(Builder builder) {
        super(builder.name, builder.description, builder.defaultValue);
    }

    @Override
    public void save(CompoundTag tag) {

    }

    @Override
    public void load(CompoundTag tag) {

    }

    public static class Builder {
        private String name;
        private String description;
        private Color defaultValue = new Color(255, 255, 255, 255);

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

        public ColorSetting build() {
            if (name.isBlank()) throw new IllegalStateException("Settings name can't be blank");
            return new ColorSetting(this);
        }
    }
}
