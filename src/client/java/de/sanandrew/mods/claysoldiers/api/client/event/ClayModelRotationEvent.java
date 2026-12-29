/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api.client.event;

import de.sanandrew.mods.claysoldiers.api.client.soldier.SoldierRenderState;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.model.HumanoidModel;

/**
 * Called after the parts of a soldier model have been posed. Listeners can change the pose of the model.<br>
 * This is also called for the models of everything a soldier wears, so these stay aligned to the soldier.
 */
@FunctionalInterface
public interface ClayModelRotationEvent
{
    Event<ClayModelRotationEvent> EVENT = EventFactory.createArrayBacked(ClayModelRotationEvent.class, listeners -> (model, state) -> {
        for( ClayModelRotationEvent listener : listeners ) {
            listener.onModelRotation(model, state);
        }
    });

    void onModelRotation(HumanoidModel<SoldierRenderState> model, SoldierRenderState state);
}
