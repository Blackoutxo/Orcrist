/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.gui;

import me.blackout.orcrist.gui.theme.OrcristGuiTheme;
import me.blackout.orcrist.gui.utils.GuiValues;
import me.blackout.orcrist.systems.Systems;
import me.blackout.orcrist.utils.Utils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import static me.blackout.orcrist.Orcrist.mc;

public class GUI extends Screen {
    private OrcristGuiTheme panel;
    private final Screen parent;

    public GUI(Screen parent) {
        super(Component.literal("Orcrist"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Utils.setHook(this::setTextInput);
        if (panel != null) return;
        panel = new OrcristGuiTheme(this, width / 2 - GuiValues.UI_W / 2, height / 2 - GuiValues.UI_H / 2);
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        Utils.beginFrame();
        panel.render(graphics, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(@NotNull MouseButtonEvent event, boolean doubleClick) {
        if (panel.mouseClicked(event.x(), event.y(), event.button())) return true;
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(@NotNull MouseButtonEvent event, double dragX, double dragY) {
        return panel.mouseDragged(dragX, dragY) || super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(@NotNull MouseButtonEvent event) {
        panel.mouseReleased();
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        panel.mouseScrolled(mouseX, mouseY, scrollY);
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return panel.keyPressed(event) || super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return panel.charTyped(event) || super.charTyped(event);
    }

    public void setTextInput(boolean on) {
        mc.onTextInputFocusChange(this, on);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        Systems.save();
        mc.gui.setScreen(parent);
        super.onClose();
    }

    @Override
    public void removed() {
        Utils.set(false);
        super.removed();
    }
}
