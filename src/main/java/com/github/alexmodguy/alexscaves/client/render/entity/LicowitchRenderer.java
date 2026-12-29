package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.ClientProxy;
import com.github.alexmodguy.alexscaves.client.model.GumbeeperModel;
import com.github.alexmodguy.alexscaves.client.model.LicowitchModel;
import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.client.render.ColorUtil;
import com.github.alexmodguy.alexscaves.client.render.entity.layer.ACItemInHandLayer;
import com.github.alexmodguy.alexscaves.server.entity.living.CorrodentEntity;
import com.github.alexmodguy.alexscaves.server.entity.living.GumWormSegmentEntity;
import com.github.alexmodguy.alexscaves.server.entity.living.GumbeeperEntity;
import com.github.alexmodguy.alexscaves.server.entity.living.LicowitchEntity;
import com.github.alexmodguy.alexscaves.server.item.ACItemRegistry;
import com.github.alexmodguy.alexscaves.server.misc.ACMath;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.github.alexthe666.citadel.client.shader.PostEffectRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.*;

public class LicowitchRenderer extends CitadelMobRenderer<LicowitchEntity, LicowitchModel> {
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/licowitch.png");

    private static final Set<LicowitchEntity> allTeleportingLicowitchOnScreen = new HashSet<>();

    private static final LicowitchModel TELEPORTING_MODEL = new LicowitchModel();

