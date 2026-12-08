package com.critlepus;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.joml.Matrix3x2fStack;

public final class Hud {
    private Hud() {}

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        Config c = Config.get();

        if (c.critEnabled) {
            draw(ctx, mc, c, "Critical: " + State.hits + "/" + c.critMax, c.critX, c.critY, c.critScale, c.critColor);
        }
        if (c.lepusEnabled) {
            long left = State.lepusEndsAt - System.currentTimeMillis();
            String s = left <= 0 ? "Lepus: READY" : String.format("Lepus: %.1fs", left / 1000.0);
            int color = left <= 0 ? 4 : c.lepusColor; // green when ready
            draw(ctx, mc, c, s, c.lepusX, c.lepusY, c.lepusScale, color);
        }
    }

    private static void draw(DrawContext ctx, MinecraftClient mc, Config c, String s,
                             float fx, float fy, float scale, int colorIndex) {
        TextRenderer tr = mc.textRenderer;
        MutableText t = Text.literal(s);
        switch (c.style) {
            case 1 -> t.formatted(Formatting.BOLD);
            case 2 -> t.formatted(Formatting.ITALIC);
            case 3 -> t.formatted(Formatting.BOLD, Formatting.ITALIC);
            default -> {}
        }
        int pad = 3;
        int w = tr.getWidth(t);
        int h = tr.fontHeight;
        float boxW = (w + pad * 2) * scale;
        float boxH = (h + pad * 2) * scale;
        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();
        float x = Math.max(0, Math.min(fx * sw, sw - boxW));
        float y = Math.max(0, Math.min(fy * sh, sh - boxH));

        Matrix3x2fStack m = ctx.getMatrices();
        m.pushMatrix();
        m.translate(x, y);
        m.scale(scale, scale);
        if (c.background) ctx.fill(0, 0, w + pad * 2, h + pad * 2, 0x90000000);
        int rgb = Config.COLORS[Math.floorMod(colorIndex, Config.COLORS.length)];
        ctx.drawText(tr, t, pad, pad, 0xFF000000 | rgb, true);
        m.popMatrix();
    }
}
