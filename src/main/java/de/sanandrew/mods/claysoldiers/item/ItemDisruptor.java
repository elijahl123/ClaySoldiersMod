/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.item;

import de.sanandrew.mods.claysoldiers.api.entity.IDisruptable;
import de.sanandrew.mods.claysoldiers.config.ConfigCategory;
import de.sanandrew.mods.claysoldiers.config.ConfigValue;
import de.sanandrew.mods.claysoldiers.config.CsmConfig;
import de.sanandrew.mods.claysoldiers.registry.CsmDataComponents;
import de.sanandrew.mods.claysoldiers.util.ClaySoldiersMod;
import de.sanandrew.mods.claysoldiers.util.EnumParticle;
import de.sanandrew.mods.claysoldiers.util.ItemStackUtils;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.Locale;
import java.util.function.Consumer;

public class ItemDisruptor
        extends Item
{
    private static final long COOLDOWN_MS = 2_000L;
    private static final double RANGE_ENTITIES = 32.0D;
    private static final double RANGE_CLAY = 4.0D;

    public ItemDisruptor(Item.Properties properties) {
        super(properties);
    }

    /** Adds all obtainable types of this item to the creative tab. */
    public void addCreativeItems(CreativeModeTab.Output output) {
        Arrays.stream(DisruptorType.VALUES).filter(type -> type != DisruptorType.UNKNOWN).map(type -> setType(new ItemStack(this), type)).forEach(output::accept);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(this.getDescriptionId() + '.' + getType(stack).name);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);

        tooltip.accept(Component.translatable(this.getDescriptionId() + ".tooltip", Component.translatable(this.getDescriptionId() + ".state." + getState(stack).getSerializedName()))
                                .withStyle(ChatFormatting.GRAY));
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, owner, slot);
        updateDurability(stack);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return disruptAction(level, player.getItemInHand(hand), player.position(), player, hand) ? InteractionResult.SUCCESS : super.use(level, player, hand);
    }

    /**
     * Kills the dolls and breaks the clay blocks around the position, depending on the state of the disruptor.
     * @param player The player using the disruptor or <tt>null</tt>, if it's used by something else, like a dispenser
     * @return <tt>true</tt>, if the disruptor was used; <tt>false</tt>, if it's still cooling down
     */
    public static boolean disruptAction(Level level, ItemStack stack, Vec3 pos, @Nullable Player player, @Nullable InteractionHand hand) {
        long currTimeMillis = System.currentTimeMillis();

        if( stack.getOrDefault(CsmDataComponents.DISRUPTOR_LAST_USED, 0L) + COOLDOWN_MS >= currTimeMillis ) {
            return false;
        }

        if( level instanceof ServerLevel serverLevel ) {
            final IDisruptable.DisruptState state = getState(stack);

            updateDurability(stack);
            stack.set(CsmDataComponents.DISRUPTOR_LAST_USED, currTimeMillis);

            if( state != IDisruptable.DisruptState.CLAY && canBreak(player, state) ) {
                for( PathfinderMob entity : level.getEntitiesOfClass(PathfinderMob.class, new AABB(pos, pos).inflate(RANGE_ENTITIES), e -> e instanceof IDisruptable) ) {
                    IDisruptable disruptable = (IDisruptable) entity;
                    if( state == IDisruptable.DisruptState.ALL || state == IDisruptable.DisruptState.ALL_DOLLS || disruptable.getDisruptableState() == state ) {
                        disruptable.disrupt();
                    }
                }

                damageStack(serverLevel, stack, pos, player, hand);
            }

            if( (state == IDisruptable.DisruptState.CLAY || state == IDisruptable.DisruptState.ALL) && canBreak(player, IDisruptable.DisruptState.CLAY) ) {
                breakClay(serverLevel, stack, pos, player, hand);
            }
        }

        return true;
    }

    private static void breakClay(ServerLevel level, ItemStack stack, Vec3 pos, @Nullable Player player, @Nullable InteractionHand hand) {
        for( BlockPos blockPos : BlockPos.betweenClosed(Mth.floor(pos.x - RANGE_CLAY), Mth.floor(pos.y - RANGE_CLAY), Mth.floor(pos.z - RANGE_CLAY),
                                                        Mth.ceil(pos.x + RANGE_CLAY), Mth.ceil(pos.y + RANGE_CLAY), Mth.ceil(pos.z + RANGE_CLAY)) )
        {
            if( stack.isEmpty() ) {
                break;
            }

            if( level.isLoaded(blockPos) && (player == null || level.mayInteract(player, blockPos)) ) {
                BlockState blockState = level.getBlockState(blockPos);
                if( blockState.is(Blocks.CLAY) ) {
                    level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_DESTROY_BLOCK, blockPos, Block.getId(blockState));
                    if( level.removeBlock(blockPos, false) ) {
                        Block.dropResources(blockState, level, blockPos, null, player, stack);
                    }

                    damageStack(level, stack, pos, player, hand);
                }
            }
        }
    }

    private static boolean isPlayer(@Nullable Player player) {
        return player != null && !(player instanceof FakePlayer);
    }

    private static boolean canBreak(@Nullable Player player, IDisruptable.DisruptState state) {
        if( state != IDisruptable.DisruptState.CLAY ) {
            return CsmConfig.BlocksAndItems.Disruptor.enableAutomatedDollDisrupt || isPlayer(player);
        } else {
            return CsmConfig.BlocksAndItems.Disruptor.enableClayBlockDisruptMode
                   && (CsmConfig.BlocksAndItems.Disruptor.enableAutomatedClayBlockDisrupt || isPlayer(player));
        }
    }

    private static void damageStack(ServerLevel level, ItemStack stack, Vec3 pos, @Nullable Player player, @Nullable InteractionHand hand) {
        if( !stack.isDamageableItem() ) {
            return;
        }

        if( player != null && hand != null ) {
            stack.hurtAndBreak(1, player, hand);
        } else {
            ItemStack particleStack = stack.copy();
            stack.hurtAndBreak(1, level, null, brokenItem -> {
                level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 0.8F, 0.8F + level.getRandom().nextFloat() * 0.4F);
                ClaySoldiersMod.proxy.spawnParticle(EnumParticle.ITEM_BREAK, level, pos.x, pos.y, pos.z, particleStack);
            });
        }
    }

    /** Applies the configured durability to the stack. A durability of 0 means the disruptor is unbreakable. */
    private static void updateDurability(ItemStack stack) {
        int durability = getType(stack).durability;
        if( durability <= 0 ) {
            stack.remove(DataComponents.MAX_DAMAGE);
            stack.remove(DataComponents.DAMAGE);
        } else if( stack.getMaxDamage() != durability ) {
            stack.set(DataComponents.MAX_DAMAGE, durability);
            stack.set(DataComponents.DAMAGE, Math.min(stack.getDamageValue(), durability));
        }
    }

    public static DisruptorType getType(ItemStack stack) {
        return ItemStackUtils.isItem(stack, ItemRegistry.DISRUPTOR) ? stack.getOrDefault(CsmDataComponents.DISRUPTOR_TYPE, DisruptorType.UNKNOWN) : DisruptorType.UNKNOWN;
    }

    public static ItemStack setType(ItemStack stack, DisruptorType type) {
        if( ItemStackUtils.isItem(stack, ItemRegistry.DISRUPTOR) ) {
            stack.set(CsmDataComponents.DISRUPTOR_TYPE, type);
            updateDurability(stack);
        }

        return stack;
    }

    public static IDisruptable.DisruptState getState(ItemStack stack) {
        return ItemStackUtils.isItem(stack, ItemRegistry.DISRUPTOR) ? stack.getOrDefault(CsmDataComponents.DISRUPTOR_STATE, IDisruptable.DisruptState.ALL_DOLLS)
                                                                    : IDisruptable.DisruptState.ALL_DOLLS;
    }

    @SuppressWarnings("UnusedReturnValue")
    public static ItemStack setState(ItemStack stack, IDisruptable.DisruptState state) {
        if( ItemStackUtils.isItem(stack, ItemRegistry.DISRUPTOR) ) {
            stack.set(CsmDataComponents.DISRUPTOR_STATE, state);
        }

        return stack;
    }

    @ConfigCategory(name = "types", comment = "Disruptor types")
    public enum DisruptorType
            implements StringRepresentable
    {
        CLAY("clay", 32),
        HARDENED("hardened", 128),
        OBSIDIAN("unbreaking", 0),
        UNKNOWN("null", 1);

        @ConfigValue(comment = "Durability of this type of disruptor. 0 durability = unbreakable", min = 0)
        public int durability;
        public final String name;

        public static final DisruptorType[] VALUES = DisruptorType.values();

        DisruptorType(String name, int durability) {
            this.name = name;
            this.durability = durability;
        }

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }
}
