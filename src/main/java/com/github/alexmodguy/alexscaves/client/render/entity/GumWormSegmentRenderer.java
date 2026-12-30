package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.GumWormSegmentModel;
import com.github.alexmodguy.alexscaves.server.entity.living.GumWormEntity;
import com.github.alexmodguy.alexscaves.server.entity.living.GumWormSegmentEntity;
import com.github.alexmodguy.alexscaves.server.misc.ACLoadedMods;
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
import org.joml.Matrix4f;

public class GumWormSegmentRenderer extends CitadelEntityRenderer<GumWormSegmentEntity> {

    private static final Identifier TEXTURE_0 = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/gum_worm_segment_0.png");
    private static final Identifier TEXTURE_1 = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/gum_worm_segment_1.png");
    private static final Identifier TEXTURE_2 = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/gum_worm_segment_2.png");
    private static final Identifier TEXTURE_CONNECTOR = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/gum_worm_connection.png");
    private static final GumWormSegmentModel MODEL = new GumWormSegmentModel();

    public GumWormSegmentRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn);
    }

    @Override
    protected AABB getBoundingBoxForCulling(GumWormSegmentEntity entity, float partialTicks) {
        return entity.getBoundingBox().inflate(8.0F);
    }

    @Override
    protected boolean affectedByCulling(GumWormSegmentEntity entity) {
        return !ACLoadedMods.isEntityCullingLoaded();
    }

    public boolean shouldRender(GumWormSegmentEntity entity, Frustum camera, double x, double y, double z, float partialTicks) {
        if (super.shouldRender(entity, camera, x, y, z, partialTicks)) {
            return true;
        } else {
            Entity nextWorm = entity.getFrontEntity();
            if (nextWorm != null) {
                Vec3 vec3 = entity.position();
                Vec3 vec31 = nextWorm.position();
                return camera.isVisible(new AABB(vec31.x, vec31.y, vec31.z, vec3.x, vec3.y, vec3.z));
            }
            return false;
        }
    }

    public void submit(CitadelEntityRenderer.State<GumWormSegmentEntity> state, PoseStack poseStack, SubmitNodeCollector bufferIn, CameraRenderState cameraState) {
        GumWormSegmentEntity entity = state.entity;
        float partialTicks = state.partialTick;
        int packedLightIn = state.lightCoords;
        Entity frontAttachedEntity = entity.getFrontEntity();
        Entity backAttachedEntity = entity.getBackEntity();
        float yRotLerp = Mth.lerp(partialTicks, entity.yRotO, entity.getYRot());
        float xRotLerp = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
        poseStack.pushPose();
        poseStack.translate(0.0D, (double) 1F, 0.0D);
        poseStack.rotate(Axis.YN.rotationDegrees(yRotLerp));
        poseStack.rotate(Axis.XP.rotationDegrees(xRotLerp + 180));
        poseStack.translate(0.0D, (double) -0.5F, 0.0D);
        MODEL.setGumVisible(frontAttachedEntity != null, backAttachedEntity != null);
        MODEL.setupAnim(entity, 0.0F, 0.0F, entity.tickCount + partialTicks, 0.0F, 0.0F);
        VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, RenderTypes.entityCutout(getTextureLocation(entity)));
        MODEL.renderToBuffer(poseStack, ivertexbuilder, packedLightIn, getOverlayCoords(entity, 0.0F), -1);
        super.submit(state, poseStack, bufferIn, cameraState);
        poseStack.popPose();
        if(frontAttachedEntity != null){
            Vec3 centeredHeight = new Vec3(0, entity.getBbHeight() * 0.5F, 0);
            Vec3 from = new Vec3(0F, 0, -0.9F).xRot((float) Math.toRadians(180 - xRotLerp)).yRot(-(float) Math.toRadians(yRotLerp)).add(centeredHeight);
            Vec3 attachment = frontAttachedEntity.getPosition(partialTicks).add(0F, entity.getBbHeight() * 0.5F, 0);
            float zBack = 0;
            float yUp = 0;
            float theirYRotLerp = Mth.lerp(partialTicks, frontAttachedEntity.yRotO, frontAttachedEntity.getYRot());
            float theirXRotLerp = frontAttachedEntity.getViewXRot(partialTicks);
            if(frontAttachedEntity instanceof GumWormSegmentEntity){
                zBack = -0.9F;
            }else if(frontAttachedEntity instanceof GumWormEntity){
                zBack = -1.7F;
            }
            Vec3 to = attachment.add(new Vec3(0F, yUp, zBack).xRot(-(float) Math.toRadians(theirXRotLerp)).yRot(-(float) Math.toRadians(theirYRotLerp))).subtract(entity.getPosition(partialTicks));
            VertexConsumer gumConsumer = GeometryBuffer.submit(bufferIn, RenderTypes.entityCutout(TEXTURE_CONNECTOR));
            poseStack.pushPose();
            poseStack.translate(from.x, from.y, from.z);
            renderGum(to.subtract(from), poseStack, gumConsumer, packedLightIn, getOverlayCoords(entity, 0.0F));
            poseStack.popPose();
        }
    }

    public static void renderGum(Vec3 to, PoseStack poseStack, VertexConsumer gumConsumer, int packedLightIn, int overlayCoords) {
        double d = to.horizontalDistance();
        float rotY = (float) (Mth.atan2(to.x, to.z) * (double) (180F / (float) Math.PI));
        float rotX = (float) (-(Mth.atan2(to.y, d) * (double) (180F / (float) Math.PI))) - 90.0F;
        float length = (float) to.length();
        poseStack.pushPose();
        poseStack.rotate(Axis.YP.rotationDegrees(rotY));
        poseStack.rotate(Axis.XP.rotationDegrees(rotX));
        poseStack.translate(0, -length, 0);
        PoseStack.Pose posestack$pose = poseStack.last();
        Matrix4f matrix4f = posestack$pose.pose();
        gumConsumer.addVertex(matrix4f, 0, 0, -0.5F).setColor(255, 255, 255, 255).setUv(0, 0).setOverlay(overlayCoords).setLight(packedLightIn).setNormal(0.0F, -1.0F, 0.0F);
        gumConsumer.addVertex(matrix4f, 0, 0, 0.5F).setColor(255, 255, 255, 255).setUv(1, 0).setOverlay(overlayCoords).setLight(packedLightIn).setNormal(0.0F, -1.0F, 0.0F);
        gumConsumer.addVertex(matrix4f, 0, length, 0.5F).setColor(255, 255, 255, 255).setUv(1, 1).setOverlay(overlayCoords).setLight(packedLightIn).setNormal(0.0F, -1.0F, 0.0F);
        gumConsumer.addVertex(matrix4f, 0, length, -0.5F).setColor(255, 255, 255, 255).setUv(0, 1).setOverlay(overlayCoords).setLight(packedLightIn).setNormal(0.0F, -1.0F, 0.0F);
        poseStack.popPose();
    }

    public static int getOverlayCoords(GumWormSegmentEntity segmentEntity, float f) {
        return OverlayTexture.pack(OverlayTexture.u(f), OverlayTexture.v(segmentEntity.renderHurtFlag));
    }

    public Identifier getTextureLocation(GumWormSegmentEntity entity) {
        switch (entity.getIndex() % 3){
            case 1:
                return TEXTURE_1;
            case 2:
                return TEXTURE_2;
            default:
                return TEXTURE_0;
        }
    }
}
