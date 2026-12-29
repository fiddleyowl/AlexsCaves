package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.FrostmintSpearModel;
import com.github.alexmodguy.alexscaves.client.model.LimestoneSpearModel;
import com.github.alexmodguy.alexscaves.server.entity.item.FrostmintSpearEntity;
import com.github.alexmodguy.alexscaves.server.entity.item.LimestoneSpearEntity;
import com.github.alexthe666.citadel.client.render.CitadelEntityRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class FrostmintSpearRenderer extends CitadelEntityRenderer<FrostmintSpearEntity> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/frostmint_spear.png");
    private static final FrostmintSpearModel MODEL = new FrostmintSpearModel();

    public FrostmintSpearRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn);
    }

    public void submit(CitadelEntityRenderer.State<FrostmintSpearEntity> state, PoseStack poseStack, SubmitNodeCollector bufferIn, CameraRenderState cameraState) {
        FrostmintSpearEntity entityIn = state.entity;
        float partialTicks = state.partialTick;
        int packedLightIn = state.lightCoords;
        poseStack.pushPose();
        poseStack.translate(0.0D, (double) 0.25F, 0.0D);
        poseStack.rotate(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entityIn.yRotO, entityIn.getYRot()) - 180F));
        poseStack.rotate(Axis.XP.rotationDegrees(Mth.lerp(partialTicks, entityIn.xRotO, entityIn.getXRot()) + 90.0F));
        poseStack.translate(0.0D, (double) 0.25F, 0.0D);
        MODEL.setupAnim(entityIn, 0.0F, 0.0F, entityIn.tickCount + partialTicks, 0.0F, 0.0F);
        VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, RenderTypes.entityCutout(getTextureLocation(entityIn)));
        MODEL.renderToBuffer(poseStack, ivertexbuilder, packedLightIn, OverlayTexture.NO_OVERLAY, -1);
        poseStack.popPose();
        super.submit(state, poseStack, bufferIn, cameraState);
    }

    public Identifier getTextureLocation(FrostmintSpearEntity entity) {
        return TEXTURE;
    }
}
