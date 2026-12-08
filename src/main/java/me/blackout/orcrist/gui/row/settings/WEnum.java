/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.gui.row.settings;

import com.mojang.blaze3d.platform.InputConstants;
import me.blackout.orcrist.settings.EnumSetting;

public class WEnum<E extends Enum<E>> extends WLabel {
    private final EnumSetting<E> setting;

    public WEnum(EnumSetting<E> setting) {
        this.setting = setting;
    }

    @Override
    protected String valueText() {
        return setting.get().toString();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == InputConstants.MOUSE_BUTTON_LEFT) setting.cycle();
        else if (button == InputConstants.MOUSE_BUTTON_RIGHT) setting.prev();
        else return false;
        return true;
    }
}
