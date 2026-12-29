package com.github.alexmodguy.alexscaves.client.render.entity.layer;

import com.github.alexmodguy.alexscaves.client.ClientProxy;
import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.client.render.ColorUtil;
import com.github.alexmodguy.alexscaves.server.entity.living.LicowitchEntity;
import com.github.alexmodguy.alexscaves.server.entity.util.PossessedByLicowitch;
import com.github.alexthe666.citadel.client.model.AdvancedEntityModel;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.github.alexthe666.citadel.client.shader.PostEffectRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.Function;

public class LicowitchPossessionLayer<T extends LivingEntity & PossessedByLicowitch, M extends AdvancedEntityModel<T>> extends RenderLayer<CitadelMobRenderer.State<T>, M> {

    private final LivingEntityRenderer<T, CitadelMobRenderer.State<T>, M> renderer;
    private AdvancedEntityModel<T> replacementModel;
    private Function<T, Identifier> replacementTexture;

    public LicowitchPossessionLayer(LivingEntityRenderer<T, CitadelMobRenderer.State<T>, M> renderLayerParent) {
        super(renderLayerParent);
        this.renderer = renderLayerParent;
    }

    public LicowitchPossessionLayer(LivingEntityRenderer<T, CitadelMobRenderer.State<T>, M> renderLayerParent, Function<T, Identifier> replacementTexture) {
        super(renderLayerParent);
        this.renderer = renderLayerParent;
        this.replacementTexture = replacementTexture;
    }

    public LicowitchPossessionLayer(LivingEntityRenderer<T, CitadelMobRenderer.State<T>, M> renderLayerParent, AdvancedEntityModel<T> replacementModel, Function<T, Identifier> replacementTexture) {
        super(renderLayerParent);
        this.renderer = renderLayerParent;
        this.replacementModel = replacementModel;
        this.replacementTexture = replacementTexture;
    }

    public void submit(PoseStack poseStack, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<T> state, float netHeadYaw, float headPitch) {
        T entity = state.entity();
        float limbSwing = state.walkAnimationPos;
        float limbSwingAmount = state.walkAnimationSpeed;
        float ageInTicks = state.ageInTicks;
        if (entity.getPossessedByLicowitchId() != -1) {
            LicowitchEntity licowitch = entity.getPossessingLicowitch(entity.level());
            if (licowitch != null) {
                AdvancedEntityModel<T> model = getParentModel();
                Identifier texture = renderer.getTextureLocation(state);
                if (replacementTexture != null) {
                    texture = replacementTexture.apply(entity);
                }
                if (replacementModel != null) {
                    model = replacementModel;
                    this.getParentModel().copyPropertiesTo(model);
                    model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                }
                float possessAlpha = (float) (0.35F + (1F + Math.sin(ageInTicks * 0.2F)) * 0.15F);
                PostEffectRegistry.renderEffectForNextTick(ClientProxy.PURPLE_WITCH_SHADER);
                model.renderToBuffer(poseStack, GeometryBuffer.submit(bufferIn, RenderTypes.entityTranslucent(texture)), packedLightIn, LivingEntityRenderer.getOverlayCoords(state, 0.0F), ColorUtil.packColor(possessAlpha, 1.0F, 0.3F, 1.0F));
                model.renderToBuffer(poseStack, GeometryBuffer.submit(PostEffectRegistry.getSubmitNodeCollector(ClientProxy.PURPLE_WITCH_SHADER), ACRenderTypes.getPurpleWitch(texture)), packedLightIn, LivingEntityRenderer.getOverlayCoords(state, 0), ColorUtil.packColor(1.0F, 1F, 1F, 1F));
            }
        }
    }
}
