/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.gui.lexicon;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.client.lexicon.ILexiconRegistry;
import de.sanandrew.mods.claysoldiers.api.client.lexicon.LexiconEntry;
import de.sanandrew.mods.claysoldiers.api.client.lexicon.LexiconGroup;
import de.sanandrew.mods.claysoldiers.api.client.lexicon.LexiconRecipe;
import de.sanandrew.mods.claysoldiers.crafting.DyedGlassSoldierRecipe;
import de.sanandrew.mods.claysoldiers.crafting.DyedSoldierRecipe;
import de.sanandrew.mods.claysoldiers.item.ItemRegistry;
import de.sanandrew.mods.claysoldiers.registry.team.TeamRegistry;
import de.sanandrew.mods.claysoldiers.registry.team.Teams;
import de.sanandrew.mods.claysoldiers.util.Resources;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Stream;

public final class LexiconGroupSoldiers
{
    static final String ID = "soldiers";
    private static final int MAX_DOLLS = 8;

    private LexiconGroupSoldiers() { }

    public static void register(ILexiconRegistry registry) {
        LexiconGroup group = registry.registerGroup(new LexiconGroup(CsmConstants.ID, ID, Resources.GUI_GROUPICON_SOLDIERS.resource));

        group.addEntry(LexiconEntry.builder(group, "baseSoldier")
                                   .icon(() -> getSoldier(1, Teams.SOLDIER_CLAY))
                                   .picture(getPicture("basesoldier"))
                                   .text()
                                   .recipes(() -> LexiconRecipes.getRecipes(LexiconRecipe.Type.SHAPED, "clay_soldier"))
                                   .build());
        group.addEntry(LexiconEntry.builder(group, "dyeSoldier")
                                   .icons(() -> getColored(DyedSoldierRecipe::getTeam))
                                   .picture(getPicture("dyesoldier"))
                                   .text()
                                   .recipes(() -> getDyeRecipes("soldier/dyed", LexiconGroupSoldiers::getDyes, DyedSoldierRecipe::getTeam))
                                   .build());
        group.addEntry(LexiconEntry.builder(group, "glassSoldier")
                                   .icons(() -> getColored(DyedGlassSoldierRecipe::getTeam))
                                   .picture(getPicture("glasssoldier"))
                                   .text()
                                   .recipes(() -> getDyeRecipes("soldier/dyed_glass", color -> List.of(new ItemStack(Items.STAINED_GLASS.pick(color))),
                                                                DyedGlassSoldierRecipe::getTeam))
                                   .build());
        group.addEntry(LexiconEntry.builder(group, "miscSoldier")
                                   .icons(() -> Stream.of(Teams.SOLDIER_MELON, Teams.SOLDIER_PUMPKIN, Teams.SOLDIER_CARROT, Teams.SOLDIER_POTATO, Teams.SOLDIER_BEETROOT,
                                                          Teams.SOLDIER_COAL, Teams.SOLDIER_REDSTONE).map(team -> getSoldier(1, team)).toList())
                                   .picture(getPicture("miscsoldier"))
                                   .text()
                                   .recipes(() -> LexiconRecipes.getRecipes(LexiconRecipe.Type.SHAPED, "soldier/"))
                                   .build());
        group.addEntry(LexiconEntry.builder(group, "washSoldier")
                                   .icon(() -> new ItemStack(Items.WATER_BUCKET))
                                   .picture(getPicture("washsoldier"))
                                   .text()
                                   .recipes(LexiconGroupSoldiers::getWashRecipes)
                                   .build());
        group.addEntry(LexiconEntry.builder(group, "brickDoll")
                                   .icon(() -> new ItemStack(ItemRegistry.DOLL_BRICK_SOLDIER))
                                   .recipes(LexiconGroupSoldiers::getBrickRecipes)
                                   .text()
                                   .recipes(() -> getReviveRecipes(false))
                                   .text("gridtext")
                                   .recipes(() -> getReviveRecipes(true))
                                   .build());
    }

