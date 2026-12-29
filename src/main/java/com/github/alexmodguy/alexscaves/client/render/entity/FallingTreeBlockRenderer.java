package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.server.entity.item.FallingTreeBlockEntity;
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
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

public class FallingTreeBlockRenderer extends CitadelEntityRenderer<FallingTreeBlockEntity> {

    public FallingTreeBlockRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
    }

    public void submit(CitadelEntityRenderer.State<FallingTreeBlockEntity> state, PoseStack stack, SubmitNodeCollector source, CameraRenderState cameraState) {
        FallingTreeBlockEntity entity = state.entity;
        float f2 = state.partialTick;
        int i = state.lightCoords;
        stack.pushPose();
        float fallProgress = entity.getFallProgress(f2);
        rotateBasedOnDirection(stack, entity.getFallDirection(), fallProgress * fallProgress * 90F);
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

    private void rotateBasedOnDirection(PoseStack poseStack, Direction fallDirection, float f) {
        switch (fallDirection) {
            case NORTH:
                poseStack.rotate(Axis.XN.rotationDegrees(f));
                break;
            case SOUTH:
                poseStack.rotate(Axis.XP.rotationDegrees(f));
                break;
            case EAST:
                poseStack.rotate(Axis.ZN.rotationDegrees(f));
                break;
            case WEST:
                poseStack.rotate(Axis.ZP.rotationDegrees(f));
                break;
        }
    }

    public Identifier getTextureLocation(FallingTreeBlockEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}

