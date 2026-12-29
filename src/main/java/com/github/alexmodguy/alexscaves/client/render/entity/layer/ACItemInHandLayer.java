package com.github.alexmodguy.alexscaves.client.render.entity.layer;

import com.github.alexthe666.citadel.client.model.AdvancedEntityModel;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

// Vanilla ItemInHandLayer requires an exact model state and uses different offsets for babies.
public class ACItemInHandLayer<T extends Mob, M extends AdvancedEntityModel<T> & ArmedModel<ArmedEntityRenderState>>
        extends RenderLayer<CitadelMobRenderer.State<T>, M> {

    public ACItemInHandLayer(RenderLayerParent<CitadelMobRenderer.State<T>, M> renderer) {
        super(renderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, CitadelMobRenderer.State<T> state, float yRot, float xRot) {
        if (!state.leftHandItemStack.isEmpty() || !state.rightHandItemStack.isEmpty()) {
            poseStack.pushPose();
            if (state.isBaby) {
                poseStack.translate(0.0F, 0.75F, 0.0F);
                poseStack.scale(0.5F, 0.5F, 0.5F);
            }
            submitArmWithItem(state, state.rightHandItemState, state.rightHandItemStack, HumanoidArm.RIGHT, poseStack, collector, light);
            submitArmWithItem(state, state.leftHandItemState, state.leftHandItemStack, HumanoidArm.LEFT, poseStack, collector, light);
            poseStack.popPose();
        }
    }

    protected void submitArmWithItem(CitadelMobRenderer.State<T> state, ItemStackRenderState item, ItemStack itemStack, HumanoidArm arm, PoseStack poseStack, SubmitNodeCollector collector, int light) {
        if (!itemStack.isEmpty()) {
            poseStack.pushPose();
            getParentModel().translateToHand(state, arm, poseStack);
            poseStack.rotateDegrees(Axis.XP, -90.0F);
            poseStack.rotateDegrees(Axis.YP, 180.0F);
            poseStack.translate((arm == HumanoidArm.LEFT ? -1 : 1) / 16.0F, 0.125F, -0.625F);
            item.submit(poseStack, collector, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
            poseStack.popPose();
        }
    }
}
