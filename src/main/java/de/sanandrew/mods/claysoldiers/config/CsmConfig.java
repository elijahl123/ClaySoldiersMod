/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.config;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.item.ItemDisruptor;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumClayHorseType;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumGeckoType;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumTurtleType;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumWoolBunnyType;

import net.fabricmc.loader.api.FabricLoader;

/** The config is saved in <tt>config/claysoldiers.json5</tt> and is loaded on startup. */
public final class CsmConfig
{
    @ConfigCategory(name = Entities.CAT_NAME, comment = "Entity configuration")
    public static final class Entities
    {
        public static final String CAT_NAME = "entity values";

        @ConfigCategory(name = Soldiers.SUBCAT_ENTITY_SOLDIER, comment = "Soldier entity configuration")
        public static final class Soldiers
        {
            public static final String SUBCAT_ENTITY_SOLDIER = "soldiers";

            @ConfigValue(comment = "Maximum health of a soldier.", min = 0, max = 1024)
            public static float maxHealth = 20.0F;
            @ConfigValue(comment = "Base attack damage dealt by a soldier.", min = 0, max = 2048)
            public static float attackDamage = 1.0F;
            @ConfigValue(comment = "Movement speed of a soldier.", min = 0, max = 256)
            public static float movementSpeed = 0.3F;
            @ConfigValue(comment = "The range a soldier searches in for targets to follow.", min = 0, max = 2048)
            public static float followRange = 16.0F;
        }
    }

    @ConfigCategory(name = BlocksAndItems.CAT_NAME, comment = "Item and block configuration")
    public static final class BlocksAndItems
    {
        public static final String CAT_NAME = "blocks and items";

        @ConfigCategory(name = Dolls.SUBCAT_DOLLS, comment = "Doll items configuration.")
        public static final class Dolls
        {
            public static final String SUBCAT_DOLLS = "dolls";

            @ConfigValue(comment = "Maximum stack size of a brick doll.", min = 1, max = 64)
            public static int brickDollStackSize = 16;
            @ConfigValue(comment = "Maximum stack size of a soldier doll.", min = 1, max = 64)
            public static int soldierDollStackSize = 16;
            @ConfigValue(comment = "Maximum stack size of a horse doll.", min = 1, max = 64)
            public static int horseDollStackSize = 16;
            @ConfigValue(comment = "Maximum stack size of a pegasus doll.", min = 1, max = 64)
            public static int pegasusDollStackSize = 16;
            @ConfigValue(comment = "Maximum stack size of a turtle doll.", min = 1, max = 64)
            public static int turtleDollStackSize = 16;
            @ConfigValue(comment = "Maximum stack size of a bunny doll.", min = 1, max = 64)
            public static int bunnyDollStackSize = 16;
            @ConfigValue(comment = "Maximum stack size of a gecko doll.", min = 1, max = 64)
            public static int geckoDollStackSize = 16;
        }

        @ConfigCategory(name = Dispenser.SUBCAT_DISPENSER, comment = "Dispenser behavior configuration")
        public static final class Dispenser
        {
            public static final String SUBCAT_DISPENSER = "dispenser behavior";

            @ConfigValue(comment = "Allow dispenser to spawn soldiers via dolls.")
            public static boolean enableSoldierDispense = true;
            @ConfigValue(comment = "Allow dispenser to spawn horses via dolls.")
            public static boolean enableHorseDispense = true;
            @ConfigValue(comment = "Allow dispenser to spawn pegasi via dolls.")
            public static boolean enablePegasusDispense = true;
            @ConfigValue(comment = "Allow dispenser to spawn turtles via dolls.")
            public static boolean enableTurtleDispense = true;
            @ConfigValue(comment = "Allow dispenser to spawn bunnies via dolls.")
            public static boolean enableBunnyDispense = true;
            @ConfigValue(comment = "Allow dispenser to spawn geckos via dolls.")
            public static boolean enableGeckoDispense = true;
            @ConfigValue(comment = "Allow dispenser to use the disruptor.")
            public static boolean enableDisruptorDispense = true;
        }

