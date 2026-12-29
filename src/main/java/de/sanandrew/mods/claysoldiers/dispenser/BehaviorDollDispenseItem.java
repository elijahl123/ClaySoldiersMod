/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.dispenser;

import de.sanandrew.mods.claysoldiers.api.doll.IDollType;
import de.sanandrew.mods.claysoldiers.api.doll.ItemDoll;
import de.sanandrew.mods.claysoldiers.registry.DispenserBehaviorRegistry;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;

/** Lets the dispenser spawn the entity of a doll in front of it. */
public final class BehaviorDollDispenseItem
        implements DispenseBehavior
{
    public static final BehaviorDollDispenseItem INSTANCE = new BehaviorDollDispenseItem();
    public static final MapCodec<BehaviorDollDispenseItem> MAP_CODEC = MapCodec.unit(INSTANCE);

    private BehaviorDollDispenseItem() { }

    @Override
    public DispenseBehavior.DispenseResult execute(BlockSource source, ItemStack stack) {
        if( stack.getItem() instanceof ItemDoll<?, ?> doll && DispenserBehaviorRegistry.isEnabled(stack) && spawn(doll, source, stack) ) {
            stack.shrink(1);
            return DispenseBehavior.DispenseResult.success(stack);
        }

        return DispenseBehavior.DispenseResult.failure();
    }

    private static <T extends IDollType> boolean spawn(ItemDoll<?, T> doll, BlockSource source, ItemStack stack) {
        Direction facing = source.state().getValue(DispenserBlock.FACING);
        Vec3 pos = source.center().add(facing.getUnitVec3());

        return !doll.spawnEntities(source.level(), doll.getType(stack), 1, pos.x, pos.y, pos.z, stack).isEmpty();
    }

    @Override
    public MapCodec<BehaviorDollDispenseItem> codec() {
        return MAP_CODEC;
    }
}
