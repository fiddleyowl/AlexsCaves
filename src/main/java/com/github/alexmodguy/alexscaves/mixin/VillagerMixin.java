package com.github.alexmodguy.alexscaves.mixin;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

/**
 * Keeps the underground cabin map offer available from level 2 cartographers now that vanilla
 * selects only two trades from a larger data-driven pool.
 */
@Mixin(Villager.class)
public abstract class VillagerMixin {

    private static final ResourceKey<VillagerTrade> UNDERGROUND_CABIN_MAP_TRADE = ResourceKey.create(
            Registries.VILLAGER_TRADE, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "cartographer/2/underground_cabin_map"));
    private static final Component UNDERGROUND_CABIN_MAP_NAME = Component.translatable("item.alexscaves.underground_cabin_explorer_map");

    @Inject(method = "updateTrades", at = @At("TAIL"))
    private void ac_addUndergroundCabinMapTrade(ServerLevel level, CallbackInfo ci) {
        Villager villager = (Villager) (Object) this;
        if (!AlexsCaves.COMMON_CONFIG.cartographersSellCabinMaps.get()) {
            return;
        }
        if (!villager.getVillagerData().profession().is(VillagerProfession.CARTOGRAPHER) || villager.getVillagerData().level() != 2) {
            return;
        }
        MerchantOffers offers = villager.getOffers();
        for (MerchantOffer offer : offers) {
            ItemStack result = offer.getResult();
            if (result.is(Items.FILLED_MAP) && UNDERGROUND_CABIN_MAP_NAME.equals(result.get(DataComponents.CUSTOM_NAME))) {
                return;
            }
        }
        Optional<VillagerTrade> trade = villager.registryAccess().lookupOrThrow(Registries.VILLAGER_TRADE).getOptional(UNDERGROUND_CABIN_MAP_TRADE);
        if (trade.isEmpty()) {
            return;
        }
        LootContext lootContext = new LootContext.Builder(
                new LootParams.Builder(level)
                        .withParameter(LootContextParams.ORIGIN, villager.position())
                        .withParameter(LootContextParams.THIS_ENTITY, villager)
                        .withParameter(LootContextParams.ADDITIONAL_COST_COMPONENT_ALLOWED, Unit.INSTANCE)
                        .create(LootContextParamSets.VILLAGER_TRADE))
                .create(Optional.empty());
        MerchantOffer offer = trade.get().getOffer(lootContext);
        if (offer != null) {
            offers.add(offer);
        }
    }
}
