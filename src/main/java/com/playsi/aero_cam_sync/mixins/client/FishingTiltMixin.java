package com.playsi.aero_cam_sync.mixins.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.playsi.aero_cam_sync.client.camera.FrameVanillaState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.FishingHookRenderer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FishingHookRenderer.class)
public abstract class FishingTiltMixin {

    @ModifyExpressionValue(
            method = "getPlayerHandPos",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;getEyePosition(F)Lnet/minecraft/world/phys/Vec3;",
                    ordinal = 0)
    )
    private Vec3 aero$lineFromCamera(Vec3 eye) {
        if (!FrameVanillaState.isFresh()) return eye;

        Vec3 cameraShift = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()
                .subtract(FrameVanillaState.pos());
        return eye.add(cameraShift);
    }
}
