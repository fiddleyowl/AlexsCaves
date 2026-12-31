package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.BoundroidWinchModel;
import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.client.render.ColorUtil;
import com.github.alexmodguy.alexscaves.server.entity.living.BoundroidWinchEntity;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class BoundroidWinchRenderer extends CitadelMobRenderer<BoundroidWinchEntity, BoundroidWinchModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/boundroid_winch.png");
    private static final Identifier TEXTURE_GLOW = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/boundroid_winch_glow.png");
    private static final Identifier TEXTURE_CHAIN = Identifier.parse("minecraft:textures/block/iron_chain.png");
    public static final int MAX_CHAIN_SEGMENTS = 256;

    public BoundroidWinchRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new BoundroidWinchModel(), 0.3F);
        this.addLayer(new LayerGlow());
    }

    protected void scale(BoundroidWinchEntity mob, PoseStack matrixStackIn, float partialTicks) {

    }

    public boolean shouldRender(BoundroidWinchEntity entity, Frustum camera, double x, double y, double z, float partialTicks) {
        if (super.shouldRender(entity, camera, x, y, z, partialTicks)) {
            return true;
        } else {
            Entity weapon = entity.getHead();
            if (weapon != null) {
                Vec3 vec3 = entity.position();
                Vec3 vec31 = weapon.position();
                return camera.isVisible(new AABB(vec31.x, vec31.y, vec31.z, vec3.x, vec3.y, vec3.z));
            }
            return false;
        }
    }

    @Override
    protected void setupRotations(CitadelMobRenderer.State<BoundroidWinchEntity> state, PoseStack poseStack, float bodyRot, float entityScale) {
        if (state.isUpsideDown) {
            poseStack.translate(0.0F, (state.boundingBoxHeight + 0.1F) / entityScale, 0.0F);
            poseStack.rotate(Axis.ZP.rotationDegrees(180.0F));
        }
    }

    public void submit(CitadelMobRenderer.State<BoundroidWinchEntity> state, PoseStack poseStack, SubmitNodeCollector source, CameraRenderState cameraState) {
        BoundroidWinchEntity entity = state.entity();
        float partialTicks = state.partialTick;
        int packedLight = state.lightCoords;
        super.submit(state, poseStack, source, cameraState);
        Vec3 translateFrom = entity.getPosition(partialTicks);
        Vec3 modelOffset = model.getChainPosition(new Vec3(0, 0.1F, 0));
        Vec3 chainTo = entity.getChainTo(partialTicks).subtract(translateFrom);
        Vec3 chainFrom = entity.getChainFrom(partialTicks).add(modelOffset).subtract(translateFrom).subtract(chainTo);

        VertexConsumer chainBuffer = GeometryBuffer.submit(source, RenderTypes.entityCutout(TEXTURE_CHAIN));
        int overlayHurtEffect = getOverlayCoords(state, this.getWhiteOverlayProgress(state));
        poseStack.pushPose();
        poseStack.translate(chainTo.x, chainTo.y, chainTo.z);
        renderChain(chainFrom, poseStack, chainBuffer, packedLight, overlayHurtEffect);
        poseStack.popPose();
    }


    private double modifyVecAngle(double dimension) {
        float abs = (float) Math.abs(dimension);
        return Math.signum(dimension) * Math.clamp(Math.pow(abs, 0.1), 0.01 * abs, abs);
    }

    public Identifier getTextureLocation(BoundroidWinchEntity entity) {
        return TEXTURE;
    }

    public static void renderChain(Vec3 to, PoseStack poseStack, VertexConsumer buffer, int packedLightIn, int overlayCoords) {
        double d = to.horizontalDistance();
        float rotY = (float) (Mth.atan2(to.x, to.z) * (double) (180F / (float) Math.PI));
        float rotX = (float) (-(Mth.atan2(to.y, d) * (double) (180F / (float) Math.PI))) - 90.0F;
        float chainWidth = 3F / 16F;
        float chainOffset = chainWidth * -0.5F;
        float chainLength = (float) to.length();
        poseStack.pushPose();
        poseStack.rotate(Axis.YP.rotationDegrees(rotY));
        poseStack.rotate(Axis.XP.rotationDegrees(rotX));
        poseStack.translate(0, -chainLength, 0);
        PoseStack.Pose posestack$pose = poseStack.last();
        Matrix4f matrix4f = posestack$pose.pose();
        Matrix3f matrix3f = posestack$pose.normal();
        //x links
        buffer.addVertex(matrix4f, chainOffset, 0, 0).setColor(255, 255, 255, 255).setUv((float) 0, (float) chainLength).setOverlay(overlayCoords).setLight(packedLightIn).setNormal(0.0F, -1.0F, 0.0F);
        buffer.addVertex(matrix4f, chainWidth + chainOffset, 0, 0).setColor(255, 255, 255, 255).setUv((float) chainWidth, (float) chainLength).setOverlay(overlayCoords).setLight(packedLightIn).setNormal(0.0F, -1.0F, 0.0F);
        buffer.addVertex(matrix4f, chainWidth + chainOffset, chainLength, 0).setColor(255, 255, 255, 255).setUv((float) chainWidth, (float) 0).setOverlay(overlayCoords).setLight(packedLightIn).setNormal(0.0F, -1.0F, 0.0F);
        buffer.addVertex(matrix4f, chainOffset, chainLength, 0).setColor(255, 255, 255, 255).setUv((float) 0, (float) 0).setOverlay(overlayCoords).setLight(packedLightIn).setNormal(0.0F, -1.0F, 0.0F);
        float pixelSkip = 2.5F / 16F;
        //z links
        buffer.addVertex(matrix4f, 0, pixelSkip, chainOffset).setColor(255, 255, 255, 255).setUv((float) chainWidth, (float) chainLength + pixelSkip).setOverlay(overlayCoords).setLight(packedLightIn).setNormal(0.0F, -1.0F, 0.0F);
        buffer.addVertex(matrix4f, 0, pixelSkip, chainWidth + chainOffset).setColor(255, 255, 255, 255).setUv((float) chainWidth * 2, (float) chainLength + pixelSkip).setOverlay(overlayCoords).setLight(packedLightIn).setNormal(0.0F, -1.0F, 0.0F);
        buffer.addVertex(matrix4f, 0, chainLength + pixelSkip, chainWidth + chainOffset).setColor(255, 255, 255, 255).setUv((float) chainWidth * 2, (float) pixelSkip).setOverlay(overlayCoords).setLight(packedLightIn).setNormal(0.0F, -1.0F, 0.0F);
        buffer.addVertex(matrix4f, 0, chainLength + pixelSkip, chainOffset).setColor(255, 255, 255, 255).setUv((float) chainWidth, (float) pixelSkip).setOverlay(overlayCoords).setLight(packedLightIn).setNormal(0.0F, -1.0F, 0.0F);
        poseStack.popPose();
    }

    class LayerGlow extends RenderLayer<CitadelMobRenderer.State<BoundroidWinchEntity>, BoundroidWinchModel> {

        public LayerGlow() {
            super(BoundroidWinchRenderer.this);
        }

        public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<BoundroidWinchEntity> state, float netHeadYaw, float headPitch) {
            float ageInTicks = state.ageInTicks;
            VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, ACRenderTypes.getEyesAlphaEnabled(TEXTURE_GLOW));
            float alpha = (float) (1F + Math.sin(ageInTicks * 0.1F + 2F)) * 0.1F + 0.5F;
            this.getParentModel().renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn, LivingEntityRenderer.getOverlayCoords(state, 0.0F), ColorUtil.packColor(1.0F, 1.0F, 1.0F, alpha));
        }
    }
}

