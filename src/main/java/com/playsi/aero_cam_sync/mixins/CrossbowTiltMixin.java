package com.playsi.aero_cam_sync.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.playsi.aero_cam_sync.TiltAccess;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

@Mixin(CrossbowItem.class)
public abstract class CrossbowTiltMixin {

    @Inject(method = "shootProjectile", at = @At("HEAD"))
    private void aero$shootFromCamera(LivingEntity shooter, Projectile projectile, int index,
                                      float velocity, float inaccuracy, float angle,
                                      @Nullable LivingEntity target, CallbackInfo ci) {
        if (!(shooter instanceof Player player)) return;

        Quaternionf posTilt = TiltAccess.getPosTilt(player);
        if (posTilt == null) return;

        Vec3 spawn = TiltAccess.cameraAnchoredPos(player, projectile.position(), posTilt);
        projectile.setPos(spawn.x, spawn.y, spawn.z);
    }

    @WrapOperation(
            method = "shootProjectile",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;getUpVector(F)Lnet/minecraft/world/phys/Vec3;")
    )
    private Vec3 aero$tiltSpreadAxis(LivingEntity shooter, float partialTick, Operation<Vec3> original) {
        Vec3 up = original.call(shooter, partialTick);
        if (!(shooter instanceof Player player)) return up;

        Quaternionf lookTilt = TiltAccess.getLookTilt(player);
        if (lookTilt == null) return up;

        Vector3f tilted = lookTilt.transform(new Vector3f((float) up.x, (float) up.y, (float) up.z));
        return new Vec3(tilted.x, tilted.y, tilted.z);
    }
}
