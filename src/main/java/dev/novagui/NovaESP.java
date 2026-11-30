package dev.novagui;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

public final class NovaESP {
    private NovaESP() {}

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(NovaESP::render);
    }

    private static void render(WorldRenderContext context) {
        Minecraft mc = Minecraft.getInstance();
        if (!NovaConfig.esp || mc.player == null || mc.level == null
                || context.matrices() == null || context.consumers() == null) return;

        Vec3 camera = context.worldState().cameraRenderState.pos;
        PoseStack matrices = context.matrixStack();
        VertexConsumer lines = context.consumers().getBuffer(RenderTypes.lines());

        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity living) || entity == mc.player || !living.isAlive()) continue;

            boolean isPlayer = entity instanceof Player;
            if (isPlayer && !NovaConfig.espPlayers) continue;
            if (!isPlayer && !NovaConfig.espMobs) continue;

            double distance = mc.player.distanceTo(entity);
            if (distance > NovaConfig.espRange) continue;
            if (NovaConfig.espIgnoreInvisible && living.isInvisible()) continue;

            int theme = NovaConfig.accent;
            float r = NovaConfig.espThemeColor ? ((theme >> 16) & 255) / 255.0f : (isPlayer ? 0.25f : 1.0f);
            float g = NovaConfig.espThemeColor ? ((theme >> 8) & 255) / 255.0f : (isPlayer ? 0.75f : 0.55f);
            float b = NovaConfig.espThemeColor ? (theme & 255) / 255.0f : (isPlayer ? 1.0f : 0.2f);

            AABB worldBox = entity.getBoundingBox().inflate(0.035);
            AABB relative = worldBox.move(-camera.x, -camera.y, -camera.z);

            matrices.pushPose();
            if (NovaConfig.espGlow) {
                LevelRenderer.renderLineBox(matrices, lines, relative.inflate(0.045), r, g, b, 0.22f);
            }
            if (NovaConfig.esp3d) {
                LevelRenderer.renderLineBox(matrices, lines, relative, r, g, b, 1.0f);
            }
            if (NovaConfig.esp2d) {
                double cx = (relative.minX + relative.maxX) * 0.5;
                double halfWidth = Math.max(0.18, (relative.maxX - relative.minX) * 0.5);
                AABB flat = new AABB(cx - halfWidth, relative.minY, relative.minZ - 0.012,
                        cx + halfWidth, relative.maxY, relative.minZ + 0.012);
                LevelRenderer.renderLineBox(matrices, lines, flat, r, g, b, 1.0f);
            }
            matrices.popPose();
        }
    }
}
