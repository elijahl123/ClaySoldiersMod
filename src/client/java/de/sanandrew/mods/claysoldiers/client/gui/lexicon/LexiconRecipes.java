/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.gui.lexicon;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.client.lexicon.LexiconRecipe;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.FurnaceRecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Holds the recipes the server has sent and converts them, so they can be shown in the lexicon. */
public final class LexiconRecipes
{
    private static Map<Identifier, List<RecipeDisplay>> recipes = Map.of();

    private LexiconRecipes() { }

    public static void setRecipes(Map<Identifier, List<RecipeDisplay>> newRecipes) {
        recipes = newRecipes;
    }

    /** @return <tt>true</tt>, if the recipe exists and isn't turned off by the server. */
    public static boolean isEnabled(String path) {
        return recipes.containsKey(CsmConstants.id(path));
    }

    /** @return all recipes with an ID, whose path starts with the prefix. */
    public static List<LexiconRecipe> getRecipes(LexiconRecipe.Type type, String pathPrefix) {
        ClientLevel level = Minecraft.getInstance().level;
        if( level == null ) {
            return List.of();
        }

        ContextMap context = SlotDisplayContext.fromLevel(level);
        List<LexiconRecipe> result = new ArrayList<>();
        recipes.forEach((id, displays) -> {
            if( id.getPath().startsWith(pathPrefix) ) {
                displays.stream().map(display -> convert(display, context)).filter(recipe -> recipe != null && recipe.type() == type).forEach(result::add);
            }
        });

        return result;
    }

    @Nullable
    private static LexiconRecipe convert(RecipeDisplay display, ContextMap context) {
        List<ItemStack> results = display.result().resolveForStacks(context);
        return switch( display ) {
            case ShapedCraftingRecipeDisplay shaped -> LexiconRecipe.shaped(shaped.width(), resolve(shaped.ingredients(), context), results);
            case ShapelessCraftingRecipeDisplay shapeless -> LexiconRecipe.shapeless(resolve(shapeless.ingredients(), context), results);
            case FurnaceRecipeDisplay furnace -> LexiconRecipe.smelting(furnace.ingredient().resolveForStacks(context), furnace.fuel().resolveForStacks(context), results);
            default -> null;
        };
    }

    private static List<List<ItemStack>> resolve(List<SlotDisplay> displays, ContextMap context) {
        return displays.stream().map(display -> display.resolveForStacks(context)).toList();
    }
}
