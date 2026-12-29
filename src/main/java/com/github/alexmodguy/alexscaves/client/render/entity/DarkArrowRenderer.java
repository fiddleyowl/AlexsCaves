package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.DarkArrowModel;
import com.github.alexmodguy.alexscaves.client.render.ColorUtil;
import com.github.alexmodguy.alexscaves.server.entity.item.DarkArrowEntity;
import com.github.alexthe666.citadel.client.render.CitadelEntityRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class DarkArrowRenderer extends CitadelEntityRenderer<DarkArrowEntity> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/dark_arrow.png");
    private static final DarkArrowModel MODEL = new DarkArrowModel();

    public DarkArrowRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public void submit(CitadelEntityRenderer.State<DarkArrowEntity> state, PoseStack poseStack, SubmitNodeCollector bufferSource, CameraRenderState cameraState) {
        DarkArrowEntity entity = state.entity;
        float partialTicks = state.partialTick;
        poseStack.pushPose();
        poseStack.rotate(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entity.yRotO, entity.getYRot())));
        poseStack.rotate(Axis.XN.rotationDegrees(Mth.lerp(partialTicks, entity.xRotO, entity.getXRot())));
        poseStack.translate(0.0D, (double) 1.5F, -0.15D);
        poseStack.rotate(Axis.XP.rotationDegrees(180));
        float f9 = (float) entity.shakeTime - partialTicks;
        if (f9 > 0.0F) {
            float f10 = -Mth.sin(f9 * 3.0F) * f9;
            poseStack.rotate(Axis.ZP.rotationDegrees(f10));
        }
        float ageInTicks = entity.tickCount + partialTicks;
        float invFade = 1.0F - entity.getFadeOut(ageInTicks - entity.tickCount);
        float alpha = Math.min(ageInTicks / 4F, 1F) * invFade;
        RenderType renderType = RenderTypes.entityTranslucent(this.getTextureLocation(entity));
        VertexConsumer vertexconsumer = GeometryBuffer.submit(bufferSource, renderType);
        MODEL.setupAnim(entity, 0.0F, 0.0F, ageInTicks, 0.0F, 0.0F);
        MODEL.renderToBuffer(poseStack, vertexconsumer, 240, OverlayTexture.NO_OVERLAY, ColorUtil.packColor(entity.getArrowRed(partialTicks), 0.0F, 0.0F, alpha));
        poseStack.popPose();
        super.submit(state, poseStack, bufferSource, cameraState);
    }

    @Override
    public Identifier getTextureLocation(DarkArrowEntity entity) {
        return TEXTURE;
    }

}
