package com.github.alexmodguy.alexscaves.mixin;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.TradeSets;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.storage.loot.LootContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;

@Mixin(AbstractVillager.class)
public abstract class VillagerMixin {

    private static final Identifier CARTOGRAPHER_MAP = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "cartographer/2/underground_cabin_map");
    private static final Identifier WANDERING_TRADER_MAP = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "wandering_trader/underground_cabin_map");

    @WrapOperation(method = "addOffersFromTradeSet", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/npc/villager/AbstractVillager;addOffersFromItemListingsWithoutDuplicates(Lnet/minecraft/world/level/storage/loot/LootContext;Lnet/minecraft/world/item/trading/MerchantOffers;Lnet/minecraft/core/HolderSet;I)V"))
    private void ac_rollCabinMap(LootContext context, MerchantOffers offers, HolderSet<VillagerTrade> trades, int count,
                                 Operation<Void> original, ServerLevel level, MerchantOffers merchantOffers, ResourceKey<TradeSet> tradeSet) {
        boolean cartographer = tradeSet == TradeSets.CARTOGRAPHER_LEVEL_2;
        if (!cartographer && tradeSet != TradeSets.WANDERING_TRADER_COMMON) {
            original.call(context, offers, trades, count);
            return;
        }

        // Before the expanded vanilla pools, the cabin map competed with 2 or 64 vanilla listings.
        // Keep extra modded trades in the draw and let vanilla evaluate their predicates as usual.
        Identifier mapId = cartographer ? CARTOGRAPHER_MAP : WANDERING_TRADER_MAP;
        int vanillaCount = 0;
        VillagerTrade map = null;
        List<Holder<VillagerTrade>> others = new ArrayList<>();
        for (Holder<VillagerTrade> trade : trades) {
            if (trade.is(mapId)) {
                map = trade.value();
            } else {
                others.add(trade);
                if (trade.is(key -> key.identifier().getNamespace().equals(Identifier.DEFAULT_NAMESPACE))) {
                    vanillaCount++;
                }
            }
        }
        int oldCount = cartographer ? 2 : 64;
        if (map == null || vanillaCount <= oldCount || count <= 0) {
            original.call(context, offers, trades, count);
            return;
        }

        int start = offers.size();
        int slot = context.getRandom().nextInt(oldCount + others.size() - vanillaCount + 1);
        MerchantOffer offer = slot < count ? map.getOffer(context) : null;
        original.call(context, offers, HolderSet.direct(others), offer == null ? count : count - 1);
        if (slot >= count && offers.size() - start < count) {
            offer = map.getOffer(context);
        }
        if (offer != null) {
            offers.add(Math.min(start + slot, offers.size()), offer);
        }
    }
}
