/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.gui.widget;

import com.mojang.blaze3d.platform.InputConstants;
import me.blackout.orcrist.gui.utils.GuiValues;
import me.blackout.orcrist.settings.KeybindSetting;
import net.minecraft.client.input.KeyEvent;

import java.awt.*;

public class WKeybind extends WLabel {
    private final KeybindSetting keyBind;
    private boolean listening;

    public WKeybind(KeybindSetting setting) {
        super(setting.name);
        this.keyBind = setting;
    }

    @Override
    protected String valueText() {
        return listening ? "...." : keyBind.label();
    }

    @Override
    protected Color color() {
        return listening ? GuiValues.TEXT_DIM : GuiValues.TEXT;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == InputConstants.MOUSE_BUTTON_LEFT) listening = !listening;
        else if (button == InputConstants.MOUSE_BUTTON_RIGHT) keyBind.unbind();
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!listening) return false;

        int key = event.key();
        if (key == InputConstants.KEY_ESCAPE) {}
        else if (key == InputConstants.KEY_DELETE) keyBind.unbind();
        else keyBind.bind(event);

        listening = false;
        return true;
    }

    @Override
    public void onFocusChange(boolean focused) {
        super.onFocusChange(focused);
        if (!focused) listening = false;
    }
}
