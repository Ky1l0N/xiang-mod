package com.dfzhb.xiang.client;

import com.dfzhb.xiang.XiangMod;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Client-only JEI integration. JEI discovers this class through @JeiPlugin.
 */
@JeiPlugin
public final class XiangJeiPlugin implements IModPlugin {
    public static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(XiangMod.MOD_ID, "jei_plugin");

    public static final RecipeType<CreativeMeCellRecipe> RECIPE_TYPE =
            RecipeType.create(XiangMod.MOD_ID, "creative_me_cell_acquisition", CreativeMeCellRecipe.class);

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
                new CreativeMeCellRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        ItemStack cell = CreativeMeCellRecipe.creativeCell();
        if (cell.isEmpty()) {
            // AE2 19.x is a required dependency, so this should only happen
            // in an unusual broken/partial dev environment. Registering no
            // recipe is safer than registering an empty output ingredient.
            return;
        }
        registration.addRecipes(RECIPE_TYPE, List.of(new CreativeMeCellRecipe(cell)));
    }
}
