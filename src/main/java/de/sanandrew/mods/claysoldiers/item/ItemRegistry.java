/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.item;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.config.CsmConfig;
import de.sanandrew.mods.claysoldiers.registry.DispenserBehaviorRegistry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public final class ItemRegistry
{
    public static final ItemSoldier DOLL_SOLDIER = register("doll_soldier", ItemSoldier::new, doll(CsmConfig.BlocksAndItems.Dolls.soldierDollStackSize));
    public static final ItemMountHorse DOLL_HORSE = register("doll_horse", ItemMountHorse::new, doll(CsmConfig.BlocksAndItems.Dolls.horseDollStackSize));
    public static final ItemMountPegasus DOLL_PEGASUS = register("doll_pegasus", ItemMountPegasus::new, doll(CsmConfig.BlocksAndItems.Dolls.pegasusDollStackSize));
    public static final ItemMountTurtle DOLL_TURTLE = register("doll_turtle", ItemMountTurtle::new, doll(CsmConfig.BlocksAndItems.Dolls.turtleDollStackSize));
    public static final ItemMountBunny DOLL_BUNNY = register("doll_bunny", ItemMountBunny::new, doll(CsmConfig.BlocksAndItems.Dolls.bunnyDollStackSize));
    public static final ItemMountGecko DOLL_GECKO = register("doll_gecko", ItemMountGecko::new, doll(CsmConfig.BlocksAndItems.Dolls.geckoDollStackSize));
    public static final ItemDisruptor DISRUPTOR = register("disruptor", ItemDisruptor::new,
                                                           new Item.Properties().stacksTo(1).dispensed(DispenserBehaviorRegistry.DISRUPTOR));
    public static final Item DOLL_BRICK_SOLDIER = register("doll_brick_soldier", Item::new,
                                                           new Item.Properties().stacksTo(CsmConfig.BlocksAndItems.Dolls.brickDollStackSize));
    public static final Item SHEAR_BLADE = register("shear_blade", Item::new, new Item.Properties());
    /** Not obtainable, it's only used to render the shields soldiers hold in their hand. See {@link EnumShieldTypes} for the different shields. */
    public static final Item SOLDIER_SHIELD = register("shield", Item::new, new Item.Properties());
    public static final ItemLexicon LEXICON = register("lexicon", ItemLexicon::new, new Item.Properties().stacksTo(1));

    private ItemRegistry() { }

    private static Item.Properties doll(int stackSize) {
        return new Item.Properties().stacksTo(stackSize).dispensed(DispenserBehaviorRegistry.DOLL);
    }

    private static <T extends Item> T register(String name, Function<Item.Properties, T> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, CsmConstants.id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
    }

    /** Makes sure the items are registered. The config needs to be loaded at this point! */
    public static void initialize() { }
}
