package dev.novagui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.DeltaTracker;

public final class NovaHud {
    private NovaHud() {}

    public static void render(GuiGraphics graphics, DeltaTracker tickCounter) {
        if (!NovaConfig.hud) return;

        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || client.options.hideGui) return;

        var player = client.player;
        String[] lines = {
                "NOVA  |  " + client.getFps() + " FPS",
                "XYZ  " + player.getBlockX() + "  /  " + player.getBlockY() + "  /  " + player.getBlockZ(),
                "HP  " + Math.round(player.getHealth()) + "   FOOD  " + player.getFoodData().getFoodLevel()
        };

        int left = 8, top = 8, width = 150, height = lines.length * 12 + 8;
        graphics.fill(left, top, left + width, top + height, 0xB9101420);
        graphics.fill(left, top, left + 2, top + height, NovaConfig.accent);
        for (int i = 0; i < lines.length; i++) {
            graphics.drawString(client.font, lines[i], left + 7, top + 5 + i * 12,
                    i == 0 ? NovaConfig.accent : 0xFFF0F4FC, true);
        }
    }
}
