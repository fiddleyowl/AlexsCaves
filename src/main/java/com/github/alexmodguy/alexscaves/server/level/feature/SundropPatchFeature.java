package com.github.alexmodguy.alexscaves.server.level.feature;

import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.block.SprinklesBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

public class SundropPatchFeature implements Feature {

    @Override
    public MapCodec<? extends Feature> codec() {
        return ACFeatureRegistry.SUNDROP_PATCH.get();
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource randomsource, BlockPos origin) {
        BlockPos below = origin;
        if (!level.getBlockState(below.below()).isSolid()) {
            return false;
        }
        BlockPos.MutableBlockPos pillar = new BlockPos.MutableBlockPos();
        pillar.set(below);
        for (int i = 0; i < 3 + randomsource.nextInt(4); i++) {
            BlockPos offset = below.offset(randomsource.nextInt(12) - 6, 1, randomsource.nextInt(12) - 6);
            while (level.isEmptyBlock(offset) && offset.getY() > level.getMinY()) {
                offset = offset.below();
            }
            if (level.getBlockState(offset).isFaceSturdy(level, offset, Direction.UP) && level.getBlockState(offset).is(ACBlockRegistry.BLOCK_OF_FROSTED_CHOCOLATE.get()) && level.isEmptyBlock(offset.above())) {
                BlockState randomState = ACBlockRegistry.SUNDROP.get().defaultBlockState();
                level.setBlock(offset.above(), randomState, 3);

            }
        }
        return true;
    }
}
