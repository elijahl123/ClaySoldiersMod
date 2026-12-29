/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.gui.lexicon;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.client.lexicon.ILexiconRegistry;
import de.sanandrew.mods.claysoldiers.api.client.lexicon.LexiconElement;
import de.sanandrew.mods.claysoldiers.api.client.lexicon.LexiconEntry;
import de.sanandrew.mods.claysoldiers.api.client.lexicon.LexiconGroup;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.IHandedUpgradeable;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgrade;
import de.sanandrew.mods.claysoldiers.registry.upgrade.UpgradeRegistry;
import de.sanandrew.mods.claysoldiers.util.Resources;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public final class LexiconGroupUpgrades
{
    static final String ID = "upgrades";

    private LexiconGroupUpgrades() { }

    public static void register(ILexiconRegistry registry) {
        LexiconGroup group = registry.registerGroup(new LexiconGroup(CsmConstants.ID, ID, Resources.GUI_GROUPICON_UPGRADES.resource));

        List<ISoldierUpgrade> upgrades = new ArrayList<>(UpgradeRegistry.INSTANCE.getUpgrades());
        upgrades.sort(Comparator.<ISoldierUpgrade, EnumUpgradeType>comparing(upgrade -> upgrade.getType(Hand.MAIN))
                                .thenComparing(upgrade -> upgrade.getType(Hand.OFF))
                                .thenComparing(ISoldierUpgrade::getShortName));

        addType(group, upgrades, EnumUpgradeType.MAIN_HAND, Items.ARROW, false);
        addType(group, upgrades, EnumUpgradeType.OFF_HAND, Items.SHIELD, false);
        addType(group, upgrades, EnumUpgradeType.CORE, Items.IRON_INGOT, false);
        addType(group, upgrades, EnumUpgradeType.BEHAVIOR, Items.WHEAT, false);
        addType(group, upgrades, EnumUpgradeType.MISC, Items.EGG, false);
        addType(group, upgrades, EnumUpgradeType.ENHANCEMENT, Items.FLINT, true);

        for( ISoldierUpgrade upgrade : upgrades ) {
            group.addEntry(LexiconEntry.builder(group, upgrade.getShortName())
                                       .icons(() -> Arrays.stream(upgrade.getItems()).map(ItemStack::new).toList())
                                       .picture(Identifier.fromNamespaceAndPath(upgrade.getModId(), String.format("textures/gui/lexicon/page_pics/upgrades/%s_%s.png",
                                                                                                                  upgrade.getModId(), upgrade.getShortName())))
                                       .text()
                                       .build());
        }
    }

    private static void addType(LexiconGroup group, List<ISoldierUpgrade> upgrades, EnumUpgradeType type, Item icon, boolean isLast) {
        LexiconEntry.Builder builder = LexiconEntry.builder(group, "cat_" + type.name().toLowerCase(Locale.ROOT))
                                                   .icon(() -> new ItemStack(icon))
                                                   .text()
                                                   .element(new LexiconElement.Entries(() -> upgrades.stream()
                                                                                                     .filter(upgrade -> upgrade.getType(Hand.MAIN) == type
                                                                                                                                || upgrade.getType(Hand.OFF) == type)
                                                                                                     .map(upgrade -> group.getEntry(upgrade.getShortName()))
                                                                                                     .filter(Objects::nonNull)
                                                                                                     .toList()));
        if( isLast ) {
            builder.divider();
        }

        group.addEntry(builder.build());
    }

    /** Dummies used to get the type of an upgrade for each hand. */
    private enum Hand
            implements IHandedUpgradeable
    {
        MAIN,
        OFF;

        @Override
        public boolean hasMainHandUpgrade() {
            return this == OFF;
        }

        @Override
        public boolean hasOffHandUpgrade() {
            return this == MAIN;
        }
    }
}
