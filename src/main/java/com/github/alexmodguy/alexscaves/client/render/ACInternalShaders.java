package com.github.alexmodguy.alexscaves.client.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.resources.Identifier;

public class ACInternalShaders {

    static RenderPipeline.Builder entity(String shader) {
        return core(shader).withVertexBinding(0, DefaultVertexFormat.ENTITY)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0);
    }

    static RenderPipeline.Builder shadedEntity(String shader) {
        return entity(shader).withBindGroupLayout(BindGroupLayouts.FOG)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER2);
    }

    static RenderPipeline.Builder animatedEntity(String shader) {
        return shadedEntity(shader).withBindGroupLayout(BindGroupLayouts.LIGHTING);
    }

    static RenderPipeline.Builder hologram() {
        return core("hologram").withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR);
    }

    private static RenderPipeline.Builder core(String shader) {
        Identifier location = Identifier.fromNamespaceAndPath("alexscaves", "core/rendertype_" + shader);
        return RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                .withVertexShader(location)
                .withFragmentShader(location)
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withPrimitiveTopology(PrimitiveTopology.QUADS);
    }
}
