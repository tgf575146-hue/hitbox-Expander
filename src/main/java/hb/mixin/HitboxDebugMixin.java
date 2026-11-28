package hb.mixin;

import hb.HbClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.debug.EntityHitboxDebugRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityHitboxDebugRenderer.class)
public class HitboxDebugMixin {
    @Unique private static Entity hb$entity;
    @Unique private static Box hb$original;

    @Inject(method = "drawHitbox", at = @At("HEAD"))
    private void hb$before(Entity entity, float tickProgress, boolean flag, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        hb$entity = null;
        if (mc == null || mc.player == null || entity == mc.player) return;
        if (!(entity instanceof LivingEntity)) return;
        hb$entity = entity;
        hb$original = entity.getBoundingBox();
        entity.setBoundingBox(hb$original.expand(HbClient.margin));
    }

    @Inject(method = "drawHitbox", at = @At("RETURN"))
    private void hb$after(Entity entity, float tickProgress, boolean flag, CallbackInfo ci) {
        if (hb$entity != null) {
            hb$entity.setBoundingBox(hb$original);
            hb$entity = null;
            hb$original = null;
        }
    }
}
