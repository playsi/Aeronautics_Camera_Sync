package com.playsi.aero_cam_sync.mixins.compat;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.playsi.aero_cam_sync.TiltAccess;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorInteractionHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ChainConveyorInteractionHandler.class, remap = false)
public abstract class CreateChainConveyorEyeMixin {

    @WrapOperation(
            method = "clientTick",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getEyePosition()Lnet/minecraft/world/phys/Vec3;",
                    remap = true),
            require = 0
    )
    private static Vec3 aero$tiltedEye(LocalPlayer player, Operation<Vec3> original) {
        Vec3 eye = original.call(player);
        Vec3 offset = TiltAccess.aimEyeOffset(player);
        return offset == null ? eye : eye.add(offset);
    }
}