    private static Identifier getPicture(String name) {
        return CsmConstants.id("textures/gui/lexicon/page_pics/soldiers/" + CsmConstants.ID + '_' + name + ".png");
    }

    private static ItemStack getSoldier(int count, UUID team) {
        return TeamRegistry.INSTANCE.getNewTeamStack(count, team);
    }

    private static List<ItemStack> getColored(Function<DyeColor, UUID> team) {
        return Arrays.stream(DyeColor.values()).map(color -> getSoldier(1, team.apply(color))).toList();
    }

    private static List<ItemStack> getAllSoldiers() {
        return TeamRegistry.INSTANCE.getTeams().stream().map(team -> TeamRegistry.INSTANCE.getNewTeamStack(1, team)).toList();
    }

    private static List<ItemStack> getDyes(DyeColor color) {
        return BuiltInRegistries.ITEM.stream().map(ItemStack::new).filter(stack -> stack.get(DataComponents.DYE) == color).toList();
    }

    private static List<LexiconRecipe> getDyeRecipes(String recipeId, Function<DyeColor, List<ItemStack>> material, Function<DyeColor, UUID> team) {
        List<LexiconRecipe> recipes = new ArrayList<>();
        if( LexiconRecipes.isEnabled(recipeId) ) {
            List<ItemStack> soldiers = getAllSoldiers();
            for( int count = 1; count <= MAX_DOLLS; count++ ) {
                for( DyeColor color : DyeColor.values() ) {
                    recipes.add(getConversion(material.apply(color), soldiers, count, team.apply(color)));
                }
            }
        }

        return recipes;
    }

    private static List<LexiconRecipe> getWashRecipes() {
        List<LexiconRecipe> recipes = new ArrayList<>();
        if( LexiconRecipes.isEnabled("soldier/clear") ) {
            List<ItemStack> soldiers = getAllSoldiers();
            for( int count = 1; count <= MAX_DOLLS; count++ ) {
                recipes.add(getConversion(List.of(new ItemStack(Items.WATER_BUCKET)), soldiers, count, Teams.SOLDIER_CLAY));
            }
        }

        return recipes;
    }

    private static LexiconRecipe getConversion(List<ItemStack> material, List<ItemStack> soldiers, int count, UUID resultTeam) {
        List<List<ItemStack>> ingredients = new ArrayList<>();
        ingredients.add(material);
        ingredients.addAll(Collections.nCopies(count, soldiers));

        return LexiconRecipe.shapeless(ingredients, List.of(getSoldier(count, resultTeam)));
    }

    /** The recipe itself only knows the soldier doll item, thus the ingredient is replaced by the dolls of all teams. */
    private static List<LexiconRecipe> getBrickRecipes() {
        return LexiconRecipes.getRecipes(LexiconRecipe.Type.SMELTING, "soldier/brick").stream()
                             .map(recipe -> LexiconRecipe.smelting(getAllSoldiers(), recipe.ingredients().get(1), recipe.results()))
                             .toList();
    }

    private static List<LexiconRecipe> getReviveRecipes(boolean withTeam) {
        if( !LexiconRecipes.isEnabled("soldier/brick_conversion") ) {
            return List.of();
        }

        List<ItemStack> brickDoll = List.of(new ItemStack(ItemRegistry.DOLL_BRICK_SOLDIER));
        List<ItemStack> ghastTear = List.of(new ItemStack(Items.GHAST_TEAR));
        if( withTeam ) {
            return getAllSoldiers().stream().map(soldier -> LexiconRecipe.shapeless(List.of(brickDoll, ghastTear, List.of(soldier)), List.of(soldier))).toList();
        }

        return List.of(LexiconRecipe.shapeless(List.of(brickDoll, ghastTear), List.of(getSoldier(1, Teams.SOLDIER_CLAY))));
    }
}
