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
import de.sanandrew.mods.claysoldiers.api.doll.IDollType;
import de.sanandrew.mods.claysoldiers.api.doll.ItemDoll;
import de.sanandrew.mods.claysoldiers.item.ItemRegistry;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumClayHorseType;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumGeckoType;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumTurtleType;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumWoolBunnyType;
import de.sanandrew.mods.claysoldiers.util.Resources;

import net.minecraft.resources.Identifier;

import java.util.Arrays;
import java.util.List;

public final class LexiconGroupMounts
{
    static final String ID = "mounts";

    private LexiconGroupMounts() { }

    public static void register(ILexiconRegistry registry) {
        LexiconGroup group = registry.registerGroup(new LexiconGroup(CsmConstants.ID, ID, Resources.GUI_GROUPICON_MOUNTS.resource));

        group.addEntry(LexiconEntry.builder(group, "title")
                                   .icons(() -> List.of(EnumClayHorseType.DIRT.getTypeStack(),
                                                        ItemRegistry.DOLL_PEGASUS.getTypeStack(EnumClayHorseType.DIRT),
                                                        EnumTurtleType.COBBLE.getTypeStack(),
                                                        EnumWoolBunnyType.BLACK.getTypeStack(),
                                                        EnumGeckoType.OAK_BIRCH.getTypeStack()))
                                   .picture(getPicture("mounts"))
                                   .text()
                                   .divider()
                                   .build());
        addMount(group, "horse", "horses", ItemRegistry.DOLL_HORSE, EnumClayHorseType.VALUES);
        addMount(group, "pegasus", "pegasi", ItemRegistry.DOLL_PEGASUS, EnumClayHorseType.VALUES);
        addMount(group, "turtle", "turtles", ItemRegistry.DOLL_TURTLE, EnumTurtleType.VALUES);
        addMount(group, "bunny", "bunnies", ItemRegistry.DOLL_BUNNY, EnumWoolBunnyType.VALUES);
        addMount(group, "gecko", "geckos", ItemRegistry.DOLL_GECKO, EnumGeckoType.VALUES);
    }

    private static <T extends IDollType> void addMount(LexiconGroup group, String id, String picture, ItemDoll<?, T> item, T[] types) {
        group.addEntry(LexiconEntry.builder(group, id)
                                   .icons(() -> Arrays.stream(types).filter(IDollType::isVisible).map(item::getTypeStack).toList())
                                   .picture(getPicture(picture))
                                   .text()
                                   .recipes(() -> LexiconRecipes.getRecipes(LexiconRecipe.Type.SHAPED, id + '/'))
                                   .build());
    }

    private static Identifier getPicture(String name) {
        return CsmConstants.id("textures/gui/lexicon/page_pics/mounts/" + CsmConstants.ID + '_' + name + ".png");
    }
}
