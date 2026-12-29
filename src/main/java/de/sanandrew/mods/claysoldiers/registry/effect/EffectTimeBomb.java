/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.registry.effect;

import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.effect.ISoldierEffect;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.effect.ISoldierEffectInst;

import net.minecraft.world.level.Level;

public class EffectTimeBomb
        implements ISoldierEffect
{
    public static final EffectTimeBomb INSTANCE = new EffectTimeBomb();

    private EffectTimeBomb() { }

    @Override
    public void onExpired(ISoldier<?> soldier, ISoldierEffectInst effectInst) {
        if( !soldier.getEntity().level().isClientSide() ) {
            soldier.getEntity().level().explode(null, soldier.getEntity().getX(), soldier.getEntity().getY(), soldier.getEntity().getZ(), 1.5F, Level.ExplosionInteraction.NONE);
        }
    }

    @Override
    public boolean syncData() {
        return true;
    }
}
