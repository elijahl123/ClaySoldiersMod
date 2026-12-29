/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.item;

import de.sanandrew.mods.claysoldiers.entity.mount.EntityWoolBunny;
import de.sanandrew.mods.claysoldiers.registry.CsmDataComponents;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumWoolBunnyType;
import de.sanandrew.mods.claysoldiers.util.CsmSounds;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ItemMountBunny
        extends ItemMountDoll<EntityWoolBunny, EnumWoolBunnyType>
{
    public ItemMountBunny(Item.Properties properties) {
        super(properties, CsmDataComponents.BUNNY_TYPE, EnumWoolBunnyType.VALUES, EnumWoolBunnyType.UNKNOWN);
    }

    @Override
    public EntityWoolBunny createEntity(Level level, EnumWoolBunnyType type, ItemStack newDollStack) {
        return new EntityWoolBunny(level, type, newDollStack);
    }

    @Override
    public SoundEvent getPlacementSound() {
        return CsmSounds.WOOL_BREAK;
    }
}
