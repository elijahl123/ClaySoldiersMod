/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.item;

import de.sanandrew.mods.claysoldiers.entity.mount.EntityGecko;
import de.sanandrew.mods.claysoldiers.registry.CsmDataComponents;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumGeckoType;
import de.sanandrew.mods.claysoldiers.util.CsmSounds;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ItemMountGecko
        extends ItemMountDoll<EntityGecko, EnumGeckoType>
{
    public ItemMountGecko(Item.Properties properties) {
        super(properties, CsmDataComponents.GECKO_TYPE, EnumGeckoType.VALUES, EnumGeckoType.UNKNOWN);
    }

    @Override
    public EntityGecko createEntity(Level level, EnumGeckoType type, ItemStack newDollStack) {
        return new EntityGecko(level, type, newDollStack);
    }

    @Override
    public SoundEvent getPlacementSound() {
        return CsmSounds.WOOL_BREAK;
    }
}
