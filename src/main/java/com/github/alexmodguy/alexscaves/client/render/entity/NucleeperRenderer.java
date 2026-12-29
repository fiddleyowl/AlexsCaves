package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.NucleeperModel;
import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.client.render.ColorUtil;
import com.github.alexmodguy.alexscaves.client.render.entity.layer.NucleeperEnergySwirlLayer;
import com.github.alexmodguy.alexscaves.server.entity.living.NucleeperEntity;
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
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import static net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY;

public class NucleeperRenderer extends CitadelMobRenderer<NucleeperEntity, NucleeperModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/nucleeper/nucleeper.png");
    private static final Identifier TEXTURE_GLOW = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/nucleeper/nucleeper_glow.png");
    private static final Identifier TEXTURE_GLASS = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/nucleeper/nucleeper_glass.png");
    private static final Identifier TEXTURE_BUTTONS_0 = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/nucleeper/nucleeper_buttons_0.png");
    private static final Identifier TEXTURE_BUTTONS_1 = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/nucleeper/nucleeper_buttons_1.png");
    private static final Identifier TEXTURE_BUTTONS_2 = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/nucleeper/nucleeper_buttons_2.png");
    private static final Identifier TEXTURE_EXPLODE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/nucleeper/nucleeper_explode.png");


    public NucleeperRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new NucleeperModel(0.0F), 0.8F);
        this.addLayer(new LayerGlow());
        this.addLayer(new NucleeperEnergySwirlLayer(this));
    }

    protected void scale(NucleeperEntity mob, PoseStack poseStack, float partialTicks) {
    }

    public Identifier getTextureLocation(NucleeperEntity entity) {
        return TEXTURE;
    }

    private static void shineOriginVertex(VertexConsumer p_114220_, Matrix4f p_114221_, float xOffset, float yOffset) {
        p_114220_.addVertex(p_114221_, 0.0F, 0.0F, 0.0F).setColor(0, 255, 0, 230);
    }

    private static void shineLeftCornerVertex(VertexConsumer p_114215_, Matrix4f p_114216_, float p_114217_, float p_114218_, float xOffset, float yOffset) {
        p_114215_.addVertex(p_114216_, -ACMath.HALF_SQRT_3 * p_114218_, p_114217_, 0).setColor(0, 255, 0, 0);
    }

    private static void shineRightCornerVertex(VertexConsumer p_114224_, Matrix4f p_114225_, float p_114226_, float p_114227_, float xOffset, float yOffset) {
        p_114224_.addVertex(p_114225_, ACMath.HALF_SQRT_3 * p_114227_, p_114226_, 0).setColor(0, 255, 0, 0);
    }


    public void submit(CitadelMobRenderer.State<NucleeperEntity> state, PoseStack poseStack, SubmitNodeCollector bufferIn, CameraRenderState cameraState) {
        NucleeperEntity entityIn = state.entity();
        float partialTicks = state.partialTick;
        float closeProgress = entityIn.getCloseProgress(partialTicks);
        if (closeProgress > 0F && entityIn.isAlive() && !entityIn.isExploding()) {
            float sq = Mth.sqrt(closeProgress);
            float length = sq * 3;
            float width = (1F - sq) * 1.25F;
            Vec3 modelOffset = model.getSirenPosition(new Vec3(0, -0.5F, 0));
            poseStack.pushPose();
            poseStack.translate(modelOffset.x, modelOffset.y, modelOffset.z);
            poseStack.rotate(Axis.YP.rotationDegrees(entityIn.getSirenAngle(partialTicks)));
            poseStack.pushPose();
            poseStack.rotate(Axis.ZN.rotationDegrees(90));
            PoseStack.Pose posestack$pose = poseStack.last();
            Matrix4f matrix4f1 = posestack$pose.pose();
            VertexConsumer lightConsumer = GeometryBuffer.submit(bufferIn, ACRenderTypes.getNucleeperLights());
            shineOriginVertex(lightConsumer, matrix4f1, 0, 0);
            shineLeftCornerVertex(lightConsumer, matrix4f1, length, width, 0, 0);
            shineRightCornerVertex(lightConsumer, matrix4f1, length, width, 0, 0);
            shineLeftCornerVertex(lightConsumer, matrix4f1, length, width, 0, 0);
            Matrix4f matrix4f2 = posestack$pose.pose();
            poseStack.rotate(Axis.ZN.rotationDegrees(180));
            shineOriginVertex(lightConsumer, matrix4f2, 0, 0);
            shineLeftCornerVertex(lightConsumer, matrix4f2, length, width, 0, 0);
            shineRightCornerVertex(lightConsumer, matrix4f2, length, width, 0, 0);
            shineLeftCornerVertex(lightConsumer, matrix4f2, length, width, 0, 0);
            poseStack.popPose();
            poseStack.popPose();
        }
        super.submit(state, poseStack, bufferIn, cameraState);
    }

    class LayerGlow extends RenderLayer<CitadelMobRenderer.State<NucleeperEntity>, NucleeperModel> {

        public LayerGlow() {
            super(NucleeperRenderer.this);
        }

        public void submit(PoseStack poseStack, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<NucleeperEntity> state, float netHeadYaw, float headPitch) {
            NucleeperEntity entitylivingbaseIn = state.entity();
            float partialTicks = state.partialTick;
            float ageInTicks = state.ageInTicks;
            float alpha = (float) (1F + Math.sin(ageInTicks * 0.3F)) * 0.25F + 0.5F;
            float explodeProgress = entitylivingbaseIn.getExplodeProgress(partialTicks);
            VertexConsumer ivertexbuilder1 = GeometryBuffer.submit(bufferIn, ACRenderTypes.getEyesAlphaEnabled(TEXTURE_GLOW));
            this.getParentModel().renderToBuffer(poseStack, ivertexbuilder1, packedLightIn, LivingEntityRenderer.getOverlayCoords(state, 0.0F), ColorUtil.packColor(1.0F, 1.0F, 1.0F, alpha));
            VertexConsumer ivertexbuilder2 = GeometryBuffer.submit(bufferIn, RenderTypes.entityTranslucent(TEXTURE_GLASS));
            this.getParentModel().renderToBuffer(poseStack, ivertexbuilder2, packedLightIn, LivingEntityRenderer.getOverlayCoords(state, 0.0F), -1);
            Identifier buttons;
            int buttonDiv = entitylivingbaseIn.tickCount / 5 % 6;
            if(entitylivingbaseIn.isCharged()){
                buttonDiv = entitylivingbaseIn.tickCount / 2 % 6;
            }
            if (buttonDiv < 2) {
                buttons = TEXTURE_BUTTONS_0;
            } else if (buttonDiv < 4) {
                buttons = TEXTURE_BUTTONS_1;
            } else {
                buttons = TEXTURE_BUTTONS_2;
            }
            VertexConsumer ivertexbuilder3 = GeometryBuffer.submit(bufferIn, RenderTypes.eyes(buttons));
            this.getParentModel().renderToBuffer(poseStack, ivertexbuilder3, packedLightIn, LivingEntityRenderer.getOverlayCoords(state, 0.0F), -1);
            VertexConsumer ivertexbuilder4 = GeometryBuffer.submit(bufferIn, ACRenderTypes.getEyesAlphaEnabled(TEXTURE_EXPLODE));
            this.getParentModel().renderToBuffer(poseStack, ivertexbuilder4, packedLightIn, LivingEntityRenderer.getOverlayCoords(state, 0.0F), ColorUtil.packColor(1.0F, 1.0F, 1.0F, explodeProgress));

        }
    }
}


