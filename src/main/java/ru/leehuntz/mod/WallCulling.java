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
 * Lightweight visibility cache for mobs hidden behind solid geometry.
 * Visibility is refreshed every four client ticks instead of ray-testing
 * every mob on every frame/tick.
 */
public final class WallCulling {
    private record CachedVisibility(boolean hidden, long checkedAtTick) {
    }

    private static final Map<Mob, CachedVisibility> CACHE = new WeakHashMap<>();

    private WallCulling() {
    }

    public static boolean shouldHide(Mob mob, double cameraX, double cameraY, double cameraZ) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!ModConfig.wallCulling || minecraft.level == null || minecraft.player == null) {
            return false;
        }

        long tick = minecraft.level.getGameTime();
        CachedVisibility cached = CACHE.get(mob);
        if (cached != null && tick - cached.checkedAtTick() < 4) {
            return cached.hidden();
        }

        // Bound cache growth in unusually crowded scenes. Weak keys also allow
        // removed mobs to be garbage-collected without keeping references alive.
        if (CACHE.size() > 512) {
            CACHE.clear();
        }

        Vec3 camera = new Vec3(cameraX, cameraY, cameraZ);
        var box = mob.getBoundingBox();
        double middleX = (box.minX + box.maxX) * 0.5;
        double middleZ = (box.minZ + box.maxZ) * 0.5;
        double height = box.maxY - box.minY;

        // A mob is hidden only if all three sample points are blocked.
        // This keeps partially visible mobs from popping out behind corners.
        boolean hidden = isBlocked(minecraft, camera,
                new Vec3(middleX, box.minY + height * 0.82, middleZ))
                && isBlocked(minecraft, camera,
                new Vec3(middleX, box.minY + height * 0.50, middleZ))
                && isBlocked(minecraft, camera,
                new Vec3(middleX, box.minY + height * 0.18, middleZ));

        CACHE.put(mob, new CachedVisibility(hidden, tick));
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
