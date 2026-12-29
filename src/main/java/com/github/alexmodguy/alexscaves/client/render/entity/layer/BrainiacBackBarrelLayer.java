package com.github.alexmodguy.alexscaves.client.render.entity.layer;

import com.github.alexmodguy.alexscaves.client.model.BrainiacModel;
import com.github.alexmodguy.alexscaves.client.render.entity.BrainiacRenderer;
import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.entity.living.BrainiacEntity;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;

public class BrainiacBackBarrelLayer extends RenderLayer<CitadelMobRenderer.State<BrainiacEntity>, BrainiacModel> {

    public BrainiacBackBarrelLayer(BrainiacRenderer render) {
        super(render);
    }

    public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<BrainiacEntity> state, float netHeadYaw, float headPitch) {
        BrainiacEntity brainiac = state.entity();
        if (brainiac.hasBarrel()) {
            boolean hand = (brainiac.getAnimation() == BrainiacEntity.ANIMATION_THROW_BARREL || brainiac.getAnimation() == BrainiacEntity.ANIMATION_DRINK_BARREL) && brainiac.getAnimationTick() > 10;
            matrixStackIn.pushPose();
            getParentModel().translateToArmOrChest(matrixStackIn, hand);
            matrixStackIn.translate(-0.5F, -0.7F, 1.01F);
            if (hand) {
                matrixStackIn.translate(1.25F, 2.1F, -1.5F);
                matrixStackIn.rotate(Axis.ZP.rotationDegrees(90));
            } else {
                matrixStackIn.rotate(Axis.XP.rotationDegrees(-90));
            }
            BlockModelRenderState blockModel = new BlockModelRenderState();
            Minecraft.getInstance().getModelManager().getBlockModelSet().get(ACBlockRegistry.WASTE_DRUM.get().defaultBlockState()).update(blockModel, ACBlockRegistry.WASTE_DRUM.get().defaultBlockState(), BlockDisplayContext.create(), 42L);
            blockModel.submitMultiLayer(matrixStackIn, bufferIn, packedLightIn, OverlayTexture.NO_OVERLAY, state.outlineColor);
            matrixStackIn.popPose();
        }
    }
}
