package com.github.alexmodguy.alexscaves.server.level.feature;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

class FillInBubblesWithWaterFeature implements Feature {
    @Override
    public MapCodec<? extends Feature> codec() {
        return ACFeatureRegistry.FILL_IN_BUBBLES_WITH_WATER.get();
    }

    public boolean place(WorldGenLevel worldgenlevel, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 16; ++i) {
            for (int j = 0; j < 16; ++j) {
                int k = origin.getX() + i;
                int l = origin.getZ() + j;
                int i1 = worldgenlevel.getSeaLevel() - 2;
                pos.set(k, i1, l);

            }
        }
        return true;
    }
}
