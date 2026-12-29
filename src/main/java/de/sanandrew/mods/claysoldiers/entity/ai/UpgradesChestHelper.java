/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.entity.ai;

import de.sanandrew.mods.claysoldiers.api.event.SoldierInventoryEvent;
import de.sanandrew.mods.claysoldiers.entity.soldier.EntityClaySoldier;
import de.sanandrew.mods.claysoldiers.item.ItemRegistry;
import de.sanandrew.mods.claysoldiers.registry.team.TeamRegistry;
import de.sanandrew.mods.claysoldiers.util.ItemStackUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.TriState;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.stream.IntStream;

/** Lets soldiers take items from inventories, which are marked by an item frame containing a doll of the soldiers' team or a brick doll. */
public final class UpgradesChestHelper
{
    private UpgradesChestHelper() { }

    /** Finds the position of an inventory which contains an item the soldier is able to use. */
    @Nullable
    public static BlockPos findValidInventory(EntityClaySoldier soldier) {
        List<ItemFrame> frames = soldier.level().getEntitiesOfClass(ItemFrame.class, EntityAISearchTarget.getTargetableArea(soldier), e -> {
            if( e.isAlive() && soldier.hasLineOfSight(e) ) {
                ItemStack stack = e.getItem();
                return (ItemStackUtils.isItem(stack, ItemRegistry.DOLL_SOLDIER) && TeamRegistry.INSTANCE.getTeam(stack).getId().equals(soldier.getSoldierTeam().getId()))
                       || ItemStackUtils.isItem(stack, ItemRegistry.DOLL_BRICK_SOLDIER);
            }

            return false;
        });

        for( ItemFrame frame : frames ) {
            BlockPos pos = frame.getPos().relative(frame.getDirection().getOpposite());
            if( ItemStackUtils.isValid(getStackFromInv(soldier, pos)) ) {
                return pos;
            }
        }

        return null;
    }

    /** Gets the first stack in the inventory the soldier is able to use. This is not a copy, so changing the stack changes the inventory. */
    public static ItemStack getStackFromInv(EntityClaySoldier soldier, @Nullable BlockPos pos) {
        Container container = getContainer(soldier.level(), pos);
        if( container == null ) {
            return ItemStack.EMPTY;
        }

        for( int slot : getSlots(container) ) {
            ItemStack stack = container.getItem(slot);
            if( !ItemStackUtils.isValid(stack) || (container instanceof WorldlyContainer worldly && !worldly.canTakeItemThroughFace(slot, stack, Direction.DOWN)) ) {
                continue;
            }

            SoldierInventoryEvent.ItemValid event = new SoldierInventoryEvent.ItemValid(soldier, pos, stack);
            SoldierInventoryEvent.ItemValid.EVENT.invoker().onItemValidity(event);
            if( event.isCanceled() || event.getResult() == TriState.FALSE ) {
                return ItemStack.EMPTY;
            } else if( event.getResult() == TriState.TRUE ) {
                return stack;
            }
        }

        return ItemStack.EMPTY;
    }

    public static boolean isInventoryValid(Level level, @Nullable BlockPos pos) {
        return getContainer(level, pos) != null;
    }

    public static void markChanged(Level level, BlockPos pos) {
        Container container = getContainer(level, pos);
        if( container != null ) {
            container.setChanged();
        }
    }

    private static int[] getSlots(Container container) {
        return container instanceof WorldlyContainer worldly ? worldly.getSlotsForFace(Direction.DOWN) : IntStream.range(0, container.getContainerSize()).toArray();
    }

    @Nullable
    private static Container getContainer(Level level, @Nullable BlockPos pos) {
        return pos != null && level.isLoaded(pos) && level.getBlockEntity(pos) != null ? HopperBlockEntity.getContainerAt(level, pos) : null;
    }
}
