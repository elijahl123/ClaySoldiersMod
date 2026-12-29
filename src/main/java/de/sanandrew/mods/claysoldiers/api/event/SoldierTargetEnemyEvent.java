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
import net.minecraft.util.TriState;
import net.minecraft.world.entity.LivingEntity;

/**
 * Fired when a soldier wants to attack a target. {@link TriState#TRUE} forces the target to be valid, {@link TriState#FALSE} forces it to be invalid
 * and {@link TriState#DEFAULT} uses the default team check.
 */
public class SoldierTargetEnemyEvent
{
    public static final Event<Callback> EVENT = EventFactory.createArrayBacked(Callback.class, callbacks -> event -> {
        for( Callback callback : callbacks ) {
            callback.onTargetingEnemy(event);
        }
    });

    public final ISoldier<?> attacker;
    public final LivingEntity target;
    public final boolean autoTargeted;

    private TriState result = TriState.DEFAULT;

    public SoldierTargetEnemyEvent(ISoldier<?> attacker, LivingEntity target, boolean autoTargeted) {
        this.attacker = attacker;
        this.target = target;
        this.autoTargeted = autoTargeted;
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
        void onTargetingEnemy(SoldierTargetEnemyEvent event);
    }
}
