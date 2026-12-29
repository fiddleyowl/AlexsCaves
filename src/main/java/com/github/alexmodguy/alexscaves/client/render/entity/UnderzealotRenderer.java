package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.UnderzealotModel;
import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.server.entity.living.UnderzealotEntity;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;

import javax.annotation.Nullable;

public class UnderzealotRenderer extends CitadelMobRenderer<UnderzealotEntity, UnderzealotModel> implements CustomBookEntityRenderer {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/underzealot.png");

    private boolean sepia = false;
    public UnderzealotRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new UnderzealotModel(), 0.25F);
    }


    public void submit(CitadelMobRenderer.State<UnderzealotEntity> state, PoseStack poseStack, SubmitNodeCollector source, CameraRenderState cameraState) {
        UnderzealotEntity entity = state.entity();
        float partialTicks = state.partialTick;
        this.model.noBurrowing = sepia;
        if(entity.getBuriedProgress(partialTicks) == 1.0F && !sepia){
            return;
        }
        super.submit(state, poseStack, source, cameraState);
    }

    @Nullable
    protected RenderType getRenderType(CitadelMobRenderer.State<UnderzealotEntity> state, boolean normal, boolean translucent, boolean outline) {
        return sepia ? ACRenderTypes.getBookWidget(TEXTURE, true) : super.getRenderType(state, normal, translucent, outline);
    }

    @Override
    public void setSepiaFlag(boolean sepiaFlag) {
        this.sepia = sepiaFlag;
    }

    public Identifier getTextureLocation(UnderzealotEntity entity) {
        return TEXTURE;
    }
}


