/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.gui.screen;

import me.blackout.orcrist.gui.GuiRenderer;
import me.blackout.orcrist.gui.WidgetScreen;
import me.blackout.orcrist.gui.widget.WColorQuad;
import me.blackout.orcrist.gui.widget.WSlider;
import me.blackout.orcrist.gui.widget.WTable;
import me.blackout.orcrist.settings.ColorSetting;
import me.blackout.orcrist.systems.Config;
import me.blackout.orcrist.utils.Utils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.awt.*;

import static me.blackout.orcrist.Orcrist.mc;

public class ColorSettingScreen extends WidgetScreen {
    private static final String[] Channels = {"R", "G", "B", "A"};

    private static final int PW = 170, PH = 156;

    private final ColorSetting setting;
    private final Color original;
    private final GuiRenderer renderer = new GuiRenderer();

    private WTable table;

    public ColorSettingScreen(Screen parent, ColorSetting setting) {
        super(Component.literal("Pick Color"), parent);
        this.setting = setting;
        this.original = setting.get();
    }

    @Override
    protected void build() {
        Utils.setHook(on -> mc.onTextInputFocusChange(this, on));

        table = add(new WTable(renderer, 0.15));
        table.add("", new WColorQuad(setting::get));

        for (int i = 0; i < Channels.length; i++) {
            int channel = i;

            table.add(Channels[i], new WSlider(0, 255, 0,
                    () -> get(channel),
                    v -> set(channel, (int) Math.round(v)),
                    () -> setting.set(original)));
        }
    }

    @Override
    protected void layout() {
        table.setBound(left() + 8, top() + 2, PW - 16, PH - 30);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {

    }

    private int top() { return (height - PH) / 2; }
    private int left() { return (width - PW) / 2; }

    private int get(int channel) {
        Color c = setting.get();
        return switch (channel) {
            case 0 -> c.getRed();
            case 1 -> c.getGreen();
            case 2 -> c.getBlue();
            default -> c.getAlpha();
        };
    }

    private void set(int channel, int value) {
        Color c = setting.get();
        int[] rgba = {c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha()};
        rgba[channel] = Math.max(0, Math.min(255, value));

        setting.set(new Color(rgba[0], rgba[1], rgba[2], rgba[3]));
    }

    @Override
    protected void onClosed() {
        Config.save();
    }
}
