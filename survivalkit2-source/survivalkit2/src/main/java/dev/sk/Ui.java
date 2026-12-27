package dev.sk;

import net.minecraft.client.gui.GuiGraphics;

final class Ui {
    static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF3DD6C6);
        g.fill(x, y, x + w, y + h, 0xF0141A24);
        g.fill(x, y, x + w, y + 20, 0xFF1F2A3A);
    }
}
