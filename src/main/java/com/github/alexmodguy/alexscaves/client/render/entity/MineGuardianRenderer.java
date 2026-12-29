package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.MineGuardianModel;
import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.client.render.ColorUtil;
import com.github.alexmodguy.alexscaves.server.entity.living.MineGuardianEntity;
import com.github.alexmodguy.alexscaves.server.misc.ACMath;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import static net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY;

public class MineGuardianRenderer extends CitadelMobRenderer<MineGuardianEntity, MineGuardianModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/mine_guardian.png");
    private static final Identifier TEXTURE_SLEEPING = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/mine_guardian_sleeping.png");
    private static final Identifier TEXTURE_EYE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/mine_guardian_eye.png");
    private static final Identifier TEXTURE_EXPLODE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/mine_guardian_explode.png");


    public MineGuardianRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new MineGuardianModel(), 0.8F);
        this.addLayer(new LayerGlow());
    }

    protected void scale(MineGuardianEntity mob, PoseStack poseStack, float partialTicks) {
        poseStack.scale(1.5F, 1.5F, 1.5F);
    }

    public Identifier getTextureLocation(MineGuardianEntity entity) {
        return entity.isEyeClosed() ? TEXTURE_SLEEPING : TEXTURE;
    }

    private static void shineOriginVertex(VertexConsumer p_114220_, Matrix4f p_114221_, float xOffset, float yOffset) {
        p_114220_.addVertex(p_114221_, 0.0F, 0.0F, 0.0F).setColor(230, 0, 0, 230);
    }

    private static void shineLeftCornerVertex(VertexConsumer p_114215_, Matrix4f p_114216_, float p_114217_, float p_114218_, float xOffset, float yOffset) {
        p_114215_.addVertex(p_114216_, -ACMath.HALF_SQRT_3 * p_114218_, p_114217_, 0).setColor(255, 0, 0, 0);
    }

    private static void shineRightCornerVertex(VertexConsumer p_114224_, Matrix4f p_114225_, float p_114226_, float p_114227_, float xOffset, float yOffset) {
        p_114224_.addVertex(p_114225_, ACMath.HALF_SQRT_3 * p_114227_, p_114226_, 0).setColor(255, 0, 0, 0);
    }


    public void submit(CitadelMobRenderer.State<MineGuardianEntity> state, PoseStack poseStack, SubmitNodeCollector bufferIn, CameraRenderState cameraState) {
        MineGuardianEntity entityIn = state.entity();
        float partialTicks = state.partialTick;
        super.submit(state, poseStack, bufferIn, cameraState);
        float bodyYaw = Mth.rotLerp(partialTicks, entityIn.yBodyRotO, entityIn.yBodyRot);
        float scanProgress = entityIn.getScanProgress(partialTicks);
        if (scanProgress > 0F && entityIn.isAlive() && !entityIn.isExploding()) {
            float ticks = entityIn.tickCount + partialTicks;
            float length = (float) (scanProgress * (4 + Math.sin(ticks * 0.2F + 2)));
            float width = scanProgress * scanProgress * 1F;
            float extraX = (float) (scanProgress * (Math.sin(ticks * 0.1F) * 3));
            poseStack.pushPose();
            poseStack.translate(0, 0.5F, 0);
            poseStack.rotate(Axis.YN.rotationDegrees(bodyYaw));
            poseStack.translate(extraX * 0.5F / 16F, 0.25F, 0.75F);
            poseStack.rotate(Axis.YP.rotationDegrees((float) (Math.sin(ticks * 0.1F) * 32 * scanProgress)));
            model.translateToEye(poseStack);
            poseStack.pushPose();
            poseStack.rotate(Axis.XP.rotationDegrees(90));
            poseStack.rotate(Axis.YP.rotationDegrees(90));
            poseStack.translate(0F, -0.5F, 0F);
            PoseStack.Pose posestack$pose = poseStack.last();
            Matrix4f matrix4f1 = posestack$pose.pose();
            VertexConsumer lightConsumer = GeometryBuffer.submit(bufferIn, ACRenderTypes.getSubmarineLights());
            shineOriginVertex(lightConsumer, matrix4f1, 0, 0);
            shineLeftCornerVertex(lightConsumer, matrix4f1, length, width, 0, 0);
            shineRightCornerVertex(lightConsumer, matrix4f1, length, width, 0, 0);
            shineLeftCornerVertex(lightConsumer, matrix4f1, length, width, 0, 0);
            poseStack.popPose();
            poseStack.popPose();
        }
    }

    class LayerGlow extends RenderLayer<CitadelMobRenderer.State<MineGuardianEntity>, MineGuardianModel> {

        public LayerGlow() {
            super(MineGuardianRenderer.this);
        }

        public void submit(PoseStack poseStack, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<MineGuardianEntity> state, float netHeadYaw, float headPitch) {
            MineGuardianEntity entitylivingbaseIn = state.entity();
            float partialTicks = state.partialTick;
            float explodeProgress = entitylivingbaseIn.getExplodeProgress(partialTicks);
            if (!entitylivingbaseIn.isEyeClosed()) {
                VertexConsumer ivertexbuilder1 = GeometryBuffer.submit(bufferIn, RenderTypes.eyes(TEXTURE_EYE));
                this.getParentModel().renderToBuffer(poseStack, ivertexbuilder1, packedLightIn, LivingEntityRenderer.getOverlayCoords(state, 0.0F), -1);
            }
            VertexConsumer ivertexbuilder4 = GeometryBuffer.submit(bufferIn, ACRenderTypes.getEyesAlphaEnabled(TEXTURE_EXPLODE));
            this.getParentModel().renderToBuffer(poseStack, ivertexbuilder4, packedLightIn, LivingEntityRenderer.getOverlayCoords(state, 0.0F), ColorUtil.packColor(1.0F, 1.0F, 1.0F, explodeProgress));

        }
    }
}


