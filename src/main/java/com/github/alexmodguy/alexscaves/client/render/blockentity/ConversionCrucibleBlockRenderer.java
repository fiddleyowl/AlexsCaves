package com.github.alexmodguy.alexscaves.client.render.blockentity;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.ClientProxy;
import com.github.alexmodguy.alexscaves.client.render.ColorUtil;
import com.github.alexmodguy.alexscaves.client.model.ConversionCrucibleModel;
import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.client.render.entity.SugarStaffHexRenderer;
import com.github.alexmodguy.alexscaves.server.block.blockentity.ConversionCrucibleBlockEntity;
import com.github.alexmodguy.alexscaves.server.misc.ACMath;
import com.github.alexthe666.citadel.client.render.CitadelBlockEntityRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.github.alexthe666.citadel.client.shader.PostEffectRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix3f;
import org.joml.Matrix4f;


public class ConversionCrucibleBlockRenderer<T extends ConversionCrucibleBlockEntity> implements CitadelBlockEntityRenderer<T> {

    private static final ConversionCrucibleModel MODEL = new ConversionCrucibleModel();
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/conversion_crucible.png");
    private static final Identifier TEXTURE_OVERLAY = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/conversion_crucible_active.png");
    private static final Identifier TEXTURE_FLUID = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/conversion_crucible_fluid.png");
    private static final Identifier TEXTURE_HEX = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/sugar_staff_hex.png");

    protected final RandomSource random = RandomSource.create();

    public ConversionCrucibleBlockRenderer(BlockEntityRendererProvider.Context rendererDispatcherIn) {

    }

    @Override
    public void render(T crucible, float partialTicks, PoseStack poseStack, SubmitNodeCollector bufferIn, int combinedLightIn, int combinedOverlayIn) {
        float conversionProgress = crucible.getConversionProgress(partialTicks);
        float splashProgress = crucible.getSplashProgress(partialTicks);
        float showItemProgress = crucible.getItemDisplayProgress(partialTicks) * (1F - splashProgress);
        float conversionProgressSq = conversionProgress * conversionProgress;
        float conversionProgressSqrt = (float) Math.sqrt(conversionProgress);
        float ageInTicks = crucible.tickCount + partialTicks;
        ItemStack displayStack = crucible.getDisplayItem();
        int intcolor = crucible.getConvertingToColor();
        float r = (float) ((intcolor & 16711680) >> 16) / 255.0F;
        float g = (float) ((intcolor & '\uff00') >> 8) / 255.0F;
        float b = (float) ((intcolor & 255) >> 0) / 255.0F;
        float bob1 = (float) (Math.sin(ageInTicks * 0.5F) * 0.25F) + 0.75F;
        float bob2 = ((float) (Math.sin(ageInTicks * 0.25F) * 0.25F) + 0.75F) * 0.4F;

        poseStack.pushPose();
        poseStack.translate(0.5F, 1.5F, 0.5F);
        poseStack.rotate(Axis.XP.rotationDegrees(-180));
        MODEL.hideBeam(true);
        MODEL.hideSauce(true);
        MODEL.setupAnim(null, splashProgress, conversionProgress, ageInTicks, 0, 0);
        MODEL.setFilledLevel(crucible.getFilledLevel());
        MODEL.renderToBuffer(poseStack, GeometryBuffer.submit(bufferIn, RenderTypes.entityCutout(TEXTURE)), combinedLightIn, combinedOverlayIn, ColorUtil.packColor(1.0F, 1.0F, 1.0F, 1.0F));
        if(conversionProgress > 0){
            poseStack.pushPose();
            poseStack.translate(0, 1.3F, 0);
            poseStack.rotate(Axis.YP.rotationDegrees(ageInTicks * 15.0F));
            poseStack.scale(15 * conversionProgress, 15 * conversionProgress, 15 * conversionProgress);
            for(int i = 0; i < 5; i++){
                float f = (1F - i / 5F) * 0.5F;
                float bob3 = (float) (Math.sin(ageInTicks * 0.5F + i) * 0.005F);
                SugarStaffHexRenderer.renderHex(poseStack, bufferIn, ACRenderTypes.getVoidBeingCloud(TEXTURE_HEX), f * conversionProgressSqrt, r, g, b);
                poseStack.translate(0, -0.005F - bob3 * 0.03F, 0);
            }
            poseStack.popPose();
        }
        if(crucible.getFilledLevel() > 0){
            MODEL.hideBeam(true);
            MODEL.hideSauce(false);
            MODEL.renderToBuffer(poseStack, GeometryBuffer.submit(bufferIn, ACRenderTypes.getVoidBeingCloud(TEXTURE_FLUID)), combinedLightIn, combinedOverlayIn, ColorUtil.packColor(r, g, b, 1.0F));
        }
        MODEL.hideBeam(false);
        MODEL.hideSauce(true);
        MODEL.renderToBuffer(poseStack, GeometryBuffer.submit(bufferIn, ACRenderTypes.getVoidBeingCloud(TEXTURE_OVERLAY)), combinedLightIn, combinedOverlayIn, ColorUtil.packColor(r, g, b, Math.max(splashProgress, bob1 * conversionProgress)));
        poseStack.popPose();
        float cameraY = Minecraft.getInstance().getEntityRenderDispatcher().camera.yRot();
        float lightLength = 1.25F + bob2;
        float lightWidth = 0.35F;
        Component text = crucible.getDisplayText();
        if(showItemProgress > 0.0F) {
            poseStack.translate(0.5F, 1.25F, 0.5F);
            if(!displayStack.isEmpty()) {
                poseStack.pushPose();
                poseStack.translate(-0.15F, bob2 - 0.15F, -0.15F);
                poseStack.scale(0.35F, 0.35F, 0.35F);
                poseStack.translate(0.5F, 0.0, 0.5F);
                poseStack.rotate(Axis.YN.rotationDegrees(ageInTicks * 3.0F));
                poseStack.translate(0.0F, 0.5F, 0.0F);
                ItemStackRenderState item = new ItemStackRenderState();
                Minecraft.getInstance().getItemModelResolver().updateForTopItem(item, displayStack, ItemDisplayContext.NONE, crucible.getLevel(), null, 0);
                renderModel(poseStack, bufferIn, item, showItemProgress * 0.35F, r, g, b);
                poseStack.popPose();
            }
            if(text != null){
                poseStack.pushPose();
                poseStack.translate(0F, 0.45F + bob2, 0F);
                poseStack.rotate(Axis.YP.rotationDegrees(180 - cameraY));
                poseStack.rotate(Axis.XP.rotationDegrees(180));
                poseStack.scale(0.02F, 0.02F, 0.02F);
                float f = (float)(-Minecraft.getInstance().font.width(text) / 2);
                bufferIn.submitText(poseStack, f, 0.0F, text.getVisualOrderText(), false, Font.DisplayMode.NORMAL, 240, ARGB.color(Math.clamp((int) (showItemProgress * 255), 4, 255), 255, 255, 255), 0, ARGB.color((int) (Math.clamp((int) (showItemProgress * 200), 4, 255)), (int) (r * 255), (int) (g * 255), (int) (b * 255)));
                poseStack.popPose();
            }
            poseStack.pushPose();
            poseStack.translate(0F, -1.1F, 0F);
            poseStack.rotate(Axis.YP.rotationDegrees(180 - cameraY));
            PoseStack.Pose posestack$pose1 = poseStack.last();
            Matrix4f matrix4f2 = posestack$pose1.pose();
            VertexConsumer lightConsumer = GeometryBuffer.submit(bufferIn, ACRenderTypes.getCrucibleItemBeam());
            shineOriginVertex(lightConsumer, matrix4f2, 0, 0, r, g, b, 12 * showItemProgress);
            shineLeftCornerVertex(lightConsumer, matrix4f2, lightLength, lightWidth, 0, 0, r, g, b, 0);
            shineRightCornerVertex(lightConsumer, matrix4f2, lightLength, lightWidth, 0, 0, r, g, b, 0);
            shineLeftCornerVertex(lightConsumer, matrix4f2, lightLength, lightWidth, 0, 0, r, g, b, 0);
            poseStack.popPose();
        }
    }

