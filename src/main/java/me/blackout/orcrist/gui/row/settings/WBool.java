/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.gui.row.settings;

import com.mojang.blaze3d.platform.InputConstants;
import me.blackout.orcrist.gui.utils.GuiValues;
import me.blackout.orcrist.gui.widget.Widget;
import me.blackout.orcrist.settings.BoolSetting;
import me.blackout.orcrist.utils.Utils;
import me.blackout.orcrist.renderer.Renderer2D;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class WBool extends Widget {
    private final int P_WIDTH = 12, P_HEIGHT = 10, KNOB = 8;
    private final BoolSetting bool;
    private double knob;

    public WBool(BoolSetting setting) {
        this.bool = setting;
        this.knob = setting.get() ? 1 : 0;
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        boolean on = bool.get();
        knob = Utils.animate(knob, on ? 1 : 0, 18);

        int px = x + w - 5 - P_WIDTH;
        int py = y + (h - P_HEIGHT) / 2;

        Renderer2D.quadRoundedH(graphics, px, py, P_WIDTH, P_HEIGHT, on ? GuiValues.BTN_ON : GuiValues.BTN_OFF);

        double knobX = (px - 3) + P_HEIGHT / 2.0 + knob * (P_WIDTH - 3);
        double knobY = py + P_HEIGHT / 2.0;
        Renderer2D.circle(graphics, knobX, knobY, KNOB, on ? GuiValues.KNOB.darker() : GuiValues.KNOB);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int b) {
        if (b == InputConstants.MOUSE_BUTTON_LEFT) bool.toggle();
        else if (b == InputConstants.MOUSE_BUTTON_RIGHT) bool.reset();
        else return false;
        return true;
    }
}
