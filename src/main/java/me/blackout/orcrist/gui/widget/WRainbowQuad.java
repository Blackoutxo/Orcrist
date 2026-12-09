/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.gui.widget;

import me.blackout.orcrist.renderer.Renderer2D;
import me.blackout.orcrist.settings.ColorSetting;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.awt.*;

public class WRainbowQuad extends Widget {
    private static final Color[] STOPS = {
            new Color(255, 0, 0), new Color(255, 255, 0), new Color(0, 255, 0),
            new Color(0, 255, 255), new Color(0, 0, 255), new Color(255, 0, 255),
            new Color(255, 0, 0)
    };

    private final ColorSetting setting;
    private float hue;
    private boolean dragging;

    public WRainbowQuad(ColorSetting setting) {
        this.setting = setting;
        sync();
    }

    private void sync() {
        Color c = setting.get();
        float[] hsb = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(), null);
        if (hsb[1] > 0.01f && hsb[2] > 0.01f) hue = hsb[0];
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, int x, int y) {

        int bx = x + 4;
        int by = y + 4;
        int bw = w - 8;
        int bh = h - 8;

        int segments = STOPS.length - 1;

        for (int i = 0; i < segments; i++) {
            double x1 = bx + (double) bw * i / segments;
            double x2 = bx + (double) bw * (i + 1) / segments;

            Renderer2D.horizontalGradient(graphics, x1, by, x2, by + bh, STOPS[i], STOPS[i + 1]);
        }
    }

    private void setFromMouse(double mouseX) {

    }
}
