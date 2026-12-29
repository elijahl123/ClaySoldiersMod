/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.registry;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.config.CsmConfig;
import de.sanandrew.mods.claysoldiers.dispenser.BehaviorDisruptorDispenseItem;
import de.sanandrew.mods.claysoldiers.dispenser.BehaviorDollDispenseItem;
import de.sanandrew.mods.claysoldiers.item.ItemRegistry;

import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Registers how dispensers handle the items of this mod. Which behaviors are used for an item is defined in the data pack,
 * see <tt>data/claysoldiers/dispense_behavior</tt>.
 */
public final class DispenserBehaviorRegistry
{
    public static final ResourceKey<List<DispenseBehavior>> DOLL = ResourceKey.create(Registries.DISPENSE_BEHAVIOR, CsmConstants.id("doll"));
    public static final ResourceKey<List<DispenseBehavior>> DISRUPTOR = ResourceKey.create(Registries.DISPENSE_BEHAVIOR, CsmConstants.id("disruptor"));

    private DispenserBehaviorRegistry() { }

    public static void initialize() {
        Registry.register(BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE, CsmConstants.id("spawn_doll"), BehaviorDollDispenseItem.MAP_CODEC);
        Registry.register(BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE, CsmConstants.id("use_disruptor"), BehaviorDisruptorDispenseItem.MAP_CODEC);
    }

    public static boolean isEnabled(ItemStack stack) {
        Item item = stack.getItem();
        if( item == ItemRegistry.DOLL_SOLDIER ) return CsmConfig.BlocksAndItems.Dispenser.enableSoldierDispense;
        if( item == ItemRegistry.DOLL_HORSE ) return CsmConfig.BlocksAndItems.Dispenser.enableHorseDispense;
        if( item == ItemRegistry.DOLL_PEGASUS ) return CsmConfig.BlocksAndItems.Dispenser.enablePegasusDispense;
        if( item == ItemRegistry.DOLL_TURTLE ) return CsmConfig.BlocksAndItems.Dispenser.enableTurtleDispense;
        if( item == ItemRegistry.DOLL_BUNNY ) return CsmConfig.BlocksAndItems.Dispenser.enableBunnyDispense;
        if( item == ItemRegistry.DOLL_GECKO ) return CsmConfig.BlocksAndItems.Dispenser.enableGeckoDispense;
        if( item == ItemRegistry.DISRUPTOR ) return CsmConfig.BlocksAndItems.Dispenser.enableDisruptorDispense;
        return true;
    }
}