        @ConfigCategory(name = Disruptor.SUBCAT_DISRUPTOR, comment = "Disruptor item configuration")
        public static final class Disruptor
        {
            public static final String SUBCAT_DISRUPTOR = "disruptor";

            @ConfigValue(comment = "Allow disruptor to break clay blocks.")
            public static boolean enableClayBlockDisruptMode = true;
            @ConfigValue(comment = "Allow disruptor to be automateable (through dispenser or fake player) regarding clay creatures.")
            public static boolean enableAutomatedDollDisrupt = true;
            @ConfigValue(comment = "Allow disruptor to be automateable (through dispenser or fake player) regarding clay block break.")
            public static boolean enableAutomatedClayBlockDisrupt = true;
        }
    }

    @ConfigCategory(name = Recipes.CAT_NAME, comment = "Custom coded recipe configuration")
    public static final class Recipes
    {
        public static final String CAT_NAME = "recipes";

        @ConfigValue(comment = "Allow recipe registration of dyed clay soldiers.")
        public static boolean enableDyedSoldierRecipe = true;
        @ConfigValue(comment = "Allow recipe registration of glass clay soldiers.")
        public static boolean enableDyedGlassSoldierRecipe = true;
        @ConfigValue(comment = "Allow recipe registration of resource clay soldiers. (Melon, Coal, Redstone, etc.)")
        public static boolean enableResourceSoldierRecipe = true;
        @ConfigValue(comment = "Allow recipe registration of washing clay soldiers. (Bucket of water + teamed soldier doll -> clay soldier doll)")
        public static boolean enableSoldierWashRecipe = true;
        @ConfigValue(comment = "Allow cauldron to wash clay soldiers. (teamed soldier doll -> clay soldier doll)")
        public static boolean enableCauldronSoldierWash = true;
        @ConfigValue(comment = "Allow recipe registration of reverting brick soldier dolls to regular soldier dolls. (ghast tear + brick soldier doll (+ opt. teamed soldier doll) -> (teamed) soldier doll)")
        public static boolean enableBrickSoldierReverseRecipe = true;
    }

    @ConfigCategory(name = Lexicon.CAT_NAME, comment = "Clay Lexicon configuration")
    public static final class Lexicon
    {
        public static final String CAT_NAME = "lexicon";

        @ConfigValue(comment = "Force unicode font to be used in clay lexicon.")
        public static boolean lexiconForceUnicode = false;
    }

    private CsmConfig() { }

    public static void initialize() {
        ConfigFile config = new ConfigFile(FabricLoader.getInstance().getConfigDir().resolve(CsmConstants.ID + ".json5"));

        config.addClass("", Entities.class);
        config.addClass(Entities.CAT_NAME, Entities.Soldiers.class);
        config.addEnum(Entities.CAT_NAME, EnumClayHorseType.class, EnumClayHorseType::isValid);
        config.addEnum(Entities.CAT_NAME, EnumTurtleType.class, EnumTurtleType::isValid);
        config.addEnum(Entities.CAT_NAME, EnumWoolBunnyType.class, EnumWoolBunnyType::isValid);
        config.addEnum(Entities.CAT_NAME, EnumGeckoType.class, EnumGeckoType::isValid);

        config.addClass("", BlocksAndItems.class);
        config.addClass(BlocksAndItems.CAT_NAME, BlocksAndItems.Dolls.class);
        config.addClass(BlocksAndItems.CAT_NAME, BlocksAndItems.Dispenser.class);
        config.addClass(BlocksAndItems.CAT_NAME, BlocksAndItems.Disruptor.class);
        config.addEnum(BlocksAndItems.CAT_NAME + '/' + BlocksAndItems.Disruptor.SUBCAT_DISRUPTOR, ItemDisruptor.DisruptorType.class,
                       type -> type != ItemDisruptor.DisruptorType.UNKNOWN);

        config.addClass("", Recipes.class);
        config.addClass("", Lexicon.class);

        config.load();
    }
}
