/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.renderer;

import com.google.gson.JsonPrimitive;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

import java.awt.*;

import static me.blackout.orcrist.Orcrist.mc;

public class Renderer2D {
    private static final Color CHECKER_LIGHT = new Color(255, 255, 255);
    private static final Color CHECKER_DARk = new Color(192, 192, 192);

    // Icons
    private static final Identifier ARROW = Identifier.fromNamespaceAndPath("orcrist", "icons/elements/arrow.png");
    private static final Identifier CIRCLE = Identifier.fromNamespaceAndPath("orcrist", "icons/elements/circle.png");
    private static final Identifier TRIANGLE = Identifier.fromNamespaceAndPath("orcrist", "icons/elements/triangle.png");

    // Corners
    public static final int TOP_LEFT = 1, TOP_RIGHT = 2, BOTTOM_LEFT = 4, BOTTOM_RIGHT = 8;
    public static final int TOP = TOP_LEFT | TOP_RIGHT;
    public static final int BOTTOM = BOTTOM_LEFT | BOTTOM_RIGHT;
    public static final int LEFT = TOP_LEFT | BOTTOM_LEFT;
    public static final int RIGHT = TOP_RIGHT | BOTTOM_RIGHT;
    public static final int ALL = TOP | BOTTOM;

    // Text
    private static final Style style = Style.EMPTY.withFont(
            FontDescription.CODEC
                    .parse(JsonOps.INSTANCE, new JsonPrimitive("orcrist:spacegrotesk"))
                    .result()
                    .orElseThrow()
    );

    private static Component styled(String text) {
        return Component.literal(text).setStyle(style);
    }

    public static void text(GuiGraphicsExtractor graphics, String text, int x, int y, Color color) {
        graphics.text(mc.font, styled(text), x, y, color.getRGB());
    }

    // Texture icon
    public static void icon(GuiGraphicsExtractor graphics, Identifier tex, int texSize, double x, double y, double size, float rotation, Color color) {
        graphics.pose().pushMatrix();
        graphics.pose().translate((float) x, (float) y);
        graphics.pose().rotate((float) Math.toRadians(rotation));
        float s = (float) (size / texSize);

        graphics.pose().scale(s, s);
        graphics.pose().translate(-texSize / 2f, -texSize / 2f);

        graphics.blit(RenderPipelines.GUI_TEXTURED, tex, 0, 0, 0, 0, texSize, texSize, texSize, texSize, color.getRGB());

        graphics.pose().popMatrix();
    }

    public static void arrow(GuiGraphicsExtractor graphics, double x, double y, double size, float rotation, Color color) {
        icon(graphics, ARROW, 32, x, y, size, rotation, color);
    }

    public static void circle(GuiGraphicsExtractor graphics, double x, double y, double size, Color color) {
        icon(graphics, CIRCLE, 64, x, y, size, 0, color);
    }

    public static void triangle(GuiGraphicsExtractor graphics, double x, double y, double size, float rotation, Color color) {
        icon(graphics, TRIANGLE, 128, x, y, size, rotation, color);
    }

    // Checker board
    public static void checker(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        checker(graphics, x, y, width, height, 4);
    }

    public static void checker(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int size) {
        quadWH(graphics, x, y, width, height, CHECKER_LIGHT);

        for (int row = 0; row * size < height; row++) {
            int y1 = y + row * size;
            int y2 = Math.min(y1 + size, y + height);

            for (int col = (row & 1) == 0 ? 1 : 0; col * size < width; col += 2) {
                 int x1 = x + col * size;
                 quad(graphics, x1, y1, Math.min(x1 + size, x + width), y2, CHECKER_DARk);
            }
        }
    }

    // Rounded corners quads
    public static void quadRoundedH(GuiGraphicsExtractor graphics, int x, int y, int width, int height, double round, Color color) {
        circle(graphics, x, y + height / round, height, color);
        circle(graphics, x + width, y + height / round, height, color);
        quadWH(graphics, x, y, width, height, color);
    }

    public static void quadRounded(GuiGraphicsExtractor graphics, int x, int y, int width, int height, double radius, Color color) {
        quadRounded(graphics, x, y, width, height, ALL, radius, color);
    }

    public static void quadRounded(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int corners, double radius, Color color) {
        int r = (int) (Math.round(Math.min(radius, Math.min(width, height)/ 2.0)));

        if (r <= 0) {
            quadWH(graphics, x, y, width, height, color);
            return;
        }

        quadWH(graphics, x + r, y, width - r * 2, height, color);
        quadWH(graphics, x, y + r, r, height - r * 2, color);
        quadWH(graphics, x + width - r, y + r, r, height - r * 2, color);

        cornerOrSquare(graphics, x, y, r, 0, 0, (corners & TOP_LEFT) != 0, color);
        cornerOrSquare(graphics, x + width - r, y, r, 1, 0, (corners & TOP_RIGHT) != 0, color);
        cornerOrSquare(graphics, x, y + height - r, r, 0, 1, (corners & BOTTOM_LEFT) != 0, color);
        cornerOrSquare(graphics, x + width - r, y + height - r, r, 1, 1, (corners & BOTTOM_RIGHT) != 0, color);
    }

    private static void cornerOrSquare(GuiGraphicsExtractor graphics, int x, int y, int r, int flipX, int flipY, boolean round, Color color) {
        if (round) corner(graphics, x, y, r, flipX, flipY, color);
        else quadWH(graphics, x, y, r, r, color);
    }

