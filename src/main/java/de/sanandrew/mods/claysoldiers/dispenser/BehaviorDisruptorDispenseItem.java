/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.dispenser;

import de.sanandrew.mods.claysoldiers.item.ItemDisruptor;
import de.sanandrew.mods.claysoldiers.item.ItemRegistry;
import de.sanandrew.mods.claysoldiers.registry.DispenserBehaviorRegistry;
import de.sanandrew.mods.claysoldiers.util.ItemStackUtils;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;

/** Lets the dispenser use the disruptor instead of dropping it. */
public final class BehaviorDisruptorDispenseItem
        implements DispenseBehavior
{
    public static final BehaviorDisruptorDispenseItem INSTANCE = new BehaviorDisruptorDispenseItem();
    public static final MapCodec<BehaviorDisruptorDispenseItem> MAP_CODEC = MapCodec.unit(INSTANCE);

    private BehaviorDisruptorDispenseItem() { }

    @Override
    public DispenseBehavior.DispenseResult execute(BlockSource source, ItemStack stack) {
        if( !ItemStackUtils.isItem(stack, ItemRegistry.DISRUPTOR) || !DispenserBehaviorRegistry.isEnabled(stack) ) {
            return DispenseBehavior.DispenseResult.failure();
        }

        Direction facing = source.state().getValue(DispenserBlock.FACING);
        boolean used = ItemDisruptor.disruptAction(source.level(), stack, source.center().add(facing.getUnitVec3().scale(1.5D)), null, null);

        return used ? DispenseBehavior.DispenseResult.success(stack) : DispenseBehavior.DispenseResult.stoppingFailure();
    }

    @Override
    public MapCodec<BehaviorDisruptorDispenseItem> codec() {
        return MAP_CODEC;
    }
}
