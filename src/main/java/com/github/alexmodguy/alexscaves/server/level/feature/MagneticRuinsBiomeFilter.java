package com.github.alexmodguy.alexscaves.server.level.feature;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunctions;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;

public class MagneticRuinsBiomeFilter implements PlacementFilter {
    private static final Identifier WARPED_DEPTH = Identifier.fromNamespaceAndPath("terralith", "overworld/warped_depth");

    @Override
    public boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos origin) {
        if (BiomeFilter.biome().shouldPlace(context, random, origin)) {
            return true;
        }
        // Terralith 3 puts the world floor below the magnetic biome's depth range.
        // Test the same column at cave height without moving the ruins' floor search.
        return usesWarpedDepth(context.generator()) && BiomeFilter.biome().shouldPlace(context, random, origin.atY(0));
    }

    static boolean usesWarpedDepth(ChunkGenerator chunkGenerator) {
        return chunkGenerator instanceof NoiseBasedChunkGenerator generator
                && generator.generatorSettings().value().noiseRouter().depth() instanceof DensityFunctions.HolderHolder depth
                && depth.function().is(WARPED_DEPTH);
    }

    @Override
    public MapCodec<MagneticRuinsBiomeFilter> codec() {
        return ACFeatureRegistry.MAGNETIC_RUINS_BIOME.get();
    }
}
