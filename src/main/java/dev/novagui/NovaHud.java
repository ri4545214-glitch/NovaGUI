package dev.novagui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.DeltaTracker;

import java.util.ArrayList;
import java.util.List;

public final class NovaHud {
    private NovaHud() {}

    public static void render(GuiGraphics graphics, DeltaTracker tickCounter) {
        if (!NovaConfig.hud) return;

        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || client.options.hideGui) return;

        var player = client.player;
        List<String> lines = new ArrayList<>();
        lines.add("NOVA  |  " + client.getFps() + " FPS");
        lines.add("XYZ  " + player.getBlockX() + "  /  " + player.getBlockY() + "  /  " + player.getBlockZ());
        lines.add("HP  " + Math.round(player.getHealth()) + "   FOOD  " + player.getFoodData().getFoodLevel());
        if (NovaConfig.extraWatermark) lines.add("✦ NOVA CLIENT");
        if (NovaConfig.extraDirection) lines.add("FACING  " + player.getDirection().getName().toUpperCase(java.util.Locale.ROOT));
        if (NovaConfig.extraClock) lines.add("WORLD TIME  " + (client.level.getDayTime() % 24000L));
        if (NovaConfig.extraArmor) lines.add("ARMOR  " + player.getArmorValue() + " / 20");
        if (NovaConfig.extraEffects) lines.add("ACTIVE EFFECTS  " + player.getActiveEffects().size());
        if (NovaConfig.extraTarget && client.crosshairPickEntity != null)
            lines.add("TARGET  " + client.crosshairPickEntity.getName().getString());
        if (NovaConfig.extraKeys) lines.add("KEYS  " + (client.options.keyUp.isDown() ? "W" : "-") + " "
                + (client.options.keyLeft.isDown() ? "A" : "-") + " "
                + (client.options.keyDown.isDown() ? "S" : "-") + " "
                + (client.options.keyRight.isDown() ? "D" : "-"));
        if (NovaConfig.extraWorld) lines.add("WORLD  " + client.level.dimension().location().getPath());
        if (NovaConfig.extraSpeed) lines.add("MOTION  " + String.format(java.util.Locale.ROOT, "%.2f",
                player.getDeltaMovement().horizontalDistance()));
        if (NovaConfig.extraCoords) lines.add("BLOCK  " + player.blockPosition().toShortString());
        if (NovaConfig.hudSpeed) {
            double speed = Math.sqrt(player.getDeltaMovement().x * player.getDeltaMovement().x
                    + player.getDeltaMovement().z * player.getDeltaMovement().z) * 20.0;
            lines.add(String.format(java.util.Locale.ROOT, "SPEED  %.1f BPS", speed));
        }

        int left = 8, top = 8, width = 190, height = lines.size() * 12 + 8;
        graphics.fill(left, top, left + width, top + height, 0xC9101420);
        graphics.fill(left, top, left + 2, top + height, NovaConfig.accent);
        graphics.fill(left + 2, top, left + width, top + 1, 0x553296FF);
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(client.font, lines.get(i), left + 8, top + 5 + i * 12,
                    i == 0 ? NovaConfig.accent : 0xFFF0F4FC, true);
        }
    }
}
