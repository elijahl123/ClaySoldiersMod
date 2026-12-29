/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.registry.effect;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.attribute.AttributeHelper;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.effect.ISoldierEffect;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.effect.ISoldierEffectInst;

import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class EffectSlimeball
        implements ISoldierEffect
{
    public static final EffectSlimeball INSTANCE = new EffectSlimeball();

    private EffectSlimeball() { }

    @Override
    public void onAdded(ISoldier<?> soldier, ISoldierEffectInst effectInst) {
        AttributeHelper.tryApplyMoveSpeedModifier(soldier.getEntity(), STANDSTILL);
        AttributeHelper.tryApplyKnockbackResModifier(soldier.getEntity(), FULL_KB_RESIST);
    }

    @Override
    public void onExpired(ISoldier<?> soldier, ISoldierEffectInst effectInst) {
        AttributeHelper.tryRemoveMoveSpeedModifier(soldier.getEntity(), STANDSTILL);
        AttributeHelper.tryRemoveKnockbackResModifier(soldier.getEntity(), FULL_KB_RESIST);
    }

    @Override
    public boolean syncData() {
        return true;
    }

    private static final AttributeModifier STANDSTILL = new AttributeModifier(CsmConstants.id("slimeball.mv"), -1.0D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    private static final AttributeModifier FULL_KB_RESIST = new AttributeModifier(CsmConstants.id("slimeball.kb"), 1.0D, AttributeModifier.Operation.ADD_VALUE);
}
