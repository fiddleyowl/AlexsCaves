package com.github.alexmodguy.alexscaves.mixin;

import com.github.alexmodguy.alexscaves.server.enchantment.ACEnchantmentLootFilter;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.util.Util;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Optional;

@Mixin(EnchantRandomlyFunction.class)
public abstract class EnchantRandomlyFunctionMixin {

    @Shadow
    private Optional<HolderSet<Enchantment>> options;

    @Shadow
    private boolean onlyCompatible;

    @Shadow
    private ItemStack enchantItem(ItemStack itemStack, Holder<Enchantment> enchantment, LootContext context) {
        throw new AssertionError();
    }

    @Inject(method = "run", at = @At("HEAD"), cancellable = true)
    private void ac_filterLootEnchantments(ItemStack itemStack, LootContext context, CallbackInfoReturnable<ItemStack> cir) {
        RandomSource random = context.getRandom();
        boolean targetIsBook = itemStack.is(Items.BOOK);
        boolean shouldCheckCompatibility = !targetIsBook && this.onlyCompatible;
        List<Holder<Enchantment>> candidates = ACEnchantmentLootFilter.lootCandidates(context.getLevel().registryAccess(), this.options)
                .stream()
                .filter(candidate -> !shouldCheckCompatibility || itemStack.supportsEnchantment(candidate))
                .toList();
        Optional<Holder<Enchantment>> enchantment = Util.getRandomSafe(candidates, random);
        if (enchantment.isEmpty()) {
            cir.setReturnValue(itemStack);
            return;
        }
        cir.setReturnValue(this.enchantItem(itemStack, enchantment.get(), context));
    }
}
