/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.item;

import de.sanandrew.mods.claysoldiers.entity.mount.EntityTurtle;
import de.sanandrew.mods.claysoldiers.registry.CsmDataComponents;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumTurtleType;
import de.sanandrew.mods.claysoldiers.util.CsmSounds;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ItemMountTurtle
        extends ItemMountDoll<EntityTurtle, EnumTurtleType>
{
    public ItemMountTurtle(Item.Properties properties) {
        super(properties, CsmDataComponents.TURTLE_TYPE, EnumTurtleType.VALUES, EnumTurtleType.UNKNOWN);
    }

    @Override
    public EntityTurtle createEntity(Level level, EnumTurtleType type, ItemStack newDollStack) {
        return new EntityTurtle(level, type, newDollStack);
    }

    @Override
    public SoundEvent getPlacementSound() {
        return CsmSounds.GRAVEL_BREAK;
    }
}
