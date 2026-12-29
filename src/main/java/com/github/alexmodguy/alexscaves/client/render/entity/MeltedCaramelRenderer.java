package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.entity.item.MeltedCaramelEntity;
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
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class MeltedCaramelRenderer extends CitadelEntityRenderer<MeltedCaramelEntity> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/caramel_cube/melted_caramel.png");

    public MeltedCaramelRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public void submit(CitadelEntityRenderer.State<MeltedCaramelEntity> state, PoseStack poseStack, SubmitNodeCollector multiBufferSource, CameraRenderState cameraState) {
        MeltedCaramelEntity entity = state.entity;
        float partialTicks = state.partialTick;
        int packedLight = state.lightCoords;
        poseStack.pushPose();
        float despawnsIn = entity.getDespawnTime(partialTicks);
        float randomRotation = entity.getId() % 4 * 90;
        float randomYOffset = entity.getYRenderOffset();
        float despawnAlpha = Math.min(20F, despawnsIn) / 20F;
        PoseStack.Pose posestack$pose = poseStack.last();
        Matrix4f matrix4f = posestack$pose.pose();
        Matrix3f matrix3f = posestack$pose.normal();
        float alpha = despawnAlpha;
        poseStack.translate(0, randomYOffset, 0);
        poseStack.rotate(Axis.YP.rotationDegrees(randomRotation));
        VertexConsumer vertexconsumer = GeometryBuffer.submit(multiBufferSource, RenderTypes.entityTranslucent(getTextureLocation(entity)));
        vertex(vertexconsumer, matrix4f, matrix3f, packedLight, 0.0F, 0, 0, 1, alpha);
        vertex(vertexconsumer, matrix4f, matrix3f, packedLight, 1.0F, 0, 1, 1, alpha);
        vertex(vertexconsumer, matrix4f, matrix3f, packedLight, 1.0F, 1, 1, 0, alpha);
        vertex(vertexconsumer, matrix4f, matrix3f, packedLight, 0.0F, 1, 0, 0, alpha);
        poseStack.popPose();
        super.submit(state, poseStack, multiBufferSource, cameraState);
    }

    private static void vertex(VertexConsumer vertexConsumer, Matrix4f matrix4f, Matrix3f matrix3f, int p_253829_, float x, int y, int u, int v, float alpha) {
        vertexConsumer.addVertex(matrix4f, x - 0.5F, (float) 0.01F, y - 0.5F).setColor(1F, 1F, 1F, alpha).setUv((float) u, (float) v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(p_253829_).setNormal(0.0F, 1.0F, 0.0F);
    }

    public Identifier getTextureLocation(MeltedCaramelEntity gumballEntity) {
        return TEXTURE;
    }
}