    private static void corner(GuiGraphicsExtractor graphics, int x, int y, int radius, int qx, int qy, Color color) {
        final int tex = 64, half_tex = tex / 2;

        graphics.pose().pushMatrix();
        graphics.pose().translate((float) x, (float) y);
        graphics.pose().scale(radius / (float) half_tex, radius / (float) half_tex);

        graphics.blit(RenderPipelines.GUI_TEXTURED, CIRCLE, 0, 0, qx * half_tex, qy * half_tex, half_tex, half_tex, tex, tex, color.getRGB());

        graphics.pose().popMatrix();
    }

    // Lines
    public static void drawHorizontalLine(GuiGraphicsExtractor graphics, int x, int fromY, int toY, Color color) {
        graphics.horizontalLine(x, fromY, toY, color.getRGB());
    }

    public static void drawVerticalLine(GuiGraphicsExtractor graphics, int x, int fromY, int toY, Color color) {
        graphics.verticalLine(x, fromY, toY, color.getRGB());
    }

    // Quads
    public static void quadWH(GuiGraphicsExtractor graphics, int x, int y, int width, int height, Color color) {
        quad(graphics, x, y, x + width, y + height, color);
    }

    public static void quad(GuiGraphicsExtractor graphics, int x1, int y1, int x2, int y2, Color color) {
        int ax = round(Math.min(x1, x2)), ay = round(Math.min(y1, y2));
        int bx = round(Math.max(x1, x2)), by = round(Math.max(y1, y2));
        graphics.fill(ax, ay, bx, by, color.getRGB());
    }

    public static void outlinedQuad(GuiGraphicsExtractor graphics, int x, int y, int width, int height, Color bgColor, Color outlineColor) {
        quad(graphics, x, y, x + width, y + height, bgColor);
        graphics.outline(x, y, width, height, outlineColor.getRGB());
    }

    public static void fill(GuiGraphicsExtractor graphics, int x1, int y1, int x2, int y2, Color color) {
        int ax = round(Math.min(x1, x2)), ay = round(Math.min(y1, y2));
        int bx = round(Math.min(x1, x2)), by = round(Math.min(y1, y2));
        graphics.fill(ax, ay, bx, by, color.getRGB());
    }

    // Gradients
    public static void verticalGradient(GuiGraphicsExtractor graphics, double x1, double y1, double x2, double y2, Color topColor, Color bottomColor) {
        graphics.fillGradient(round(x1), round(y1), round(x2), round(y2), topColor.getRGB(), bottomColor.getRGB());
    }

    public static void verticalGradient(GuiGraphicsExtractor graphics, double x1, double y1, double x2, double y2, double radius, int corner, Color topColor, Color bottomColor) {
        if (corner <= 0 || radius <= 0) {
            verticalGradient(graphics, x1, y1, x2, y2, topColor, bottomColor);
            return;
        }

        int left = round(Math.min(x1, x2)), right = round(Math.max(x1, x2));
        int top = round(Math.min(y1, y2)), bottom = round(Math.max(y1, y2));
        int w = right - left, h = bottom - top;

        if (w <= 0 || h <= 0) return;

        int r = (int) (Math.round(Math.min(radius, Math.min(w, h) / 2.0)));
        for (int i = 0; i < h; i++) {
            float t = h == 1 ? 0 : i / (float) (h - 1);
            int leftIns = 0, rightIns = 0;

            if (r > 0) {
                int fromBottom = h - 1 - i;

                if (i < r) {
                    int in = cornerInset(r, i);
                    if ((corner & TOP_LEFT) != 0) leftIns = Math.max(leftIns, in);
                    if ((corner & TOP_RIGHT) != 0) rightIns = Math.max(rightIns, in);
                }

                if (fromBottom < r) {
                    int in = cornerInset(r, fromBottom);
                    if ((corner & BOTTOM_LEFT) != 0) leftIns = Math.max(leftIns, in);
                    if ((corner & BOTTOM_RIGHT) != 0) rightIns = Math.max(rightIns, in);
                }
            }

            if (top + leftIns >= bottom + rightIns) continue;

            graphics.fill(left + leftIns, top + i, right - rightIns, top + i + 1, lerpColor(topColor.getRGB(), bottomColor.getRGB(), t));
        }
    }

    public static void horizontalGradient(GuiGraphicsExtractor graphics, double x1, double y1, double x2, double y2, Color leftColor, Color rightColor) {
        int left = round(Math.min(x1, x2)), right = round(Math.max(x1, x2));
        int top = round(Math.min(y1, y2)), bottom = round(Math.max(y1, y2));
        int w = right - left;

        if (w <= 0) return;

        for (int i = 0; i < w; i++) {
            float t = w == 1 ? 0f : i / (float) (w - 1);
            graphics.fill(left + i, top, left + i + 1, bottom, lerpColor(leftColor.getRGB(), rightColor.getRGB(), t));
        }
    }

    private static int cornerInset(int r, int d) {
        double dx = r - d - 0.5;
        return (int) Math.round(r - Math.sqrt(r * r - dx * dx));
    }

    // Scissors
    public static void startScissor(GuiGraphicsExtractor graphics, double x, double y, double width, double height) {
        graphics.enableScissor(round(x), round(y), round(x + width), round(y + height));
    }

    public static void stopScissor(GuiGraphicsExtractor graphics) {
        graphics.disableScissor();
    }

    // Helpers
    private static int round(double v) {
        return (int) Math.round(v);
    }

    private static int lerpColor(int a, int b, float t) {
        int aa = (a >>> 24) & 255, ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int ba = (b >>> 24) & 255, br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        return ((int) (aa + (ba - aa) * t) << 24)
                | ((int) (ar + (br - ar) * t) << 16)
                | ((int) (ag + (bg - ag) * t) << 8)
                |  (int) (ab + (bb - ab) * t);
    }
}
