/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.registry.upgrade;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgFunctions;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgrade;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.IUpgradeRegistry;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.UpgradeFunctions;
import de.sanandrew.mods.claysoldiers.util.ItemStackUtils;

import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class UpgradeRegistry
        implements IUpgradeRegistry
{
    public static final UpgradeRegistry INSTANCE = new UpgradeRegistry();

    private static final EnumUpgFunctions[] EMPTY_FUNCS = {};

    private final List<ISoldierUpgrade> upgrades = new ArrayList<>();
    private final Map<UUID, ISoldierUpgrade> idToUpgradeMap = new HashMap<>();
    private final Map<ISoldierUpgrade, UUID> upgradeToIdMap = new HashMap<>();

    private UpgradeRegistry() { }

    @Override
    public boolean registerUpgrade(UUID id, ISoldierUpgrade upgrade) {
        if( id == null || upgrade == null ) {
            CsmConstants.LOG.warn("Upgrade ID and instance cannot be null for ID {}!", id);
            return false;
        }

        if( this.idToUpgradeMap.containsKey(id) ) {
            CsmConstants.LOG.warn("Duplicate Upgrade ID {}!", id);
            return false;
        }

        if( this.upgradeToIdMap.containsKey(upgrade) ) {
            CsmConstants.LOG.warn("Duplicate Upgrade instances for {}!", id);
            return false;
        }

        this.idToUpgradeMap.put(id, upgrade);
        this.upgradeToIdMap.put(upgrade, id);
        this.upgrades.add(upgrade);

        return true;
    }

    @Override
    @Nullable
    public ISoldierUpgrade getUpgrade(UUID id) {
        return this.idToUpgradeMap.get(id);
    }

    @Override
    @Nullable
    public UUID getId(ISoldierUpgrade upgrade) {
        return this.upgradeToIdMap.get(upgrade);
    }

    @Override
    @Nullable
    public ISoldierUpgrade getUpgrade(ItemStack stack) {
        if( !ItemStackUtils.isValid(stack) ) {
            return null;
        }

        for( ISoldierUpgrade upgrade : this.upgrades ) {
            if( upgrade.isUpgradeItem(stack) ) {
                return upgrade;
            }
        }

        return null;
    }

    @Override
    public List<ISoldierUpgrade> getUpgrades() {
        return Collections.unmodifiableList(this.upgrades);
    }

    public static EnumUpgFunctions[] getFuncCalls(ISoldierUpgrade upgrade) {
        UpgradeFunctions a = upgrade.getClass().getAnnotation(UpgradeFunctions.class);
        return a != null ? a.value() : EMPTY_FUNCS;
    }
}
