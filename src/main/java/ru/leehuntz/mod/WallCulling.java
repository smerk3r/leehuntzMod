package ru.leehuntz.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Visibility cache for wall culling. Each mob is ray-tested at most once per
 * client tick; partially visible mobs remain visible.
 */
public final class WallCulling {
    private record CachedVisibility(boolean hidden) {
    }

    private static final Map<Mob, CachedVisibility> CACHE = new WeakHashMap<>();
    private static long cacheTick = Long.MIN_VALUE;

    private WallCulling() {
    }

    public static boolean shouldHide(Mob mob, double cameraX, double cameraY, double cameraZ) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!ModConfig.wallCulling || minecraft.level == null || minecraft.player == null) {
            return false;
        }

        long tick = minecraft.level.getGameTime();
        if (tick != cacheTick) {
            CACHE.clear();
            cacheTick = tick;
        }

        CachedVisibility cached = CACHE.get(mob);
        if (cached != null) {
            return cached.hidden();
        }

        Vec3 camera = new Vec3(cameraX, cameraY, cameraZ);
        var box = mob.getBoundingBox();
        double middleX = (box.minX + box.maxX) * 0.5;
        double middleZ = (box.minZ + box.maxZ) * 0.5;
        double height = box.maxY - box.minY;

        // Test the head, torso and lower body so a mob peeking around a wall
        // is not incorrectly removed from the render list.
        boolean hidden = isBlocked(minecraft, camera,
                new Vec3(middleX, box.minY + height * 0.82, middleZ))
                && isBlocked(minecraft, camera,
                new Vec3(middleX, box.minY + height * 0.50, middleZ))
                && isBlocked(minecraft, camera,
                new Vec3(middleX, box.minY + height * 0.18, middleZ));

        CACHE.put(mob, new CachedVisibility(hidden));
        return hidden;
    }

    private static boolean isBlocked(Minecraft minecraft, Vec3 camera, Vec3 target) {
        double targetDistance = camera.distanceToSqr(target);
        if (targetDistance < 0.01) {
            return false;
        }

        BlockHitResult hit = minecraft.level.clip(new ClipContext(
                camera,
                target,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                minecraft.player
        ));

        return hit.getType() == HitResult.Type.BLOCK
                && hit.getLocation().distanceToSqr(camera) < targetDistance - 0.02;
    }
}
