package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.client.ClientProxy;
import com.github.alexmodguy.alexscaves.server.entity.item.DesolateDaggerEntity;
import com.github.alexthe666.citadel.client.render.CitadelEntityRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.github.alexthe666.citadel.client.shader.PostEffectRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class DesolateDaggerRenderer extends CitadelEntityRenderer<DesolateDaggerEntity> {

    public DesolateDaggerRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    public void submit(CitadelEntityRenderer.State<DesolateDaggerEntity> state, PoseStack poseStack, SubmitNodeCollector source, CameraRenderState cameraState) {
        DesolateDaggerEntity entity = state.entity;
        float partialTicks = state.partialTick;
        super.submit(state, poseStack, source, cameraState);
        float ageInTicks = partialTicks + entity.tickCount;
        double stab = Math.max(entity.getStab(partialTicks), Math.sin(ageInTicks * 0.1F) * 0.2F);
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.5D, 0.0D);
        poseStack.rotate(Axis.YN.rotationDegrees(Mth.lerp(partialTicks, entity.yRotO, entity.getYRot()) + 90.0F));
        poseStack.rotate(Axis.ZN.rotationDegrees((float) (Mth.lerp(partialTicks, entity.xRotO, entity.getXRot()) + 5F * Math.sin(ageInTicks * 0.2F))));
        poseStack.rotate(Axis.ZN.rotationDegrees(45));
        float f = 1.0F;
        float f1 = 0;
        float f2 = 0;
        float startAlpha = ageInTicks < 3 ? 0 : (ageInTicks - 3) / 6F;
        float alpha = (float) Math.min(0.6F + stab, Math.min(1F, startAlpha));
        int redOverlay = OverlayTexture.pack(OverlayTexture.u(0), OverlayTexture.v(true));
        poseStack.translate(stab, stab + Math.cos(ageInTicks * 0.1F) * 0.2F, 0);
        renderModel(poseStack, source, entity.daggerRenderStack, entity.level(), alpha, f, f1, f2, 240, redOverlay, null);
        poseStack.popPose();
    }

    static void renderModel(PoseStack poseStack, SubmitNodeCollector source, ItemStack stack, Level level, float alpha, float red, float green, float blue, int light, int overlay, @Nullable RenderType glow) {
        ItemStackRenderState item = new ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(item, stack, ItemDisplayContext.NONE, level, null, 0);
        int color = ARGB.colorFromFloat(alpha, Math.clamp(red, 0.0F, 1.0F), Math.clamp(green, 0.0F, 1.0F), Math.clamp(blue, 0.0F, 1.0F));
        // Item transforms already apply the half-block origin offset.
        item.submit(poseStack, new SubmitNodeStorage() {
            @Override
            public void submitItem(PoseStack pose, ItemDisplayContext context, int lightCoords, int overlayCoords, int outline, int[] tints, ItemQuads quads, ItemStackRenderState.FoilType foil) {
                renderQuadList(pose.last(), GeometryBuffer.submit(source, Sheets.translucentItemSheet()), color, quads.all(), lightCoords, overlayCoords);
                if (glow != null) {
                    renderQuadList(pose.last(), GeometryBuffer.submit(PostEffectRegistry.getSubmitNodeCollector(ClientProxy.PURPLE_WITCH_SHADER), glow), -1, quads.all(), lightCoords, overlayCoords);
                }
            }
        }, light, overlay, 0);
    }

    private static void renderQuadList(PoseStack.Pose pose, VertexConsumer buffer, int color, List<BakedQuad> quads, int light, int overlay) {
        QuadInstance instance = new QuadInstance();
        instance.setColor(color);
        instance.setLightCoords(light);
        instance.setOverlayCoords(overlay);
        for (BakedQuad quad : quads) {
            buffer.putBakedQuad(pose, quad, instance);
        }
    }

    public Identifier getTextureLocation(DesolateDaggerEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}

