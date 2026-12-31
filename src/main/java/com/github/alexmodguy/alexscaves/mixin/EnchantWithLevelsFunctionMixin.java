package com.github.alexmodguy.alexscaves.mixin;

import com.github.alexmodguy.alexscaves.server.enchantment.ACEnchantmentLootFilter;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.EnchantWithLevelsFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Optional;

@Mixin(EnchantWithLevelsFunction.class)
public abstract class EnchantWithLevelsFunctionMixin {

    @Shadow
    private Holder<ContextIntProvider> levels;

    @Shadow
    private Optional<HolderSet<Enchantment>> options;

    @Shadow
    private boolean includeAdditionalCostComponent;

    @Inject(method = "run", at = @At("HEAD"), cancellable = true)
    private void ac_filterLootEnchantments(ItemStack itemStack, LootContext context, CallbackInfoReturnable<ItemStack> cir) {
        RandomSource random = context.getRandom();
        HolderLookup.Provider registryAccess = context.getLevel().registryAccess();
        int enchantmentCost = this.levels.value().getInt(context);
        List<Holder<Enchantment>> candidates = ACEnchantmentLootFilter.lootCandidates(registryAccess, this.options);
        ItemStack result = EnchantmentHelper.enchantItem(random, itemStack, enchantmentCost, candidates.stream());
        if (this.includeAdditionalCostComponent
                && context.hasParameter(LootContextParams.ADDITIONAL_COST_COMPONENT_ALLOWED)
                && !result.isEmpty()
                && enchantmentCost > 0) {
            result.set(DataComponents.ADDITIONAL_TRADE_COST, enchantmentCost);
        }
        cir.setReturnValue(result);
    }
}