    private static void renderModel(PoseStack poseStack, SubmitNodeCollector source, ItemStackRenderState item, float alpha, float red, float green, float blue) {
        QuadInstance instance = new QuadInstance();
        instance.setColor(ARGB.colorFromFloat(alpha, Math.clamp(red, 0.0F, 1.0F), Math.clamp(green, 0.0F, 1.0F), Math.clamp(blue, 0.0F, 1.0F)));
        instance.setLightCoords(240);
        item.submit(poseStack, new SubmitNodeStorage() {
            @Override
            public void submitItem(PoseStack pose, ItemDisplayContext context, int light, int overlay, int outline, int[] tints, ItemQuads quads, ItemStackRenderState.FoilType foil) {
                Map<Identifier, VertexConsumer> buffers = new HashMap<>();
                for (BakedQuad quad : quads.all()) {
                    Identifier atlas = quad.materialInfo().sprite().atlasLocation();
                    VertexConsumer buffer = buffers.computeIfAbsent(atlas, id -> GeometryBuffer.submit(source, ACRenderTypes.getTeslaBulb(id)));
                    buffer.putBakedQuad(pose.last(), quad, instance);
                }
            }
        }, 240, OverlayTexture.NO_OVERLAY, 0);
    }


    private static void shineOriginVertex(VertexConsumer vertexConsumer, Matrix4f matrix4f, float xOffset, float yOffset, float r, float g, float b, float a) {
        vertexConsumer.addVertex(matrix4f, 0.0F, 0.0F, 0.0F).setColor(r, g, b, a);
    }

    private static void shineLeftCornerVertex(VertexConsumer vertexConsumer, Matrix4f matrix4f, float length, float width, float xOffset, float yOffset, float r, float g, float b, float a) {
        vertexConsumer.addVertex(matrix4f, -ACMath.HALF_SQRT_3 * width, length, 0).setColor(r, g, b, a);
    }

    private static void shineRightCornerVertex(VertexConsumer vertexConsumer, Matrix4f matrix4f, float length, float width, float xOffset, float yOffset, float r, float g, float b, float a) {
        vertexConsumer.addVertex(matrix4f, ACMath.HALF_SQRT_3 * width, length, 0).setColor(r, g, b, a);
    }

    public int getViewDistance() {
        return 128;
    }

    @Override
    public AABB getRenderBoundingBox(T blockEntity) {
        return blockEntity.getRenderBoundingBox();
    }
}
