package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.entity.item.ThrownWasteDrumEntity;
import com.github.alexthe666.citadel.client.render.CitadelEntityRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

public class ThrownWasteDrumEntityRenderer extends CitadelEntityRenderer<ThrownWasteDrumEntity> {

    public ThrownWasteDrumEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    public void submit(CitadelEntityRenderer.State<ThrownWasteDrumEntity> renderState, PoseStack poseStack, SubmitNodeCollector source, CameraRenderState cameraState) {
        ThrownWasteDrumEntity entity = renderState.entity;
        float partialTicks = renderState.partialTick;
        int lightIn = renderState.lightCoords;
        super.submit(renderState, poseStack, source, cameraState);
        float ageInTicks = entity.tickCount + partialTicks;
        float progress = (entity.getOnGroundFor() + partialTicks) / ThrownWasteDrumEntity.MAX_TIME;
        if (progress > 1.0F) {
            return;
        }
        float expandScale = 1F + (float) Math.sin(progress * progress * Math.PI) * 0.5F;
        poseStack.pushPose();
        poseStack.scale(1F, 1 - progress * 0.03F, 1F);
        poseStack.pushPose();
        poseStack.scale(expandScale, expandScale - progress * 0.3F, expandScale);
        poseStack.translate(0D, 0.5D, 0D);
        if (entity.onGround()) {
            poseStack.rotate(Axis.XP.rotationDegrees(90));
        } else {
            poseStack.rotate(Axis.YN.rotationDegrees(Mth.lerp(partialTicks, entity.yRotO, entity.getYRot()) - 90.0F));
            poseStack.rotate(Axis.ZP.rotationDegrees((float) (ageInTicks * 25)));
        }
        poseStack.translate(-0.5D, -0.5D, -0.5D);
        BlockState state = ACBlockRegistry.WASTE_DRUM.get().defaultBlockState();
        float f = 1.0F - progress * 0.5F;
        float f1 = 1.0F + progress;
        float f2 = 1.0F - progress;
        NuclearBombRenderer.renderModel(poseStack, source, state, f, f1, f2, lightIn);
        poseStack.popPose();
        poseStack.popPose();
    }

    public Identifier getTextureLocation(ThrownWasteDrumEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}

