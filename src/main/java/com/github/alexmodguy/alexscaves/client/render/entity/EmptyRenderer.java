package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexthe666.citadel.client.render.CitadelEntityRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

public class EmptyRenderer<T extends Entity> extends CitadelEntityRenderer<T> {

    public EmptyRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    public void submit(CitadelEntityRenderer.State<T> state, PoseStack poseStack, SubmitNodeCollector source, CameraRenderState cameraState) {
        super.submit(state, poseStack, source, cameraState);
    }

    public Identifier getTextureLocation(T entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}

