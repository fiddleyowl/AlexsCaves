package com.github.alexmodguy.alexscaves.mixin;

import com.github.alexmodguy.alexscaves.server.enchantment.ACEnchantmentLootFilter;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(EnchantRandomlyFunction.class)
public abstract class EnchantRandomlyFunctionMixin {

    @ModifyExpressionValue(method = "run", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/storage/loot/functions/EnchantRandomlyFunction;options:Ljava/util/Optional;"))
    private Optional<HolderSet<Enchantment>> ac_filterLootEnchantments(Optional<HolderSet<Enchantment>> options, ItemStack itemStack, LootContext context) {
        return Optional.of(HolderSet.direct(ACEnchantmentLootFilter.lootCandidates(context.getLevel().registryAccess(), options)));
    }
}
