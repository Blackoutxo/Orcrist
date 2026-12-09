/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.gui.widget;

import me.blackout.orcrist.gui.WidgetScreen;
import me.blackout.orcrist.utils.Utils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;

public abstract class Widget {
    protected int x, y, w, h;
    private boolean focused;

    private WidgetScreen screen;

    public void setBound(int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    public boolean contains(double mouseX, double mouseY) {
        return Utils.hovered(mouseX, mouseY, this.x, this.y, w, h);
    }

    public abstract void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY);

    public boolean mouseClicked(double mouseX, double mouseY, int button) { return false; }
    public void mouseDragged(double mouseX, double mouseY) {}
    public void mouseReleased() {}
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) { return false; }

    public boolean keyPressed(KeyEvent event) { return false; }
    public boolean charTyped(CharacterEvent event) { return false; }

    public boolean wantsTextInput() { return false; }
    public boolean focused() { return focused; }
    public void onFocusChange(boolean focused) { this.focused = focused; }

    protected void focus() { if (screen != null) screen.focusWidget(this); }

    public final void attach(WidgetScreen screen) { this.screen = screen; }
}
