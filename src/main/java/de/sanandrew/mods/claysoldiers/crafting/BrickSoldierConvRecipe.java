/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.crafting;

import de.sanandrew.mods.claysoldiers.api.entity.soldier.ITeam;
import de.sanandrew.mods.claysoldiers.item.ItemRegistry;
import de.sanandrew.mods.claysoldiers.registry.team.TeamRegistry;
import de.sanandrew.mods.claysoldiers.registry.team.Teams;
import de.sanandrew.mods.claysoldiers.util.ItemStackUtils;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.NonNullList;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;

/** Reverts a brick soldier doll with a ghast tear, optionally to the team of another soldier doll. Neither the tear nor the other doll is used up. */
public class BrickSoldierConvRecipe
        extends SoldierRecipe
{
    private static final BrickSoldierConvRecipe INSTANCE = new BrickSoldierConvRecipe();
    public static final RecipeSerializer<BrickSoldierConvRecipe> SERIALIZER = new RecipeSerializer<>(MapCodec.unit(INSTANCE), StreamCodec.unit(INSTANCE));

    @Override
    protected ItemStack getResult(CraftingInput input) {
        ITeam resultTeam = null;
        boolean hasGhastTear = false;
        boolean hasBrickDoll = false;

        for( ItemStack stack : input.items() ) {
            if( stack.isEmpty() ) {
                continue;
            }

            if( !hasBrickDoll && ItemStackUtils.isItem(stack, ItemRegistry.DOLL_BRICK_SOLDIER) ) {
                hasBrickDoll = true;
            } else if( !hasGhastTear && stack.is(Items.GHAST_TEAR) ) {
                hasGhastTear = true;
            } else if( resultTeam == null && ItemStackUtils.isItem(stack, ItemRegistry.DOLL_SOLDIER) ) {
                resultTeam = TeamRegistry.INSTANCE.getTeam(stack);
                if( resultTeam == TeamRegistry.NULL_TEAM ) {
                    return ItemStack.EMPTY;
                }
            } else {
                return ItemStack.EMPTY;
            }
        }

        if( hasGhastTear && hasBrickDoll ) {
            return TeamRegistry.INSTANCE.getNewTeamStack(1, resultTeam != null ? resultTeam : TeamRegistry.INSTANCE.getTeam(Teams.SOLDIER_CLAY));
        }

        return ItemStack.EMPTY;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for( int i = 0, max = input.size(); i < max; i++ ) {
            ItemStack stack = input.getItem(i);
            if( !ItemStackUtils.isItem(stack, ItemRegistry.DOLL_BRICK_SOLDIER) ) {
                remaining.set(i, stack.copyWithCount(1));
            }
        }

        return remaining;
    }

    @Override
    public RecipeSerializer<BrickSoldierConvRecipe> getSerializer() {
        return SERIALIZER;
    }
}
