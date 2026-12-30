package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.VesperModel;
import com.github.alexmodguy.alexscaves.server.entity.living.VesperEntity;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;

public class VesperRenderer extends CitadelMobRenderer<VesperEntity, VesperModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/vesper.png");

    public VesperRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new VesperModel(), 0.35F);
    }

    @Override
    protected AABB getBoundingBoxForCulling(VesperEntity entity, float partialTicks) {
        return entity.getBoundingBox().inflate(3, 3, 3);
    }

    public Identifier getTextureLocation(VesperEntity entity) {
        return TEXTURE;
    }
}


