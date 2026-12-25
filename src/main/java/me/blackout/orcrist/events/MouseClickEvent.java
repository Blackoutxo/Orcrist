/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.events;

import me.blackout.orcrist.eventBus.Cancellable;
import net.minecraft.client.input.MouseButtonInfo;

public class MouseClickEvent extends Cancellable {
    private static final MouseClickEvent INSTANCE = new MouseClickEvent();

    private MouseButtonInfo input;
    private int action;

    public static MouseClickEvent get(MouseButtonInfo input, int action) {
        INSTANCE.reset();
        INSTANCE.input = input;
        INSTANCE.action = action;
        return INSTANCE;
    }

    public int getButton() {
        return INSTANCE.input.button();
    }
    public int getAction() {
        return action;
    }
}
