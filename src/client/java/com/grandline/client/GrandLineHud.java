package com.grandline.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public class GrandLineHud {
    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        Font font = mc.font;
        int x = 10;
        int y = graphics.guiHeight() - 62;
        int w = 148;
        int h = 52;

        // Translucent dark navy panel
        graphics.fill(x, y, x + w, y + h, 0xA8101824);
        graphics.fill(x, y, x + w, y + 1, 0xFFF2C23A);

        String fruitLine = ClientPlayerState.devilFruit.getDisplayName();
        String moveLine = "[Z] " + ClientPlayerState.devilFruit.getTechniqueName(ClientPlayerState.selectedTechnique);
        if (ClientPlayerState.cooldownTicks > 0) {
            moveLine += " (" + String.format("%.1fs", ClientPlayerState.cooldownTicks / 20.0) + ")";
        }

        graphics.drawString(font, fruitLine, x + 6, y + 5, 0xFFFFFFFF, true);
        graphics.drawString(font, moveLine, x + 6, y + 16, 0xFFFFD566, true);

        // Energy bar
        int barX = x + 6;
        int barY = y + 28;
        int barW = w - 12;
        int barH = 6;
        graphics.fill(barX, barY, barX + barW, barY + barH, 0xFF2B3340);
        int fillW = (int) ((ClientPlayerState.energy / 100.0) * barW);
        graphics.fill(barX, barY, barX + fillW, barY + barH, 0xFF39C6F5);

        String footer = "B:" + ClientPlayerState.belly + "  $" + ClientPlayerState.bounty;
        if (ClientPlayerState.armamentActive) footer += "  [ARM]";
        if (ClientPlayerState.observationActive) footer += "  [OBS]";
        graphics.drawString(font, footer, x + 6, y + 38, 0xFFD9E6F2, true);
    }
}
