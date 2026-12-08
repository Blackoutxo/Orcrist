/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.gui;

import me.blackout.orcrist.gui.widget.Widget;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

import static me.blackout.orcrist.Orcrist.mc;

public abstract class WidgetScreen extends Screen {

    protected final Screen parent;

    private final List<Widget> widgets = new ArrayList<>();
    private Widget pressed;
    private Widget focused;
    private boolean closed;

    protected WidgetScreen(Component title, Screen parent) {
        super(title);
        this.parent = parent;
    }

    protected abstract void build();
    protected abstract void layout();
    protected abstract void onClosed();

    protected <T extends Widget> T add(T widget) {
        widget.attach(this);
        widgets.add(widget);
        return widget;
    }

    public static void open(Screen screen) {
        mc.setScreenAndShow(screen);
    }

    @Override
    protected void init() {
        setFocus(null);
        pressed = null;
        widgets.clear();
        build();
        layout();
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        for (Widget widget : widgets) widget.render(graphics, mouseX, mouseY);
    }

    public void focusWidget(Widget widget) { setFocus(widget); }

    private void setFocus(Widget widget) {
        if (focused == widget) return;
        if (focused != null) focused.onFocusChange(false);
        focused = widget;
        if (focused != null) focused.onFocusChange(true);
        mc.onTextInputFocusChange(this, focused != null && focused.wantsTextInput());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean click) {
        for (int i = widgets.size() - 1; i >= 0; i--) {
            Widget widget = widgets.get(i);
            if (!widget.contains(event.x(), event.y())) continue;

            if (widget.mouseClicked(event.x(), event.y(), event.button())) {
                pressed = widget;
                setFocus(widget);
                return true;
            }
        }

        setFocus(null);
        return super.mouseClicked(event, click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        for (int i = widgets.size() - 1; i >= 0; i--) {
            Widget widget = widgets.get(i);
            if (widget.contains(mouseX, mouseY) && widget.mouseScrolled(mouseX, mouseY, scrollY)) return true;
        }

        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (pressed == null) return super.mouseReleased(event);
        pressed.mouseReleased();
        pressed = null;
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double x, double y) {
        if (pressed == null) return super.mouseDragged(event, x, y);
        pressed.mouseDragged(x, y);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (focused != null && focused.keyPressed(event)) return true;

        for (int i = widgets.size() - 1; i >= 0; i--) {
            Widget widget = widgets.get(i);
            if (widget != focused && widget.keyPressed(event)) return true;
        }

        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (focused != null && focused.charTyped(event)) return true;
        return super.charTyped(event);
    }

    @Override
    public void onClose() {
        open(parent);
    }

    @Override
    public void removed() {
        if (closed) return;
        closed = true;

        setFocus(null);
        onClosed();
        super.removed();
    }
}
