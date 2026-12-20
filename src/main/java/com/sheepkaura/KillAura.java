package com.sheepkaura;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Kill Aura module for SHEEPkAURA.
 * Runs on every client tick: finds the nearest valid living entity within range,
 * aims the player at it and attacks while respecting the attack cooldown.
 *
 * TARGETING NOTE (fixed): the previous version filtered entities by their runtime
 * Java class in a single AABB query and excluded "self" via Entity.getId(), which
 * is unreliable on the client (ids can collide / wrappers are not LivingEntity),
 * so most entities were silently skipped. The fix:
 *   - self-exclusion is done by object identity AND UUID (never by int id),
 *   - the spatial scan uses an accept-everything predicate, then resolves each
 *     hit to a real LivingEntity (re-fetched from the level by UUID if needed),
 *   - as a complete fallback we also iterate level.entitiesForRendering(),
 *     deduplicating by UUID, so no mob type can be missed.
 */
public class KillAura {
    private final Minecraft mc = Minecraft.getInstance();

    public void tick() {
        if (!Config.getInstance().enabled) {
            return;
        }

        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        MultiPlayerGameMode interactionManager = mc.gameMode;
        if (player == null || level == null || interactionManager == null) {
            return;
        }

        // Respect attack cooldown: only attack when the cooldown is nearly finished.
        float progress = player.getAttackStrengthScale(0.0f);
        if (progress < 0.95f) {
            return;
        }

        double radius = Config.getInstance().radius;
        LivingEntity target = findNearestTarget(player, level, radius);
        if (target == null) {
            return;
        }

        // Aim at the target.
        lookAt(target);

        // Attack the target (sends the attack packet to the server).
        interactionManager.attack(player, target);
    }

    /**
     * Find the nearest valid living entity within range.
     * Scans BOTH the AABB query and the full tracked-entity list so no mob type
     * can be missed; duplicates are skipped by UUID.
     */
    private LivingEntity findNearestTarget(LocalPlayer player, ClientLevel level, double radius) {
        LivingEntity best = null;
        double bestDist = radius * radius;

        java.util.Set<java.util.UUID> seen = new java.util.HashSet<>();

        // Pass 1: fast spatial query (accept-predicate so nothing is pre-filtered).
        AABB box = player.getBoundingBox().inflate(radius, radius, radius);
        for (Entity entity : level.getEntities(player, box, e -> true)) {
            LivingEntity living = resolveLiving(level, entity);
            if (living == null || !seen.add(living.getUUID())) {
                continue;
            }
            if (!isValidTarget(player, living)) {
                continue;
            }
            double dist = player.distanceToSqr(living);
            if (dist < bestDist) {
                bestDist = dist;
                best = living;
            }
        }

        // Pass 2: complete fallback over all tracked/rendered entities.
        for (Entity entity : level.entitiesForRendering()) {
            LivingEntity living = resolveLiving(level, entity);
            if (living == null || !seen.add(living.getUUID())) {
                continue;
            }
            if (player.distanceToSqr(living) > radius * radius) {
                continue;
            }
            if (!isValidTarget(player, living)) {
                continue;
            }
            double dist = player.distanceToSqr(living);
            if (dist < bestDist) {
                bestDist = dist;
                best = living;
            }
        }

        return best;
    }

    /**
     * Resolve an entity reference to a real LivingEntity. Some lookups can return
     * stale wrappers; re-fetch from the level by UUID when possible.
     */
    private LivingEntity resolveLiving(ClientLevel level, Entity entity) {
        if (entity == null) {
            return null;
        }
        if (entity instanceof LivingEntity living) {
            return living;
        }
        Entity fresh = level.getEntity(entity.getUUID());
        return (fresh instanceof LivingEntity living) ? living : null;
    }

    /**
     * Check whether an entity is a valid kill-aura target.
     * Self is excluded by identity + UUID (int ids are unreliable on the client).
     */
    private boolean isValidTarget(LocalPlayer player, LivingEntity target) {
        if (target.isRemoved() || !target.isAlive()) {
            return false;
        }

        // Exclude the player themselves — by object identity AND UUID, not int id.
        if (target == player || target.getUUID().equals(player.getUUID())) {
            return false;
        }

        // Other players.
        if (target instanceof Player other) {
            if (!Config.getInstance().targetPlayers) {
                return false;
            }
            // Optionally skip players in creative mode.
            if (Config.getInstance().excludePlayersInCreative && other.isCreative()) {
                return false;
            }
            return true;
        }

        // Mobs / animals — attack ANY living entity that is not us.
        return Config.getInstance().targetMobs;
    }

    /**
     * Rotate the player's yaw and pitch to face the target entity.
     */
    private void lookAt(LivingEntity target) {
        Vec3 eye = mc.player.getEyePosition();
        Vec3 center = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0);

        double dx = center.x - eye.x;
        double dy = center.y - eye.y;
        double dz = center.z - eye.z;

        double dist = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float pitch = (float) (-Math.toDegrees(Math.atan2(dy, dist)));

        // Mojang mappings in 1.21.11: yaw == yRot, pitch == xRot.
        mc.player.setYRot(yaw);
        mc.player.setXRot(Mth.clamp(pitch, -90.0f, 90.0f));
    }
}
