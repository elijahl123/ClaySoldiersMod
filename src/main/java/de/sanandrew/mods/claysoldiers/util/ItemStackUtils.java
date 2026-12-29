/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.util;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ColorCollection;
import org.jspecify.annotations.Nullable;

public final class ItemStackUtils
{
    private ItemStackUtils() { }

    public static boolean isValid(@Nullable ItemStack stack) {
        return stack != null && !stack.isEmpty();
    }

    public static boolean isItem(@Nullable ItemStack stack, Item item) {
        return isValid(stack) && stack.is(item);
    }

    public static boolean isItem(@Nullable ItemStack stack, ColorCollection<Item> items) {
        return isValid(stack) && items.asList().contains(stack.getItem());
    }

    /** Checks if two stacks hold the same item with the same data. The stack size is ignored. */
    public static boolean areEqual(ItemStack first, ItemStack second) {
        return ItemStack.isSameItemSameComponents(first, second);
    }

    /** Drops an item at the position of the entity without any motion applied to it. */
    @Nullable
    public static ItemEntity dropItem(Entity entity, ItemStack stack, float yOffset) {
        if( entity.level() instanceof ServerLevel level && isValid(stack) ) {
            return entity.spawnAtLocation(level, stack, yOffset);
        }

        return null;
    }
}
