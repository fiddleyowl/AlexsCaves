package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.MineGuardianAnchorModel;
import com.github.alexmodguy.alexscaves.server.entity.item.MineGuardianAnchorEntity;
import com.github.alexthe666.citadel.client.render.CitadelEntityRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class MineGuardianAnchorRenderer extends CitadelEntityRenderer<MineGuardianAnchorEntity> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/mine_guardian_anchor.png");
    private static final Identifier TEXTURE_CHAIN = Identifier.withDefaultNamespace("textures/block/iron_chain.png");
    private static final MineGuardianAnchorModel MODEL = new MineGuardianAnchorModel();

    public MineGuardianAnchorRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn);
    }

    public boolean shouldRender(MineGuardianAnchorEntity entity, Frustum camera, double x, double y, double z, float partialTicks) {
        if (super.shouldRender(entity, camera, x, y, z, partialTicks)) {
            return true;
        } else {
            Entity guardian = entity.getGuardian();
            if (guardian != null) {
                Vec3 vec3 = entity.position();
                Vec3 vec31 = guardian.position();
                return camera.isVisible(new AABB(vec31.x, vec31.y, vec31.z, vec3.x, vec3.y, vec3.z));
            }
            return false;
        }
    }

    public void submit(CitadelEntityRenderer.State<MineGuardianAnchorEntity> state, PoseStack poseStack, SubmitNodeCollector bufferIn, CameraRenderState cameraState) {
        MineGuardianAnchorEntity entity = state.entity;
        float partialTicks = state.partialTick;
        int packedLightIn = state.lightCoords;
        poseStack.pushPose();
        poseStack.translate(0.0D, (double) 1.35F, 0.0D);
        poseStack.rotate(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entity.yRotO, entity.getYRot())));
        poseStack.rotate(Axis.XP.rotationDegrees(Mth.lerp(partialTicks, entity.xRotO, entity.getXRot()) + 180));
        MODEL.setupAnim(entity, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
        VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, RenderTypes.entityCutout(TEXTURE));
        MODEL.renderToBuffer(poseStack, ivertexbuilder, packedLightIn, OverlayTexture.NO_OVERLAY, -1);
        super.submit(state, poseStack, bufferIn, cameraState);
        poseStack.popPose();

        Vec3 translateFrom = entity.getPosition(partialTicks);
        Vec3 modelOffset = MODEL.getChainPosition(new Vec3(0, 0.1F, 0));
        Vec3 chainTo = entity.getChainFrom(partialTicks).add(modelOffset).subtract(translateFrom);
        Vec3 chainFrom = entity.getChainTo(partialTicks).subtract(translateFrom).subtract(chainTo);
        VertexConsumer chainBuffer = GeometryBuffer.submit(bufferIn, RenderTypes.entityCutout(TEXTURE_CHAIN));
        poseStack.pushPose();
        poseStack.translate(chainTo.x, chainTo.y, chainTo.z);
        BoundroidWinchRenderer.renderChain(chainFrom, poseStack, chainBuffer, packedLightIn, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    public Identifier getTextureLocation(MineGuardianAnchorEntity entity) {
        return TEXTURE;
    }
}
