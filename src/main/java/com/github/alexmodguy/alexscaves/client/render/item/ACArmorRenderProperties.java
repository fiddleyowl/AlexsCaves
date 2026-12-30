package com.github.alexmodguy.alexscaves.client.render.item;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.model.layered.*;
import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.server.item.*;
import com.github.alexthe666.citadel.client.model.CitadelArmorStandModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.object.armorstand.ArmorStandArmorModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Function;

public class ACArmorRenderProperties implements IClientItemExtensions {

    private static final Identifier DARKNESS_ARMOR = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/armor/darkness_armor.png");
    private static final Identifier RAINBOUNCE_BOOTS = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/armor/rainbounce_boots.png");
    private static final Identifier DARKNESS_ARMOR_GLOW = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/armor/darkness_armor_glow.png");
    private static EntityModelSet models;
    private static final Map<Model<?>, CitadelArmorStandModel> standModels = new IdentityHashMap<>();
    public static ArmorModelSet<PrimordialArmorModel> PRIMORDIAL_ARMOR_MODEL;
    public static ArmorModelSet<HazmatArmorModel> HAZMAT_ARMOR_MODEL;
    public static ArmorModelSet<DivingArmorModel> DIVING_ARMOR_MODEL;
    public static ArmorModelSet<DarknessArmorModel> DARKNESS_ARMOR_MODEL;
    public static ArmorModelSet<RainbounceArmorModel> RAINBOUNCE_ARMOR_MODEL;
    public static ArmorModelSet<GingerbreadArmorModel> GINGERBREAD_ARMOR_MODEL;


    public static void initializeModels() {
        models = Minecraft.getInstance().getEntityModels();
        standModels.clear();
        PRIMORDIAL_ARMOR_MODEL = bake(ACModelLayers.PRIMORDIAL_ARMOR, PrimordialArmorModel::new);
        HAZMAT_ARMOR_MODEL = bake(ACModelLayers.HAZMAT_ARMOR, HazmatArmorModel::new);
        DIVING_ARMOR_MODEL = bake(ACModelLayers.DIVING_ARMOR, DivingArmorModel::new);
        DARKNESS_ARMOR_MODEL = bake(ACModelLayers.DARKNESS_ARMOR, DarknessArmorModel::new);
        RAINBOUNCE_ARMOR_MODEL = bake(ACModelLayers.RAINBOUNCE_ARMOR, RainbounceArmorModel::new);
        GINGERBREAD_ARMOR_MODEL = bake(ACModelLayers.GINGERBREAD_ARMOR, GingerbreadArmorModel::new);
    }

    private static <M extends HumanoidModel<?>> ArmorModelSet<M> bake(ModelLayerLocation layer, Function<ModelPart, M> factory) {
        // Each submitted slot needs its own visibility until the model is drawn.
        ArmorModelSet<M> set = ArmorModelSet.bake(new ArmorModelSet<>(layer, layer, layer, layer), models, factory);
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            HumanoidModel<?> model = set.get(slot);
            model.head.visible = model.hat.visible = slot == EquipmentSlot.HEAD;
            model.body.visible = slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS;
            model.leftArm.visible = model.rightArm.visible = slot == EquipmentSlot.CHEST;
            model.leftLeg.visible = model.rightLeg.visible = slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
            standModels.put(model, new CitadelArmorStandModel(model));
        }
        return set;
    }

    @Override
    public Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type, EquipmentClientInfo.Layer layer, Identifier _default) {
        return layer.textureId().withPath(path -> "textures/armor/" + path + ".png");
    }

    @Override
    public Model getGenericArmorModel(ItemStack itemStack, EquipmentClientInfo.LayerType layerType, Model _default) {
        Model model = getArmorModel(itemStack, _default);
        return _default instanceof ArmorStandArmorModel && model != _default ? standModels.get(model) : model;
    }

    private Model getArmorModel(ItemStack itemStack, Model _default) {
        Equippable equippable = itemStack.get(DataComponents.EQUIPPABLE);
        if (equippable == null || equippable.slot().getType() != EquipmentSlot.Type.HUMANOID_ARMOR) {
            return _default;
        }
        EquipmentSlot slot = equippable.slot();
        if (models != Minecraft.getInstance().getEntityModels()) {
            initializeModels();
        }
        if (itemStack.getItem() instanceof PrimordialArmorItem) {
            return PRIMORDIAL_ARMOR_MODEL.get(slot);
        }
        if (itemStack.getItem() instanceof HazmatArmorItem) {
            return HAZMAT_ARMOR_MODEL.get(slot);
        }
        if (itemStack.getItem() instanceof DivingArmorItem) {
            return DIVING_ARMOR_MODEL.get(slot);
        }
        if (itemStack.getItem() instanceof DarknessArmorItem) {
            return DARKNESS_ARMOR_MODEL.get(slot);
        }
        if (itemStack.getItem() instanceof RainbounceBootsItem) {
            return RAINBOUNCE_ARMOR_MODEL.get(slot);
        }
        if (itemStack.getItem() instanceof GingerbreadArmorItem) {
            return GINGERBREAD_ARMOR_MODEL.get(slot);
        }
        return _default;
    }

    public static void renderCustomArmor(PoseStack poseStack, SubmitNodeCollector collector, int light, ItemStack itemStack, EquipmentSlot slot, HumanoidRenderState state) {
        if (models != Minecraft.getInstance().getEntityModels()) {
            initializeModels();
        }
        HumanoidModel<HumanoidRenderState> armorModel = itemStack.getItem() instanceof DarknessArmorItem ? DARKNESS_ARMOR_MODEL.get(slot) : RAINBOUNCE_ARMOR_MODEL.get(slot);
        if (state instanceof ArmorStandRenderState) {
            armorModel = standModels.get(armorModel);
        }
        if (itemStack.getItem() instanceof DarknessArmorItem) {
            collector.order(1).submitModel(armorModel, state, poseStack, RenderTypes.entityTranslucent(DARKNESS_ARMOR), light, OverlayTexture.NO_OVERLAY, state.outlineColor);
            collector.order(2).submitModel(armorModel, state, poseStack, ACRenderTypes.getEyesAlphaEnabled(DARKNESS_ARMOR_GLOW), 240, OverlayTexture.NO_OVERLAY, state.outlineColor);
        } else if (itemStack.getItem() instanceof RainbounceBootsItem) {
            collector.order(1).submitModel(armorModel, state, poseStack, ACRenderTypes.getTeslaBulb(RAINBOUNCE_BOOTS), 240, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
        if (itemStack.hasFoil()) {
            collector.order(3).submitModel(armorModel, state, poseStack, RenderTypes.trimmedArmorGlint(), light, OverlayTexture.NO_OVERLAY, 0);
        }
    }
}
