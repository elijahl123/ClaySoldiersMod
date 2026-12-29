/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.item;

import de.sanandrew.mods.claysoldiers.api.doll.IDollType;
import de.sanandrew.mods.claysoldiers.api.doll.ItemDoll;
import de.sanandrew.mods.claysoldiers.util.ItemStackUtils;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Base class for all dolls spawning a mount. The type of the mount is saved within a data component. */
public abstract class ItemMountDoll<E extends Mob, T extends Enum<T> & IDollType>
        extends ItemDoll<E, T>
{
    private final DataComponentType<T> typeComponent;
    private final T[] types;
    private final T unknownType;

    protected ItemMountDoll(Item.Properties properties, DataComponentType<T> typeComponent, T[] types, T unknownType) {
        super(properties);

        this.typeComponent = typeComponent;
        this.types = types;
        this.unknownType = unknownType;
    }

    @Override
    public T getType(ItemStack stack) {
        return ItemStackUtils.isItem(stack, this) ? stack.getOrDefault(this.typeComponent, this.unknownType) : this.unknownType;
    }

    @Override
    public T[] getTypes() {
        return this.types;
    }

    @Override
    public ItemStack getTypeStack(T type) {
        ItemStack stack = new ItemStack(this);
        stack.set(this.typeComponent, type);
        return stack;
    }
}
