package ru.leehuntz.mod.mixin;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.leehuntz.mod.ModConfig;
import ru.leehuntz.mod.WallCulling;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private <E extends Entity> void leehuntzmod$cullMobsBehindWalls(
            E entity,
            Frustum frustum,
            double cameraX,
            double cameraY,
            double cameraZ,
            float partialTicks,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (ModConfig.wallCulling && entity instanceof Mob mob
                && WallCulling.shouldHide(mob, cameraX, cameraY, cameraZ)) {
            cir.setReturnValue(false);
        }
    }
}
