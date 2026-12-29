package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.TephraModel;
import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.client.render.ColorUtil;
import com.github.alexmodguy.alexscaves.server.entity.item.TephraEntity;
import com.github.alexthe666.citadel.client.render.CitadelEntityRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class TephraRenderer extends CitadelEntityRenderer<TephraEntity> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/tephra.png");
    private static final TephraModel MODEL = new TephraModel();
    private static final Identifier TRAIL_TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/particle/teletor_trail.png");

    public TephraRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn);
    }

    public void submit(CitadelEntityRenderer.State<TephraEntity> state, PoseStack poseStack, SubmitNodeCollector bufferIn, CameraRenderState cameraState) {
        TephraEntity entityIn = state.entity;
        float partialTicks = state.partialTick;
        int packedLightIn = state.lightCoords;
        float scale = entityIn.getLerpedScale(partialTicks) == 0 ? 1.0F : entityIn.getLerpedScale(partialTicks);
        float glowAmount = scale / Math.max(entityIn.getMaxScale(), 1.0F);
        poseStack.pushPose();
        poseStack.translate(0, 0.25F, 0F);
        poseStack.scale(scale, scale, scale);
        MODEL.setupAnim(entityIn, 0.0F, 0.0F, entityIn.tickCount + partialTicks, 0.0F, 0.0F);
        VertexConsumer ivertexbuilder1 = GeometryBuffer.submit(bufferIn, RenderTypes.entityCutout(TEXTURE));
        MODEL.renderToBuffer(poseStack, ivertexbuilder1, packedLightIn, OverlayTexture.NO_OVERLAY, -1);
        VertexConsumer ivertexbuilder2 = GeometryBuffer.submit(bufferIn, ACRenderTypes.getEyesAlphaEnabled(TEXTURE));
        MODEL.renderToBuffer(poseStack, ivertexbuilder2, 240, OverlayTexture.NO_OVERLAY, ColorUtil.packColor(1.0F, 1.0F, 1.0F, glowAmount));
        poseStack.popPose();
        super.submit(state, poseStack, bufferIn, cameraState);
    }
    public Identifier getTextureLocation(TephraEntity entity) {
        return TEXTURE;
    }
}
