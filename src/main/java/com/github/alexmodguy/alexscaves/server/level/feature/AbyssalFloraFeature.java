package com.github.alexmodguy.alexscaves.server.level.feature;

import com.github.alexmodguy.alexscaves.server.level.feature.config.AbyssalFloraFeatureConfiguration;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

public class AbyssalFloraFeature implements Feature {

    final AbyssalFloraFeatureConfiguration config;

    public AbyssalFloraFeature(AbyssalFloraFeatureConfiguration config) {
        this.config = config;
    }

    @Override
    public MapCodec<? extends Feature> codec() {
        return ACFeatureRegistry.ABYSSAL_FLORA.get();
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource randomsource, BlockPos origin) {
        BlockPos.MutableBlockPos trenchBottom = new BlockPos.MutableBlockPos();
        trenchBottom.set(origin);
        while (!level.getBlockState(trenchBottom).getFluidState().isEmpty() && trenchBottom.getY() > level.getMinY()) {
            trenchBottom.move(0, -1, 0);
        }
        if (origin.getY() - trenchBottom.getY() < 15) {
            return false;
        }
        BlockPos above = trenchBottom.above();
        if (canReplace(level.getBlockState(above))) {
            level.setBlock(above, this.config.floraBlock.getState(level, randomsource, above), 2);
        }
        return true;
    }

    private static boolean canReplace(BlockState state) {
        return state.getFluidState().is(FluidTags.WATER) && state.liquid();
    }
}
