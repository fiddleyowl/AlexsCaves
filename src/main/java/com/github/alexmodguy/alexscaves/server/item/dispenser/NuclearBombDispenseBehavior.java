package com.github.alexmodguy.alexscaves.server.item.dispenser;

import com.github.alexmodguy.alexscaves.server.entity.item.NuclearBombEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;

public class NuclearBombDispenseBehavior implements DispenseBehavior {
    public static final NuclearBombDispenseBehavior INSTANCE = new NuclearBombDispenseBehavior();
    public static final MapCodec<NuclearBombDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

    private NuclearBombDispenseBehavior() {
    }

    @Override
    public DispenseBehavior.DispenseResult execute(BlockSource blockSource, ItemStack itemStack) {
        ServerLevel level = blockSource.level();
        BlockPos blockpos = blockSource.pos().relative(blockSource.state().getValue(DispenserBlock.FACING));
        NuclearBombEntity nuclearBomb = new NuclearBombEntity(level, (double) blockpos.getX() + 0.5D, (double) blockpos.getY(), (double) blockpos.getZ() + 0.5D);
        level.addFreshEntity(nuclearBomb);
        level.playSound((Entity) null, nuclearBomb.getX(), nuclearBomb.getY(), nuclearBomb.getZ(), SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.gameEvent((Entity) null, GameEvent.ENTITY_PLACE, blockpos);
        itemStack.shrink(1);
        return DispenseBehavior.DispenseResult.success(itemStack);
    }

    @Override
    public MapCodec<? extends DispenseBehavior> codec() {
        return MAP_CODEC;
    }
}
