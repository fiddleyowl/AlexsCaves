package com.github.alexmodguy.alexscaves.server.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.material.MapColor;

public class PorousCoprolithBlock extends Block {
    public PorousCoprolithBlock(Properties properties) {
        super(properties.mapColor(MapColor.DIRT).requiresCorrectToolForDrops().strength(1.75F, 4.0F).sound(BlockSoundSets.CALCITE).noOcclusion());
    }

}
