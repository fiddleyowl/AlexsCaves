package com.github.alexmodguy.alexscaves.server.level.feature;

import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

public class AmberMonolithFeature implements Feature {

    @Override
    public MapCodec<? extends Feature> codec() {
        return ACFeatureRegistry.AMBER_MONOLITH.get();
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource randomsource, BlockPos origin) {
        BlockPos below = origin;
        if (!level.getBlockState(below.below()).isSolid()) {
            return false;
        }
        BlockPos.MutableBlockPos pillar = new BlockPos.MutableBlockPos();
        pillar.set(below);
        for (int i = 0; i < 4 + randomsource.nextInt(2); i++) {
            level.setBlock(pillar, ACBlockRegistry.LIMESTONE_PILLAR.get().defaultBlockState(), 3);
            pillar.move(0, 1, 0);
        }
        level.setBlock(pillar, ACBlockRegistry.AMBER_MONOLITH.get().defaultBlockState(), 3);
        if (randomsource.nextBoolean()) {
            pillar.move(0, 1, 0);
            level.setBlock(pillar, ACBlockRegistry.LIMESTONE_SLAB.get().defaultBlockState(), 3);
        }
        BlockPos pillarTop = pillar.immutable();
        for (int i = 0; i < 4 + randomsource.nextInt(6); i++) {
            BlockPos offset = pillarTop.offset(randomsource.nextInt(6) - 3, 1, randomsource.nextInt(6) - 3);
            while (level.isEmptyBlock(offset) && offset.getY() > level.getMinY()) {
                offset = offset.below();
            }
            if (level.getBlockState(offset).isFaceSturdy(level, offset, Direction.UP) && level.isEmptyBlock(offset.above())) {
                BlockState randomState;
                float f = randomsource.nextFloat();
                if (f < 0.3F) {
                    randomState = ACBlockRegistry.LIMESTONE_SLAB.get().defaultBlockState();
                } else if (f < 0.6F) {
                    randomState = ACBlockRegistry.LIMESTONE_PILLAR.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
                } else if (f < 0.9F) {
                    randomState = ACBlockRegistry.LIMESTONE_PILLAR.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
                } else {
                    randomState = ACBlockRegistry.AMBER.get().defaultBlockState();
                }
                level.setBlock(offset.above(), randomState, 3);

            }
        }
        return true;
    }
}
