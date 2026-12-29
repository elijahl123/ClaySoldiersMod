/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api.client.lexicon;

import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * A recipe which can be shown in the lexicon.
 *
 * @param type        the kind of layout
 * @param width       the amount of columns
 * @param ingredients the ingredients, row by row. Each of them is a list of all items which can be used. An empty list is an empty slot.
 * @param results     the result, more than one if it depends on the ingredients
 */
public record LexiconRecipe(Type type, int width, List<List<ItemStack>> ingredients, List<ItemStack> results)
{
    public static LexiconRecipe shaped(int width, List<List<ItemStack>> ingredients, List<ItemStack> results) {
        return new LexiconRecipe(Type.SHAPED, width, ingredients, results);
    }

    public static LexiconRecipe shapeless(List<List<ItemStack>> ingredients, List<ItemStack> results) {
        return new LexiconRecipe(Type.SHAPELESS, ingredients.size() == 4 ? 2 : Math.min(ingredients.size(), 3), ingredients, results);
    }

    public static LexiconRecipe smelting(List<ItemStack> ingredient, List<ItemStack> fuel, List<ItemStack> results) {
        return new LexiconRecipe(Type.SMELTING, 1, List.of(ingredient, fuel), results);
    }

    public int height() {
        return (this.ingredients.size() + this.width - 1) / this.width;
    }

    public enum Type
    {
        SHAPED,
        SHAPELESS,
        SMELTING
    }
}
