package dev.sk;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;

public class PotionScreen extends Screen {
    private static final int PER_PAGE = 12;
    private static int page, level = 1;
    private final Screen parent;

    public PotionScreen(Screen parent) {
        super(Component.literal("藥水效果（右上角輸入等級 1-256）"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Config c = SurvivalKit.config;
        var all = BuiltInRegistries.MOB_EFFECT.listElements().toList();
        int pages = (all.size() + PER_PAGE - 1) / PER_PAGE;
        page = Math.floorMod(page, pages);
        int x = width / 2 - 150, y = height / 2 - 112;

        EditBox box = new EditBox(font, x + 250, y + 24, 50, 18, Component.literal("level"));
        box.setMaxLength(3);
        box.setValue(Integer.toString(level));
        box.setResponder(s -> {
            try { level = Math.max(1, Math.min(256, Integer.parseInt(s))); } catch (NumberFormatException ignored) { }
        });
        addRenderableWidget(box);

        for (int i = page * PER_PAGE; i < Math.min(all.size(), (page + 1) * PER_PAGE); i++) {
            var effect = all.get(i);
            String id = effect.key().identifier().toString();
            int n = i - page * PER_PAGE;
            Integer on = c.effects.get(id);
            Component label = Component.literal(on == null ? "" : "§a[" + on + "] ")
                    .append(effect.value().getDisplayName());
            addRenderableWidget(Button.builder(label, b -> {
                // same level again = off, different level = change
                Integer old = c.effects.remove(id);
                if (old != null) SurvivalKit.removals.add(id);
                if (old == null || old != level) c.effects.put(id, level);
                rebuildWidgets();
            }).bounds(x + (n % 2) * 152, y + 46 + (n / 2) * 22, 148, 20).build());
        }

        int by = y + 184;
        addRenderableWidget(Button.builder(Component.literal("上一頁"), b -> { page--; rebuildWidgets(); })
                .bounds(x, by, 72, 20).build());
        addRenderableWidget(Button.builder(Component.literal("下一頁"), b -> { page++; rebuildWidgets(); })
                .bounds(x + 76, by, 72, 20).build());
        addRenderableWidget(Button.builder(Component.literal("全部清除"), b -> {
            SurvivalKit.removals.addAll(c.effects.keySet());
            c.effects.clear();
            rebuildWidgets();
        }).bounds(x + 152, by, 72, 20).build());
        addRenderableWidget(Button.builder(Component.literal("返回"), b -> onClose())
                .bounds(x + 228, by, 72, 20).build());
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta);
        int x = width / 2 - 158, y = height / 2 - 112;
        Ui.panel(g, x, y, 316, 212);
        g.drawCenteredString(font, title, width / 2, y + 6, 0xFFFFFFFF);
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void removed() { SurvivalKit.config.save(); }
}
