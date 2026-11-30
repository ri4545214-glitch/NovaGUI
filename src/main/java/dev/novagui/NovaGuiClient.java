package dev.novagui;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class NovaGuiClient implements ClientModInitializer {
    public static final String MOD_ID = "novagui";
    private static KeyMapping openGui;
    private static boolean fullbrightApplied;
    private static double previousGamma = 50.0;
    private static boolean sprintSetByNova;

    @Override
    public void onInitializeClient() {
        NovaConfig.load();
        NovaESP.register();
        NovaCombat.register();

        openGui = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.novagui.open",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.MISC
        ));

        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(MOD_ID, "client_hud"),
                NovaHud::render
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new NovaScreen());
                } else if (client.screen instanceof NovaScreen) {
                    client.setScreen(null);
                }
            }

            NovaSafety.enforce(client);
            updateSprint(client);
            updateFullbright(client);
        });
    }

    private static void updateSprint(Minecraft client) {
        if (client.player == null || client.options == null) {
            sprintSetByNova = false;
            return;
        }

        boolean shouldSprint = NovaConfig.sprint
                && client.options.keyUp.isDown()
                && !client.options.keyDown.isDown()
                && !client.player.isShiftKeyDown()
                && !client.player.horizontalCollision
                && !client.player.isPassenger()
                && !client.player.getAbilities().flying;

        if (shouldSprint) {
            client.player.setSprinting(true);
            sprintSetByNova = true;
        } else if (sprintSetByNova) {
            client.player.setSprinting(false);
            sprintSetByNova = false;
        }
    }

    private static void updateFullbright(Minecraft client) {
        if (client.options == null) return;

        if (NovaConfig.fullbright && !fullbrightApplied) {
            previousGamma = client.options.gamma().get();
            client.options.gamma().set(100.0);
            fullbrightApplied = true;
        } else if (!NovaConfig.fullbright && fullbrightApplied) {
            client.options.gamma().set(previousGamma);
            fullbrightApplied = false;
        }
    }
}
