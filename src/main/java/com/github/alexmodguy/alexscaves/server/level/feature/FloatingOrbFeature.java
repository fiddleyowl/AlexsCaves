package com.github.alexmodguy.alexscaves.server.level.feature;

import com.github.alexmodguy.alexscaves.server.level.feature.config.FloatingOrbFeatureConfig;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public class FloatingOrbFeature implements Feature {

    final FloatingOrbFeatureConfig config;

    public FloatingOrbFeature(FloatingOrbFeatureConfig config) {
        this.config = config;
    }

    @Override
    public MapCodec<? extends Feature> codec() {
        return ACFeatureRegistry.FLOATING_ORB.get();
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource randomSource, BlockPos origin) {
        BlockPos pos = origin;
        if (!canReplace(level.getBlockState(pos))) {
            return false;
        }
        int minRadius = this.config.minRadius;
        int radAdd = Math.max(1, this.config.maxRadius - this.config.minRadius);
        int radius = minRadius + randomSource.nextInt(radAdd);
        drawOrb(level, pos, randomSource, this.config.orbBlock, radius + randomSource.nextInt(2) - 1, radius + randomSource.nextInt(2) - 1, radius + randomSource.nextInt(2) - 1);
        return true;
    }

    private static boolean canReplace(BlockState state) {
        return state.isAir() || state.canBeReplaced();
    }

    private static void drawOrb(WorldGenLevel level, BlockPos center, RandomSource random, BlockStateProvider blockState, int radiusX, int radiusY, int radiusZ) {
        double equalRadius = (radiusX + radiusY + radiusZ) / 3.0D;
        for (int x = -radiusX; x <= radiusX; x++) {
            for (int y = -radiusY; y <= radiusY; y++) {
                for (int z = -radiusZ; z <= radiusZ; z++) {
                    BlockPos fill = center.offset(x, y, z);
                    if (fill.distToLowCornerSqr(center.getX(), center.getY(), center.getZ()) <= equalRadius * equalRadius + random.nextFloat() * 2) {
                        if (canReplace(level.getBlockState(fill))) {
                            level.setBlock(fill, blockState.getState(level, random, fill), 3);
                        }
                    }
                }
            }
        }
    }
}
