package com.dfzhb.xiang.client;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * A display-only JEI recipe. It represents the fake "acquisition method" of
 * AE2's Creative ME Storage Cell.
 */
public record CreativeMeCellRecipe(ItemStack cell) {
    /**
     * AE2 19.x (Minecraft 1.21.1) renamed the old creative item/fluid cells
     * into one Creative ME Storage Cell. Its translation key is
     * {@code item.ae2.creative_storage_cell}.
     */
    public static final ResourceLocation CREATIVE_CELL_ID =
            ResourceLocation.fromNamespaceAndPath("ae2", "creative_storage_cell");

    public CreativeMeCellRecipe {
        cell = cell.copy();
    }

    @Override
    public ItemStack cell() {
        return cell.copy();
    }

    /**
     * Looks the cell up through the item registry instead of referencing an
     * AE2 class directly, keeping the mod's compile-time coupling to JEI only.
     */
    public static ItemStack creativeCell() {
        Item item = BuiltInRegistries.ITEM.get(CREATIVE_CELL_ID);
        if (item == null || item == Items.AIR) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(item);
    }
}
