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
import net.minecraft.core.NonNullList;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;

/** Fired on the server when a soldier dies, right before its drops are spawned. */
public class SoldierDeathEvent
{
    public static final Event<Callback> EVENT = EventFactory.createArrayBacked(Callback.class, callbacks -> event -> {
        for( Callback callback : callbacks ) {
            callback.onSoldierDeath(event);
        }
    });

    public final ISoldier<?> soldier;
    public final DamageSource dmgSource;
    /** The items dropped by the soldier. This list can be modified. */
    public final NonNullList<ItemStack> drops;

    public SoldierDeathEvent(ISoldier<?> entity, DamageSource source, NonNullList<ItemStack> drops) {
        this.soldier = entity;
        this.dmgSource = source;
        this.drops = drops;
    }

    @FunctionalInterface
    public interface Callback
    {
        void onSoldierDeath(SoldierDeathEvent event);
    }
}
