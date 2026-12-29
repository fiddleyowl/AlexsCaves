package com.github.alexmodguy.alexscaves.server.level.feature;

import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.block.PingPongSpongeBlock;
import com.github.alexmodguy.alexscaves.server.misc.ACTagRegistry;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

public class PingPongSpongeFeature implements Feature {

    @Override
    public MapCodec<? extends Feature> codec() {
        return ACFeatureRegistry.PING_PONG_SPONGE.get();
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource randomsource, BlockPos origin) {
        BlockPos.MutableBlockPos trenchBottom = new BlockPos.MutableBlockPos();
        trenchBottom.set(origin);
        while (!level.getBlockState(trenchBottom).getFluidState().isEmpty() && trenchBottom.getY() > level.getMinY()) {
            trenchBottom.move(0, -1, 0);
        }
        if (!level.getBlockState(trenchBottom.below()).is(ACBlockRegistry.MUCK.get()) || origin.getY() - trenchBottom.getY() < 15) {
            return false;
        }
        int height = (int) Math.ceil(randomsource.nextFloat() * 3.5F);
        BlockPos genAt = trenchBottom.immutable();
        for (int i = 0; i <= height; i++) {
            BlockPos trunk = genAt.above(i);
            if (canReplace(level.getBlockState(trunk))) {
                level.setBlock(trunk, ACBlockRegistry.PING_PONG_SPONGE.get().defaultBlockState().setValue(PingPongSpongeBlock.TOP, i == height), 2);
            }
        }
        return true;
    }

    private static boolean canReplace(BlockState state) {
        return !state.is(ACTagRegistry.UNMOVEABLE) && state.getFluidState().is(FluidTags.WATER);
    }
}
