/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.test;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.doll.IDollType;
import de.sanandrew.mods.claysoldiers.api.doll.ItemDoll;
import de.sanandrew.mods.claysoldiers.api.entity.IDisruptable;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.effect.ISoldierEffect;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.EnumUpgradeType;
import de.sanandrew.mods.claysoldiers.api.entity.soldier.upgrade.ISoldierUpgrade;
import de.sanandrew.mods.claysoldiers.entity.EntityRegistry;
import de.sanandrew.mods.claysoldiers.entity.mount.EntityClayHorse;
import de.sanandrew.mods.claysoldiers.entity.mount.EntityTurtle;
import de.sanandrew.mods.claysoldiers.entity.soldier.EntityClaySoldier;
import de.sanandrew.mods.claysoldiers.item.ItemDisruptor;
import de.sanandrew.mods.claysoldiers.item.ItemRegistry;
import de.sanandrew.mods.claysoldiers.network.packet.PacketParticle;
import de.sanandrew.mods.claysoldiers.network.packet.PacketSwitchDisruptorState;
import de.sanandrew.mods.claysoldiers.network.packet.PacketSyncEffects;
import de.sanandrew.mods.claysoldiers.network.packet.PacketSyncRecipes;
import de.sanandrew.mods.claysoldiers.network.packet.PacketSyncUpgrades;
import de.sanandrew.mods.claysoldiers.registry.effect.EffectRegistry;
import de.sanandrew.mods.claysoldiers.registry.effect.Effects;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumClayHorseType;
import de.sanandrew.mods.claysoldiers.registry.mount.EnumTurtleType;
import de.sanandrew.mods.claysoldiers.registry.team.TeamRegistry;
import de.sanandrew.mods.claysoldiers.registry.team.Teams;
import de.sanandrew.mods.claysoldiers.registry.upgrade.UpgradeRegistry;
import de.sanandrew.mods.claysoldiers.registry.upgrade.Upgrades;
import de.sanandrew.mods.claysoldiers.util.CsmCreativeTabs;
import de.sanandrew.mods.claysoldiers.util.EnumParticle;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

public class CsmGameTests
{
    private static final int RECIPE_COUNT = 100;

    // region recipes
    @GameTest
    public void allRecipesAreLoaded(GameTestHelper helper) {
        List<Identifier> ids = helper.getLevel().getServer().getRecipeManager().getRecipes().stream().map(holder -> holder.id().identifier())
                                     .filter(id -> id.getNamespace().equals(CsmConstants.ID)).toList();
        helper.assertValueEqual(ids.size(), RECIPE_COUNT, "amount of recipes");
        helper.succeed();
    }

    @GameTest
    public void craftSoldiers(GameTestHelper helper) {
        assertCrafted(helper, List.of(new ItemStack(Items.CLAY), new ItemStack(Items.SOUL_SAND)), 1, soldiers(4, Teams.SOLDIER_CLAY));
        assertCrafted(helper, List.of(soldiers(1, Teams.SOLDIER_CLAY), new ItemStack(Items.DYE.pick(DyeColor.RED)), soldiers(1, Teams.SOLDIER_BLUE)), 3, soldiers(2, Teams.SOLDIER_RED));
        assertCrafted(helper, List.of(new ItemStack(Items.STAINED_GLASS.pick(DyeColor.LIME)), soldiers(1, Teams.SOLDIER_BLUE)), 2, soldiers(1, Teams.SOLDIER_GLASSLIME));
        assertCrafted(helper, List.of(new ItemStack(Items.WATER_BUCKET), soldiers(1, Teams.SOLDIER_BLUE)), 2, soldiers(1, Teams.SOLDIER_CLAY));
        assertCrafted(helper, List.of(new ItemStack(ItemRegistry.DOLL_BRICK_SOLDIER), new ItemStack(Items.GHAST_TEAR)), 2, soldiers(1, Teams.SOLDIER_CLAY));
        assertCrafted(helper, List.of(new ItemStack(ItemRegistry.DOLL_BRICK_SOLDIER), new ItemStack(Items.GHAST_TEAR), soldiers(1, Teams.SOLDIER_COAL)), 3,
                      soldiers(1, Teams.SOLDIER_COAL));

        ItemStack doll = soldiers(1, Teams.SOLDIER_CLAY);
        ItemStack none = ItemStack.EMPTY;
        assertCrafted(helper, List.of(none, doll, none, doll, new ItemStack(Items.COAL), doll, none, doll, none), 3, soldiers(4, Teams.SOLDIER_COAL));
        helper.succeed();
    }

