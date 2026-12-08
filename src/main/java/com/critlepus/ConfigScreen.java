package com.critlepus;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class ConfigScreen extends Screen {
    public ConfigScreen() {
        super(Text.literal("Critical & Lepus"));
    }

    @Override
    protected void init() {
        Config c = Config.get();
        int colW = 150, gap = 10, row = 22, top = 40;
        int left = width / 2 - colW - gap / 2;
        int right = width / 2 + gap / 2;

        column(left, top, colW, row, "Critical counter",
                () -> c.critEnabled, v -> c.critEnabled = v,
                () -> c.critX, v -> c.critX = (float) v,
                () -> c.critY, v -> c.critY = (float) v,
                () -> c.critScale, v -> c.critScale = (float) v,
                () -> c.critColor, v -> c.critColor = v);

        column(right, top, colW, row, "Lepus timer",
                () -> c.lepusEnabled, v -> c.lepusEnabled = v,
                () -> c.lepusX, v -> c.lepusX = (float) v,
                () -> c.lepusY, v -> c.lepusY = (float) v,
                () -> c.lepusScale, v -> c.lepusScale = (float) v,
                () -> c.lepusColor, v -> c.lepusColor = v);

        int by = top + row * 5 + 8;
        int w3 = 100;
        int x0 = width / 2 - (w3 * 3 + 10) / 2;

        addDrawableChild(ButtonWidget.builder(styleLabel(c), b -> {
            c.style = (c.style + 1) % Config.STYLE_NAMES.length;
            b.setMessage(styleLabel(c));
        }).dimensions(x0, by, w3, 20).build());

        addDrawableChild(ButtonWidget.builder(onOff("Background", c.background), b -> {
            c.background = !c.background;
            b.setMessage(onOff("Background", c.background));
        }).dimensions(x0 + w3 + 5, by, w3, 20).build());

        addDrawableChild(ButtonWidget.builder(onOff("Players only", c.playersOnly), b -> {
            c.playersOnly = !c.playersOnly;
            b.setMessage(onOff("Players only", c.playersOnly));
        }).dimensions(x0 + (w3 + 5) * 2, by, w3, 20).build());

        int by2 = by + row + 4;
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset counter & timer"), b -> State.resetAll())
                .dimensions(width / 2 - colW - gap / 2, by2, colW, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(width / 2 + gap / 2, by2, colW, 20).build());
    }

    private void column(int x, int y, int w, int row, String name,
                        BooleanSupplier en, Consumer<Boolean> setEn,
                        DoubleSupplier gx, DoubleConsumer sx,
                        DoubleSupplier gy, DoubleConsumer sy,
                        DoubleSupplier gs, DoubleConsumer ss,
                        IntSupplier gc, IntConsumer sc) {
        addDrawableChild(ButtonWidget.builder(onOff(name, en.getAsBoolean()), b -> {
            setEn.accept(!en.getAsBoolean());
            b.setMessage(onOff(name, en.getAsBoolean()));
        }).dimensions(x, y, w, 20).build());

        addDrawableChild(new ValueSlider(x, y + row, w, 20, "Left/Right", 0, 1, gx.getAsDouble(), sx,
                v -> (int) Math.round(v * 100) + "%"));
        addDrawableChild(new ValueSlider(x, y + row * 2, w, 20, "Up/Down", 0, 1, gy.getAsDouble(), sy,
                v -> (int) Math.round(v * 100) + "%"));
        addDrawableChild(new ValueSlider(x, y + row * 3, w, 20, "Size", 0.5, 3.0, gs.getAsDouble(), ss,
                v -> String.format("%.1fx", v)));

        addDrawableChild(ButtonWidget.builder(colorLabel(gc.getAsInt()), b -> {
            sc.accept((gc.getAsInt() + 1) % Config.COLORS.length);
            b.setMessage(colorLabel(gc.getAsInt()));
        }).dimensions(x, y + row * 4, w, 20).build());
    }

    private static Text onOff(String label, boolean on) {
        return Text.literal(label + ": " + (on ? "ON" : "OFF"));
    }

    private static Text styleLabel(Config c) {
        return Text.literal("Font: " + Config.STYLE_NAMES[c.style]);
    }

    private static Text colorLabel(int i) {
        return Text.literal("Color: " + Config.COLOR_NAMES[i]);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 16, 0xFFFFFFFF);
        Hud.render(ctx); // live preview of where the HUD sits
    }

    @Override
    public void removed() {
        Config.save();
    }

    private static class ValueSlider extends SliderWidget {
        private final String label;
        private final double min, max;
        private final DoubleConsumer onChange;
        private final java.util.function.Function<Double, String> fmt;

        ValueSlider(int x, int y, int w, int h, String label, double min, double max, double current,
                    DoubleConsumer onChange, java.util.function.Function<Double, String> fmt) {
            super(x, y, w, h, Text.empty(), (current - min) / (max - min));
            this.label = label;
            this.min = min;
            this.max = max;
            this.onChange = onChange;
            this.fmt = fmt;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal(label + ": " + fmt.apply(min + value * (max - min))));
        }

        @Override
        protected void applyValue() {
            onChange.accept(min + value * (max - min));
        }
    }
}
