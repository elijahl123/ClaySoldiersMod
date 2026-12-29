/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api.entity.soldier.effect;

import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.UUID;

@SuppressWarnings("UnusedReturnValue")
public interface IEffectRegistry
{
    boolean registerEffect(UUID id, ISoldierEffect effect);

    @Nullable
    ISoldierEffect getEffect(UUID id);

    @Nullable
    UUID getId(ISoldierEffect effect);

    List<ISoldierEffect> getEffects();
}
