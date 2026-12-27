package dev.sk;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleConsumer;

public class MenuScreen extends Screen {
    public MenuScreen() { super(Component.literal("SurvivalKit 2")); }

    @Override
    protected void init() {
        Config c = SurvivalKit.config;
        int x = width / 2 - 150, y = height / 2 - 112;
        toggle(x, y + 26, "飛行", () -> c.flight, () -> c.flight = !c.flight);
        toggle(x + 152, y + 26, "NoClip", () -> c.noclip, () -> c.noclip = !c.noclip);
        y += 50;
        row(x, y, "飛行速度", 1, 10, c.fly, v -> c.fly = v);
        row(x, y += 22, "移動速度", 1, 10, c.move, v -> c.move = v);
        row(x, y += 22, "游泳速度", 1, 10, c.swim, v -> c.swim = v);
        row(x, y += 22, "跳躍力道", 1, 10, c.jump, v -> c.jump = v);
        row(x, y += 22, "挖掘速度", 1, 10, c.mine, v -> c.mine = v);
        row(x, y += 22, "飢餓消耗", 1, 10, c.hunger, v -> c.hunger = v);
        row(x, y += 22, "受傷倍率", 0, 1, c.damage, v -> c.damage = v);
        y += 24;
        addRenderableWidget(Button.builder(Component.literal("藥水效果"), b -> minecraft.setScreen(new PotionScreen(this)))
                .bounds(x, y, 98, 20).build());
        addRenderableWidget(Button.builder(Component.literal("更改快捷鍵"), b -> minecraft.setScreen(new KeyBindsScreen(this, minecraft.options)))
                .bounds(x + 101, y, 98, 20).build());
        addRenderableWidget(Button.builder(Component.literal("重設倍率"), b -> {
            c.fly = c.move = c.swim = c.jump = c.mine = c.hunger = c.damage = 1;
            rebuildWidgets();
        }).bounds(x + 202, y, 98, 20).build());
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta);
        int x = width / 2 - 158, y = height / 2 - 112;
        Ui.panel(g, x, y, 316, 224);
        g.drawCenteredString(font, title, width / 2, y + 6, 0xFFFFFFFF);
    }

    private void toggle(int x, int y, String name, BooleanSupplier get, Runnable flip) {
        addRenderableWidget(Button.builder(label(name, get), b -> {
            flip.run();
            b.setMessage(label(name, get));
        }).bounds(x, y, 148, 20).build());
    }

    private static Component label(String name, BooleanSupplier get) {
        return Component.literal(name + (get.getAsBoolean() ? "：§a開啟" : "：§7關閉"));
    }

    private static String text(double v) {
        return v == Math.rint(v) ? Long.toString((long) v) : Double.toString(v);
    }

    /** Slider for the common range, text box on the right for any value. */
    private void row(int x, int y, String name, double min, double max, double now, DoubleConsumer set) {
        double limit = max <= 1 ? 1 : Config.MAX;
        EditBox box = new EditBox(font, x + 240, y, 60, 20, Component.literal(name));
        box.setMaxLength(8);
        box.setValue(text(now));
        Slider slider = new Slider(x, y, name, min, max, now, v -> {
            set.accept(v);
            box.setValue(text(v));
        });
        box.setResponder(s -> {
            try {
                double v = Double.parseDouble(s);
                if (v >= min && v <= limit) {
                    set.accept(v);
                    slider.show(v);
                }
            } catch (NumberFormatException ignored) { }
        });
        addRenderableWidget(slider);
        addRenderableWidget(box);
    }

    private static class Slider extends AbstractSliderButton {
        private final String name;
        private final double min, max;
        private final DoubleConsumer set;
        private double shown;

        Slider(int x, int y, String name, double min, double max, double now, DoubleConsumer set) {
            super(x, y, 236, 20, Component.empty(), clamp((now - min) / (max - min)));
            this.name = name;
            this.min = min;
            this.max = max;
            this.set = set;
            show(now);
        }

        private static double clamp(double v) { return Math.max(0, Math.min(1, v)); }

        void show(double v) {
            shown = v;
            value = clamp((v - min) / (max - min));
            updateMessage();
        }

        @Override protected void updateMessage() {
            if (name != null) setMessage(Component.literal(name + "：" + text(shown) + "x"));
        }

        @Override protected void applyValue() {
            shown = Math.round((min + value * (max - min)) * 10) / 10.0;
            set.accept(shown);
        }
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void removed() { SurvivalKit.config.save(); }
}
