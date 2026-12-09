/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.gui.widget;

import com.mojang.blaze3d.platform.InputConstants;
import me.blackout.orcrist.gui.WidgetScreen;
import me.blackout.orcrist.gui.screen.ColorSettingScreen;
import me.blackout.orcrist.renderer.Renderer2D;
import me.blackout.orcrist.settings.ColorSetting;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.awt.*;
import java.util.function.Supplier;

import static me.blackout.orcrist.Orcrist.mc;

public class WColorQuad extends Widget {
    private final Supplier<Color> color;
    private final ColorSetting setting;

    public WColorQuad(Supplier<Color> color) {
        this.color = color;
        this.setting = null;
    }

    public WColorQuad(ColorSetting setting) {
        this.color = setting::get;
        this.setting = setting;
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int qx = x + w - 20, qy = y + 2, qw =  20, qh = h - 4;

        //Renderer2D.checker(graphics, qx, qy, qw, qh);
        Renderer2D.quadWH(graphics, qx, qy, qw, qh, color.get());
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        System.out.println("QUAD click button=" + button + " setting=" + setting);
        //if (setting == null) return false;

        if (button == InputConstants.MOUSE_BUTTON_LEFT) WidgetScreen.open(new ColorSettingScreen(mc.gui.screen(), setting));
        else if (button == InputConstants.MOUSE_BUTTON_RIGHT) setting.reset();
        else return false;

        return true;
    }
}
