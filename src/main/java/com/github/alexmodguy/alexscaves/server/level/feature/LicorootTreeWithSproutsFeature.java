package com.github.alexmodguy.alexscaves.server.level.feature;

import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

public class LicorootTreeWithSproutsFeature extends LicorootTreeFeature {

    @Override
    public MapCodec<? extends Feature> codec() {
        return ACFeatureRegistry.LICOROOT_TREE_WITH_SPROUTS.get();
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource randomSource, BlockPos origin) {
        BlockPos pos = origin;
        if (super.place(level, chunkGenerator, randomSource, origin)) {
            BlockPos.MutableBlockPos branchPos = new BlockPos.MutableBlockPos();

            for (int i = 0; i < 3 + randomSource.nextInt(4); i++) {
                branchPos.set(pos);
                branchPos.move(randomSource.nextInt(12) - 6, randomSource.nextInt(12), randomSource.nextInt(12) - 6);
                while (level.isEmptyBlock(branchPos) && branchPos.getY() > level.getMinY()) {
                    branchPos.move(0, -1, 0);
                }
                if (level.getBlockState(branchPos).isCollisionShapeFullBlock(level, branchPos)) {
                    branchPos.move(0, 1, 0);
                    if (level.getBlockState(branchPos).canBeReplaced() && level.getBlockState(branchPos.below()).is(ACBlockRegistry.BLOCK_OF_FROSTED_CHOCOLATE.get())) {
                        level.setBlock(branchPos, ACBlockRegistry.LICOROOT_SPROUT.get().defaultBlockState(), 3);
                    }
                }
            }
            return true;
        }
        return false;
    }
}
