package de.sanandrew.mods.claysoldiers.test;

import de.sanandrew.mods.claysoldiers.api.doll.IDollType;
import de.sanandrew.mods.claysoldiers.api.doll.ItemDoll;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgrade;
import de.sanandrew.mods.claysoldiers.client.gui.lexicon.GuiLexicon;
import de.sanandrew.mods.claysoldiers.entity.EntityRegistry;
import de.sanandrew.mods.claysoldiers.entity.soldier.EntityClaySoldier;
import de.sanandrew.mods.claysoldiers.item.ItemDisruptor;
import de.sanandrew.mods.claysoldiers.item.ItemRegistry;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumClayHorseType;
import de.sanandrew.mods.claysoldiers.registry.team.TeamRegistry;
import de.sanandrew.mods.claysoldiers.registry.team.Teams;
import de.sanandrew.mods.claysoldiers.registry.upgrade.UpgradeRegistry;
import de.sanandrew.mods.claysoldiers.util.CsmCreativeTabs;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.entity.EntityTypeTest;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/** Takes screenshots of the content of this mod, which are saved to <tt>build/run/clientGameTest/screenshots</tt>. */
public class CsmClientGameTest
        implements FabricClientGameTest
{
    private static final int FLOOR_Y = 100;

    @Override
    public void runTest(ClientGameTestContext context) {
        context.getInput().resizeWindow(1280, 720);
        try( TestSingleplayerContext world = context.worldBuilder().create() ) {
            TestServerContext server = world.getServer();
            server.runOnServer(CsmClientGameTest::prepareWorld);
            context.waitTicks(40);

            setHudHidden(context, true);
            testDolls(context, server);
            testUpgrades(context, server);
            testBattle(context, server);
            setHudHidden(context, false);
            testItems(context, server);
            testLexicon(context, server);
        }
    }

    private static void setHudHidden(ClientGameTestContext context, boolean hidden) {
        context.runOnClient(minecraft -> {
            if( minecraft.gui.hud.isHidden() != hidden ) {
                minecraft.gui.hud.toggle();
            }
        });
    }

    private static void prepareWorld(MinecraftServer server) {
        ServerLevel level = server.overworld();
        for( BlockPos pos : BlockPos.betweenClosed(-16, FLOOR_Y - 1, -16, 16, FLOOR_Y - 1, 16) ) {
            level.setBlockAndUpdate(pos, Blocks.SMOOTH_STONE.defaultBlockState());
        }
        getPlayer(server).setGameMode(GameType.CREATIVE);
        view(server, 0.0D, 3.0D, -3.0D, 45.0F);
    }

    private static ServerPlayer getPlayer(MinecraftServer server) {
        return server.getPlayerList().getPlayers().getFirst();
    }

    /** Moves the camera, which looks towards +Z. */
    private static void view(MinecraftServer server, double x, double y, double z, float pitch) {
        ServerPlayer player = getPlayer(server);
        player.getAbilities().flying = true;
        player.onUpdateAbilities();
        player.teleportTo(server.overworld(), x, FLOOR_Y + y - player.getEyeHeight(), z, Set.of(), 0.0F, pitch, true);
    }

    private static void clear(MinecraftServer server) {
        server.overworld().getEntities(EntityTypeTest.forClass(Entity.class), entity -> !(entity instanceof Player)).forEach(Entity::discard);
    }

    private static <T extends IDollType> List<Mob> spawnRow(MinecraftServer server, ItemDoll<?, T> doll, List<T> types, int columns, double startZ) {
        List<Mob> mobs = new ArrayList<>();
        for( int i = 0; i < types.size(); i++ ) {
            double x = (columns - 1) * 0.3D - i % columns * 0.6D;
            double z = startZ + i / columns * 0.8D;
            Mob mob = doll.spawnEntities(server.overworld(), types.get(i), 1, x, FLOOR_Y, z, doll.getTypeStack(types.get(i))).getFirst();
            freeze(mob, x, z);
            mobs.add(mob);
        }

        return mobs;
    }

    private static void freeze(Mob mob, double x, double z) {
        mob.setNoAi(true);
        mob.snapTo(x, FLOOR_Y, z, 180.0F, 0.0F);
        mob.setYHeadRot(180.0F);
        mob.setYBodyRot(180.0F);
    }

    private static void testDolls(ClientGameTestContext context, TestServerContext server) {
        server.runOnServer(s -> {
            clear(s);
            spawnRow(s, ItemRegistry.DOLL_SOLDIER, Arrays.stream(ItemRegistry.DOLL_SOLDIER.getTypes()).filter(IDollType::isVisible).toList(), 10, 0.0D);
            view(s, 0.0D, 2.0D, -2.2D, 32.0F);
        });
        context.waitTicks(20);
        context.takeScreenshot("soldiers");

        server.runOnServer(s -> {
            clear(s);
            spawnRow(s, ItemRegistry.DOLL_HORSE, visible(ItemRegistry.DOLL_HORSE), 10, 0.0D);
            spawnRow(s, ItemRegistry.DOLL_PEGASUS, visible(ItemRegistry.DOLL_PEGASUS), 10, 1.0D);
            spawnRow(s, ItemRegistry.DOLL_TURTLE, visible(ItemRegistry.DOLL_TURTLE), 10, 2.0D);
        });
        context.waitTicks(20);
        context.takeScreenshot("mounts1");

        server.runOnServer(s -> {
            clear(s);
            spawnRow(s, ItemRegistry.DOLL_BUNNY, visible(ItemRegistry.DOLL_BUNNY), 9, 0.0D);
            spawnRow(s, ItemRegistry.DOLL_GECKO, visible(ItemRegistry.DOLL_GECKO), 9, 1.2D);
        });
        context.waitTicks(20);
        context.takeScreenshot("mounts2");
    }

    private static <T extends IDollType> List<T> visible(ItemDoll<?, T> doll) {
        return Arrays.stream(doll.getTypes()).filter(IDollType::isVisible).toList();
    }

    private static void testUpgrades(ClientGameTestContext context, TestServerContext server) {
        int amount = UpgradeRegistry.INSTANCE.getUpgrades().size();
        for( int page = 0; page * 12 < amount; page++ ) {
            int start = page * 12;
            server.runOnServer(s -> {
                clear(s);
                List<ISoldierUpgrade> upgrades = UpgradeRegistry.INSTANCE.getUpgrades().subList(start, Math.min(start + 12, amount));
                List<Mob> soldiers = spawnRow(s, ItemRegistry.DOLL_SOLDIER, Collections.nCopies(upgrades.size(), TeamRegistry.INSTANCE.getTeam(Teams.SOLDIER_CLAY)), 4, 0.0D);
                for( int i = 0; i < upgrades.size(); i++ ) {
                    ItemStack stack = new ItemStack(upgrades.get(i).getItems()[0]);
                    ((EntityClaySoldier) soldiers.get(i)).addUpgrade(upgrades.get(i), stack);
                    soldiers.get(i).setCustomName(Component.literal(upgrades.get(i).getShortName()));
                }
                view(s, 0.0D, 0.9D, -0.75D, 25.0F);
            });
            context.waitTicks(20);
            context.takeScreenshot("upgrades" + page);
        }
    }

    private static void testBattle(ClientGameTestContext context, TestServerContext server) {
        server.runOnServer(s -> {
            clear(s);
            for( int i = 0; i < 12; i++ ) {
                spawnRow(s, ItemRegistry.DOLL_SOLDIER, List.of(TeamRegistry.INSTANCE.getTeam(i % 2 == 0 ? Teams.SOLDIER_RED : Teams.SOLDIER_BLUE)), 1, 0.5D).forEach(mob -> {
                    mob.setNoAi(false);
                    mob.snapTo(s.overworld().getRandom().nextDouble() * 3.0D - 1.5D, FLOOR_Y, s.overworld().getRandom().nextDouble() * 3.0D);
                });
            }
            List.of(Items.STICK, Items.LEATHER, Items.EMERALD, Items.GRAVEL, Items.GOLD_NUGGET, Items.EGG, Items.BOWL, Items.MAGMA_CREAM).forEach(item -> {
                ItemEntity entity = new ItemEntity(s.overworld(), s.overworld().getRandom().nextDouble() * 3.0D - 1.5D, FLOOR_Y, s.overworld().getRandom().nextDouble() * 3.0D,
                                                   new ItemStack(item, 2));
                s.overworld().addFreshEntity(entity);
            });
            ItemRegistry.DOLL_HORSE.spawnEntities(s.overworld(), EnumClayHorseType.GRASS, 2, 0.0D, FLOOR_Y, 1.0D, EnumClayHorseType.GRASS.getTypeStack());
        });
        for( int i = 0; i < 4; i++ ) {
            context.waitTicks(30);
            context.takeScreenshot("battle" + i);
        }
    }

    private static void testItems(ClientGameTestContext context, TestServerContext server) {
        server.runOnServer(s -> {
            clear(s);
            getPlayer(s).setItemInHand(InteractionHand.MAIN_HAND, ItemDisruptor.setType(new ItemStack(ItemRegistry.DISRUPTOR), ItemDisruptor.DisruptorType.CLAY));
        });
        context.waitTicks(10);
        context.getInput().holdShift();
        context.waitTicks(2);
        context.getInput().scroll(1.0D);
        context.waitTicks(5);
        context.takeScreenshot("disruptor");
        context.getInput().releaseShift();
        ItemDisruptor.DisruptorType type = server.computeOnServer(s -> ItemDisruptor.getType(getPlayer(s).getMainHandItem()));
        if( type != ItemDisruptor.DisruptorType.CLAY ) {
            throw new AssertionError("Lost the disruptor type");
        }

        for( CreativeModeTab tab : List.of(CsmCreativeTabs.DOLLS, CsmCreativeTabs.MISC) ) {
            context.runOnClient(minecraft -> {
                CreativeModeInventoryScreen screen = new CreativeModeInventoryScreen(minecraft.player, minecraft.level.enabledFeatures(), false);
                minecraft.gui.setScreen(screen);
                screen.setSelectedTab(tab);
            });
            context.waitTicks(5);
            context.takeScreenshot("creative_" + tab.getDisplayName().getString().replace(' ', '_'));
            if( tab == CsmCreativeTabs.DOLLS ) {
                context.getInput().scroll(-10.0D);
                context.waitTicks(2);
                context.takeScreenshot("creative_scrolled");
            }
        }
        context.setScreen(() -> null);

        // place a doll with a right click
        server.runOnServer(s -> {
            view(s, 0.0D, 1.6D, 0.0D, 60.0F);
            getPlayer(s).setItemInHand(InteractionHand.MAIN_HAND, TeamRegistry.INSTANCE.getNewTeamStack(1, Teams.SOLDIER_RED));
        });
        context.waitTicks(5);
        context.getInput().pressKey(options -> options.keyUse);
        context.waitTicks(10);
        if( server.computeOnServer(s -> s.overworld().getEntities(EntityRegistry.CLAY_SOLDIER, entity -> true).size()) != 1 ) {
            throw new AssertionError("The soldier wasn't placed");
        }
        context.takeScreenshot("placed_soldier");
    }

    private static void testLexicon(ClientGameTestContext context, TestServerContext server) {
        server.runOnServer(s -> getPlayer(s).setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ItemRegistry.LEXICON)));
        context.waitTicks(5);
        context.getInput().pressKey(options -> options.keyUse);
        context.waitForScreen(GuiLexicon.class);
        context.takeScreenshot("lexicon_home");
        for( String target : List.of("soldiers", "soldiers:baseSoldier", "soldiers:dyeSoldier", "soldiers:brickDoll", "upgrades", "upgrades:cat_main_hand", "upgrades:arrow",
                                     "mounts:horse", "misc:disruptor", "info:info") )
        {
            context.runOnClient(minecraft -> ((GuiLexicon) minecraft.gui.screen()).openEntry(target));
            context.waitTick();
            context.takeScreenshot("lexicon_" + target.replace(':', '_'));
            context.getInput().scroll(-100.0D);
            context.waitTick();
            context.takeScreenshot("lexicon_" + target.replace(':', '_') + "_end");
        }

        context.runOnClient(minecraft -> ((GuiLexicon) minecraft.gui.screen()).openSearch(""));
        context.waitTick();
        context.getInput().typeChars("feather");
        context.waitTicks(2);
        context.takeScreenshot("lexicon_search");
        context.setScreen(() -> null);
    }
}
