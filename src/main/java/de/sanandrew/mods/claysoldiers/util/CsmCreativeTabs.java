/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.util;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.item.ItemDisruptor;
import de.sanandrew.mods.claysoldiers.item.ItemRegistry;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class CsmCreativeTabs
{
    /** A soldier doll without a team is used as icon, which gets rendered with a different team every few seconds. */
    public static final CreativeModeTab DOLLS = register("dolls", () -> new ItemStack(ItemRegistry.DOLL_SOLDIER), output -> {
        ItemRegistry.DOLL_SOLDIER.addCreativeItems(output);
        ItemRegistry.DOLL_HORSE.addCreativeItems(output);
        ItemRegistry.DOLL_PEGASUS.addCreativeItems(output);
        ItemRegistry.DOLL_TURTLE.addCreativeItems(output);
        ItemRegistry.DOLL_BUNNY.addCreativeItems(output);
        ItemRegistry.DOLL_GECKO.addCreativeItems(output);
    });

    public static final CreativeModeTab MISC = register("misc", () -> ItemDisruptor.setType(new ItemStack(ItemRegistry.DISRUPTOR), ItemDisruptor.DisruptorType.CLAY), output -> {
        ItemRegistry.DISRUPTOR.addCreativeItems(output);
        output.accept(ItemRegistry.DOLL_BRICK_SOLDIER);
        output.accept(ItemRegistry.SHEAR_BLADE);
        output.accept(ItemRegistry.LEXICON);
    });

    private CsmCreativeTabs() { }

    private static CreativeModeTab register(String name, Supplier<ItemStack> icon, Consumer<CreativeModeTab.Output> items) {
        return Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, CsmConstants.id(name),
                                 FabricCreativeModeTab.builder().title(Component.translatable("itemGroup." + CsmConstants.ID + '.' + name)).icon(icon)
                                                      .displayItems((params, output) -> items.accept(output)).build());
    }

    /** Makes sure the creative tabs are registered. */
    public static void initialize() { }
}
