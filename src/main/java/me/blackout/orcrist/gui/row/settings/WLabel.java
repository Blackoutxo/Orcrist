/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.gui.row.settings;

import me.blackout.orcrist.gui.GuiRenderer;
import me.blackout.orcrist.gui.utils.GuiValues;
import me.blackout.orcrist.gui.widget.Widget;
import me.blackout.orcrist.renderer.Renderer2D;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.awt.*;

public abstract class WLabel extends Widget {
    private GuiRenderer renderer = new GuiRenderer();

    protected abstract String valueText();
    protected Color color() { return new Color(255, 255,255); }

    @Override
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        Renderer2D.quadWH(graphics, x, y, w, h, GuiValues.ROW);

        String value = valueText();
        renderer.text(graphics, value, x + w - 8 - renderer.width(value, 9), y + (h - 11) / 2, 9, color());
    }
}
