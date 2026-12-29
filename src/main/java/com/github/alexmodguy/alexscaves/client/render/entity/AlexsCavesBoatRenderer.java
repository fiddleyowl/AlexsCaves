package com.github.alexmodguy.alexscaves.client.render.entity;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.ACBoatChestModel;
import com.github.alexmodguy.alexscaves.client.model.ACBoatModel;
import com.github.alexmodguy.alexscaves.client.model.PewenBoatModel;
import com.github.alexmodguy.alexscaves.client.model.ThornwoodBoatModel;
import com.github.alexmodguy.alexscaves.server.entity.util.AlexsCavesBoat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import org.joml.Quaternionf;

import java.util.HashMap;

public class AlexsCavesBoatRenderer<T extends AbstractBoat & AlexsCavesBoat> extends EntityRenderer<T, AlexsCavesBoatRenderer.State> {

    public static class State extends BoatRenderState {
        AlexsCavesBoat.Type type;
    }

    private final HashMap<AlexsCavesBoat.Type, Identifier> textureMap = new HashMap<>();
    private final HashMap<AlexsCavesBoat.Type, ACBoatModel> modelMap = new HashMap<>();

    private static final Identifier CHEST_TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/boat/chest.png");
    private static final ACBoatChestModel CHEST_MODEL = new ACBoatChestModel();

    private final boolean isChest;

    public AlexsCavesBoatRenderer(EntityRendererProvider.Context context, boolean isChest) {
        super(context);
        for (AlexsCavesBoat.Type type : AlexsCavesBoat.Type.values()) {
            textureMap.put(type, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/entity/boat/" + type.getName() + "_boat.png"));
        }
        modelMap.put(AlexsCavesBoat.Type.PEWEN, new PewenBoatModel());
        modelMap.put(AlexsCavesBoat.Type.THORNWOOD, new ThornwoodBoatModel());
        this.isChest = isChest;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.type = entity.getACBoatType();
        state.yRot = entity.getYRot(partialTicks);
        state.hurtTime = entity.getHurtTime() - partialTicks;
        state.damageTime = Math.max(entity.getDamage() - partialTicks, 0.0F);
        state.hurtDir = entity.getHurtDir();
        state.bubbleAngle = entity.getBubbleAngle(partialTicks);
        state.isUnderWater = entity.isUnderWater();
        state.rowingTimeLeft = entity.getRowingTime(0, partialTicks);
        state.rowingTimeRight = entity.getRowingTime(1, partialTicks);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector bufferIn, CameraRenderState camera) {
        ACBoatModel model = modelMap.get(state.type);
        poseStack.pushPose();
        poseStack.translate(0.0F, 1.5F, 0.0F);
        poseStack.rotateDegrees(Axis.YP, 180.0F - state.yRot);
        float f = state.hurtTime;
        float f1 = state.damageTime;
        if (f > 0.0F) {
            poseStack.rotateDegrees(Axis.XP, Mth.sin(f) * f * f1 / 10.0F * (float) state.hurtDir);
        }

        float f2 = state.bubbleAngle;
        if (!Mth.equal(f2, 0.0F)) {
            poseStack.rotate((new Quaternionf()).setAngleAxis(f2 * ((float) Math.PI / 180F), 1.0F, 0.0F, 1.0F));
        }

        poseStack.scale(-1.0F, -1.0F, 1.0F);
        if (isChest) {
            poseStack.pushPose();
            poseStack.translate(0.0F, -0.25F, 0.5F);
            bufferIn.submitModel(CHEST_MODEL, state, poseStack, RenderTypes.entityCutout(CHEST_TEXTURE), state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
            poseStack.popPose();
        }
        bufferIn.submitModel(model, state, poseStack, RenderTypes.entityCutout(textureMap.get(state.type)), state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        if (!state.isUnderWater) {
            bufferIn.submitCustomGeometry(poseStack, RenderTypes.waterMask(), (pose, vertices) -> {
                PoseStack maskStack = new PoseStack();
                maskStack.last().set(pose);
                model.getWaterMask().render(maskStack, vertices, state.lightCoords, OverlayTexture.NO_OVERLAY);
            });
        }
        poseStack.popPose();
        super.submit(state, poseStack, bufferIn, camera);
    }
}
