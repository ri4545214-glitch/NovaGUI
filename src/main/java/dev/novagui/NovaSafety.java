package dev.novagui;

import net.minecraft.client.Minecraft;

/**
 * Fair-play guard: restricted gameplay advantages are disabled on multiplayer servers.
 * This is a compliance safeguard, not an anti-cheat bypass or ban guarantee.
 */
public final class NovaSafety {
    private NovaSafety() {}

    public static boolean isMultiplayer(Minecraft client) {
        return client != null && client.level != null && !client.isLocalServer();
    }

    public static void enforce(Minecraft client) {
        if (!isMultiplayer(client)) return;

        boolean changed = NovaConfig.esp || NovaConfig.aimbot || NovaConfig.autoMace
                || NovaConfig.shieldBreaker || NovaConfig.maceAim
                || NovaConfig.sprint || NovaConfig.fullbright;

        NovaConfig.esp = false;
        NovaConfig.aimbot = false;
        NovaConfig.autoMace = false;
        NovaConfig.shieldBreaker = false;
        NovaConfig.maceAim = false;
        NovaConfig.sprint = false;
        NovaConfig.fullbright = false;

        if (changed) NovaConfig.save();
    }
}
