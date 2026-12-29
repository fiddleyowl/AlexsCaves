package com.github.alexmodguy.alexscaves.client.gui.book.widget;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.server.recipe.RecipeCaveMap;
import com.github.alexthe666.citadel.ClientProxy;
import com.github.alexthe666.citadel.client.render.GeometryBuffer;
import com.github.alexthe666.citadel.recipe.SpecialRecipeInGuideBook;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import static net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY;

public class CraftingRecipeWidget extends BookWidget {

    @Expose
    @SerializedName("recipe_id")
    private String recipeId;
    @Expose
    private boolean sepia;

    @Expose(serialize = false, deserialize = false)
    private Recipe<?> recipe;

    private static final int GRID_TEXTURE_SIZE = 64;

    @Expose(serialize = false, deserialize = false)
    private boolean smelting = false;

    private static final Identifier CRAFTING_GRID_TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/gui/book/crafting_grid.png");
    private static final Identifier SMELTING_GRID_TEXTURE = Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "textures/gui/book/smelting_grid.png");

    public CraftingRecipeWidget(int displayPage, String recipeId, boolean sepia, int x, int y, float scale) {
        super(displayPage, Type.CRAFTING_RECIPE, x, y, scale);
        this.recipeId = recipeId;
        this.sepia = sepia;
    }

    public void render(PoseStack poseStack, SubmitNodeCollector bufferSource, float partialTicks, boolean onFlippingPage) {
        if (recipe == null && recipeId != null) {
            recipe = getRecipeByName(recipeId);
            if(recipe instanceof AbstractCookingRecipe){
                smelting = true;
            }
        }
        if(recipe != null){
            float itemScale = 16.0F;
            float playerTicks = Minecraft.getInstance().player.tickCount;
            VertexConsumer vertexconsumer = GeometryBuffer.submit(bufferSource, ACRenderTypes.getBookWidget(smelting ? SMELTING_GRID_TEXTURE : CRAFTING_GRID_TEXTURE, sepia));
            poseStack.pushPose();
            poseStack.translate(getX(), getY(), 0);
            poseStack.scale(getScale(), getScale(), 1);
            poseStack.pushPose();
            poseStack.scale(1.5F, 1.5F, 1);
            PoseStack.Pose posestack$pose = poseStack.last();
            Matrix4f matrix4f = posestack$pose.pose();
            Matrix3f matrix3f = posestack$pose.normal();
            float scaledU1 = 55 / (float)GRID_TEXTURE_SIZE;
            float scaledV1 = 37 / (float)GRID_TEXTURE_SIZE;
            float texWidth = 55 / 2F;
            float texHeight = 37 / 2F;
            vertexconsumer.addVertex(matrix4f, -texWidth, -texHeight, 0.0F).setColor(1.0F, 1.0F, 1.0F, 1.0F).setUv(0, 0).setOverlay(NO_OVERLAY).setLight(240).setNormal(0.0F, 1.0F, 0.0F);
            vertexconsumer.addVertex(matrix4f, texWidth, -texHeight, 0.0F).setColor(1.0F, 1.0F, 1.0F, 1.0F).setUv(scaledU1, 0).setOverlay(NO_OVERLAY).setLight(240).setNormal(0.0F, 1.0F, 0.0F);
            vertexconsumer.addVertex(matrix4f, texWidth, texHeight, 0.0F).setColor(1.0F, 1.0F, 1.0F, 1.0F).setUv(scaledU1, scaledV1).setOverlay(NO_OVERLAY).setLight(240).setNormal(0.0F, 1.0F, 0.0F);
            vertexconsumer.addVertex(matrix4f, -texWidth, texHeight, 0.0F).setColor(1.0F, 1.0F, 1.0F, 1.0F).setUv(0, scaledV1).setOverlay(NO_OVERLAY).setLight(240).setNormal(0.0F, 1.0F, 0.0F);
            poseStack.popPose();


            if(recipe instanceof AbstractCookingRecipe cooking){
                poseStack.pushPose();
                poseStack.translate(43, -15, 0);
                poseStack.scale(1.35F, 1.35F, 1);
                ItemWidget.renderItem(getDisplayResult(recipe), poseStack, bufferSource, sepia, itemScale * 1.25F);
                poseStack.popPose();

                ItemStack stack = getDisplayStack(cooking.input(), playerTicks);

                poseStack.pushPose();
                poseStack.translate(-27.5F, -12.5F, 0);
                ItemWidget.renderItem(stack, poseStack, bufferSource, sepia, itemScale);
                poseStack.popPose();

            }else{
                poseStack.pushPose();
                poseStack.translate(57, 2, 0);
                poseStack.scale(1.35F, 1.35F, 1);
                ItemWidget.renderItem(getDisplayResult(recipe), poseStack, bufferSource, sepia, itemScale * 1.25F);
                poseStack.popPose();

                List<Optional<Ingredient>> ingredients;
                if (recipe instanceof SpecialRecipeInGuideBook special) {
                    ingredients = special.getDisplayIngredients().stream().map(Optional::ofNullable).toList();
                } else if (recipe instanceof ShapedRecipe shaped) {
                    ingredients = shaped.getIngredients();
                } else {
                    ingredients = recipe.placementInfo().ingredients().stream().map(Optional::of).toList();
                }
                NonNullList<ItemStack> displayedStacks = NonNullList.create();
                int width = 3;
                int height = 3;
                if(recipe instanceof ShapedRecipe shapedRecipe){
                    width = shapedRecipe.getWidth();
                    height = shapedRecipe.getHeight();
                }
                int renderY = 0;
                int renderX = 0;
                for (int i = 0; i < ingredients.size(); i++) {
                    ItemStack stack = ingredients.get(i).map(ingredient -> getDisplayStack(ingredient, playerTicks)).orElse(ItemStack.EMPTY);
                    if(i % width == 0){
                        if(i != 0){
                            renderY++;
                        }
                        renderX = 0;
                    }else{
                        renderX++;
                    }
                    if (!stack.isEmpty()) {
                        poseStack.pushPose();
                        poseStack.translate(-33 + renderX * 18.75F, -18.5F + renderY * 19.5F, 0);
                        ItemWidget.renderItem(stack, poseStack, bufferSource, sepia, itemScale);
                        poseStack.popPose();
                    }
                    displayedStacks.add(i, stack);
                }
            }
            poseStack.popPose();
        }
    }

    private ItemStack getDisplayStack(Ingredient ingredient, float playerTicks) {
        List<Holder<Item>> choices = ingredient.items().toList();
        if (choices.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int currentIndex = (int) ((playerTicks / 20F) % choices.size());
        return new ItemStack(choices.get(currentIndex));
    }

    private ItemStack getDisplayResult(Recipe<?> recipe) {
        if (recipe instanceof RecipeCaveMap caveMap) {
            return caveMap.getResultItem(Minecraft.getInstance().level.registryAccess());
        }
        return recipe.display().stream().findFirst()
                .map(display -> display.result().resolveForFirstStack(SlotDisplayContext.fromLevel(Minecraft.getInstance().level)))
                .orElse(ItemStack.EMPTY);
    }

    private Recipe<?> getRecipeByName(String registryName) {
        Identifier id = Identifier.tryParse(registryName);
        if (id == null) {
            return null;
        }
        RecipeHolder<?> holder = ClientProxy.bookRecipes.byKey(ResourceKey.create(Registries.RECIPE, id));
        return holder == null ? null : holder.value();
    }
}
