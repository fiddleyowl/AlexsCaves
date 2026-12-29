package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.entity.item.NuclearBombEntity;
import com.github.alexthe666.citadel.client.render.CitadelEntityRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class NuclearBombRenderer extends CitadelEntityRenderer<NuclearBombEntity> {

    public NuclearBombRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    public void submit(CitadelEntityRenderer.State<NuclearBombEntity> renderState, PoseStack poseStack, SubmitNodeCollector source, CameraRenderState cameraState) {
        NuclearBombEntity entity = renderState.entity;
        float partialTicks = renderState.partialTick;
        super.submit(renderState, poseStack, source, cameraState);
        float progress = (entity.getTime() + partialTicks) / NuclearBombEntity.MAX_TIME;
        float expandScale = 1F + (float) Math.sin(progress * progress * Math.PI) * 0.5F;
        poseStack.pushPose();
        poseStack.rotate(Axis.YP.rotationDegrees((float) (Math.cos((double) entity.tickCount * 3.25D) * 1.2F * progress * Math.PI)));
        poseStack.scale(1F + progress * 0.03F, 1, 1F + progress * 0.03F);
        poseStack.pushPose();
        poseStack.scale(expandScale, expandScale - progress * 0.3F, expandScale);
        poseStack.translate(-0.5D, 0.0D, -0.5D);
        BlockState state = ACBlockRegistry.NUCLEAR_BOMB.get().defaultBlockState();
        float f = 1.0F - progress * 0.5F;
        float f1 = 1.0F + progress;
        float f2 = 1.0F - progress;
        renderModel(poseStack, source, state, f, f1, f2, 240);
        poseStack.popPose();
        poseStack.popPose();
    }

    public static void renderModel(PoseStack poseStack, SubmitNodeCollector source, BlockState state, float red, float green, float blue, int light) {
        BlockStateModel model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(BlockAndTintGetter.EMPTY, BlockPos.ZERO, state, RandomSource.create(42L), parts);
        QuadInstance instance = new QuadInstance();
        instance.setColor(ARGB.colorFromFloat(1.0F, Math.clamp(red, 0.0F, 1.0F), Math.clamp(green, 0.0F, 1.0F), Math.clamp(blue, 0.0F, 1.0F)));
        instance.setLightCoords(light);
        Map<RenderType, VertexConsumer> buffers = new HashMap<>();
        for (BlockStateModelPart part : parts) {
            for (Direction direction : Direction.values()) {
                renderQuadList(poseStack.last(), source, buffers, instance, part.getQuads(direction));
            }
            renderQuadList(poseStack.last(), source, buffers, instance, part.getQuads(null));
        }
    }

    private static void renderQuadList(PoseStack.Pose pose, SubmitNodeCollector source, Map<RenderType, VertexConsumer> buffers, QuadInstance instance, List<BakedQuad> quads) {
        for (BakedQuad quad : quads) {
            VertexConsumer buffer = buffers.computeIfAbsent(quad.materialInfo().itemRenderType(), type -> GeometryBuffer.submit(source, type));
            buffer.putBakedQuad(pose, quad, instance);
        }
    }

    public Identifier getTextureLocation(NuclearBombEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}

