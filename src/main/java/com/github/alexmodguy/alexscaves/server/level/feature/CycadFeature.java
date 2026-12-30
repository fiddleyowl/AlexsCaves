package com.github.alexmodguy.alexscaves.server.level.feature;

import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.block.CycadBlock;
import com.github.alexmodguy.alexscaves.server.misc.ACTagRegistry;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

public class CycadFeature implements Feature {

    @Override
    public MapCodec<? extends Feature> codec() {
        return ACFeatureRegistry.CYCAD.get();
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource randomsource, BlockPos origin) {
        BlockPos treeBottom = origin;
        if (!level.getBlockState(treeBottom.below()).is(BlockTags.SUBSTRATE_OVERWORLD)) {
            return false;
        }
        int height = 1 + (int) Math.ceil(randomsource.nextFloat() * 2.5F);
        for (int i = 0; i <= height; i++) {
            BlockPos trunk = treeBottom.above(i);
            if (canReplace(level.getBlockState(trunk))) {
                level.setBlock(trunk, ACBlockRegistry.CYCAD.get().defaultBlockState().setValue(CycadBlock.TOP, i == height), 2);
            }
        }
        return true;
    }

    private static boolean canReplace(BlockState state) {
        return (state.isAir() || state.canBeReplaced()) && !state.is(ACTagRegistry.UNMOVEABLE) && state.getFluidState().isEmpty();
    }
}
