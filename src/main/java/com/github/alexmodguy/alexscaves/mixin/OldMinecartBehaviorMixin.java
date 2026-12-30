package com.github.alexmodguy.alexscaves.mixin;

import com.github.alexmodguy.alexscaves.server.entity.util.MagLevMinecartAccessor;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartBehavior;
import net.minecraft.world.entity.vehicle.minecart.OldMinecartBehavior;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(OldMinecartBehavior.class)
public abstract class OldMinecartBehaviorMixin extends MinecartBehavior {

    protected OldMinecartBehaviorMixin(AbstractMinecart minecart) {
        super(minecart);
    }

    @Inject(
            method = {"getPos"},
            remap = true,
            at = @At(value = "RETURN"),
            cancellable = true
    )
    public void ac_getPos(double x, double y, double z, CallbackInfoReturnable<Vec3> cir) {
        float partialTicks = AlexsCaves.PROXY.getPartialTicks();
        double magLevAmount = ((MagLevMinecartAccessor) this.minecart).getMagLevProgress(partialTicks);
        if (magLevAmount >= 0.0F) {
            double yClientSide = this.minecart.yOld + (this.minecart.getY() - this.minecart.yOld) * partialTicks;
            Vec3 prev = cir.getReturnValue();
            Vec3 modified = prev == null ? this.minecart.getPosition(partialTicks) : new Vec3(prev.x, prev.y + (yClientSide - prev.y) * magLevAmount, prev.z);
            cir.setReturnValue(modified);
        }
    }

    @Inject(
            method = {"getPosOffs"},
            remap = true,
            at = @At(value = "RETURN"),
            cancellable = true
    )
    public void ac_getPosOffs(double x, double y, double z, double offset, CallbackInfoReturnable<Vec3> cir) {
        float partialTicks = AlexsCaves.PROXY.getPartialTicks();
        double magLevAmount = ((MagLevMinecartAccessor) this.minecart).getMagLevProgress(partialTicks);
        if (magLevAmount >= 0.0F) {
            double yClientSide = this.minecart.yOld + (this.minecart.getY() - this.minecart.yOld) * partialTicks;
            Vec3 prev = cir.getReturnValue();
            Vec3 modified = prev == null ? this.minecart.getPosition(partialTicks) : new Vec3(prev.x, prev.y + (yClientSide - prev.y) * magLevAmount, prev.z);
            cir.setReturnValue(modified);
        }
    }
}
