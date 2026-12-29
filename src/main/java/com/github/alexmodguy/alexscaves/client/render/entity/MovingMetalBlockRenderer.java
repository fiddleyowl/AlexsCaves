package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.server.entity.item.MovingMetalBlockEntity;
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

public class MovingMetalBlockRenderer extends CitadelEntityRenderer<MovingMetalBlockEntity> {

    public MovingMetalBlockRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
    }

    public void submit(CitadelEntityRenderer.State<MovingMetalBlockEntity> state, PoseStack stack, SubmitNodeCollector source, CameraRenderState cameraState) {
        MovingMetalBlockEntity entity = state.entity;
        int i = state.lightCoords;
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

        super.submit(state, stack, source, cameraState);
    }


    public Identifier getTextureLocation(MovingMetalBlockEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}

