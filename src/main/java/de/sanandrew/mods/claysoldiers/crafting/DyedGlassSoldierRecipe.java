/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.crafting;

import de.sanandrew.mods.claysoldiers.registry.team.TeamRegistry;
import de.sanandrew.mods.claysoldiers.registry.team.Teams;
import de.sanandrew.mods.claysoldiers.util.ItemStackUtils;
import de.sanandrew.mods.claysoldiers.util.MiscUtils;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.UUID;

/** Turns any amount of soldier dolls into glass soldier dolls with a single stained glass. */
public class DyedGlassSoldierRecipe
        extends SoldierRecipe
{
    private static final DyedGlassSoldierRecipe INSTANCE = new DyedGlassSoldierRecipe();
    public static final RecipeSerializer<DyedGlassSoldierRecipe> SERIALIZER = new RecipeSerializer<>(MapCodec.unit(INSTANCE), StreamCodec.unit(INSTANCE));

    public static UUID getTeam(DyeColor color) {
        return switch( color ) {
            case BLACK -> Teams.SOLDIER_GLASSBLACK;
            case RED -> Teams.SOLDIER_GLASSRED;
            case GREEN -> Teams.SOLDIER_GLASSGREEN;
            case BROWN -> Teams.SOLDIER_GLASSBROWN;
            case BLUE -> Teams.SOLDIER_GLASSBLUE;
            case PURPLE -> Teams.SOLDIER_GLASSPURPLE;
            case CYAN -> Teams.SOLDIER_GLASSCYAN;
            case LIGHT_GRAY -> Teams.SOLDIER_GLASSLIGHTGRAY;
            case GRAY -> Teams.SOLDIER_GLASSGRAY;
            case PINK -> Teams.SOLDIER_GLASSPINK;
            case LIME -> Teams.SOLDIER_GLASSLIME;
            case YELLOW -> Teams.SOLDIER_GLASSYELLOW;
            case LIGHT_BLUE -> Teams.SOLDIER_GLASSLIGHTBLUE;
            case MAGENTA -> Teams.SOLDIER_GLASSMAGENTA;
            case ORANGE -> Teams.SOLDIER_GLASSORANGE;
            case WHITE -> Teams.SOLDIER_GLASSWHITE;
        };
    }

    @Nullable
    private static DyeColor getColor(ItemStack stack) {
        return ItemStackUtils.isItem(stack, Items.STAINED_GLASS) ? MiscUtils.getColor(stack, Items.STAINED_GLASS) : null;
    }

    @Override
    protected ItemStack getResult(CraftingInput input) {
        int count = countDolls(input, stack -> getColor(stack) != null);
        if( count > 0 ) {
            DyeColor color = input.items().stream().map(DyedGlassSoldierRecipe::getColor).filter(Objects::nonNull).findFirst().orElse(DyeColor.WHITE);
            return TeamRegistry.INSTANCE.getNewTeamStack(count, getTeam(color));
        }

        return ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<DyedGlassSoldierRecipe> getSerializer() {
        return SERIALIZER;
    }
}
