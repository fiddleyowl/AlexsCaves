package com.github.alexmodguy.alexscaves.client.model.baked;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class BakedModelShadeLayerFullbright extends DelegateBlockStateModel {

    private final Map<BlockStateModelPart, BlockStateModelPart> fullbrightParts = new ConcurrentHashMap<>();

    public BakedModelShadeLayerFullbright(BlockStateModel originalModel) {
        super(originalModel);
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts) {
        int start = parts.size();
        super.collectParts(level, pos, state, random, parts);
        for (int i = start; i < parts.size(); i++) {
            parts.set(i, fullbrightParts.computeIfAbsent(parts.get(i), BakedModelShadeLayerFullbright::transformUnshadedQuads));
        }
    }

    private static BlockStateModelPart transformUnshadedQuads(BlockStateModelPart part) {
        QuadCollection.Builder quads = new QuadCollection.Builder();
        for (BakedQuad quad : part.getQuads(null)) {
            quads.addUnculledFace(setFullbright(quad));
        }
        for (Direction side : Direction.values()) {
            for (BakedQuad quad : part.getQuads(side)) {
                quads.addCulledFace(side, setFullbright(quad));
            }
        }
        return new SimpleModelWrapper(quads.build(), part.useAmbientOcclusion(), part.particleMaterial());
    }

    private static BakedQuad setFullbright(BakedQuad quad) {
        BakedQuad.MaterialInfo material = quad.materialInfo();
        // Unshaded elements in these models use the upward shade direction in 26.4.
        if (material.shadeDirectionOverride() != Direction.UP) {
            return quad;
        }
        BakedQuad.MaterialInfo fullbright = new BakedQuad.MaterialInfo(material.sprite(), material.layer(),
                material.itemRenderType(), material.itemGlintRenderType(), material.itemGlintSpecialRenderType(),
                material.tintIndex(), material.shadeDirectionOverride(), 15, material.ambientOcclusion());
        return new BakedQuad(quad.position0(), quad.position1(), quad.position2(), quad.position3(),
                quad.packedUV0(), quad.packedUV1(), quad.packedUV2(), quad.packedUV3(), quad.direction(),
                fullbright, quad.bakedNormals(), quad.bakedColors());
    }
}
