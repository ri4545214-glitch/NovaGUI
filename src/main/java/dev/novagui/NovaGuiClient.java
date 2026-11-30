package dev.novagui;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class NovaGuiClient implements ClientModInitializer {
    public static final String MOD_ID = "novagui";
    private static KeyMapping openGui;

    @Override
    public void onInitializeClient() {
        NovaConfig.load();
        openGui = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.novagui.open",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.MISC
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new NovaScreen());
                } else if (client.screen instanceof NovaScreen) {
                    client.setScreen(null);
                }
            }
        });
    }
}
