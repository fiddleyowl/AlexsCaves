package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.GossamerWormModel;
import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.server.entity.living.GossamerWormEntity;
import com.github.alexmodguy.alexscaves.server.entity.living.GossamerWormPartEntity;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.entity.PartEntity;

import javax.annotation.Nullable;

public class GossamerWormRenderer extends CitadelMobRenderer<GossamerWormEntity, GossamerWormModel> implements CustomBookEntityRenderer {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/gossamer_worm.png");

    private boolean sepia;

    public GossamerWormRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new GossamerWormModel(), 0.9F);
    }

    public boolean shouldRender(GossamerWormEntity entity, Frustum camera, double x, double y, double z, float partialTicks) {
        if (super.shouldRender(entity, camera, x, y, z, partialTicks)) {
            return true;
        } else {
            for (PartEntity part : entity.getParts()) {
                if (camera.isVisible(part instanceof GossamerWormPartEntity segment ? segment.getBoundingBoxForCulling() : part.getBoundingBox())) {
                    return true;
                }
            }
            return false;
        }
    }

    public void submit(CitadelMobRenderer.State<GossamerWormEntity> state, PoseStack poseStack, SubmitNodeCollector source, CameraRenderState cameraState) {
        state.setRenderData(STRAIGHTEN, sepia);
        super.submit(state, poseStack, source, cameraState);
    }

    @Nullable
    protected RenderType getRenderType(CitadelMobRenderer.State<GossamerWormEntity> state, boolean normal, boolean translucent, boolean outline) {
        GossamerWormEntity gossamerWorm = state.entity();
        Identifier resourcelocation = this.getTextureLocation(gossamerWorm);
        if (translucent) {
            return RenderTypes.entityTranslucentCull(resourcelocation);
        } else if (normal) {
            return sepia ? ACRenderTypes.getBookWidget(resourcelocation, true) : ACRenderTypes.getGhostly(resourcelocation);
        } else {
            return outline ? RenderTypes.outline(resourcelocation) : null;
        }
    }

    @Override
    public void setSepiaFlag(boolean sepiaFlag) {
        this.sepia = sepiaFlag;
    }

    public Identifier getTextureLocation(GossamerWormEntity entity) {
        return TEXTURE;
    }
}


