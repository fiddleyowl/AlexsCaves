package com.github.alexmodguy.alexscaves.client.render.entity.layer;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.NucleeperModel;
import com.github.alexmodguy.alexscaves.server.entity.living.NucleeperEntity;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.monster.creeper.CreeperModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.Creeper;

public class NucleeperEnergySwirlLayer  extends RenderLayer<CitadelMobRenderer.State<NucleeperEntity>, NucleeperModel> {
    private static final Identifier POWER_LOCATION = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/nucleeper/nucleeper_charged.png");
    private final NucleeperModel model = new NucleeperModel(1.0F);

    public NucleeperEnergySwirlLayer(RenderLayerParent<CitadelMobRenderer.State<NucleeperEntity>, NucleeperModel> renderer) {
        super(renderer);
    }

    protected float xOffset(float f) {
        return f * 0.01F;
    }

    protected Identifier getTextureLocation() {
        return POWER_LOCATION;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, CitadelMobRenderer.State<NucleeperEntity> state, float yRot, float xRot) {
        if (state.entity().isPowered()) {
            float age = state.ageInTicks;
            collector.order(1).submitModel(model, state, poseStack, RenderTypes.energySwirl(getTextureLocation(), xOffset(age) % 1.0F, age * 0.01F % 1.0F),
                    light, OverlayTexture.NO_OVERLAY, -8355712, null, state.outlineColor);
        }
    }
}
