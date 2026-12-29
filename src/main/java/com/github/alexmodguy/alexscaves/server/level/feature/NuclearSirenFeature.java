package com.github.alexmodguy.alexscaves.server.level.feature;

import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

public class NuclearSirenFeature implements Feature {

    @Override
    public MapCodec<? extends Feature> codec() {
        return ACFeatureRegistry.NUCLEAR_SIREN.get();
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource randomsource, BlockPos origin) {
        BlockPos below = origin;
        if (!level.getBlockState(below.below()).isSolid()) {
            return false;
        }
        BlockPos.MutableBlockPos pillar = new BlockPos.MutableBlockPos();
        pillar.set(below);
        int concrete = 0;
        while(concrete < 1 || !level.getFluidState(pillar).isEmpty()){
            concrete++;
            level.setBlock(pillar, ACBlockRegistry.CINDER_BLOCK.get().defaultBlockState(), 3);
            pillar.move(0, 1, 0);
        }
        level.setBlock(pillar, ACBlockRegistry.CINDER_BLOCK_WALL.get().defaultBlockState(), 3);
        pillar.move(0, 1, 0);
        for (int i = 0; i < 1 + randomsource.nextInt(2); i++) {
            level.setBlock(pillar, Blocks.DARK_OAK_FENCE.defaultBlockState(), 3);
            pillar.move(0, 1, 0);
        }
        level.setBlock(pillar, ACBlockRegistry.NUCLEAR_SIREN.get().defaultBlockState(), 3);
        return true;
    }
}