    @GameTest
    public void craftMountsAndTools(GameTestHelper helper) {
        ItemStack none = ItemStack.EMPTY;
        ItemStack soulSand = new ItemStack(Items.SOUL_SAND);
        ItemStack dirt = new ItemStack(Items.DIRT);
        assertCrafted(helper, List.of(dirt, soulSand, dirt, dirt, none, dirt), 3, ItemRegistry.DOLL_HORSE.getTypeStack(EnumClayHorseType.DIRT).copyWithCount(2));
        helper.succeed();
    }

    private static void assertCrafted(GameTestHelper helper, List<ItemStack> ingredients, int width, ItemStack expected) {
        CraftingInput input = CraftingInput.of(width, ingredients.size() / width, ingredients);
        ItemStack result = helper.getLevel().getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel())
                                 .map(recipe -> recipe.value().assemble(input)).orElse(ItemStack.EMPTY);
        helper.assertTrue(ItemStack.matches(result, expected), "Expected " + expected + ' ' + expected.getComponentsPatch() + ", but got "
                                                                       + result + ' ' + result.getComponentsPatch());
    }
    // endregion

    // region dolls
    @GameTest
    public void dollPlacesSoldiers(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 0, 4);
        helper.setBlock(pos, Blocks.STONE);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack stack = soldiers(5, Teams.SOLDIER_RED);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);

        player.setShiftKeyDown(true);
        useOn(helper, player, pos);
        helper.assertValueEqual(stack.getCount(), 4, "remaining dolls after sneaking");
        helper.assertEntitiesPresent(EntityRegistry.CLAY_SOLDIER, 1);

        player.setShiftKeyDown(false);
        useOn(helper, player, pos);
        helper.assertTrue(stack.isEmpty(), "All dolls should be used up");
        helper.assertEntitiesPresent(EntityRegistry.CLAY_SOLDIER, 5);
        for( EntityClaySoldier soldier : helper.getEntities(EntityRegistry.CLAY_SOLDIER) ) {
            helper.assertValueEqual(soldier.getSoldierTeam().getId(), Teams.SOLDIER_RED, "team");
        }
        helper.succeed();
    }

    private static void useOn(GameTestHelper helper, Player player, BlockPos pos) {
        BlockPos absPos = helper.absolutePos(pos);
        player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(absPos), Direction.UP, absPos, false)));
    }

    @GameTest
    public void allTypesCanBeSpawned(GameTestHelper helper) {
        buildArena(helper);
        int amount = 0;
        amount += spawnAll(helper, ItemRegistry.DOLL_SOLDIER);
        amount += spawnAll(helper, ItemRegistry.DOLL_HORSE);
        amount += spawnAll(helper, ItemRegistry.DOLL_PEGASUS);
        amount += spawnAll(helper, ItemRegistry.DOLL_TURTLE);
        amount += spawnAll(helper, ItemRegistry.DOLL_BUNNY);
        amount += spawnAll(helper, ItemRegistry.DOLL_GECKO);
        helper.assertTrue(amount > 100, "Only spawned " + amount);

        // the type must survive saving and loading
        for( Mob mob : helper.getLevel().getEntitiesOfClass(Mob.class, helper.getBounds()) ) {
            TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
            helper.assertTrue(mob.save(output), "Can't save " + mob);
            CompoundTag tag = output.buildResult();
            Entity copy = EntityType.loadEntityRecursive(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), tag), helper.getLevel(), EntitySpawnReason.LOAD, entity -> entity);
            helper.assertTrue(copy != null, "Can't load " + tag);
            helper.assertTrue(ItemStack.isSameItemSameComponents(((Mob) copy).getPickResult(), mob.getPickResult()), "Type is lost for " + tag);
        }
        helper.succeed();
    }

    private static <T extends IDollType> int spawnAll(GameTestHelper helper, ItemDoll<?, T> doll) {
        int amount = 0;
        for( T type : doll.getTypes() ) {
            if( type.isVisible() ) {
                Vec3 pos = helper.absoluteVec(new Vec3(1.5D + amount % 5, 1.0D, 1.5D + amount / 5 % 5));
                ItemStack stack = doll.getTypeStack(type);
                helper.assertFalse(stack.isEmpty(), "No item for " + type.getName());
                helper.assertValueEqual(doll.spawnEntities(helper.getLevel(), type, 1, pos.x, pos.y, pos.z, stack).size(), 1, "spawned " + type.getName());
                amount++;
            }
        }

        return amount;
    }

    @GameTest(maxTicks = 40)
    public void dispenserPlacesSoldiers(GameTestHelper helper) {
        BlockPos pos = new BlockPos(3, 1, 3);
        helper.setBlock(pos, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
        helper.setBlock(pos.east().below(), Blocks.STONE);
        helper.getBlockEntity(pos, DispenserBlockEntity.class).setItem(0, soldiers(3, Teams.SOLDIER_GREEN));
        helper.pulseRedstone(pos.above(), 4);
        helper.succeedWhen(() -> helper.assertEntityPresent(EntityRegistry.CLAY_SOLDIER));
    }
    // endregion

    // region behavior
    @GameTest(maxTicks = 1200)
    public void enemiesFight(GameTestHelper helper) {
        buildArena(helper);
        spawnSoldiers(helper, Teams.SOLDIER_RED, 4, 2.0D);
        spawnSoldiers(helper, Teams.SOLDIER_BLUE, 4, 6.0D);
        helper.succeedWhen(() -> helper.assertValueEqual(helper.getEntities(EntityRegistry.CLAY_SOLDIER).stream().map(soldier -> soldier.getSoldierTeam().getId())
                                                                .distinct().count(), 1L, "remaining teams"));
    }

    @GameTest(maxTicks = 220)
    public void alliesDontFight(GameTestHelper helper) {
        buildArena(helper);
        spawnSoldiers(helper, Teams.SOLDIER_RED, 6, 4.0D);
        helper.runAfterDelay(200, () -> {
            List<EntityClaySoldier> soldiers = helper.getEntities(EntityRegistry.CLAY_SOLDIER);
            helper.assertValueEqual(soldiers.size(), 6, "remaining soldiers");
            soldiers.forEach(soldier -> helper.assertValueEqual(soldier.getHealth(), soldier.getMaxHealth(), "health"));
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 300)
    public void soldierPicksUpItems(GameTestHelper helper) {
        buildArena(helper);
        EntityClaySoldier soldier = spawnSoldiers(helper, Teams.SOLDIER_RED, 1, 2.0D).getFirst();
        helper.spawnItem(Items.STICK, new Vec3(5.5D, 1.0D, 5.5D));
        helper.spawnItem(Items.LEATHER, new Vec3(5.5D, 1.0D, 2.5D));
        helper.succeedWhen(() -> {
            helper.assertTrue(soldier.hasUpgrade(Upgrades.MH_STICK, EnumUpgradeType.MAIN_HAND), "Stick isn't picked up");
            helper.assertTrue(soldier.hasUpgrade(Upgrades.MC_LEATHER, EnumUpgradeType.MISC), "Leather isn't picked up");
        });
    }

    @GameTest(maxTicks = 300)
    public void soldierRidesHorse(GameTestHelper helper) {
        buildArena(helper);
        EntityClaySoldier soldier = spawnSoldiers(helper, Teams.SOLDIER_RED, 1, 2.0D).getFirst();
        Vec3 pos = helper.absoluteVec(new Vec3(5.5D, 1.0D, 5.5D));
        ItemRegistry.DOLL_HORSE.spawnEntities(helper.getLevel(), EnumClayHorseType.DIRT, 1, pos.x, pos.y, pos.z, EnumClayHorseType.DIRT.getTypeStack());
        helper.succeedWhen(() -> helper.assertTrue(soldier.getVehicle() instanceof EntityClayHorse, "Soldier isn't riding"));
    }

    @GameTest(maxTicks = 600)
    public void soldierTakesItemsFromChest(GameTestHelper helper) {
        buildArena(helper);
        EntityClaySoldier soldier = spawnSoldiers(helper, Teams.SOLDIER_RED, 1, 2.0D).getFirst();
        BlockPos pos = new BlockPos(5, 1, 5);
        helper.setBlock(pos, Blocks.CHEST);
        helper.getBlockEntity(pos, ChestBlockEntity.class).setItem(3, new ItemStack(Items.STICK, 2));
        ItemFrame frame = new ItemFrame(helper.getLevel(), helper.absolutePos(pos.west()), Direction.WEST);
        frame.setItem(new ItemStack(ItemRegistry.DOLL_BRICK_SOLDIER));
        helper.getLevel().addFreshEntity(frame);
        helper.succeedWhen(() -> helper.assertTrue(soldier.hasUpgrade(Upgrades.MH_STICK, EnumUpgradeType.MAIN_HAND), "Stick isn't taken from the chest"));
    }

    @GameTest(maxTicks = 400)
    public void throwablesAreThrown(GameTestHelper helper) {
        buildArena(helper);
        EntityClaySoldier thrower = spawnSoldiers(helper, Teams.SOLDIER_RED, 1, 2.0D).getFirst();
        EntityClaySoldier target = spawnSoldiers(helper, Teams.SOLDIER_BLUE, 1, 6.0D).getFirst();
        target.setNoAi(true);
        thrower.addUpgrade(UpgradeRegistry.INSTANCE.getUpgrade(Upgrades.OH_GRAVEL), new ItemStack(Items.GRAVEL));
        AtomicBoolean isThrown = new AtomicBoolean();
        helper.onEachTick(() -> {
            if( !helper.getEntities(EntityRegistry.PROJECTILE_GRAVEL).isEmpty() ) {
                isThrown.set(true);
            }
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(isThrown.get(), "Nothing was thrown");
            helper.assertTrue(target.getHealth() < target.getMaxHealth(), "Target isn't hurt");
        });
    }

    @GameTest
    public void soldierDropsDoll(GameTestHelper helper) {
        buildArena(helper);
        EntityClaySoldier soldier = spawnSoldiers(helper, Teams.SOLDIER_PINK, 1, 4.0D).getFirst();
        soldier.addUpgrade(UpgradeRegistry.INSTANCE.getUpgrade(Upgrades.MC_LEATHER), new ItemStack(Items.LEATHER));
        soldier.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(helper.makeMockPlayer(GameType.SURVIVAL)), 1000.0F);
        helper.runAfterDelay(2, () -> {
            helper.assertItemEntityPresent(ItemRegistry.DOLL_SOLDIER);
            helper.assertItemEntityPresent(Items.LEATHER);
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 60)
    public void burnedSoldierDropsBrickDoll(GameTestHelper helper) {
        buildArena(helper);
        EntityClaySoldier soldier = spawnSoldiers(helper, Teams.SOLDIER_PINK, 1, 4.0D).getFirst();
        soldier.hurtServer(helper.getLevel(), helper.getLevel().damageSources().inFire(), 1000.0F);
        helper.succeedWhen(() -> helper.assertItemEntityPresent(ItemRegistry.DOLL_BRICK_SOLDIER));
    }

    /** The disruptor has a large range and would affect other tests, thus it needs its own environment to run separately. */
    @GameTest(environment = "claysoldiers-gametest:disruptor")
    public void disruptorKillsDolls(GameTestHelper helper) {
        buildArena(helper);
        spawnSoldiers(helper, Teams.SOLDIER_RED, 3, 4.0D);
        EntityTurtle turtle = (EntityTurtle) ItemRegistry.DOLL_TURTLE.createEntity(helper.getLevel(), EnumTurtleType.COBBLE, EnumTurtleType.COBBLE.getTypeStack());
        turtle.snapTo(helper.absoluteVec(new Vec3(3.0D, 1.0D, 3.0D)));
        helper.getLevel().addFreshEntity(turtle);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.snapTo(helper.absoluteVec(new Vec3(4.0D, 1.0D, 4.0D)));
        ItemStack stack = ItemDisruptor.setType(new ItemStack(ItemRegistry.DISRUPTOR), ItemDisruptor.DisruptorType.CLAY);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        stack.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.runAfterDelay(5, () -> {
            helper.getEntities(EntityRegistry.CLAY_SOLDIER).forEach(soldier -> helper.assertFalse(soldier.isAlive(), "Soldier is alive"));
            helper.assertFalse(turtle.isAlive(), "Turtle is alive");
            helper.assertItemEntityPresent(ItemRegistry.DOLL_SOLDIER);
            helper.assertItemEntityPresent(ItemRegistry.DOLL_TURTLE);
            helper.assertValueEqual(stack.getDamageValue(), 1, "damage of the disruptor");
            helper.succeed();
        });
    }
    // endregion

    // region upgrades
    /** Each soldier gets one upgrade for each of its items and needs to keep it after being saved and loaded. */
    @GameTest
    public void upgradesAreSaved(GameTestHelper helper) {
        buildArena(helper);
        for( ISoldierUpgrade upgrade : UpgradeRegistry.INSTANCE.getUpgrades() ) {
            helper.assertTrue(upgrade.getItems().length > 0, "No items for " + upgrade.getShortName());
            for( Item item : upgrade.getItems() ) {
                EntityClaySoldier soldier = spawnSoldiers(helper, Teams.SOLDIER_RED, 1, 4.0D).getFirst();
                EnumUpgradeType type = upgrade.getType(soldier);
                helper.assertTrue(soldier.addUpgrade(upgrade, new ItemStack(item)) != null, "Can't add " + upgrade.getShortName());
                helper.assertTrue(soldier.hasUpgrade(upgrade, type), "Doesn't have " + upgrade.getShortName());

                TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
                helper.assertTrue(soldier.save(output), "Can't save the soldier");
                Entity copy = EntityType.loadEntityRecursive(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), output.buildResult()), helper.getLevel(), EntitySpawnReason.LOAD, entity -> entity);
                helper.assertTrue(copy instanceof EntityClaySoldier loaded && loaded.hasUpgrade(upgrade, type), "Upgrade is lost: " + upgrade.getShortName());
                helper.assertTrue(ItemStack.matches(((EntityClaySoldier) copy).getUpgradeInstance(upgrade, type).getSavedStack(), new ItemStack(item)),
                                  "Item is lost: " + item);
                soldier.discard();
            }
        }
        helper.succeed();
    }

    /** Lets soldiers with each upgrade fight, to check that none of them causes an error. */
    @GameTest(maxTicks = 700)
    public void upgradesWorkInBattle(GameTestHelper helper) {
        buildArena(helper);
        List<ISoldierUpgrade> upgrades = UpgradeRegistry.INSTANCE.getUpgrades();
        for( int i = 0; i < upgrades.size(); i++ ) {
            EntityClaySoldier soldier = spawnSoldiers(helper, i % 2 == 0 ? Teams.SOLDIER_RED : Teams.SOLDIER_BLUE, 1, i % 2 == 0 ? 2.0D : 6.0D).getFirst();
            giveUpgrade(soldier, upgrades.get(i));
            giveUpgrade(soldier, upgrades.get((i * 7 + 3) % upgrades.size()));
            giveUpgrade(soldier, upgrades.get((i * 11 + 5) % upgrades.size()));
        }
        helper.runAfterDelay(650, helper::succeed);
    }

    @GameTest(maxTicks = 400)
    public void ghastTearRevivesBrickDolls(GameTestHelper helper) {
        buildArena(helper);
        EntityClaySoldier soldier = spawnSoldiers(helper, Teams.SOLDIER_CYAN, 1, 2.0D).getFirst();
        giveUpgrade(soldier, Upgrades.MC_GHASTTEAR);
        helper.spawnItem(ItemRegistry.DOLL_BRICK_SOLDIER, new Vec3(5.5D, 1.0D, 5.5D));
        helper.succeedWhen(() -> {
            helper.assertEntitiesPresent(EntityRegistry.CLAY_SOLDIER, 2);
            helper.assertTrue(helper.getEntities(EntityRegistry.CLAY_SOLDIER).stream().allMatch(e -> e.getSoldierTeam() == soldier.getSoldierTeam()), "Wrong team");
        });
    }

    @GameTest(maxTicks = 400)
    public void clayRevivesDolls(GameTestHelper helper) {
        buildArena(helper);
        EntityClaySoldier soldier = spawnSoldiers(helper, Teams.SOLDIER_CYAN, 1, 2.0D).getFirst();
        giveUpgrade(soldier, Upgrades.MC_CLAY);
        Vec3 pos = helper.absoluteVec(new Vec3(5.5D, 1.0D, 5.5D));
        helper.getLevel().addFreshEntity(new ItemEntity(helper.getLevel(), pos.x, pos.y, pos.z, soldiers(1, Teams.SOLDIER_CYAN)));
        helper.succeedWhen(() -> helper.assertEntitiesPresent(EntityRegistry.CLAY_SOLDIER, 2));
    }

    @GameTest
    public void enderPearlConvertsEnemies(GameTestHelper helper) {
        buildArena(helper);
        EntityClaySoldier soldier = spawnSoldiers(helper, Teams.SOLDIER_RED, 1, 3.5D).getFirst();
        EntityClaySoldier target = spawnSoldiers(helper, Teams.SOLDIER_BLUE, 1, 4.0D).getFirst();
        giveUpgrade(soldier, Upgrades.MC_ENDERPEARL);
        target.setHealth(0.5F);
        soldier.doHurtTarget(helper.getLevel(), target);
        helper.assertTrue(target.isAlive(), "The target is dead");
        helper.assertTrue(target.hasUpgrade(Upgrades.MC_ENDERPEARL, EnumUpgradeType.MISC), "The target isn't converted");
        helper.assertItemEntityNotPresent(ItemRegistry.DOLL_SOLDIER);
        helper.succeed();
    }

    @GameTest(maxTicks = 100)
    public void magmaCreamKillsAttacker(GameTestHelper helper) {
        buildArena(helper);
        EntityClaySoldier attacker = spawnSoldiers(helper, Teams.SOLDIER_RED, 1, 3.5D).getFirst();
        EntityClaySoldier target = spawnSoldiers(helper, Teams.SOLDIER_BLUE, 1, 4.0D).getFirst();
        giveUpgrade(target, Upgrades.MC_MAGMACREAM);
        target.setHealth(0.5F);
        attacker.doHurtTarget(helper.getLevel(), target);
        helper.assertFalse(target.isAlive(), "The target isn't dead");
        helper.assertTrue(attacker.hasEffect(Effects.TIME_BOMB), "The attacker has no bomb");
        helper.succeedWhen(() -> helper.assertFalse(attacker.isAlive(), "The attacker isn't dead"));
    }

    @GameTest
    public void foodHeals(GameTestHelper helper) {
        buildArena(helper);
        EntityClaySoldier soldier = spawnSoldiers(helper, Teams.SOLDIER_RED, 1, 4.0D).getFirst();
        soldier.addUpgrade(UpgradeRegistry.INSTANCE.getUpgrade(Upgrades.MC_FOOD), new ItemStack(Items.COOKED_BEEF));
        soldier.setHealth(4.0F);
        soldier.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(spawnSoldiers(helper, Teams.SOLDIER_BLUE, 1, 5.0D).getFirst()), 1.0F);
        helper.assertValueEqual(soldier.getHealth(), 7.0F, "health");
        helper.succeed();
    }

    @GameTest(maxTicks = 200)
    public void featherPreventsFallDamage(GameTestHelper helper) {
        buildArena(helper);
        EntityClaySoldier faller = spawnSoldiers(helper, Teams.SOLDIER_RED, 1, 2.0D).getFirst();
        EntityClaySoldier glider = spawnSoldiers(helper, Teams.SOLDIER_RED, 1, 5.0D).getFirst();
        giveUpgrade(glider, Upgrades.MC_FEATHER);
        faller.snapTo(faller.position().add(0.0D, 6.0D, 0.0D));
        glider.snapTo(glider.position().add(0.0D, 6.0D, 0.0D));
        helper.succeedWhen(() -> {
            helper.assertTrue(faller.onGround() && glider.onGround(), "Still falling");
            helper.assertTrue(faller.getHealth() < faller.getMaxHealth(), "No fall damage without a feather");
            helper.assertValueEqual(glider.getHealth(), glider.getMaxHealth(), "health with a feather");
        });
    }

    @GameTest(maxTicks = 220)
    public void wheatAndEggPreventFights(GameTestHelper helper) {
        buildArena(helper);
        EntityClaySoldier passive = spawnSoldiers(helper, Teams.SOLDIER_RED, 1, 2.0D).getFirst();
        EntityClaySoldier hidden = spawnSoldiers(helper, Teams.SOLDIER_BLUE, 1, 6.0D).getFirst();
        giveUpgrade(passive, Upgrades.BH_WHEAT);
        giveUpgrade(hidden, Upgrades.MC_EGG);
        hidden.setNoAi(true);
        helper.runAfterDelay(200, () -> {
            helper.assertValueEqual(hidden.getHealth(), hidden.getMaxHealth(), "health");
            helper.assertTrue(passive.getTarget() == null, "The passive soldier has a target");
            helper.succeed();
        });
    }

    @GameTest
    public void cauldronWashesDolls(GameTestHelper helper) {
        BlockPos pos = new BlockPos(3, 1, 3);
        helper.setBlock(pos, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, soldiers(5, Teams.SOLDIER_RED));
        useOn(helper, player, pos);
        helper.assertTrue(ItemStack.matches(player.getMainHandItem(), soldiers(5, Teams.SOLDIER_CLAY)), "Dolls aren't washed");
        helper.assertBlockProperty(pos, LayeredCauldronBlock.LEVEL, 2);
        helper.succeed();
    }

    @GameTest(environment = "claysoldiers-gametest:disruptor")
    public void disruptorBreaksClay(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 1, 4);
        helper.setBlock(pos, Blocks.CLAY);
        helper.setBlock(pos.above(), Blocks.STONE);
        ItemStack stack = ItemDisruptor.setType(new ItemStack(ItemRegistry.DISRUPTOR), ItemDisruptor.DisruptorType.HARDENED);
        ItemDisruptor.setState(stack, IDisruptable.DisruptState.CLAY);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.snapTo(helper.absoluteVec(new Vec3(3.0D, 1.0D, 3.0D)));
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        stack.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertBlockPresent(Blocks.AIR, pos);
        helper.assertBlockPresent(Blocks.STONE, pos.above());
        helper.assertItemEntityPresent(Items.CLAY_BALL);
        helper.succeed();
    }

    private static void giveUpgrade(EntityClaySoldier soldier, UUID upgradeId) {
        giveUpgrade(soldier, UpgradeRegistry.INSTANCE.getUpgrade(upgradeId));
    }

    private static void giveUpgrade(EntityClaySoldier soldier, ISoldierUpgrade upgrade) {
        ItemStack stack = new ItemStack(upgrade.getItems()[0]);
        if( soldier.canPickupUpgrade(upgrade, stack) ) {
            soldier.addUpgrade(upgrade, stack);
        }
    }
    // endregion

    // region network
    /** Game tests don't send data through an actual connection, thus check that everything can be written and read again. */
    @GameTest
    public void networkDataCanBeRead(GameTestHelper helper) {
        buildArena(helper);
        for( EnumParticle particle : EnumParticle.VALUES ) {
            assertSurvivesNetwork(helper, PacketParticle.STREAM_CODEC, new PacketParticle(particle, 1.0D, 2.0D, 3.0D, ItemStack.EMPTY));
            assertSurvivesNetwork(helper, PacketParticle.STREAM_CODEC, new PacketParticle(particle, 1.0D, 2.0D, 3.0D, new ItemStack(Items.STICK)));
        }
        assertSurvivesNetwork(helper, PacketSwitchDisruptorState.STREAM_CODEC, new PacketSwitchDisruptorState(true));
        assertSurvivesNetwork(helper, PacketSyncRecipes.STREAM_CODEC, PacketSyncRecipes.create(helper.getLevel().getServer()));

        for( ISoldierUpgrade upgrade : UpgradeRegistry.INSTANCE.getUpgrades() ) {
            EntityClaySoldier soldier = spawnSoldiers(helper, Teams.SOLDIER_RED, 1, 4.0D).getFirst();
            soldier.addUpgrade(upgrade, new ItemStack(upgrade.getItems()[0]));
            assertSurvivesNetwork(helper, PacketSyncUpgrades.STREAM_CODEC, PacketSyncUpgrades.create(soldier, true, soldier.getUpgradeInstanceList()));
            soldier.discard();
        }
        EntityClaySoldier soldier = spawnSoldiers(helper, Teams.SOLDIER_RED, 1, 4.0D).getFirst();
        for( ISoldierEffect effect : EffectRegistry.INSTANCE.getEffects() ) {
            assertSurvivesNetwork(helper, PacketSyncEffects.STREAM_CODEC, PacketSyncEffects.create(soldier, true, List.of(soldier.addEffect(effect, 20))));
        }
        soldier.discard();

        CreativeModeTab.ItemDisplayParameters parameters = new CreativeModeTab.ItemDisplayParameters(helper.getLevel().enabledFeatures(), true, helper.getLevel().registryAccess());
        for( CreativeModeTab tab : List.of(CsmCreativeTabs.DOLLS, CsmCreativeTabs.MISC) ) {
            tab.buildContents(parameters);
            for( ItemStack stack : tab.getDisplayItems() ) {
                assertSurvivesNetwork(helper, ItemStack.STREAM_CODEC, stack);
            }
        }
        for( RecipeHolder<?> recipe : helper.getLevel().getServer().getRecipeManager().getRecipes() ) {
            if( recipe.id().identifier().getNamespace().equals(CsmConstants.ID) ) {
                assertSurvivesNetwork(helper, RecipeHolder.STREAM_CODEC, recipe);
            }
        }
        helper.succeed();
    }

    /** Encodes and decodes the value and expects to get the same bytes, if the decoded value is encoded again. */
    private static <T> void assertSurvivesNetwork(GameTestHelper helper, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, T value) {
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
        codec.encode(buf, value);
        ByteBuf expected = buf.copy();
        T decoded = codec.decode(buf);
        helper.assertValueEqual(buf.readableBytes(), 0, "remaining bytes of " + value);
        buf.clear();
        codec.encode(buf, decoded);
        helper.assertTrue(ByteBufUtil.equals(expected, buf), "Decoded value isn't the same as " + value);
    }
    // endregion

    private static ItemStack soldiers(int count, UUID team) {
        return TeamRegistry.INSTANCE.getNewTeamStack(count, team);
    }

    /** Places a floor with walls around it. */
    private static void buildArena(GameTestHelper helper) {
        for( int x = 0; x < 8; x++ ) {
            for( int z = 0; z < 8; z++ ) {
                helper.setBlock(x, 0, z, Blocks.STONE);
                if( x == 0 || z == 0 || x == 7 || z == 7 ) {
                    helper.setBlock(x, 1, z, Blocks.GLASS);
                    helper.setBlock(x, 2, z, Blocks.GLASS);
                }
            }
        }
    }

    private static List<EntityClaySoldier> spawnSoldiers(GameTestHelper helper, UUID team, int count, double x) {
        Vec3 pos = helper.absoluteVec(new Vec3(x, 1.0D, 4.0D));
        return ItemRegistry.DOLL_SOLDIER.spawnEntities(helper.getLevel(), TeamRegistry.INSTANCE.getTeam(team), count, pos.x, pos.y, pos.z, soldiers(1, team));
    }
}
