package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.CandicornModel;
import com.github.alexmodguy.alexscaves.client.render.entity.layer.CandicornRiderLayer;
import com.github.alexmodguy.alexscaves.client.render.entity.layer.LicowitchPossessionLayer;
import com.github.alexmodguy.alexscaves.server.entity.living.CandicornEntity;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;

public class CandicornRenderer extends CitadelMobRenderer<CandicornEntity, CandicornModel> {
    private static final Identifier TEXTURE_0 = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/candicorn_0.png");
    private static final Identifier TEXTURE_1 = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/candicorn_1.png");
    private static final Identifier TEXTURE_2 = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/candicorn_2.png");
    private static final Identifier TEXTURE_3 = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/candicorn_3.png");
    private static final Identifier TEXTURE_4 = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/candicorn_4.png");

    public CandicornRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new CandicornModel(), 0.8F);
        this.addLayer(new CandicornRiderLayer(this));
        this.addLayer(new LicowitchPossessionLayer(this));
    }

    public void submit(CitadelMobRenderer.State<CandicornEntity> state, PoseStack poseStack, SubmitNodeCollector source, CameraRenderState cameraState) {
        super.submit(state, poseStack, source, cameraState);
    }

    public Identifier getTextureLocation(CandicornEntity entity) {
        switch (entity.getVariant()) {
            case 1:
                return TEXTURE_1;
            case 2:
                return TEXTURE_2;
            case 3:
                return TEXTURE_3;
            case 4:
                return TEXTURE_4;
            default:
                return TEXTURE_0;
        }
    }
}


