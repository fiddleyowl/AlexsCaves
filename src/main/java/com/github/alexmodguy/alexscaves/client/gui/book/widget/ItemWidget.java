package com.github.alexmodguy.alexscaves.client.gui.book.widget;

import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.client.render.item.ACItemstackRenderer;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.google.gson.annotations.Expose;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import net.minecraft.core.registries.Registries;

public class ItemWidget extends BookWidget {

    @Expose
    private String item;
    @Expose
    private String nbt;
    @Expose
    private boolean sepia;

    @Expose(serialize = false, deserialize = false)
    private ItemStack actualItem = ItemStack.EMPTY;

    public ItemWidget(int displayPage, String item, String nbt, boolean sepia, int x, int y, float scale) {
        super(displayPage, Type.ITEM, x, y, scale);
        this.item = item;
        this.nbt = nbt;
        this.sepia = sepia;
    }

    public void render(PoseStack poseStack, SubmitNodeCollector bufferSource, float partialTicks, boolean onFlippingPage) {
        if (actualItem == null && item != null) {
            actualItem = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(item)));
            if (nbt != null && !nbt.isEmpty()) {
                CompoundTag parsedTag = null;
                try {
                    parsedTag = TagParser.parseCompoundFully(nbt);
                } catch (CommandSyntaxException e) {
                    e.printStackTrace();
                }
                if (parsedTag != null) {
                    final CompoundTag finalTag = parsedTag;
                    CustomData.update(DataComponents.CUSTOM_DATA, actualItem, existingTag -> {
                        existingTag.merge(finalTag);
                    });
                }
            }
        }
        float scale = 16.0F * getScale();

        poseStack.pushPose();
        poseStack.translate(getX(), getY(), 0);
        poseStack.translate(0, 0, 50);
        renderItem(actualItem, poseStack, bufferSource, sepia, scale);
        poseStack.popPose();

    }

    public static void renderItem(ItemStack itemStack, PoseStack poseStack, SubmitNodeCollector bufferSource, boolean sepia, float scale){
        if(itemStack == null){
            return;
        }
        poseStack.pushPose();
        try {
            poseStack.scale(scale, scale, scale);
            if (!sepia) {
                poseStack.rotate(Axis.YP.rotationDegrees(180F));
                poseStack.rotate(Axis.ZP.rotationDegrees(180F));
            } else {
                poseStack.rotate(Axis.ZN.rotationDegrees(180F));
                poseStack.scale(-1F, 1F, 1F);
                ACItemstackRenderer.sepiaFlag = true;
            }
            if (sepia) {
                renderSepiaItem(poseStack, itemStack, bufferSource);
            } else {
                ItemStackRenderState item = new ItemStackRenderState();
                Minecraft.getInstance().getItemModelResolver().updateForTopItem(item, itemStack, ItemDisplayContext.GUI, Minecraft.getInstance().level, null, 0);
                item.submit(poseStack, bufferSource, 240, OverlayTexture.NO_OVERLAY, 0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (sepia) {
                ACItemstackRenderer.sepiaFlag = false;
            }
            poseStack.popPose();
        }
    }

    public static void renderSepiaItem(PoseStack poseStack, ItemStack itemStack, SubmitNodeCollector bufferSource) {
        ItemStackRenderState item = new ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(item, itemStack, ItemDisplayContext.GUI, Minecraft.getInstance().level, null, 0);
        item.submit(poseStack, new SubmitNodeStorage() {
            @Override
            public void submitItem(PoseStack pose, ItemDisplayContext context, int light, int overlay, int outline, int[] tints, ItemQuads quads, ItemStackRenderState.FoilType foil) {
                QuadInstance instance = new QuadInstance();
                instance.setLightCoords(light);
                instance.setOverlayCoords(overlay);
                Map<Identifier, VertexConsumer> buffers = new HashMap<>();
                for (BakedQuad quad : quads.all()) {
                    Identifier atlas = quad.materialInfo().sprite().atlasLocation();
                    VertexConsumer buffer = buffers.computeIfAbsent(atlas, id -> GeometryBuffer.submit(bufferSource, ACRenderTypes.getBookWidget(id, true)));
                    buffer.putBakedQuad(pose.last(), quad, instance);
                }
            }

            @Override
            public void submitCustomGeometry(PoseStack pose, RenderType type, SubmitNodeCollector.CustomGeometryRenderer geometry) {
                bufferSource.submitCustomGeometry(pose, type, geometry);
            }
        }, 240, OverlayTexture.NO_OVERLAY, 0);
    }
}
