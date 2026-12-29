package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.FerrouslimeModel;
import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.client.render.ColorUtil;
import com.github.alexmodguy.alexscaves.server.entity.living.FerrouslimeEntity;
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
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class FerrouslimeRenderer extends CitadelEntityRenderer<FerrouslimeEntity> implements CustomBookEntityRenderer {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/ferrouslime.png");
    private static final Identifier TEXTURE_EYES = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/ferrouslime_eyes.png");
    private static final Identifier TEXTURE_GEL = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/ferrouslime_gel.png");
    public static final FerrouslimeModel FERROUSLIME_MODEL = new FerrouslimeModel();
    private boolean sepia = false;

    public FerrouslimeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
    }

    public void submit(CitadelEntityRenderer.State<FerrouslimeEntity> state, PoseStack poseStack, SubmitNodeCollector source, CameraRenderState cameraState) {
        FerrouslimeEntity entity = state.entity;
        float partialTicks = state.partialTick;
        int light = state.lightCoords;
        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        poseStack.pushPose();
        poseStack.translate(0, 0.2F + entity.getBbHeight() * 0.5F, 0);
        float ageInTicks = entity.tickCount + partialTicks;
        float orbitDist = entity.getSlimeSize(partialTicks) * 0.1F;
        for (int i = 1; i <= entity.getHeadCount(); i++) {
            Vec3 vec3 = entity.getHeadOffsetPos(i);
            if (i > entity.prevHeadCount) {
                vec3 = vec3.scale(entity.getMergeProgress(partialTicks));
            }
            poseStack.pushPose();
            poseStack.translate(vec3.x + orbitDist * Math.sin(i + ageInTicks * 0.05F), vec3.y + orbitDist * Math.sin(2 + i + ageInTicks * 0.1F), vec3.z + orbitDist * Math.cos(i + ageInTicks * 0.035F));
            poseStack.rotate(Axis.YP.rotationDegrees(180 - bodyYaw));
            renderHead(entity, partialTicks, poseStack, source, light);
            poseStack.popPose();
        }
        float gelSize = entity.getSlimeSize(partialTicks) - 0.2F;
        poseStack.pushPose();
        if(sepia || entity.isFakeEntity()){
            renderGel(entity, partialTicks, poseStack, GeometryBuffer.submit(source, ACRenderTypes.getBookWidget(TEXTURE_GEL, sepia)), gelSize, light);
        }else{
            renderGel(entity, partialTicks, poseStack, GeometryBuffer.submit(source, ACRenderTypes.getGel(TEXTURE_GEL)), gelSize, light);
            renderGelSpikes(entity, partialTicks, poseStack, GeometryBuffer.submit(source, ACRenderTypes.getGelTriangles(TEXTURE_GEL)), gelSize, light);
        }
        poseStack.popPose();
        poseStack.popPose();
        super.submit(state, poseStack, source, cameraState);
    }

    private void renderHead(FerrouslimeEntity entity, float partialTicks, PoseStack poseStack, SubmitNodeCollector source, int packedLight) {
        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float headYaw = Mth.rotLerp(partialTicks, entity.yHeadRotO, entity.yHeadRot) - bodyYaw;
        float headPitch = Mth.rotLerp(partialTicks, entity.xRotO, entity.getXRot());
        poseStack.pushPose();
        poseStack.rotate(Axis.ZP.rotationDegrees(180));
        FERROUSLIME_MODEL.setupAnim(entity, 0, 0, entity.tickCount + partialTicks, headYaw, headPitch);
        VertexConsumer textureConsumer = GeometryBuffer.submit(source, sepia ? ACRenderTypes.getBookWidget(TEXTURE, true) : RenderTypes.entityCutout(TEXTURE));
        FERROUSLIME_MODEL.renderToBuffer(poseStack, textureConsumer, packedLight, OverlayTexture.pack(0.0F, entity.hurtTime > 0 || entity.deathTime > 0), -1);
        VertexConsumer eyesConsumer = GeometryBuffer.submit(source, sepia ? ACRenderTypes.getBookWidget(TEXTURE_EYES, true) : RenderTypes.eyes(TEXTURE_EYES));
        FERROUSLIME_MODEL.renderToBuffer(poseStack, eyesConsumer, packedLight, OverlayTexture.pack(0.0F, entity.hurtTime > 0 || entity.deathTime > 0), -1);
        poseStack.popPose();
    }


    private void renderGelSpikes(FerrouslimeEntity entity, float partialTicks, PoseStack poseStack, VertexConsumer consumer, float size, int packedLight) {
        float length = (size + 1) * entity.getAttackProgress(partialTicks);
        if (length > 0) {
            for (int i = 0; i < 8; i++) {
                poseStack.pushPose();
                poseStack.rotate(Axis.YP.rotationDegrees(i * 45));
                poseStack.rotate(Axis.XP.rotationDegrees(20 * (float) Math.sin(i * 2.3F + (entity.tickCount + partialTicks) * 0.4F)));
                poseStack.rotate(Axis.ZP.rotationDegrees(20 * (float) Math.sin(i * 2.3F + (entity.tickCount + partialTicks) * 0.4F)));
                Matrix4f cubeAt = poseStack.last().pose();
                Matrix3f matrix3f = poseStack.last().normal();
                this.spikeCubeFace(entity, cubeAt, matrix3f, consumer, size * 0.25F, length, size * 0.25F, packedLight);
                poseStack.popPose();
            }
        }
    }

    private void spikeCubeFace(FerrouslimeEntity entity, Matrix4f matrix4f, Matrix3f matrix3f, VertexConsumer vertexConsumer, float offset, float length, float width, int packedLightIn) {
        int overlayCoords = OverlayTexture.pack(0.0F, entity.hurtTime > 0 || entity.deathTime > 0);
        int hurtColor = entity.hurtTime > 0 || entity.deathTime > 0 ? 10 : 255;
        vertexConsumer.addVertex(matrix4f, 0, 0, offset + length).setColor(255, hurtColor, hurtColor, 255).setUv((float) 0, (float) 0).setOverlay(overlayCoords).setLight(packedLightIn).setNormal(0.0F, -1.0F, 0.0F);
        vertexConsumer.addVertex(matrix4f, 0, width, offset).setColor(255, hurtColor, hurtColor, 255).setUv((float) width, (float) length).setOverlay(overlayCoords).setLight(packedLightIn).setNormal(0.0F, -1.0F, 0.0F);
        vertexConsumer.addVertex(matrix4f, 0, -width, offset).setColor(255, hurtColor, hurtColor, 255).setUv((float) 0, (float) length).setOverlay(overlayCoords).setLight(packedLightIn).setNormal(0.0F, -1.0F, 0.0F);

    }

    private void renderGel(FerrouslimeEntity entity, float partialTicks, PoseStack poseStack, VertexConsumer consumer, float size, int packedLight) {
        Matrix4f cubeAt = poseStack.last().pose();
        Matrix3f matrix3f = poseStack.last().normal();
        float cubeStart = size * -0.5F;
        float cubeEnd = size * 0.5F;
        float textureScale = cubeEnd - cubeStart;
        float spike = 1;
        this.renderCubeFace(entity, cubeAt, matrix3f, consumer, packedLight, cubeStart, cubeEnd, cubeStart, cubeEnd, cubeEnd, cubeEnd, cubeEnd, cubeEnd, textureScale);
        this.renderCubeFace(entity, cubeAt, matrix3f, consumer, packedLight, cubeStart, cubeEnd, cubeEnd, cubeStart, cubeStart, cubeStart, cubeStart, cubeStart, textureScale);
        this.renderCubeFace(entity, cubeAt, matrix3f, consumer, packedLight, cubeEnd, cubeEnd, cubeEnd, cubeStart, cubeStart, cubeEnd, cubeEnd, cubeStart, textureScale);
        this.renderCubeFace(entity, cubeAt, matrix3f, consumer, packedLight, cubeStart, cubeStart, cubeStart, cubeEnd, cubeStart, cubeEnd, cubeEnd, cubeStart, textureScale);
        this.renderCubeFace(entity, cubeAt, matrix3f, consumer, packedLight, cubeStart, cubeEnd, cubeStart, cubeStart, cubeStart, cubeStart, cubeEnd, cubeEnd, textureScale);
        this.renderCubeFace(entity, cubeAt, matrix3f, consumer, packedLight, cubeStart, cubeEnd, cubeEnd, cubeEnd, cubeEnd, cubeEnd, cubeStart, cubeStart, textureScale);
    }

    private void renderCubeFace(FerrouslimeEntity entity, Matrix4f matrix4f, Matrix3f matrix3f, VertexConsumer vertexConsumer, int packedLightIn, float f1, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float textureScale) {
        int overlayCoords = OverlayTexture.pack(0.0F, entity.hurtTime > 0 || entity.deathTime > 0);
        int hurtColor = entity.hurtTime > 0 || entity.deathTime > 0 ? 10 : 255;
        vertexConsumer.addVertex(matrix4f, f1, f3, f5).setColor(255, hurtColor, hurtColor, 255).setUv((float) 0, (float) textureScale).setOverlay(overlayCoords).setLight(packedLightIn).setNormal(0.0F, -1.0F, 0.0F);
        vertexConsumer.addVertex(matrix4f, f2, f3, f6).setColor(255, hurtColor, hurtColor, 255).setUv((float) textureScale, (float) textureScale).setOverlay(overlayCoords).setLight(packedLightIn).setNormal(0.0F, -1.0F, 0.0F);
        vertexConsumer.addVertex(matrix4f, f2, f4, f7).setColor(255, hurtColor, hurtColor, 255).setUv((float) textureScale, (float) 0).setOverlay(overlayCoords).setLight(packedLightIn).setNormal(0.0F, -1.0F, 0.0F);
        vertexConsumer.addVertex(matrix4f, f1, f4, f8).setColor(255, hurtColor, hurtColor, 255).setUv((float) 0, (float) 0).setOverlay(overlayCoords).setLight(packedLightIn).setNormal(0.0F, -1.0F, 0.0F);
    }

    public Identifier getTextureLocation(FerrouslimeEntity entity) {
        return TEXTURE;
    }

    @Override
    public void setSepiaFlag(boolean sepiaFlag) {
        sepia = sepiaFlag;
    }
}

