package com.github.alexmodguy.alexscaves.server.block.grower;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.Feature;


public class PewenGrower {

    public static final ResourceKey<Feature> PEWEN_TREE = ResourceKey.create(Registries.FEATURE, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "pewen_tree"));

    public static final TreeGrower GROWER = new TreeGrower(
            WeightedList.of(PEWEN_TREE), WeightedList.of(), WeightedList.of(), PEWEN_TREE
    );
}
