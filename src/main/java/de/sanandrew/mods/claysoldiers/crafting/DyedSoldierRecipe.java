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
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.UUID;

/** Dyes any amount of soldier dolls with a single dye. */
public class DyedSoldierRecipe
        extends SoldierRecipe
{
    private static final DyedSoldierRecipe INSTANCE = new DyedSoldierRecipe();
    public static final RecipeSerializer<DyedSoldierRecipe> SERIALIZER = new RecipeSerializer<>(MapCodec.unit(INSTANCE), StreamCodec.unit(INSTANCE));

    public static UUID getTeam(DyeColor color) {
        return switch( color ) {
            case BLACK -> Teams.SOLDIER_BLACK;
            case RED -> Teams.SOLDIER_RED;
            case GREEN -> Teams.SOLDIER_GREEN;
            case BROWN -> Teams.SOLDIER_BROWN;
            case BLUE -> Teams.SOLDIER_BLUE;
            case PURPLE -> Teams.SOLDIER_PURPLE;
            case CYAN -> Teams.SOLDIER_CYAN;
            case LIGHT_GRAY -> Teams.SOLDIER_CLAY;
            case GRAY -> Teams.SOLDIER_GRAY;
            case PINK -> Teams.SOLDIER_PINK;
            case LIME -> Teams.SOLDIER_LIME;
            case YELLOW -> Teams.SOLDIER_YELLOW;
            case LIGHT_BLUE -> Teams.SOLDIER_LIGHTBLUE;
            case MAGENTA -> Teams.SOLDIER_MAGENTA;
            case ORANGE -> Teams.SOLDIER_ORANGE;
            case WHITE -> Teams.SOLDIER_WHITE;
        };
    }

    @Nullable
    private static DyeColor getColor(ItemStack stack) {
        return stack.get(DataComponents.DYE);
    }

    @Override
    protected ItemStack getResult(CraftingInput input) {
        int count = countDolls(input, stack -> getColor(stack) != null);
        if( count > 0 ) {
            DyeColor color = input.items().stream().map(DyedSoldierRecipe::getColor).filter(Objects::nonNull).findFirst().orElse(DyeColor.WHITE);
            return TeamRegistry.INSTANCE.getNewTeamStack(count, getTeam(color));
        }

        return ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<DyedSoldierRecipe> getSerializer() {
        return SERIALIZER;
    }
}
