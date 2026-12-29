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

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.entity.PathfinderMob;

public class EffectRedstone
        implements ISoldierEffect
{
    public static final EffectRedstone INSTANCE = new EffectRedstone();

    private EffectRedstone() { }

    @Override
    public void onTick(ISoldier<?> soldier, ISoldierEffectInst effectInst) {
        PathfinderMob soldierL = soldier.getEntity();
        if( soldierL.level().isClientSide() && soldierL.getRandom().nextInt(10) == 0 ) {
            soldierL.level().addParticle(DustParticleOptions.REDSTONE, soldierL.getX(), soldierL.getY() + soldierL.getEyeHeight(), soldierL.getZ(), 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    public boolean syncData() {
        return true;
    }
}
