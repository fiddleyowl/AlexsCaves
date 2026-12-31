package com.github.alexmodguy.alexscaves.server.enchantment;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;

/**
 * Applies the enchantments_in_loot config to the data-driven random enchantment loot functions.
 */
public final class ACEnchantmentLootFilter {

    private ACEnchantmentLootFilter() {
    }

    public static boolean isCavesEnchantment(Holder<Enchantment> enchantment) {
        return enchantment.unwrapKey().map(key -> key.identifier().getNamespace().equals(AlexsCaves.MODID)).orElse(false);
    }

    public static List<Holder<Enchantment>> lootCandidates(HolderLookup.Provider registryAccess, Optional<HolderSet<Enchantment>> options) {
        HolderLookup.RegistryLookup<Enchantment> lookup = registryAccess.lookupOrThrow(Registries.ENCHANTMENT);
        boolean includeCaves = AlexsCaves.COMMON_CONFIG.enchantmentsInLoot.get();
        boolean openPool = options.isEmpty() || options.get() instanceof HolderSet.Named<?> tag
                && (tag.key().equals(EnchantmentTags.ON_RANDOM_LOOT) || tag.key().equals(EnchantmentTags.TRADEABLE));
        LinkedHashSet<Holder<Enchantment>> candidates = new LinkedHashSet<>();
        (options.isPresent() ? options.get().stream() : lookup.listElements().map(holder -> (Holder<Enchantment>) holder))
                .filter(candidate -> includeCaves || !isCavesEnchantment(candidate))
                .forEach(candidates::add);
        if (includeCaves && openPool) {
            lookup.listElements().filter(ACEnchantmentLootFilter::isCavesEnchantment).forEach(candidates::add);
        }
        return new ArrayList<>(candidates);
    }
}
