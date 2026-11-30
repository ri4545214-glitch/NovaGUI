package dev.novagui;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/**
 * Client-side combat assistance for private worlds and servers where these
 * mechanics are permitted. All automation is opt-in and disabled by default.
 */
public final class NovaCombat {
    private static int attackDelay;
    private static LivingEntity currentTarget;

    private NovaCombat() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(NovaCombat::tick);
    }

    private static void tick(Minecraft mc) {
        NovaSafety.enforce(mc);
        if (NovaSafety.isMultiplayer(mc)) { currentTarget = null; return; }
        if (mc.player == null || mc.level == null || mc.gameMode == null
                || mc.screen != null || mc.player.isSpectator()) {
            currentTarget = null;
            return;
        }

        if (attackDelay > 0) attackDelay--;
        boolean combatEnabled = NovaConfig.aimbot || NovaConfig.autoMace
                || NovaConfig.shieldBreaker || NovaConfig.maceAim;
        if (!combatEnabled) {
            currentTarget = null;
            return;
        }

        currentTarget = findTarget(mc);
        if (currentTarget == null) return;

        boolean blockingPlayer = currentTarget instanceof Player && currentTarget.isBlocking();
        boolean breakingShield = NovaConfig.shieldBreaker && blockingPlayer;
        boolean usingMace = NovaConfig.autoMace && !breakingShield;

        if (breakingShield) selectAxe(mc);
        else if (usingMace) selectMace(mc);

        boolean maceInHand = mc.player.getMainHandItem().is(Items.MACE);
        boolean shouldMaceAim = NovaConfig.maceAim && maceInHand;
        if (NovaConfig.aimbot || shouldMaceAim || breakingShield || usingMace) {
            aimAt(mc, currentTarget, shouldMaceAim);
        }

        if (breakingShield && hasAxe(mc) && attackDelay == 0) {
            attack(mc, currentTarget);
        } else if (usingMace && maceInHand
                && mc.player.fallDistance > 1.5f && attackDelay == 0) {
            attack(mc, currentTarget);
        }
    }

    private static LivingEntity findTarget(Minecraft mc) {
        LivingEntity best = null;
        double bestDistance = Math.min(12.0, NovaConfig.combatRange);
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof Player target) || target == mc.player
                    || !target.isAlive() || target.isSpectator()) continue;
            double distance = mc.player.distanceTo(target);
            if (distance > bestDistance) continue;
            if (!mc.player.hasLineOfSight(target)) continue;
            bestDistance = distance;
            best = target;
        }
        return best;
    }

    private static void aimAt(Minecraft mc, LivingEntity target, boolean aimAbove) {
        Vec3 eye = mc.player.getEyePosition();
        double targetY = aimAbove
                ? target.getBoundingBox().maxY + 0.35
                : target.getBoundingBox().minY + target.getBbHeight() * 0.62;
        Vec3 point = new Vec3(target.getX(), targetY, target.getZ());
        Vec3 delta = point.subtract(eye);
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        float wantedYaw = (float)(Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0);
        float wantedPitch = (float)-Math.toDegrees(Math.atan2(delta.y, horizontal));
        float smooth = Mth.clamp(NovaConfig.aimSmoothness, 0.10f, 1.0f);
        float yaw = mc.player.getYRot()
                + Mth.wrapDegrees(wantedYaw - mc.player.getYRot()) * smooth;
        float pitch = mc.player.getXRot()
                + (wantedPitch - mc.player.getXRot()) * smooth;
        mc.player.setYRot(yaw);
        mc.player.setXRot(Mth.clamp(pitch, -90.0f, 90.0f));
    }

    private static void selectMace(Minecraft mc) {
        int slot = findHotbarItem(mc, Items.MACE);
        if (slot >= 0) mc.player.getInventory().setSelectedSlot(slot);
    }

    private static void selectAxe(Minecraft mc) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getItem(i);
            if (stack.getItem() instanceof AxeItem) {
                mc.player.getInventory().setSelectedSlot(i);
                return;
            }
        }
    }

    private static boolean hasAxe(Minecraft mc) {
        return mc.player.getMainHandItem().getItem() instanceof AxeItem;
    }

    private static int findHotbarItem(Minecraft mc, net.minecraft.world.item.Item item) {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getItem(i).is(item)) return i;
        }
        return -1;
    }

    private static void attack(Minecraft mc, LivingEntity target) {
        if (mc.player.getAttackStrengthScale(0.0f) < 0.90f) return;
        mc.gameMode.attack(mc.player, target);
        mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        attackDelay = 2;
    }
}
