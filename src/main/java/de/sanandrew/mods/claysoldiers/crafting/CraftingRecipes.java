/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.crafting;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;

import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;

public final class CraftingRecipes
{
    private CraftingRecipes() { }

    public static void initialize() {
        ResourceConditions.register(ConfigResourceCondition.TYPE);

        register("dyed_soldier", DyedSoldierRecipe.SERIALIZER);
        register("dyed_glass_soldier", DyedGlassSoldierRecipe.SERIALIZER);
        register("clear_soldier", ClearSoldierRecipe.SERIALIZER);
        register("brick_soldier_conversion", BrickSoldierConvRecipe.SERIALIZER);
    }

    private static void register(String name, RecipeSerializer<?> serializer) {
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, CsmConstants.id(name), serializer);
    }
}
