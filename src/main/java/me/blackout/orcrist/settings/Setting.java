/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.settings;

import net.minecraft.nbt.CompoundTag;

import java.util.function.BooleanSupplier;

public abstract class Setting<T> {
    public final String name;
    public final String description;
    protected T value;
    public final T defaultValue;
    private BooleanSupplier visible = () -> true;

    public Setting(String name, String description, T defaultValue) {
        this.name = name;
        this.description = description;
        this.value = defaultValue;
        this.defaultValue = defaultValue;
    }

    public T get() { return value; }
    public void set(T value) { this.value = value; }
    public void reset() { value = defaultValue; }
    public boolean isVisible() { return visible.getAsBoolean(); }

    public abstract void save(CompoundTag tag);
    public abstract void load(CompoundTag tag);

    // Visibility
    void setVisible(BooleanSupplier visible) {
        if (visible != null) this.visible = visible;
    }
}
