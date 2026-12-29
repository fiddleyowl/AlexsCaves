package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.client.render.ColorUtil;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.DeepOneModel;
import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.client.render.entity.layer.ACItemInHandLayer;
import com.github.alexmodguy.alexscaves.server.entity.living.DeepOneEntity;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

import javax.annotation.Nullable;

public class DeepOneRenderer extends CitadelMobRenderer<DeepOneEntity, DeepOneModel> implements CustomBookEntityRenderer{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/deep_one/deep_one.png");
    private static final Identifier TEXTURE_GLOW = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/deep_one/deep_one_glow.png");

    private boolean sepia;
    public DeepOneRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new DeepOneModel(), 0.45F);
        this.addLayer(new LayerGlow());
        this.addLayer(new ACItemInHandLayer<>(this));
    }

    @Override
    protected void scale(DeepOneEntity mob, PoseStack matrixStackIn, float partialTicks) {
        if (mob.isSummoned()) {
            matrixStackIn.translate(0, (mob.getBbHeight() + 1F) * (1F - mob.getSummonProgress(partialTicks)), 0);
        }
    }

    @Nullable
    protected RenderType getRenderType(CitadelMobRenderer.State<DeepOneEntity> state, boolean normal, boolean translucent, boolean outline) {
        return sepia ? ACRenderTypes.getBookWidget(TEXTURE, true) : super.getRenderType(state, normal, translucent, outline);
    }

    @Override
    public void setSepiaFlag(boolean sepiaFlag) {
        this.sepia = sepiaFlag;
    }

    public Identifier getTextureLocation(DeepOneEntity entity) {
        return TEXTURE;
    }

    class LayerGlow extends RenderLayer<CitadelMobRenderer.State<DeepOneEntity>, DeepOneModel> {

        public LayerGlow() {
            super(DeepOneRenderer.this);
        }

        public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<DeepOneEntity> state, float netHeadYaw, float headPitch) {
            DeepOneEntity entitylivingbaseIn = state.entity();
            if (!entitylivingbaseIn.isInvisible()) {
                VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, sepia ? ACRenderTypes.getBookWidget(TEXTURE_GLOW, true) : ACRenderTypes.getGhostly(TEXTURE_GLOW));
                float alpha = 1.0F;
                this.getParentModel().renderToBuffer(matrixStackIn, ivertexbuilder, 240, LivingEntityRenderer.getOverlayCoords(state, 0.0F), ColorUtil.packColor(1.0F, 1.0F, 1.0F, alpha));
            }
        }
    }
}


