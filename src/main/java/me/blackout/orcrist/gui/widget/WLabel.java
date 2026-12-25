/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.gui.widget;

import me.blackout.orcrist.gui.GuiRenderer;
import me.blackout.orcrist.gui.utils.GuiValues;
import me.blackout.orcrist.gui.widget.Widget;
import me.blackout.orcrist.renderer.Renderer2D;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.awt.*;
import java.util.function.Supplier;

public abstract class WLabel extends Widget {
    private GuiRenderer renderer = new GuiRenderer();
    private final Supplier<String> text;

    public WLabel(String text) { this.text = () -> text; }
    public WLabel(Supplier<String> text) { this.text = text; }

    protected abstract String valueText();
    protected Color color() { return new Color(255, 255,255); }

    @Override
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        String value = valueText();
        Renderer2D.quadWH(graphics, x + w - (renderer.width(value, 9) + 15), y, renderer.width(value, 9) + 15, h, GuiValues.ROW);
        renderer.text(graphics, value, x + w - 8 - renderer.width(value, 9), y + (h - 10) / 2, 9, color());
    }
}
