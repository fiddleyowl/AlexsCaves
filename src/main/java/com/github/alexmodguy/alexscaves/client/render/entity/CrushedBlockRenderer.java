package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.server.entity.item.CrushedBlockEntity;
import com.github.alexmodguy.alexscaves.server.entity.util.MovingBlockData;
import com.github.alexthe666.citadel.client.render.CitadelEntityRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.SpecialBlockModelWrapper;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

public class CrushedBlockRenderer extends CitadelEntityRenderer<CrushedBlockEntity> {

    public CrushedBlockRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
    }

    public void submit(CitadelEntityRenderer.State<CrushedBlockEntity> state, PoseStack stack, SubmitNodeCollector source, CameraRenderState cameraState) {
        CrushedBlockEntity entity = state.entity;
        float f2 = state.partialTick;
        int i = state.lightCoords;
        stack.pushPose();
        float crush = entity.getCrushProgress(f2);
        stack.translate(0F, crush * -0.5F, 0F);
        stack.scale(1F, 1F - crush, 1F);
        stack.pushPose();
        for (MovingBlockData data : entity.getData()) {
            BlockState blockstate = data.getState();
            BlockModel model = Minecraft.getInstance().getModelManager().getBlockModelSet().get(blockstate);
            if (blockstate.getRenderShape() != RenderShape.INVISIBLE || model instanceof SpecialBlockModelWrapper<?>) {
                stack.pushPose();
                stack.translate(-0.5D, -0.5D, -0.5D);
                stack.translate(data.getOffset().getX(), data.getOffset().getY(), data.getOffset().getZ());
                if (model instanceof SpecialBlockModelWrapper<?> && blockstate.hasProperty(HorizontalDirectionalBlock.FACING)) {
                    float f = blockstate.getValue(HorizontalDirectionalBlock.FACING).toYRot();
                    stack.translate(0.5D, 0.5D, 0.5D);
                    stack.rotate(Axis.YP.rotationDegrees(-f));
                    stack.translate(-0.5D, -0.5D, -0.5D);
                }
                BlockModelRenderState blockModel = new BlockModelRenderState();
                model.update(blockModel, blockstate, BlockDisplayContext.create(), 42L);
                blockModel.submitMultiLayer(stack, source, i, OverlayTexture.NO_OVERLAY, state.outlineColor);
                stack.popPose();
            }
        }
        stack.popPose();
        stack.popPose();
        super.submit(state, stack, source, cameraState);
    }

    public Identifier getTextureLocation(CrushedBlockEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}


