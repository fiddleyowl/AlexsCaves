package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.BoundroidModel;
import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.client.render.ColorUtil;
import com.github.alexmodguy.alexscaves.server.entity.living.BoundroidEntity;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

public class BoundroidRenderer extends CitadelMobRenderer<BoundroidEntity, BoundroidModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/boundroid.png");
    private static final Identifier TEXTURE_SCARED = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/boundroid_scared.png");

    public BoundroidRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new BoundroidModel(), 0.8F);
        this.addLayer(new LayerGlow());
    }

    protected void scale(BoundroidEntity mob, PoseStack matrixStackIn, float partialTicks) {
    }

    public Identifier getTextureLocation(BoundroidEntity entity) {
        return entity.isScared() ? TEXTURE_SCARED : TEXTURE;
    }

    protected boolean isShaking(CitadelMobRenderer.State<BoundroidEntity> state) {
        BoundroidEntity entity = state.entity();
        return entity.isScared() || super.isShaking(state);
    }

    class LayerGlow extends RenderLayer<CitadelMobRenderer.State<BoundroidEntity>, BoundroidModel> {

        public LayerGlow() {
            super(BoundroidRenderer.this);
        }

        public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<BoundroidEntity> state, float netHeadYaw, float headPitch) {
            BoundroidEntity entitylivingbaseIn = state.entity();
            float ageInTicks = state.ageInTicks;
            VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, ACRenderTypes.getEyesAlphaEnabled(BoundroidRenderer.this.getTextureLocation(entitylivingbaseIn)));
            float alpha = (float) (1F + Math.sin(ageInTicks * 0.1F + 2F)) * 0.1F + 0.5F;
            this.getParentModel().hideChains();
            this.getParentModel().renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn, LivingEntityRenderer.getOverlayCoords(state, 0.0F), ColorUtil.packColor(1.0F, 1.0F, 1.0F, alpha));
            this.getParentModel().showChains();
        }
    }
}


