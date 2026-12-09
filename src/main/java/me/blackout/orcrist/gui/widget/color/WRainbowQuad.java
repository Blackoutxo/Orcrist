/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.gui.widget.color;

import com.mojang.blaze3d.platform.InputConstants;
import me.blackout.orcrist.gui.widget.Widget;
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
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (dragging) setFromMouse(mouseX); else sync();

        int bx = x - 7, by = y + 4, bw = w - 8, bh = h - 8;
        int segments = STOPS.length - 1;

        //Renderer2D.horizontalGradient(graphics, x - 10, y + 4, x + w - 10, y + 100, Color.WHITE, setting.get());

        for (int i = 0; i < segments; i++) {
            double x1 = bx + (double) bw * i / segments;
            double x2 = bx + (double) bw * (i + 1) / segments;

            Renderer2D.horizontalGradient(graphics, x1, by, x2, by + bh, STOPS[i], STOPS[i + 1]);
        }

        int mx = bx + (Math.round(hue * (bw - 1)));
        Renderer2D.outlinedQuad(graphics, mx, by - 2, 1, bh + 4, Color.WHITE.darker(), Color.BLACK);
    }

    private void setFromMouse(double mouseX) {
        int bx = x - 7, bw = w - 8;
        hue = (float) (Math.max(0, Math.min(1, (mouseX - bx) / (bw - 1.0))));

        Color c = setting.get();
        float hsb[] = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(), null);
        float s = hsb[1] < 0.01f ? 1f : hsb[1];
        float v = hsb[2] < 0.01f ? 1f : hsb[2];

        Color rgb = new Color(Color.HSBtoRGB(hue, s, v));
        setting.set(new Color(rgb.getRed(), rgb.getGreen(), rgb.getBlue(), rgb.getAlpha()));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != InputConstants.MOUSE_BUTTON_LEFT) return false;
        dragging = true;
        setFromMouse(mouseX);
        return true;
    }

    @Override
    public void mouseReleased() {
        dragging = false;
    }
}
