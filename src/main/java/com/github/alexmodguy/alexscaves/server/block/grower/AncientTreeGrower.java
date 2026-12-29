package com.github.alexmodguy.alexscaves.server.block.grower;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;


public class AncientTreeGrower {

    public static final ResourceKey<Feature> ANCIENT_TREE = ResourceKey.create(Registries.FEATURE, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "ancient_tree"));
    public static final ResourceKey<Feature> GIANT_ANCIENT_TREE = ResourceKey.create(Registries.FEATURE, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "giant_ancient_tree"));

    // No 2x2 mega tree here. Ancient saplings use a 3x3 area.
    public static final TreeGrower GROWER = new TreeGrower(
            WeightedList.of(ANCIENT_TREE), WeightedList.of(), WeightedList.of(), ANCIENT_TREE
    );
    
    // For 3x3 mega tree, we provide a separate grower
    public static final TreeGrower MEGA_GROWER = new TreeGrower(
            WeightedList.of(GIANT_ANCIENT_TREE), WeightedList.of(), WeightedList.of(), GIANT_ANCIENT_TREE
    );

    public static boolean isThreeByThreeSapling(BlockState state, BlockGetter level, BlockPos pos, int x, int z) {
        Block block = state.getBlock();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                mutableBlockPos.set(pos.getX() + x + i, pos.getY(), pos.getZ() + z + j);
                if (!level.getBlockState(mutableBlockPos).is(block)) {
                    return false;
                }
            }
        }
        return true;
    }
}
