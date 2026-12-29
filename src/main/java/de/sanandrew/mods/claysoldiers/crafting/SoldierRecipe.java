/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.crafting;

import de.sanandrew.mods.claysoldiers.item.ItemRegistry;
import de.sanandrew.mods.claysoldiers.util.ItemStackUtils;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.level.Level;

import java.util.function.Predicate;

/** Base for all recipes whose result depends on the soldier dolls and other items within the crafting grid. */
public abstract class SoldierRecipe
        extends CustomRecipe
{
    /** @return The crafted item or an empty stack, if the items within the grid don't match this recipe. */
    protected abstract ItemStack getResult(CraftingInput input);

    @Override
    public final boolean matches(CraftingInput input, Level level) {
        return !this.getResult(input).isEmpty();
    }

    @Override
    public final ItemStack assemble(CraftingInput input) {
        return this.getResult(input);
    }

    /**
     * Counts the dolls within the crafting grid that should be converted by a single other item.
     * @return the amount of dolls or 0, if there are no dolls, the other item is missing or there are any unrelated items.
     */
    protected static int countDolls(CraftingInput input, Predicate<ItemStack> isConverter) {
        int dolls = 0;
        boolean hasConverter = false;

        for( ItemStack stack : input.items() ) {
            if( ItemStackUtils.isItem(stack, ItemRegistry.DOLL_SOLDIER) ) {
                dolls++;
            } else if( !stack.isEmpty() ) {
                if( hasConverter || !isConverter.test(stack) ) {
                    return 0;
                }
                hasConverter = true;
            }
        }

        return hasConverter ? dolls : 0;
    }
}
