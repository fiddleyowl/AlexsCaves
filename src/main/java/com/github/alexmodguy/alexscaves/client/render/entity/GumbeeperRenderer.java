package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.GumbeeperModel;
import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.client.render.ColorUtil;
import com.github.alexmodguy.alexscaves.client.render.entity.layer.GumbeeperEnergySwirlLayer;
import com.github.alexmodguy.alexscaves.client.render.entity.layer.LicowitchPossessionLayer;
import com.github.alexmodguy.alexscaves.server.entity.living.DeepOneMageEntity;
import com.github.alexmodguy.alexscaves.server.entity.living.GumbeeperEntity;
import com.github.alexmodguy.alexscaves.server.misc.ACMath;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import javax.annotation.Nullable;

import static net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY;

public class GumbeeperRenderer extends CitadelMobRenderer<GumbeeperEntity, GumbeeperModel> implements CustomBookEntityRenderer {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/gumbeeper.png");
    private static final Identifier TEXTURE_GLASS = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/gumbeeper_glass.png");
    private static final Identifier TEXTURE_EXPLODE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/gumbeeper_explode.png");
    private static final Identifier TEXTURE_POSSESSED = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/gumbeeper_possessed.png");
    private boolean sepia = false;

    public GumbeeperRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new GumbeeperModel(0.0F), 0.8F);
        this.addLayer(new LayerGlow());
        this.addLayer(new GumbeeperEnergySwirlLayer(this));
        this.addLayer(new LicowitchPossessionLayer<>(this, gumbeeperEntity -> TEXTURE_EXPLODE));
    }

    protected void scale(GumbeeperEntity mob, PoseStack poseStack, float partialTicks) {
    }

    public Identifier getTextureLocation(GumbeeperEntity entity) {
        return TEXTURE;
    }

    @Override
    public void setSepiaFlag(boolean sepiaFlag) {
        this.sepia = sepiaFlag;
    }

    @Nullable
    @Override
    protected RenderType getRenderType(CitadelMobRenderer.State<GumbeeperEntity> state, boolean normal, boolean translucent, boolean outline) {
        GumbeeperEntity deepOneMageEntity = state.entity();
        Identifier resourcelocation = this.getTextureLocation(deepOneMageEntity);
        if (translucent) {
            return RenderTypes.entityTranslucentCull(resourcelocation);
        } else if (normal) {
            return sepia ? ACRenderTypes.getBookWidget(resourcelocation, true) : RenderTypes.entityCutout(resourcelocation);
        } else {
            return outline ? RenderTypes.outline(resourcelocation) : null;
        }
    }

    class LayerGlow extends RenderLayer<CitadelMobRenderer.State<GumbeeperEntity>, GumbeeperModel> {

        public LayerGlow() {
            super(GumbeeperRenderer.this);
        }

        public void submit(PoseStack poseStack, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<GumbeeperEntity> state, float netHeadYaw, float headPitch) {
            GumbeeperEntity entitylivingbaseIn = state.entity();
            float partialTicks = state.partialTick;
            float ageInTicks = state.ageInTicks;
            VertexConsumer ivertexbuilder2 = GeometryBuffer.submit(bufferIn, sepia ? ACRenderTypes.getBookWidget(TEXTURE_GLASS, true) : RenderTypes.entityTranslucentCull(TEXTURE_GLASS));
            this.getParentModel().renderToBuffer(poseStack, ivertexbuilder2, packedLightIn, LivingEntityRenderer.getOverlayCoords(state, 0.0F), -1);
            float explodeProgress = entitylivingbaseIn.getExplodeProgress(partialTicks);
            float alpha = (float)(Math.sin(ageInTicks * 1.2F) + 1F) * 0.5F * explodeProgress * 0.8F;
            VertexConsumer ivertexbuilder4 = GeometryBuffer.submit(bufferIn, ACRenderTypes.getEyesAlphaEnabled(TEXTURE_EXPLODE));
            this.getParentModel().renderToBuffer(poseStack, ivertexbuilder4, packedLightIn, LivingEntityRenderer.getOverlayCoords(state, 0.0F), ColorUtil.packColor(1.0F, 1.0F, 1.0F, alpha));

        }
    }
}


