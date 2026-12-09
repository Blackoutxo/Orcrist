/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.gui.widget;

import me.blackout.orcrist.renderer.Renderer2D;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.awt.*;
import java.util.function.Supplier;

public class WColorQuad extends Widget {
    private final Supplier<Color> color;

    public WColorQuad(Supplier<Color> color) {
        this.color = color;
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, int x, int y) {
        int qx = x + 4, qy = y + 2, qw = w - 8, qh = h - 4;

        Renderer2D.checker(graphics, qx, qy, qw, qh);
        Renderer2D.outlinedQuad(graphics, qx, qy, qw, qh, color.get(), new Color(0, 0, 0));
    }
}
