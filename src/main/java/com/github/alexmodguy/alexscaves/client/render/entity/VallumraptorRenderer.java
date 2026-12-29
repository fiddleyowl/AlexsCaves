package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.VallumraptorModel;
import com.github.alexmodguy.alexscaves.server.entity.living.VallumraptorEntity;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public class VallumraptorRenderer extends CitadelMobRenderer<VallumraptorEntity, VallumraptorModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/vallumraptor.png");
    private static final Identifier TEXTURE_ELDER = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/vallumraptor_elder.png");
    private static final Identifier TEXTURE_ALAN = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/vallumraptor_alan.png");
    private static final Identifier TEXTURE_ALAN_ELDER = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/vallumraptor_alan_elder.png");
    private static final Identifier TEXTURE_RETRO = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/vallumraptor_retro.png");
    private static final Identifier TEXTURE_RETRO_ELDER = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/vallumraptor_retro_elder.png");

    private static final Identifier TEXTURE_TECTONIC = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/vallumraptor_tectonic.png");
    private static final Identifier TEXTURE_TECTONIC_ELDER = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/vallumraptor_tectonic_elder.png");

    public VallumraptorRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new VallumraptorModel(), 0.3F);
        this.addLayer(new ItemLayer());
    }

    protected void scale(VallumraptorEntity mob, PoseStack matrixStackIn, float partialTicks) {
        if (mob.isElder()) {
            matrixStackIn.scale(1.1F, 1.1F, 1.1F);
        }
        float alpha = 1.0F - 0.9F * mob.getHideProgress(partialTicks);
        this.model.setAlpha(alpha);
    }

    public Identifier getTextureLocation(VallumraptorEntity entity) {
        if(entity.hasCustomName() && "alan".equalsIgnoreCase(entity.getName().getString())){
            return entity.isElder() ? TEXTURE_ALAN_ELDER : TEXTURE_ALAN;
        }else if(entity.getAltSkin() == 1){
            return entity.isElder() ? TEXTURE_RETRO_ELDER : TEXTURE_RETRO;
        }else if(entity.getAltSkin() == 2){
            return entity.isElder() ? TEXTURE_TECTONIC_ELDER : TEXTURE_TECTONIC;
        }else{
            return entity.isElder() ? TEXTURE_ELDER : TEXTURE;
        }
    }



    @Nullable
    protected RenderType getRenderType(CitadelMobRenderer.State<VallumraptorEntity> state, boolean defColor, boolean invis, boolean v) {
        VallumraptorEntity entity = state.entity();
        if (entity.getHideProgress(1.0F) > 0.0F) {
            Identifier resourcelocation = this.getTextureLocation(entity);
            return RenderTypes.entityTranslucent(resourcelocation);
        } else {
            return super.getRenderType(state, defColor, invis, v);
        }
    }

    class ItemLayer extends RenderLayer<CitadelMobRenderer.State<VallumraptorEntity>, VallumraptorModel> {

        public ItemLayer() {
            super(VallumraptorRenderer.this);
        }

        public void submit(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<VallumraptorEntity> state, float netHeadYaw, float headPitch) {
            VallumraptorEntity entitylivingbaseIn = state.entity();
            ItemStack itemstack = entitylivingbaseIn.getMainHandItem();
            if (!itemstack.isEmpty()) {
                boolean left = entitylivingbaseIn.isLeftHanded();
                matrixStackIn.pushPose();
                if (entitylivingbaseIn.isBaby()) {
                    matrixStackIn.scale(0.5F, 0.5F, 0.5F);
                    matrixStackIn.translate(0.0D, 1.5D, 0D);
                }
                matrixStackIn.pushPose();
                getParentModel().translateToHand(matrixStackIn, left);
                if (entitylivingbaseIn.isBaby()) {
                    matrixStackIn.translate(0.0D, 0.1F, -0.6D);
                }
                matrixStackIn.translate(left ? -0.2F : 0.2F, 0.2F, -0.3F);
                matrixStackIn.rotate(Axis.XP.rotationDegrees(180));
                matrixStackIn.rotate(Axis.ZP.rotationDegrees(-10));
                CitadelMobRenderer.submitItem(entitylivingbaseIn, itemstack, ItemDisplayContext.GROUND, matrixStackIn, bufferIn, packedLightIn);
                matrixStackIn.popPose();
                matrixStackIn.popPose();
            }
        }
    }
}

