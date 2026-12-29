package com.github.alexmodguy.alexscaves.client.render.entity.layer;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.SubterranodonModel;
import com.github.alexmodguy.alexscaves.client.render.entity.SubterranodonRenderer;
import com.github.alexmodguy.alexscaves.server.entity.living.SubterranodonEntity;
import com.github.alexthe666.citadel.client.render.CitadelEntityRenderer;
import com.github.alexthe666.citadel.client.render.CitadelMobRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class SubterranodonRiderLayer extends RenderLayer<CitadelMobRenderer.State<SubterranodonEntity>, SubterranodonModel> {

    public SubterranodonRiderLayer(SubterranodonRenderer render) {
        super(render);
    }

    public void submit(PoseStack poseStack, SubmitNodeCollector bufferIn, int packedLightIn, CitadelMobRenderer.State<SubterranodonEntity> state, float netHeadYaw, float headPitch) {
        SubterranodonEntity entity = state.entity();
        float partialTicks = state.partialTick;
        float bodyYaw = entity.yBodyRotO + (entity.yBodyRot - entity.yBodyRotO) * partialTicks;
        if (entity.isVehicle()) {
            float flight = entity.getFlyProgress(partialTicks) - entity.getHoverProgress(partialTicks);
            float flightRoll = flight * entity.getFlightRoll(partialTicks);
            Vec3 offset = new Vec3(0, 0.25F, 0.5F);
            Vec3 centerLegPos = getParentModel().getLegPosition(true, offset).add(getParentModel().getLegPosition(false, offset)).scale(0.5F);
            for (Entity passenger : entity.getPassengers()) {
                if (passenger == Minecraft.getInstance().player && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
                    continue;
                }
                AlexsCaves.PROXY.releaseRenderingEntity(passenger.getUUID());
                poseStack.pushPose();
                poseStack.translate(centerLegPos.x, centerLegPos.y + passenger.getBbHeight() - 1.25F * flight, centerLegPos.z + 2 * flight);
                poseStack.rotate(Axis.XP.rotationDegrees(70F * flight));
                poseStack.rotate(Axis.XN.rotationDegrees(180F));
                poseStack.rotate(Axis.YN.rotationDegrees(360 - bodyYaw + flightRoll));
                renderPassenger(passenger, 0, 0, 0, 0, partialTicks, poseStack, bufferIn, packedLightIn);
                poseStack.popPose();
                AlexsCaves.PROXY.blockRenderingEntity(passenger.getUUID());
            }

        }
    }

    public static <E extends Entity> void renderPassenger(E entityIn, double x, double y, double z, float yaw, float partialTicks, PoseStack matrixStack, SubmitNodeCollector bufferIn, int packedLight) {
        EntityRenderDispatcher manager = Minecraft.getInstance().getEntityRenderDispatcher();
        try {
            EntityRenderState passenger = manager.extractEntity(entityIn, partialTicks);
            passenger.lightCoords = packedLight;
            if (passenger instanceof CitadelEntityRenderer.State<?> state) {
                state.yaw = yaw;
            }
            manager.submit(passenger, Minecraft.getInstance().gameRenderer.gameRenderState().levelRenderState.cameraRenderState, x, y, z, matrixStack, bufferIn);
        } catch (Throwable throwable3) {
            CrashReport crashreport = CrashReport.forThrowable(throwable3, "Rendering entity in world");
            CrashReportCategory crashreportcategory = crashreport.addCategory("Entity being rendered");
            entityIn.fillCrashReportCategory(crashreportcategory);
            CrashReportCategory crashreportcategory1 = crashreport.addCategory("Renderer details");
            crashreportcategory1.setDetail("Rotation", Float.valueOf(yaw));
            crashreportcategory1.setDetail("Delta", Float.valueOf(partialTicks));
            throw new ReportedException(crashreport);
        }
    }
}
