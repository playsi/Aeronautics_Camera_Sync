package com.playsi.aero_cam_sync.mixins.compat;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.playsi.aero_cam_sync.TiltAccess;
import dev.simulated_team.simulated.content.blocks.steering_wheel.SteeringWheelBlock;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = SteeringWheelBlock.class, remap = false)
public abstract class SimulatedSteeringWheelEyeMixin {

    @WrapOperation(
            method = "lookingAtWheel(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/core/BlockPos;FLnet/minecraft/world/phys/shapes/VoxelShape;Lnet/minecraft/world/phys/shapes/VoxelShape;)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;getEyePosition(F)Lnet/minecraft/world/phys/Vec3;",
                    remap = true),
            require = 0
    )
    private static Vec3 aero$tiltedEye(Player player, float partialTick, Operation<Vec3> original) {
        Vec3 eye = original.call(player, partialTick);
        Vec3 offset = TiltAccess.aimEyeOffset(player);
        return offset == null ? eye : eye.add(offset);
    }
}
