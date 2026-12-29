/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.util;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

import java.util.Optional;

/** Block sounds used by the dolls and upgrades. */
public final class CsmSounds
{
    public static final SoundEvent GLASS_BREAK = get(SoundEvents.GLASS.breakSound());
    public static final SoundEvent GRAVEL_BREAK = get(SoundEvents.GRAVEL.breakSound());
    public static final SoundEvent GRAVEL_STEP = get(SoundEvents.GRAVEL.stepSound());
    public static final SoundEvent SNOW_BREAK = get(SoundEvents.SNOW.breakSound());
    public static final SoundEvent WOOD_BREAK = get(SoundEvents.WOOD.breakSound());
    public static final SoundEvent WOOD_STEP = get(SoundEvents.WOOD.stepSound());
    public static final SoundEvent WOOL_BREAK = get(SoundEvents.WOOL.breakSound());
    public static final SoundEvent WOOL_STEP = get(SoundEvents.WOOL.stepSound());

    private CsmSounds() { }

    private static SoundEvent get(Optional<Holder<SoundEvent>> sound) {
        return sound.map(Holder::value).orElseThrow();
    }
}
