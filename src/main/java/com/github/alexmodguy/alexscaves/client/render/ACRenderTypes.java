package com.github.alexmodguy.alexscaves.client.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.TextRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class ACRenderTypes {
    private static final List<RenderPipeline> PIPELINES = new ArrayList<>();
    private static final BlendFunction EYES_ALPHA_TRANSPARENCY = new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE,
            BlendFactor.ONE, BlendFactor.ONE_MINUS_SRC_ALPHA);
    private static final DepthStencilState COLOR_WRITE = new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false);

    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        event.registerStaticPipeline(SUBMARINE_MASK_PIPELINE, RenderPassLayouts.COLOR_DEPTH);
        for (RenderPipeline pipeline : PIPELINES) {
            event.registerStaticPipeline(pipeline, RenderPassLayouts.COLOR_DEPTH);
        }
    }

    private static RenderPipeline pipeline(String name, RenderPipeline.Builder builder, BlendFunction blend, DepthStencilState depth, boolean cull) {
        RenderPipeline pipeline = builder.withLocation(Identifier.fromNamespaceAndPath("alexscaves", "pipeline/" + name))
                .withColorTargetState(new ColorTargetState(blend)).withDepthStencilState(depth).withCull(cull).build();
        PIPELINES.add(pipeline);
        return pipeline;
    }

    private static RenderPipeline.Builder entity(EntityRenderPipelineVariant variant) {
        return RenderPipelines.entity(new RenderPipelines.EntityParameters(variant, null)).toBuilder();
    }

    private static RenderPipeline.Builder light() {
        return RenderPipelines.additiveVisualEffect(new RenderPipelines.AdditiveVisualEffectParameters(PrimitiveTopology.QUADS, null)).toBuilder();
    }

    private static final RenderPipeline PARTICLE_TRAIL_PIPELINE = pipeline("particle_trail", entity(EntityRenderPipelineVariant.ENERGY_SWIRL),
            BlendFunction.TRANSLUCENT, DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> PARTICLE_TRAIL = Util.memoize(texture ->
            RenderType.create("particle_trail", RenderSetup.nonOitBuilder(PARTICLE_TRAIL_PIPELINE)
                    .withTexture("Sampler0", texture, () -> RenderSystem.getSamplerCache().getRepeat(FilterMode.LINEAR, true))
                    .affectsCrumbling()
                    .sortOnUpload()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup()));

    public static RenderType getParticleTrail(Identifier resourceLocation) {
        return PARTICLE_TRAIL.apply(resourceLocation);
    }

    private static final RenderPipeline VOID_BEING_PIPELINE = pipeline("void_being", entity(EntityRenderPipelineVariant.ENERGY_SWIRL),
            BlendFunction.TRANSLUCENT, DepthStencilState.DEFAULT, false);

    public static RenderType getVoidBeingCloud(Identifier resourceLocation) {
        return RenderType.create("void_being", RenderSetup.nonOitBuilder(VOID_BEING_PIPELINE)
                .withTexture("Sampler0", resourceLocation, () -> RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST, true))
                .affectsCrumbling()
                .sortOnUpload()
                .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                .createRenderSetup());
    }

    private static final RenderPipeline EYE_ALPHA_PIPELINE = pipeline("eye_alpha", entity(EntityRenderPipelineVariant.EYES),
            EYES_ALPHA_TRANSPARENCY, new DepthStencilState(CompareOp.EQUAL, true), false);
    private static final Function<Identifier, RenderType> EYE_ALPHA = Util.memoize(texture ->
            RenderType.create("eye_alpha", RenderSetup.nonOitBuilder(EYE_ALPHA_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .affectsCrumbling()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup()));

    public static RenderType getEyesAlphaEnabled(Identifier locationIn) {
        return EYE_ALPHA.apply(locationIn);
    }

    private static final RenderPipeline AMBERSOL_SHINE_PIPELINE = pipeline("ambersol_shine", light(),
            EYES_ALPHA_TRANSPARENCY, DepthStencilState.DEFAULT, true);
    private static final RenderType AMBERSOL_SHINE = RenderType.create("ambersol_shine", RenderSetup.nonOitBuilder(AMBERSOL_SHINE_PIPELINE)
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .affectsCrumbling()
            .sortOnUpload()
            .createRenderSetup());

    public static RenderType getAmbersolShine() {
        return AMBERSOL_SHINE;
    }

    private static final RenderPipeline NUCLEEPER_LIGHTS_PIPELINE = pipeline("nucleeper_lights", light(),
            EYES_ALPHA_TRANSPARENCY, DepthStencilState.DEFAULT, true);
    private static final RenderType NUCLEEPER_LIGHTS = RenderType.create("nucleeper_lights", RenderSetup.nonOitBuilder(NUCLEEPER_LIGHTS_PIPELINE)
            .affectsCrumbling()
            .sortOnUpload()
            .createRenderSetup());

    public static RenderType getNucleeperLights() {
        return NUCLEEPER_LIGHTS;
    }

    private static final RenderPipeline HOLOGRAM_LIGHTS_PIPELINE = pipeline("hologram_lights", ACInternalShaders.hologram(),
            BlendFunction.TRANSLUCENT, COLOR_WRITE, true);
    private static final RenderType HOLOGRAM_LIGHTS = RenderType.create("hologram_lights", RenderSetup.nonOitBuilder(HOLOGRAM_LIGHTS_PIPELINE)
            .affectsCrumbling()
            .sortOnUpload()
            .createRenderSetup());

    public static RenderType getHologramLights() {
        return HOLOGRAM_LIGHTS;
    }

    private static final RenderPipeline CRUCIBLE_ITEM_BEAM_PIPELINE = pipeline("crucible_item_beam", light(),
            BlendFunction.TRANSLUCENT, DepthStencilState.DEFAULT, true);
    private static final RenderType CRUCIBLE_ITEM_BEAM = RenderType.create("crucible_item_beam", RenderSetup.nonOitBuilder(CRUCIBLE_ITEM_BEAM_PIPELINE)
            .affectsCrumbling()
            .sortOnUpload()
            .createRenderSetup());

    public static RenderType getCrucibleItemBeam() {
        return CRUCIBLE_ITEM_BEAM;
    }

    private static final RenderPipeline SUBMARINE_LIGHTS_PIPELINE = pipeline("submarine_lights", light(),
            BlendFunction.TRANSLUCENT, DepthStencilState.DEFAULT, true);
    private static final RenderType SUBMARINE_LIGHTS = RenderType.create("submarine_lights", RenderSetup.nonOitBuilder(SUBMARINE_LIGHTS_PIPELINE)
            .affectsCrumbling()
            .sortOnUpload()
            .createRenderSetup());

    public static RenderType getSubmarineLights() {
        return SUBMARINE_LIGHTS;
    }

    private static final RenderPipeline FERROUSLIME_GEL_PIPELINE = pipeline("ferrouslime_gel", ACInternalShaders.animatedEntity("ferrouslime_gel"),
            BlendFunction.TRANSLUCENT, DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> FERROUSLIME_GEL = Util.memoize(texture ->
            RenderType.create("ferrouslime_gel", RenderSetup.nonOitBuilder(FERROUSLIME_GEL_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .useLightmap()
                    .useOverlay()
                    .affectsCrumbling()
                    .sortOnUpload()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup()));

    public static RenderType getGel(Identifier locationIn) {
        return FERROUSLIME_GEL.apply(locationIn);
    }

    // The model supplies entity vertices even when the shader only uses color and texture coordinates.
    private static final RenderPipeline RADIATION_GLOW_PIPELINE = pipeline("radiation_glow", ACInternalShaders.entity("irradiated"),
            BlendFunction.TRANSLUCENT, DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> RADIATION_GLOW = Util.memoize(texture ->
            RenderType.create("radiation_glow", RenderSetup.nonOitBuilder(RADIATION_GLOW_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .affectsCrumbling()
                    .sortOnUpload()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup()));

    public static RenderType getRadiationGlow(Identifier locationIn) {
        return RADIATION_GLOW.apply(locationIn);
    }

    // The model supplies entity vertices even when the shader only uses color and texture coordinates.
    private static final RenderPipeline BLUE_RADIATION_GLOW_PIPELINE = pipeline("blue_radiation_glow", ACInternalShaders.entity("blue_irradiated"),
            BlendFunction.TRANSLUCENT, DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> BLUE_RADIATION_GLOW = Util.memoize(texture ->
            RenderType.create("blue_radiation_glow", RenderSetup.nonOitBuilder(BLUE_RADIATION_GLOW_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .affectsCrumbling()
                    .sortOnUpload()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup()));

    public static RenderType getBlueRadiationGlow(Identifier locationIn) {
        return BLUE_RADIATION_GLOW.apply(locationIn);
    }

    private static final RenderPipeline FERROUSLIME_GEL_TRIANGLES_PIPELINE = pipeline("ferrouslime_gel_triangles", ACInternalShaders.animatedEntity("ferrouslime_gel").withPrimitiveTopology(PrimitiveTopology.TRIANGLES),
            BlendFunction.TRANSLUCENT, DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> FERROUSLIME_GEL_TRIANGLES = Util.memoize(texture ->
            RenderType.create("ferrouslime_gel_triangles", RenderSetup.nonOitBuilder(FERROUSLIME_GEL_TRIANGLES_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .useLightmap()
                    .useOverlay()
                    .affectsCrumbling()
                    .sortOnUpload()
                    .createRenderSetup()));

    public static RenderType getGelTriangles(Identifier locationIn) {
        return FERROUSLIME_GEL_TRIANGLES.apply(locationIn);
    }

    private static final RenderPipeline SUBMARINE_MASK_PIPELINE = RenderPipelines.WATER_MASK.toBuilder()
            .withLocation(Identifier.parse("alexscaves:pipeline/submarine_mask")).withCull(false).build();
    private static final RenderType SUBMARINE_MASK = RenderType.create("submarine_mask",
            RenderSetup.nonOitBuilder(SUBMARINE_MASK_PIPELINE).affectsCrumbling().sortOnUpload().createRenderSetup());

    public static RenderType getSubmarineMask() {
        return SUBMARINE_MASK;
    }

    private static final RenderPipeline GHOSTLY_PIPELINE = pipeline("ghostly", entity(EntityRenderPipelineVariant.TRANSLUCENT_EMISSIVE),
            BlendFunction.TRANSLUCENT, DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> GHOSTLY = Util.memoize(texture ->
            RenderType.create("ghostly", RenderSetup.nonOitBuilder(GHOSTLY_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .useOverlay()
                    .affectsCrumbling()
                    .sortOnUpload()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup()));

    public static RenderType getGhostly(Identifier texture) {
        return GHOSTLY.apply(texture);
    }

    private static final RenderPipeline TESLA_BULB_PIPELINE = pipeline("tesla_bulb", entity(EntityRenderPipelineVariant.ENERGY_SWIRL),
            BlendFunction.TRANSLUCENT, DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> TESLA_BULB = Util.memoize(texture ->
            RenderType.create("tesla_bulb", RenderSetup.nonOitBuilder(TESLA_BULB_PIPELINE)
                    .withTexture("Sampler0", texture, () -> RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST, true))
                    .sortOnUpload()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup()));

    public static RenderType getTeslaBulb(Identifier resourceLocation) {
        return TESLA_BULB.apply(resourceLocation);
    }

    // Use translucent blending like 1.20 for a more solid rainbow appearance.
    private static final RenderPipeline RAINBOW_PIPELINE = pipeline("rainbow", entity(EntityRenderPipelineVariant.ENERGY_SWIRL),
            BlendFunction.TRANSLUCENT, DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> RAINBOW = Util.memoize(texture ->
            RenderType.create("rainbow", RenderSetup.nonOitBuilder(RAINBOW_PIPELINE)
                    .withTexture("Sampler0", texture, () -> RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST, true))
                    .sortOnUpload()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup()));

    public static RenderType getRainbow(Identifier resourceLocation) {
        return RAINBOW.apply(resourceLocation);
    }

    // Entity models supply the full entity vertex format, unlike the position/color light cone.
    private static final RenderPipeline HOLOGRAM_PIPELINE = pipeline("hologram", entity(EntityRenderPipelineVariant.TRANSLUCENT),
            BlendFunction.TRANSLUCENT, DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> HOLOGRAM = Util.memoize(texture ->
            RenderType.create("hologram", RenderSetup.nonOitBuilder(HOLOGRAM_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .useLightmap()
                    .useOverlay()
                    .affectsCrumbling()
                    .sortOnUpload()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup()));

    public static RenderType getHologram(Identifier locationIn) {
        return HOLOGRAM.apply(locationIn);
    }

    private static final RenderPipeline RED_GHOST_PIPELINE = pipeline("red_ghost", ACInternalShaders.shadedEntity("red_ghost"),
            EYES_ALPHA_TRANSPARENCY, DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> RED_GHOST = Util.memoize(texture ->
            RenderType.create("red_ghost", RenderSetup.nonOitBuilder(RED_GHOST_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .useLightmap()
                    .useOverlay()
                    .sortOnUpload()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup()));

    public static RenderType getRedGhost(Identifier locationIn) {
        return RED_GHOST.apply(locationIn);
    }

    private static final RenderPipeline CAVE_MAP_BACKGROUND_PIPELINE = pipeline("cave_map_background", RenderPipelines.text(new RenderPipelines.TextParameters(TextRenderPipelineVariant.WORLD, null)).toBuilder(),
            BlendFunction.TRANSLUCENT, DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> CAVE_MAP_BACKGROUND = Util.memoize(texture ->
            RenderType.create("cave_map_background", RenderSetup.nonOitBuilder(CAVE_MAP_BACKGROUND_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .useLightmap()
                    .sortOnUpload()
                    .createRenderSetup()));
    private static final RenderPipeline CAVE_MAP_BACKGROUND_CULLED_PIPELINE = pipeline("cave_map_background_culled", RenderPipelines.text(new RenderPipelines.TextParameters(TextRenderPipelineVariant.WORLD, null)).toBuilder(),
            BlendFunction.TRANSLUCENT, DepthStencilState.DEFAULT, true);
    private static final Function<Identifier, RenderType> CAVE_MAP_BACKGROUND_CULLED = Util.memoize(texture ->
            RenderType.create("cave_map_background_culled", RenderSetup.nonOitBuilder(CAVE_MAP_BACKGROUND_CULLED_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .useLightmap()
                    .sortOnUpload()
                    .createRenderSetup()));

    public static RenderType getCaveMapBackground(Identifier locationIn, boolean showBackground) {
        return (showBackground ? CAVE_MAP_BACKGROUND : CAVE_MAP_BACKGROUND_CULLED).apply(locationIn);
    }

    // The page background must remain unlit when the covers rotate.
    private static final RenderPipeline CAVE_BOOK_PIPELINE = pipeline("cave_book", entity(EntityRenderPipelineVariant.EYES),
            BlendFunction.TRANSLUCENT, DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> CAVE_BOOK = Util.memoize(texture ->
            RenderType.create("cave_book", RenderSetup.nonOitBuilder(CAVE_BOOK_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .sortOnUpload()
                    .createRenderSetup()));

    public static RenderType getCaveBook(Identifier texture) {
        return CAVE_BOOK.apply(texture);
    }

    private static final RenderPipeline BOOK_WIDGET_PIPELINE = pipeline("book_widget", ACInternalShaders.shadedEntity("sepia"),
            BlendFunction.TRANSLUCENT, DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> BOOK_WIDGET = Util.memoize(texture ->
            RenderType.create("book_widget", RenderSetup.nonOitBuilder(BOOK_WIDGET_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .useLightmap()
                    .useOverlay()
                    .sortOnUpload()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup()));

    public static RenderType getBookWidget(Identifier locationIn, boolean sepia) {
        return sepia ? BOOK_WIDGET.apply(locationIn) : RenderTypes.entityTranslucent(locationIn);
    }

    private static final RenderPipeline BUBBLED_CULL_PIPELINE = pipeline("bubbled_cull", ACInternalShaders.animatedEntity("bubbled"),
            BlendFunction.TRANSLUCENT, DepthStencilState.DEFAULT, true);
    private static final Function<Identifier, RenderType> BUBBLED_CULL = Util.memoize(texture ->
            RenderType.create("bubbled_cull", RenderSetup.nonOitBuilder(BUBBLED_CULL_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .useLightmap()
                    .useOverlay()
                    .affectsCrumbling()
                    .sortOnUpload()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup()));

    public static RenderType getBubbledCull(Identifier locationIn) {
        return BUBBLED_CULL.apply(locationIn);
    }

    private static final RenderPipeline BUBBLED_NO_CULL_PIPELINE = pipeline("bubbled_no_cull", ACInternalShaders.animatedEntity("bubbled"),
            BlendFunction.TRANSLUCENT, DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> BUBBLED_NO_CULL = Util.memoize(texture ->
            RenderType.create("bubbled_no_cull", RenderSetup.nonOitBuilder(BUBBLED_NO_CULL_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .useLightmap()
                    .useOverlay()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup()));

    public static RenderType getBubbledNoCull(Identifier locationIn) {
        return BUBBLED_NO_CULL.apply(locationIn);
    }

    private static final RenderPipeline RAYGUN_RAY_PIPELINE = pipeline("raygun_ray", entity(EntityRenderPipelineVariant.ENERGY_SWIRL).withPrimitiveTopology(PrimitiveTopology.TRIANGLES),
            BlendFunction.TRANSLUCENT, DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> RAYGUN_RAY = Util.memoize(texture ->
            RenderType.create("raygun_ray", RenderSetup.nonOitBuilder(RAYGUN_RAY_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .affectsCrumbling()
                    .sortOnUpload()
                    .createRenderSetup()));

    public static RenderType getRaygunRay(Identifier locationIn) {
        return RAYGUN_RAY.apply(locationIn);
    }

    private static final RenderPipeline TREMORZILLA_BEAM_PIPELINE = pipeline("tremorzilla_beam", entity(EntityRenderPipelineVariant.ENERGY_SWIRL),
            BlendFunction.TRANSLUCENT, DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> TREMORZILLA_BEAM = Util.memoize(texture ->
            RenderType.create("tremorzilla_beam", RenderSetup.nonOitBuilder(TREMORZILLA_BEAM_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .affectsCrumbling()
                    .sortOnUpload()
                    .createRenderSetup()));

    public static RenderType getTremorzillaBeam(Identifier locationIn) {
        return TREMORZILLA_BEAM.apply(locationIn);
    }

    private static final RenderPipeline PURPLE_WITCH_PIPELINE = pipeline("purple_witch", ACInternalShaders.entity("purple_witch"),
            BlendFunction.LIGHTNING, DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> PURPLE_WITCH = Util.memoize(texture ->
            RenderType.create("purple_witch", RenderSetup.nonOitBuilder(PURPLE_WITCH_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .sortOnUpload()
                    .createRenderSetup()));

    public static RenderType getPurpleWitch(Identifier locationIn) {
        return PURPLE_WITCH.apply(locationIn);
    }

    private static final RenderPipeline WATCHER_APPEARANCE_PIPELINE = pipeline("watcher_appearance", entity(EntityRenderPipelineVariant.TRANSLUCENT_EMISSIVE),
            BlendFunction.TRANSLUCENT, DepthStencilState.DEFAULT, false);
    private static final Function<Identifier, RenderType> WATCHER_APPEARANCE = Util.memoize(texture ->
            RenderType.create("watcher_appearance", RenderSetup.nonOitBuilder(WATCHER_APPEARANCE_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .useOverlay()
                    .sortOnUpload()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup()));

    public static RenderType getWatcherAppearance(Identifier locationIn) {
        return WATCHER_APPEARANCE.apply(locationIn);
    }

}
