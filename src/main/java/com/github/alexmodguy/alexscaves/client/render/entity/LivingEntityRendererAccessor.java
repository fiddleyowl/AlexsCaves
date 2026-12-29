package com.github.alexmodguy.alexscaves.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public interface LivingEntityRendererAccessor {
    void scaleForHologram(LivingEntityRenderState state, PoseStack poseStack);
}
