/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api.event;

import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.util.TriState;
import net.minecraft.world.item.ItemStack;

public abstract class SoldierInventoryEvent
{
    public final ISoldier<?> soldier;
    public final BlockPos tilePos;

    private boolean canceled;

    public SoldierInventoryEvent(ISoldier<?> soldier, BlockPos tilePos) {
        this.soldier = soldier;
        this.tilePos = tilePos;
    }

    public boolean isCanceled() {
        return this.canceled;
    }

    /** Stops any further callback from being called for this event. */
    public void setCanceled(boolean canceled) {
        this.canceled = canceled;
    }

    /** Fired to determine wether or not a soldier would like to take the stack from an inventory. */
    public static class ItemValid
            extends SoldierInventoryEvent
    {
        public static final Event<Callback> EVENT = EventFactory.createArrayBacked(Callback.class, callbacks -> event -> {
            for( Callback callback : callbacks ) {
                callback.onItemValidity(event);
                if( event.isCanceled() ) {
                    break;
                }
            }
        });

        public final ItemStack stack;
        private TriState result = TriState.DEFAULT;

        public ItemValid(ISoldier<?> soldier, BlockPos tilePos, ItemStack stack) {
            super(soldier, tilePos);
            this.stack = stack.copy();
        }

        public TriState getResult() {
            return this.result;
        }

        public void setResult(TriState result) {
            this.result = result;
        }

        @FunctionalInterface
        public interface Callback
        {
            void onItemValidity(ItemValid event);
        }
    }

    /** Fired when a soldier takes a stack out of an inventory. */
    public static class Grab
            extends SoldierInventoryEvent
    {
        public static final Event<Callback> EVENT = EventFactory.createArrayBacked(Callback.class, callbacks -> event -> {
            for( Callback callback : callbacks ) {
                callback.onItemGrab(event);
                if( event.isCanceled() ) {
                    break;
                }
            }
        });

        public final ItemStack stack;

        public Grab(ISoldier<?> soldier, BlockPos tilePos, ItemStack stack) {
            super(soldier, tilePos);
            this.stack = stack;
        }

        @FunctionalInterface
        public interface Callback
        {
            void onItemGrab(Grab event);
        }
    }
}
