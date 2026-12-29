/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api.entity.soldier;

import de.sanandrew.mods.claysoldiers.api.entity.IDisruptable;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.effect.ISoldierEffect;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.effect.ISoldierEffectInst;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.IHandedUpgradeable;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgrade;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgradeInst;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.UUID;

public interface ISoldier<T extends PathfinderMob & ISoldier<T>>
        extends IDisruptable, IHandedUpgradeable
{
    void expireEffect(ISoldierEffect effect);

    ISoldierEffectInst addEffect(ISoldierEffect effect, int duration);

    boolean hasEffect(UUID effectId);

    boolean hasEffect(ISoldierEffect effect);

    int getEffectDurationLeft(ISoldierEffect effect);

    int getEffectDurationLeft(UUID effectId);

    ISoldierEffectInst getEffectInstance(UUID effectId);

    ISoldierEffectInst getEffectInstance(ISoldierEffect entry);

    void removeTask(Goal task);

    void setBreathableUnderwater(boolean breathable);

    ITeam getSoldierTeam();

    T getEntity();

    int getTextureType();

    int getTextureId();

    void setNormalTextureId(byte id);

    void setRareTextureId(byte id);

    void setUniqueTextureId(byte id);

    boolean hasBehaviorUpgrade();

    void destroyUpgrade(ISoldierUpgrade upgrade, EnumUpgradeType type, boolean silent);

    ISoldierUpgradeInst addUpgrade(ISoldierUpgrade upgrade, ItemStack stack);

    ISoldierUpgradeInst addUpgrade(ISoldierUpgrade upgrade, EnumUpgradeType type, ItemStack stack);

    ISoldierUpgradeInst getUpgradeInstance(UUID upgradeId, EnumUpgradeType type);

    boolean canPickupUpgrade(ISoldierUpgrade upgrade, ItemStack stack);

    long countUpgradesOfType(EnumUpgradeType type);

    ISoldierUpgradeInst getUpgradeInstance(ISoldierUpgrade upgrade, EnumUpgradeType type);

    boolean hasUpgrade(UUID id, EnumUpgradeType type);

    boolean hasUpgrade(ISoldierUpgrade upgrade, EnumUpgradeType type);

    boolean isEnemyValid(LivingEntity entity);

    double getChasingPosX(float partTicks);

    double getChasingPosY(float partTicks);

    double getChasingPosZ(float partTicks);

    List<ISoldierUpgradeInst> getUpgradeInstanceList();
}
