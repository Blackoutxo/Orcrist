/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.gui.screen;

import me.blackout.orcrist.gui.GuiRenderer;
import me.blackout.orcrist.gui.WidgetScreen;
import me.blackout.orcrist.gui.utils.GuiValues;
import me.blackout.orcrist.gui.widget.WColorQuad;
import me.blackout.orcrist.gui.widget.WRainbowQuad;
import me.blackout.orcrist.gui.widget.WSlider;
import me.blackout.orcrist.gui.widget.WTable;
import me.blackout.orcrist.renderer.Renderer2D;
import me.blackout.orcrist.settings.ColorSetting;
import me.blackout.orcrist.systems.Systems;
import me.blackout.orcrist.utils.Utils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.awt.*;

import static me.blackout.orcrist.Orcrist.mc;

public class ColorSettingScreen extends WidgetScreen {
    private static final String[] Channels = {"R", "G", "B", "A"};

    private static final int PW = 170, PH = 300;

    private final ColorSetting setting;
    private final Color original;
    private final GuiRenderer renderer = new GuiRenderer();

    private WTable table;

    private WRainbowQuad picker;

    public ColorSettingScreen(Screen parent, ColorSetting setting) {
        super(Component.literal("Pick Color"), parent);
        this.setting = setting;
        this.original = setting.get();
    }

    @Override
    protected void build() {
        Utils.setHook(on -> mc.onTextInputFocusChange(this, on));

        picker = add(new WRainbowQuad(setting));

        table = add(new WTable(renderer, 0.15));
        table.add("Color", new WColorQuad(setting::get));

        for (int i = 0; i < Channels.length; i++) {
            int channel = i;

            table.add(Channels[i], new WSlider(0, 255, 0,
                    () -> setting.channel(channel),
                    v -> setting.setChannel(channel, (int) Math.round(v)),
                    () -> setting.set(original)));
        }
    }

    @Override
    protected void layout() {
        picker.setBound(left() + 8, top() + 24, PW - 16, 136);
        table.setBound(left() + 8, top() + 28 + 136, PW - 16, PH - 10);
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        Renderer2D.quadRounded(graphics, left() + 1, top() + 1, PW + 1, PH + 1, 4, new Color(13, 14, 16, 189));
        Renderer2D.quadRounded(graphics, left(), top(), PW, PH, 4, GuiValues.CARD);

        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }

    private int top() { return (height - PH) / 2; }
    private int left() { return (width - PW) / 2; }

    @Override
    protected void onClosed() {
        Systems.save();
    }
}
