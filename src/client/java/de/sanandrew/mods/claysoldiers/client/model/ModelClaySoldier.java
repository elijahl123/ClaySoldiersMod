/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.model;

import de.sanandrew.mods.claysoldiers.api.client.event.ClayModelRotationEvent;
import de.sanandrew.mods.claysoldiers.api.client.soldier.SoldierRenderState;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;

public class ModelClaySoldier
        extends HumanoidModel<SoldierRenderState>
{
    public ModelClaySoldier(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(SoldierRenderState state) {
        super.setupAnim(state);

        ClayModelRotationEvent.EVENT.invoker().onModelRotation(this, state);
    }
}
