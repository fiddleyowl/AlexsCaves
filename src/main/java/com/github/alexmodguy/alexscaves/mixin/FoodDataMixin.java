package com.github.alexmodguy.alexscaves.mixin;

import com.github.alexmodguy.alexscaves.server.item.PrimordialArmorItem;
import com.github.alexmodguy.alexscaves.server.misc.ACTagRegistry;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin to modify food eating behavior for Primordial Armor bonus.
 * In 26.4.1, food consumption happens in FoodProperties#onConsume.
 */
@Mixin(FoodProperties.class)
public abstract class FoodDataMixin {

    @Inject(
            method = "onConsume",
            at = @At(value = "HEAD")
    )
    public void ac_eat(Level level, LivingEntity user, ItemStack food, Consumable consumable, CallbackInfo ci) {
        if (user instanceof Player player && food.is(ACTagRegistry.RAW_MEATS)) {
            int extraShanksFromArmor = PrimordialArmorItem.getExtraSaturationFromArmor(player);
            if (extraShanksFromArmor != 0) {
                // Add extra nutrition and saturation from Primordial Armor when eating raw meat
                player.getFoodData().eat(extraShanksFromArmor, extraShanksFromArmor * 0.125F);
            }
        }
    }
}
