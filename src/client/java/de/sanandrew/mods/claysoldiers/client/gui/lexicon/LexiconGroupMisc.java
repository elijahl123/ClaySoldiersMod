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
import de.sanandrew.mods.claysoldiers.item.ItemDisruptor;
import de.sanandrew.mods.claysoldiers.item.ItemRegistry;
import de.sanandrew.mods.claysoldiers.util.Resources;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Arrays;

public final class LexiconGroupMisc
{
    static final String ID = "misc";

    private LexiconGroupMisc() { }

    public static void register(ILexiconRegistry registry) {
        LexiconGroup group = registry.registerGroup(new LexiconGroup(CsmConstants.ID, ID, Resources.GUI_GROUPICON_MISC.resource));

        group.addEntry(LexiconEntry.builder(group, "disruptor")
                                   .icons(() -> Arrays.stream(ItemDisruptor.DisruptorType.VALUES)
                                                      .filter(type -> type != ItemDisruptor.DisruptorType.UNKNOWN)
                                                      .map(type -> ItemDisruptor.setType(new ItemStack(ItemRegistry.DISRUPTOR), type))
                                                      .toList())
                                   .picture(getPicture("disruptor"))
                                   .text()
                                   .recipes(() -> LexiconRecipes.getRecipes(LexiconRecipe.Type.SHAPED, "disruptor/"))
                                   .build());
        group.addEntry(LexiconEntry.builder(group, "dispenser")
                                   .icon(() -> new ItemStack(Items.DISPENSER))
                                   .picture(getPicture("dispenser"))
                                   .text()
                                   .build());
        group.addEntry(LexiconEntry.builder(group, "chestaccess")
                                   .icon(() -> new ItemStack(Items.CHEST))
                                   .picture(getPicture("chestaccess"))
                                   .text()
                                   .build());
    }

    private static Identifier getPicture(String name) {
        return CsmConstants.id("textures/gui/lexicon/page_pics/misc/" + CsmConstants.ID + '_' + name + ".png");
    }
}
