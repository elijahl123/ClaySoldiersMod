/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.item;

import de.sanandrew.mods.claysoldiers.entity.mount.EntityPegasus;
import de.sanandrew.mods.claysoldiers.registry.CsmDataComponents;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumClayHorseType;
import de.sanandrew.mods.claysoldiers.util.CsmSounds;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ItemMountPegasus
        extends ItemMountDoll<EntityPegasus, EnumClayHorseType>
{
    public ItemMountPegasus(Item.Properties properties) {
        super(properties, CsmDataComponents.PEGASUS_TYPE, EnumClayHorseType.VALUES, EnumClayHorseType.UNKNOWN);
    }

    @Override
    public EntityPegasus createEntity(Level level, EnumClayHorseType type, ItemStack newDollStack) {
        return new EntityPegasus(level, type, newDollStack);
    }

    @Override
    public SoundEvent getPlacementSound() {
        return CsmSounds.GRAVEL_BREAK;
    }
}
