package com.github.alexmodguy.alexscaves.mixin.client;

import com.github.alexmodguy.alexscaves.server.entity.util.MinecartAccessor;
import net.minecraft.client.resources.sounds.RidingMinecartSoundInstance;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RidingMinecartSoundInstance.class)
public abstract class RidingMinecartSoundInstanceMixin {

    @Shadow
    @Final
    private AbstractMinecart minecart;

    @Inject(
            method = {"Lnet/minecraft/client/resources/sounds/RidingMinecartSoundInstance;shoudlPlaySound()Z"},
            remap = true,
            at = @At(value = "HEAD"),
            cancellable = true
    )
    public void ac_shoudlPlaySound(CallbackInfoReturnable<Boolean> cir) {
        if (((MinecartAccessor) minecart).isOnMagLevRail()) {
            cir.setReturnValue(false);
        }
    }
}
