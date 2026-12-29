package com.github.alexmodguy.alexscaves.client.gui.book.widget;

import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.client.render.entity.CustomBookEntityRenderer;
import com.github.alexmodguy.alexscaves.mixin.LivingEntityAccessor;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.math.Axis;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.storage.TagValueInput;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class EntityWidget extends BookWidget {

    @Expose
    @SerializedName("entity_id")
    private String entityId;
    @Expose
    private String nbt;
    @Expose
    private boolean sepia;
    @Expose
    @SerializedName("rot_x")
    private float rotX;
    @Expose
    @SerializedName("rot_y")
    private float rotY;
    @Expose
    @SerializedName("rot_z")
    private float rotZ;

    @Expose(serialize = false, deserialize = false)
    private Entity actualRenderEntity = null;

    public EntityWidget(int displayPage, String entityId, boolean sepia, String entityNBT, int x, int y, float scale) {
        this(displayPage, Type.ENTITY, entityId, sepia, entityNBT, x, y, scale);
    }

    public EntityWidget(int displayPage, Type type, String entityId, boolean sepia, String entityNBT, int x, int y, float scale) {
        super(displayPage, type, x, y, scale);
        this.entityId = entityId;
        this.sepia = sepia;
        this.nbt = entityNBT;
    }


    public void render(PoseStack poseStack, SubmitNodeCollector bufferSource, float partialTicks, boolean onFlippingPage) {
        if (actualRenderEntity == null) {
            EntityType type = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse(entityId));
            if (type != null) {
                actualRenderEntity = type.create(Minecraft.getInstance().level, EntitySpawnReason.LOAD);
                if (actualRenderEntity != null) {
                    BaseSpawner.SET_DISPLAY_ENTITY_ID.process(actualRenderEntity);
                }
                if (actualRenderEntity instanceof LivingEntity living && nbt != null && !nbt.isEmpty()) {
                    try {
                        ((LivingEntityAccessor) living).alexscaves$readAdditionalSaveData(TagValueInput.create(ProblemReporter.DISCARDING, living.registryAccess(), TagParser.parseCompoundFully(nbt)));
                    } catch (CommandSyntaxException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        }
        if (actualRenderEntity == null) {
            return;
        }
        float entityScale = 100.0F * getScale();
        float entityBBSize = Math.max(actualRenderEntity.getBbWidth(), actualRenderEntity.getBbHeight());
        if ((double) entityBBSize > 1.0D) {
            entityScale /= entityBBSize * 1.5F;
        }
        poseStack.pushPose();
        poseStack.translate(getX(), getY(), 120);
        poseStack.scale(entityScale, entityScale, entityScale);
        poseStack.rotate(Axis.XP.rotationDegrees(rotX));
        poseStack.rotate(Axis.YP.rotationDegrees(rotY));
        poseStack.rotate(Axis.ZP.rotationDegrees(rotZ));
        renderEntityInSepia(actualRenderEntity, 0, partialTicks, poseStack, bufferSource, 240);
        poseStack.popPose();
    }


    protected boolean isSepia() {
        return sepia;
    }


    private void renderEntityInSepia(Entity entityIn, float yaw, float partialTicks, PoseStack matrixStack, SubmitNodeCollector bufferIn, int packedLight) {
        EntityRenderer render = null;
        EntityRenderDispatcher manager = Minecraft.getInstance().getEntityRenderDispatcher();
        try {
            render = manager.getRenderer(entityIn);
            if (entityIn instanceof LivingEntity living) {
                if(render instanceof CustomBookEntityRenderer customBookEntityRenderer){
                    if(sepia){
                        customBookEntityRenderer.setSepiaFlag(true);
                    }
                    matrixStack.rotate(Axis.YP.rotationDegrees(180));
                    matrixStack.rotate(Axis.ZP.rotationDegrees(180));
                    try {
                        EntityRenderState state = manager.extractEntity(entityIn, 0.0F);
                        state.lightCoords = packedLight;
                        manager.submit(state, Minecraft.getInstance().gameRenderer.gameRenderState().levelRenderState.cameraRenderState,
                                0.0D, 0.0D, 0.0D, matrixStack, bufferIn);
                    } finally {
                        if(sepia) {
                            customBookEntityRenderer.setSepiaFlag(false);
                        }
                    }
                }else if (render instanceof LivingEntityRenderer renderer) {
                    EntityModel model = renderer.getModel();
                    LivingEntityRenderState state = (LivingEntityRenderState) renderer.createRenderState(living, partialTicks);
                    VertexConsumer ivertexbuilder = GeometryBuffer.submit(bufferIn, ACRenderTypes.getBookWidget(renderer.getTextureLocation(state), sepia));
                    matrixStack.pushPose();
                    state.walkAnimationPos = 0.0F;
                    state.walkAnimationSpeed = 0.0F;
                    state.ageInTicks = 1.0F;
                    state.yRot = 0.0F;
                    state.xRot = 0.0F;
                    model.setupAnim(state);
                    matrixStack.scale(living.getScale(), living.getScale(), living.getScale());
                    model.renderToBuffer(matrixStack, ivertexbuilder, packedLight, OverlayTexture.NO_OVERLAY, -1);
                    matrixStack.popPose();
                }
            }
        } catch (Throwable throwable3) {
            CrashReport crashreport = CrashReport.forThrowable(throwable3, "Rendering entity in world");
            CrashReportCategory crashreportcategory = crashreport.addCategory("Entity being rendered");
            entityIn.fillCrashReportCategory(crashreportcategory);
            CrashReportCategory crashreportcategory1 = crashreport.addCategory("Renderer details");
            crashreportcategory1.setDetail("Assigned renderer", render);
            crashreportcategory1.setDetail("Rotation", Float.valueOf(yaw));
            crashreportcategory1.setDetail("Delta", Float.valueOf(partialTicks));
            throw new ReportedException(crashreport);
        }
    }

}
