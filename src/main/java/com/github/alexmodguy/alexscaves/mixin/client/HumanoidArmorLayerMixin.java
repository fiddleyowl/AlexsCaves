package com.github.alexmodguy.alexscaves.mixin.client;


import com.github.alexmodguy.alexscaves.client.render.item.ACArmorRenderProperties;
import com.github.alexmodguy.alexscaves.server.item.CustomArmorPostRender;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin {

    @Inject(method = "renderArmorPiece", at = @At("HEAD"), cancellable = true)
    private void ac_renderArmorPiece(PoseStack poseStack, SubmitNodeCollector collector, ItemStack itemStack, EquipmentSlot equipmentSlot, int light, HumanoidRenderState state, CallbackInfo ci) {
        if (itemStack.getItem() instanceof CustomArmorPostRender && HumanoidArmorLayer.shouldRender(itemStack, equipmentSlot)) {
            ACArmorRenderProperties.renderCustomArmor(poseStack, collector, light, itemStack, equipmentSlot, state);
            ci.cancel();
        }
    }
}
