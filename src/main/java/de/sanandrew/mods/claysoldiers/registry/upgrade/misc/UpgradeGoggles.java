/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.registry.upgrade.misc;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.attribute.AttributeHelper;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgFunctions;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.IHandedUpgradeable;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgrade;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgradeInst;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.UpgradeFunctions;
import de.sanandrew.mods.claysoldiers.util.CsmSounds;
import de.sanandrew.mods.claysoldiers.util.ItemStackUtils;
import de.sanandrew.mods.claysoldiers.util.MiscUtils;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.function.Function;
import java.util.stream.Stream;

@UpgradeFunctions({EnumUpgFunctions.ON_DEATH})
public class UpgradeGoggles
        implements ISoldierUpgrade
{
    private static final Item[] UPG_ITEMS = Stream.of(Stream.of(Items.GLASS, Items.GLASS_BOTTLE, Items.GLASS_PANE), Items.STAINED_GLASS.asList().stream(),
                                                      Items.STAINED_GLASS_PANE.asList().stream()).flatMap(Function.identity()).toArray(Item[]::new);

    @Override
    public String getModId() {
        return CsmConstants.ID;
    }

    @Override
    public String getShortName() {
        return "goggles";
    }

    @Override
    public Item[] getItems() {
        return UPG_ITEMS;
    }

    @Override
    public EnumUpgradeType getType(IHandedUpgradeable checker) {
        return EnumUpgradeType.MISC;
    }

    @Override
    public boolean syncData() {
        return true;
    }

    @Override
    public boolean syncNbtData() {
        return true;
    }

    @Override
    public void writeSyncData(RegistryFriendlyByteBuf buf, CompoundTag nbt) {
        buf.writeByte(nbt.contains("color") ? nbt.getByteOr("color", (byte) 0) : -1);
    }

    @Override
    public void readSyncData(RegistryFriendlyByteBuf buf, CompoundTag nbt) {
        byte color = buf.readByte();
        if( color >= 0 ) {
            nbt.putByte("color", color);
        }
    }

    @Override
    public void onAdded(ISoldier<?> soldier, ItemStack stack, ISoldierUpgradeInst upgradeInst) {
        if( !soldier.getEntity().level().isClientSide() ) {
            ItemStack orig = stack.copy();
            if( ItemStackUtils.isItem(stack, Items.GLASS_PANE) || ItemStackUtils.isItem(stack, Items.STAINED_GLASS_PANE) || ItemStackUtils.isItem(stack, Items.GLASS_BOTTLE) ) {
                soldier.getEntity().playSound(SoundEvents.ITEM_PICKUP, 0.2F, MiscUtils.randomPitch());
                stack.shrink(1);
            } else {
                soldier.getEntity().playSound(CsmSounds.GLASS_BREAK, 0.2F, MiscUtils.randomPitch());
            }

            if( ItemStackUtils.isItem(orig, Items.STAINED_GLASS) ) {
                upgradeInst.getNbtData().putByte("color", (byte) MiscUtils.getColor(orig, Items.STAINED_GLASS).getId());
            } else if( ItemStackUtils.isItem(orig, Items.STAINED_GLASS_PANE) ) {
                upgradeInst.getNbtData().putByte("color", (byte) MiscUtils.getColor(orig, Items.STAINED_GLASS_PANE).getId());
            }

            AttributeHelper.tryApplyFollowRangeModifier(soldier.getEntity(), FOLLOW_RNG);
        }
    }

    @Override
    public void onDeath(ISoldier<?> soldier, ISoldierUpgradeInst upgradeInst, DamageSource dmgSource, NonNullList<ItemStack> drops) {
        ItemStack saved = upgradeInst.getSavedStack();
        if( ItemStackUtils.isItem(saved, Items.GLASS_PANE) || ItemStackUtils.isItem(saved, Items.STAINED_GLASS_PANE) || ItemStackUtils.isItem(saved, Items.GLASS_BOTTLE) ) {
            drops.add(saved);
        }
    }

    private static final AttributeModifier FOLLOW_RNG = new AttributeModifier(CsmConstants.id("goggle_upg"), 16.0D, AttributeModifier.Operation.ADD_VALUE);
}
