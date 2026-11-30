package dev.novagui;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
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
        if (NovaSafety.isMultiplayer(mc)) return;
        if (!NovaConfig.esp || mc.player == null || mc.level == null
                || context.matrices() == null || context.consumers() == null) return;

        Vec3 camera = context.worldState().cameraRenderState.pos;
        PoseStack matrices = context.matrices();
        VertexConsumer lines = context.consumers().getBuffer(RenderTypes.lines());

        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity living) || entity == mc.player || !living.isAlive()) continue;
            boolean isPlayer = entity instanceof Player;
            if (isPlayer && !NovaConfig.espPlayers) continue;
            if (!isPlayer && !NovaConfig.espMobs) continue;
            if (mc.player.distanceTo(entity) > NovaConfig.espRange) continue;
            if (NovaConfig.espIgnoreInvisible && living.isInvisible()) continue;

            int theme = NovaConfig.accent;
            float r = NovaConfig.espThemeColor ? ((theme >> 16) & 255) / 255.0f : (isPlayer ? 0.25f : 1.0f);
            float g = NovaConfig.espThemeColor ? ((theme >> 8) & 255) / 255.0f : (isPlayer ? 0.75f : 0.55f);
            float b = NovaConfig.espThemeColor ? (theme & 255) / 255.0f : (isPlayer ? 1.0f : 0.2f);

            AABB box = entity.getBoundingBox().inflate(0.035).move(-camera.x, -camera.y, -camera.z);
            matrices.pushPose();
            if (NovaConfig.espGlow) drawBox(matrices, lines, box.inflate(0.07), r, g, b, 0.20f);
            if (NovaConfig.esp3d) drawBox(matrices, lines, box, r, g, b, 1.0f);
            if (NovaConfig.esp2d) {
                double cx = (box.minX + box.maxX) * 0.5;
                double half = Math.max(0.18, (box.maxX - box.minX) * 0.5);
                AABB flat = new AABB(cx - half, box.minY, box.minZ - 0.012,
                        cx + half, box.maxY, box.minZ + 0.012);
                drawBox(matrices, lines, flat, r, g, b, 1.0f);
            }
            matrices.popPose();
        }
    }

    private static void drawBox(PoseStack matrices, VertexConsumer out, AABB b,
                                float r, float g, float blue, float alpha) {
        PoseStack.Pose pose = matrices.last();
        double x0=b.minX, x1=b.maxX, y0=b.minY, y1=b.maxY, z0=b.minZ, z1=b.maxZ;
        line(pose,out,x0,y0,z0,x1,y0,z0,r,g,blue,alpha);
        line(pose,out,x1,y0,z0,x1,y0,z1,r,g,blue,alpha);
        line(pose,out,x1,y0,z1,x0,y0,z1,r,g,blue,alpha);
        line(pose,out,x0,y0,z1,x0,y0,z0,r,g,blue,alpha);
        line(pose,out,x0,y1,z0,x1,y1,z0,r,g,blue,alpha);
        line(pose,out,x1,y1,z0,x1,y1,z1,r,g,blue,alpha);
        line(pose,out,x1,y1,z1,x0,y1,z1,r,g,blue,alpha);
        line(pose,out,x0,y1,z1,x0,y1,z0,r,g,blue,alpha);
        line(pose,out,x0,y0,z0,x0,y1,z0,r,g,blue,alpha);
        line(pose,out,x1,y0,z0,x1,y1,z0,r,g,blue,alpha);
        line(pose,out,x1,y0,z1,x1,y1,z1,r,g,blue,alpha);
        line(pose,out,x0,y0,z1,x0,y1,z1,r,g,blue,alpha);
    }

    private static void line(PoseStack.Pose pose, VertexConsumer out,
                             double ax,double ay,double az,double bx,double by,double bz,
                             float r,float g,float b,float a) {
        out.addVertex(pose,(float)ax,(float)ay,(float)az).setColor(r,g,b,a).setNormal(pose,0,1,0);
        out.addVertex(pose,(float)bx,(float)by,(float)bz).setColor(r,g,b,a).setNormal(pose,0,1,0);
    }
}
