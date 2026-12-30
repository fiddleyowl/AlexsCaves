package com.github.alexmodguy.alexscaves.server.item;

import com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry;
import com.github.alexmodguy.alexscaves.server.entity.item.FloaterEntity;
import com.github.alexthe666.citadel.server.entity.EntityFluidHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class FloaterItem extends Item {
    public FloaterItem(Item.Properties properties) {
        super(properties);
    }

    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if(EntityFluidHelper.isInWaterOrBubble(player) && !player.isShiftKeyDown()){
            FloaterEntity floaterEntity = ACEntityRegistry.FLOATER.get().create(level, EntitySpawnReason.SPAWN_ITEM_USE);
            floaterEntity.copyPosition(player);
            if(!level.isClientSide()){
                level.addFreshEntity(floaterEntity);
            }
            player.getRootVehicle().startRiding(floaterEntity);
            if(!player.isCreative()){
                itemstack.shrink(1);
            }
            return InteractionResult.SUCCESS;
        }else{
            return InteractionResult.PASS;
        }
    }
}
