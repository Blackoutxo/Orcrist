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

public class WSaturationQuad extends Widget {
    private final Color WHITE = new Color(255, 255, 255);
    private final Color BLACk = new Color(0, 0, 0);
    private final Color CLEAR = new Color(0, 0, 0, 0);

    private final ColorSetting setting;
    private float hue, sat, bright;
    private boolean dragging;

    public WSaturationQuad(ColorSetting setting) {
        this.setting = setting;
    }

    private void sync() {
        Color c = setting.get();
        float[] hsb = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(), null);
        if (hsb[1] > 0.01f && hsb[2] > 0.01f) hue = hsb[0];
        sat = hsb[1];
        bright = hsb[2];
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (dragging) setFromMouse(mouseX, mouseY); else sync();

        Color pure = new Color(Color.HSBtoRGB(hue, 1f, 1f));

        Renderer2D.horizontalGradient(graphics, x, y, w + w, y + h, WHITE, pure);
        Renderer2D.verticalGradient(graphics, x, y, x + w, y + h, CLEAR, BLACk);

        // Cursor
        double cx = x + sat * (w - 1);
        double cy = y + (1f - bright) * (h - 1);
    }

    private void setFromMouse(double mouseX, double mouseY) {
        sat = (float) (Math.max(0, Math.min(1, (mouseX - x) / (w - 1.0))));
        bright = (float) Math.max(0, Math.min(1, (mouseY - y) / (h - 1.0)));

        Color rgb = new Color(Color.HSBtoRGB(hue, sat, bright));
        setting.set(new Color(rgb.getRed(), rgb.getGreen(), rgb.getBlue(), setting.get().getAlpha()));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != InputConstants.MOUSE_BUTTON_LEFT) return false;
        dragging = true;
        setFromMouse(mouseX, mouseY);
        return true;
    }
}
