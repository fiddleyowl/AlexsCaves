package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.CaniacModel;
import com.github.alexmodguy.alexscaves.client.model.GumWormModel;
import com.github.alexmodguy.alexscaves.server.entity.living.CaniacEntity;
import com.github.alexmodguy.alexscaves.server.entity.living.GumWormEntity;
import com.github.alexmodguy.alexscaves.server.entity.living.GumWormSegmentEntity;
import com.github.alexmodguy.alexscaves.server.entity.living.TrilocarisEntity;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class GumWormRenderer extends CitadelMobRenderer<GumWormEntity, GumWormModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/gum_worm.png");

    public GumWormRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new GumWormModel(), 1.2F);
    }

    protected float getFlipDegrees() {
        return 0.0F;
    }

    @Override
    protected void setupRotations(CitadelMobRenderer.State<GumWormEntity> state, PoseStack poseStack, float yawIn, float scale) {
        GumWormEntity entity = state.entity();
        float partialTicks = state.partialTick;
        if (this.isShaking(state)) {
            yawIn += (float)(Math.cos((double)entity.tickCount * 3.25D) * Math.PI * (double)0.4F);
        }

        poseStack.rotate(Axis.YP.rotationDegrees(180.0F - yawIn));
        poseStack.translate(0F, 1F, 0);
        poseStack.rotate(Axis.XP.rotationDegrees(-entity.getViewXRot(partialTicks)));
        poseStack.translate(0F, -1F, 0);

        if (state.isUpsideDown) {
            poseStack.translate(0.0F, entity.getBbHeight() + 0.1F, 0.0F);
            poseStack.rotate(Axis.ZP.rotationDegrees(180.0F));
        }
    }

    @Override
    protected AABB getBoundingBoxForCulling(GumWormEntity entity, float partialTicks) {
        return entity.getBoundingBox().inflate(6);
    }

    public Identifier getTextureLocation(GumWormEntity entity) {
        return TEXTURE;
    }
}


