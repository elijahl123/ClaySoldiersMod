/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.crafting;

import de.sanandrew.mods.claysoldiers.registry.team.TeamRegistry;
import de.sanandrew.mods.claysoldiers.registry.team.Teams;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;

/** Washes any amount of soldier dolls with a water bucket. */
public class ClearSoldierRecipe
        extends SoldierRecipe
{
    private static final ClearSoldierRecipe INSTANCE = new ClearSoldierRecipe();
    public static final RecipeSerializer<ClearSoldierRecipe> SERIALIZER = new RecipeSerializer<>(MapCodec.unit(INSTANCE), StreamCodec.unit(INSTANCE));

    @Override
    protected ItemStack getResult(CraftingInput input) {
        int count = countDolls(input, stack -> stack.is(Items.WATER_BUCKET));
        return count > 0 ? TeamRegistry.INSTANCE.getNewTeamStack(count, Teams.SOLDIER_CLAY) : ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<ClearSoldierRecipe> getSerializer() {
        return SERIALIZER;
    }
}