    public LicowitchRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new LicowitchModel(), 0.5F);
        this.addLayer(new ItemLayer());
        this.addLayer(new TeleportingDoubleLayer());
    }

    public static void renderEntireBatch(PoseStack posestack, SubmitNodeCollector bufferSource, CameraRenderState camera, float partialTick) {
        for (LicowitchEntity licowitch : allTeleportingLicowitchOnScreen) {
            Vec3 to = licowitch.getTeleportingToPos();
            float progress = licowitch.getTeleportingProgress(partialTick);
            if (to != null && progress > 0) {
                Vec3 cameraPos = camera.pos;
                float scale = 0.9375F;
                float bodyYaw = licowitch.yBodyRotO + (licowitch.yBodyRot - licowitch.yBodyRotO) * partialTick;
                float headYaw = Mth.rotLerp(partialTick, licowitch.yHeadRotO, licowitch.yHeadRot);
                float netHeadYaw = headYaw - bodyYaw;
                float headPitch = Mth.rotLerp(partialTick, licowitch.xRotO, licowitch.getXRot());
                try {
                    posestack.pushPose();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                posestack.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);
                posestack.translate(to.x, to.y + 1.5F, to.z);
                posestack.scale(-scale, -scale, scale);
                posestack.rotate(Axis.YN.rotationDegrees(180 - bodyYaw));
                VertexConsumer textureBuffer = GeometryBuffer.submit(bufferSource, RenderTypes.entityTranslucentCull(LicowitchRenderer.TEXTURE));
                TELEPORTING_MODEL.setupAnim(licowitch, licowitch.walkAnimation.position(partialTick), licowitch.walkAnimation.speed(partialTick), licowitch.tickCount + partialTick, netHeadYaw, headPitch);
                TELEPORTING_MODEL.renderToBuffer(posestack, textureBuffer, 240, OverlayTexture.pack(0.0F, licowitch.hurtTime > 0 || licowitch.deathTime > 0), ColorUtil.packColor(1.0F, 1.0F - (1F - progress), 1.0F, progress));
                PostEffectRegistry.renderEffectForNextTick(ClientProxy.PURPLE_WITCH_SHADER);
                VertexConsumer witchEffectBuffer = GeometryBuffer.submit(PostEffectRegistry.getSubmitNodeCollector(ClientProxy.PURPLE_WITCH_SHADER), ACRenderTypes.getPurpleWitch(LicowitchRenderer.TEXTURE));
                TELEPORTING_MODEL.renderToBuffer(posestack, witchEffectBuffer, 240, OverlayTexture.pack(0.0F, licowitch.hurtTime > 0 || licowitch.deathTime > 0), ColorUtil.packColor(1.0F, 0.0F, 1.0F, progress));
                posestack.popPose();
            }
        }
        allTeleportingLicowitchOnScreen.clear();
    }

    public void submit(CitadelMobRenderer.State<LicowitchEntity> state, PoseStack poseStack, SubmitNodeCollector bufferIn, CameraRenderState cameraState) {
        LicowitchEntity entityIn = state.entity();
        super.submit(state, poseStack, bufferIn, cameraState);
        if (entityIn.getTeleportingToPos() != null) {
            allTeleportingLicowitchOnScreen.add(entityIn);
        }
    }

    protected void scale(LicowitchEntity entity, PoseStack poseStack, float partialTicks) {
        //witches in vanilla are scaled down for some reason
        poseStack.scale(0.9375F, 0.9375F, 0.9375F);
    }

    public boolean shouldRender(LicowitchEntity entity, Frustum camera, double x, double y, double z, float partialTicks) {
        return super.shouldRender(entity, camera, x, y, z, partialTicks) || entity.getTeleportingToPos() != null;
    }

    public Identifier getTextureLocation(LicowitchEntity entity) {
        return TEXTURE;
    }

    private class ItemLayer extends ACItemInHandLayer<LicowitchEntity, LicowitchModel> {

        private ItemLayer() {
            super(LicowitchRenderer.this);
        }

        @Override
        protected void submitArmWithItem(CitadelMobRenderer.State<LicowitchEntity> state, ItemStackRenderState item, ItemStack itemStack, HumanoidArm humanoidArm, PoseStack poseStack, SubmitNodeCollector multiBufferSource, int packedLight) {
            LivingEntity livingEntity = state.entity();
            if (!itemStack.isEmpty() && livingEntity instanceof LicowitchEntity licowitch) {
                float partialTicks = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
                boolean crossedArms = licowitch.areArmsVisuallyCrossed(partialTicks);

                boolean staff = itemStack.is(ACItemRegistry.SUGAR_STAFF.get());
                poseStack.pushPose();
                if (crossedArms) {
                    this.getParentModel().translateToCrossedArms(humanoidArm, poseStack);
                } else {
                    this.getParentModel().translateToHand(state, humanoidArm, poseStack);
                }
                poseStack.rotate(Axis.XP.rotationDegrees(-90.0F));
                poseStack.rotate(Axis.YP.rotationDegrees(180.0F));
                boolean flag = humanoidArm == HumanoidArm.LEFT;
                if (crossedArms) {
                    poseStack.translate(0.0F, 0.125F, -0.125F);
                } else {
                    poseStack.translate((float) (flag ? 1 : -1) * 0.0325F, 0.125F, -0.125F);
                }
                if (staff) {
                    float forwardsBend = 0;
                    if (licowitch.getAnimation() == LicowitchEntity.ANIMATION_SPELL_0) {
                        forwardsBend = 0.66F * ACMath.cullAnimationTick(licowitch.getAnimationTick(), 1, LicowitchEntity.ANIMATION_SPELL_0, partialTicks, 18, 25);
                    }
                    if (licowitch.getAnimation() == LicowitchEntity.ANIMATION_SPELL_1) {
                        forwardsBend = 0.4F * ACMath.cullAnimationTick(licowitch.getAnimationTick(), 1, LicowitchEntity.ANIMATION_SPELL_1, partialTicks, 25, 27);
                    }
                    if (crossedArms) {
                        poseStack.translate(0.0F, 0, 0.1F);
                        poseStack.rotate(Axis.YP.rotationDegrees(90.0F));
                        poseStack.rotate(Axis.ZP.rotationDegrees(5F));
                        poseStack.rotate(Axis.XP.rotationDegrees(flag ? 20.0F : -20.0F));
                        poseStack.translate(0.0F, 0, -0.05F);
                    } else {
                        poseStack.rotate(Axis.XP.rotationDegrees(-2.5F));
                    }
                    poseStack.translate(0F, -0.25F * forwardsBend, 0F);
                    poseStack.rotate(Axis.XP.rotationDegrees(forwardsBend * -90F));
                } else {
                    poseStack.rotate(Axis.XP.rotationDegrees(10.0F));
                }
                if (licowitch.getAnimation() == LicowitchEntity.ANIMATION_EAT) {
                    float animationIntensity = ACMath.cullAnimationTick(licowitch.getAnimationTick(), 4, LicowitchEntity.ANIMATION_EAT, partialTicks, 0);
                    poseStack.rotate(Axis.XP.rotationDegrees(animationIntensity * 30.0F));
                }
                item.submit(poseStack, multiBufferSource, packedLight, OverlayTexture.NO_OVERLAY, state.outlineColor);
                poseStack.popPose();
            }
        }
    }

    protected void setupRotations(CitadelMobRenderer.State<LicowitchEntity> state, PoseStack poseStack, float f2, float f4) {
        super.setupRotations(state, poseStack, f2, f4);

    }

    class TeleportingDoubleLayer extends RenderLayer<CitadelMobRenderer.State<LicowitchEntity>, LicowitchModel> {

        public TeleportingDoubleLayer() {
            super(LicowitchRenderer.this);
        }

        public void submit(PoseStack poseStack, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<LicowitchEntity> state, float netHeadYaw, float headPitch) {
            LicowitchEntity witch = state.entity();
            float partialTicks = state.partialTick;
            float progress = witch.getTeleportingProgress(partialTicks);
            if (progress > 0.0F) {
                Vec3 to = witch.getTeleportingToPos();
                if (to != null) {
                    Vec3 vec3 = to.subtract(witch.getPosition(partialTicks));
                    if (vec3.length() > 0.5F) {
                        PostEffectRegistry.renderEffectForNextTick(ClientProxy.PURPLE_WITCH_SHADER);
                        VertexConsumer textureBuffer2 = GeometryBuffer.submit(bufferIn, RenderTypes.entityTranslucentCull(LicowitchRenderer.this.getTextureLocation(witch)));
                        this.getParentModel().renderToBuffer(poseStack, textureBuffer2, packedLightIn, LivingEntityRenderer.getOverlayCoords(state, 0.0F), ColorUtil.packColor(1.0F, 1.0F - progress, 1.0F, progress));
                        VertexConsumer witchEffectBuffer2 = GeometryBuffer.submit(PostEffectRegistry.getSubmitNodeCollector(ClientProxy.PURPLE_WITCH_SHADER), ACRenderTypes.getPurpleWitch(LicowitchRenderer.this.getTextureLocation(witch)));
                        this.getParentModel().renderToBuffer(poseStack, witchEffectBuffer2, packedLightIn, LivingEntityRenderer.getOverlayCoords(state, 0.0F), ColorUtil.packColor(1.0F, 0.0F, 1.0F, progress));
                    }
                }
            }

        }
    }
}


