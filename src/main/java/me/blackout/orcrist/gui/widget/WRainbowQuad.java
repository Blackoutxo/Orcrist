/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.gui.widget;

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

    private static final int BAR_H = 10, GAP = 6;

    private final Color WHITE = new Color(255, 255, 255);
    private final Color BLACk = new Color(0, 0, 0);
    private final Color CLEAR = new Color(0, 0, 0, 0);

    private final ColorSetting setting;
    private float hue, sat, bright;
    private int drag = 0;

    public WRainbowQuad(ColorSetting setting) {
        this.setting = setting;
        sync();
    }

    private void sync() {
        Color c = setting.get();
        float[] hsb = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(), null);
        if (hsb[1] > 0.01f && hsb[2] > 0.01f) hue = hsb[0];
        sat = hsb[1];
        bright = hsb[2];
    }

    private int squareH() { return h - BAR_H - GAP; }
    private int barY() { return y + squareH() + GAP; }

    @Override
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (drag == 1) setFromQuad(mouseX, mouseY); else if (drag == 2) setFromBar(mouseX); else sync();

        int segments = STOPS.length - 1;

        int sqH = squareH();

        // Saturation quadrant
        Color pure = new Color(Color.HSBtoRGB(hue, 1f, 1f));

        Renderer2D.horizontalGradient(graphics, x, y, x + w, y + sqH, WHITE, pure);
        Renderer2D.verticalGradient(graphics, x, y, x + w, y + sqH, CLEAR, BLACk);

        // Cursor
        double cx = x + sat * (w - 1);
        double cy = y + (1f - bright) * (sqH - 1);

        Renderer2D.circle(graphics, cx, cy, 7, WHITE);
        Renderer2D.circle(graphics, cx, cy, 5, setting.get());

        // Rainbow bar
        int by = barY();
        for (int i = 0; i < segments; i++) {
            double x1 = x + (double) w * i / segments;
            double x2 = x + (double) w * (i + 1) / segments;

            Renderer2D.horizontalGradient(graphics, x1, by, x2, by + BAR_H, STOPS[i], STOPS[i + 1]);
        }

        int mx = x + (Math.round(hue * (w - 1)));
        Renderer2D.outlinedQuad(graphics, mx, by - 2, 2, BAR_H + 4, WHITE.darker(), BLACk);
    }

    private void setFromBar(double mouseX) {
        hue = (float) (Math.max(0, Math.min(1, (mouseX - x) / (w - 1.0))));
        if (sat < 0.01f) sat = 1f;
        if (bright < 0.01f) bright = 1f;
        apply();
    }

    private void setFromQuad(double mouseX, double mouseY) {
        sat = (float) (Math.max(0, Math.min(1, (mouseX - x) / (w - 1.0))));
        bright = 1f - (float) Math.max(0, Math.min(1, (mouseY - y) / (squareH() - 1.0)));
        apply();
    }

    private void apply() {
        Color rgb = new Color(Color.HSBtoRGB(hue, sat, bright));
        setting.set(new Color(rgb.getRed(), rgb.getGreen(), rgb.getBlue(), setting.get().getAlpha()));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != InputConstants.MOUSE_BUTTON_LEFT) return false;

        if (mouseY < y + squareH()) {
            drag = 1;
            setFromQuad(mouseX, mouseY);
        } else {
            drag = 2;
            setFromBar(mouseX);
        }

        return true;
    }

    @Override
    public void mouseReleased() {
        drag = 0;
    }
}
