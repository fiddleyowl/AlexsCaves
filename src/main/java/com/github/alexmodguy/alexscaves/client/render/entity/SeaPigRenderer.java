package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.SeaPigModel;
import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.server.entity.living.SeaPigEntity;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public class SeaPigRenderer extends CitadelMobRenderer<SeaPigEntity, SeaPigModel> implements CustomBookEntityRenderer {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/sea_pig.png");
    private static final Identifier TEXTURE_INNARDS = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/sea_pig_innards.png");
    private boolean sepia = false;

    public SeaPigRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new SeaPigModel(), 0.4F);
        this.addLayer(new LayerOutside());
    }

    @Override
    public Identifier getTextureLocation(SeaPigEntity entity) {
        return TEXTURE_INNARDS;
    }

    @Nullable
    protected RenderType getRenderType(CitadelMobRenderer.State<SeaPigEntity> state, boolean normal, boolean translucent, boolean outline) {
       return sepia ? ACRenderTypes.getBookWidget(TEXTURE_INNARDS, true) : super.getRenderType(state, normal, translucent, outline);
    }

    @Override
    public void setSepiaFlag(boolean sepiaFlag) {
        this.sepia = sepiaFlag;
    }

    class LayerOutside extends RenderLayer<CitadelMobRenderer.State<SeaPigEntity>, SeaPigModel> {


        public LayerOutside() {
            super(SeaPigRenderer.this);
        }

        public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<SeaPigEntity> state, float netHeadYaw, float headPitch) {
            SeaPigEntity entitylivingbaseIn = state.entity();
            float partialTicks = state.partialTick;
            if (entitylivingbaseIn.isDigesting()) {
                ItemStack itemStack = entitylivingbaseIn.getItemInHand(InteractionHand.MAIN_HAND);
                float progress = entitylivingbaseIn.getDigestProgress(partialTicks);
                float invProgress = 1F - progress;
                matrixStackIn.pushPose();
                getParentModel().translateToBody(matrixStackIn);
                matrixStackIn.translate(0F, 0.25F - invProgress * 0.1F, -0.5F + progress * 0.2F);
                matrixStackIn.scale(invProgress, invProgress, invProgress);
                matrixStackIn.rotate(Axis.XN.rotationDegrees(200F));
                matrixStackIn.rotate(Axis.ZN.rotationDegrees((float) (Math.sin(progress * 15) * 4F)));
                CitadelMobRenderer.submitItem(entitylivingbaseIn, itemStack, ItemDisplayContext.GROUND, matrixStackIn, bufferIn, packedLightIn);
                matrixStackIn.popPose();

            }
            VertexConsumer ivertexbuilder1 = GeometryBuffer.submit(bufferIn, SeaPigRenderer.this.sepia ? ACRenderTypes.getBookWidget(TEXTURE, true) : RenderTypes.entityTranslucent(TEXTURE));
            this.getParentModel().renderToBuffer(matrixStackIn, ivertexbuilder1, packedLightIn, LivingEntityRenderer.getOverlayCoords(state, 0.0F), -1);
        }
    }

}
