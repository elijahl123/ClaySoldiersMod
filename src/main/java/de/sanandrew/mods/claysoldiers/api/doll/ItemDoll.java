/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.api.doll;

import de.sanandrew.mods.claysoldiers.api.entity.soldier.ISoldier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public abstract class ItemDoll<E extends Mob, T extends IDollType>
        extends Item
{
    public static final Random RNG = new Random();

    public ItemDoll(Item.Properties properties) {
        super(properties);
    }

    /** Adds all visible types of this doll to the creative tab. */
    public void addCreativeItems(CreativeModeTab.Output output) {
        Arrays.stream(this.getTypes()).filter(IDollType::isVisible).map(this::getTypeStack).forEach(output::accept);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(this.getDescriptionId() + '.' + this.getType(stack).getName().toLowerCase(Locale.ROOT));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        Direction facing = context.getClickedFace();
        BlockPos pos = context.getClickedPos();

        if( player != null && !player.mayUseItemAt(pos.relative(facing), facing, stack) ) {
            return InteractionResult.FAIL;
        } else if( level.isClientSide() ) {
            return InteractionResult.SUCCESS;
        } else {
            BlockState state = level.getBlockState(pos);
            double yShift = facing == Direction.UP && state.getBlock() instanceof FenceBlock ? 0.5D : 0.0D;

            pos = pos.relative(facing);

            List<E> spawns = this.spawnEntities(level, this.getType(stack), player != null && player.isShiftKeyDown() ? 1 : stack.getCount(),
                                                pos.getX() + 0.5D, pos.getY() + yShift, pos.getZ() + 0.4D + RNG.nextFloat() * 0.2D, stack);
            stack.consume(spawns.size(), player);

            return InteractionResult.SUCCESS_SERVER;
        }
    }

    /**
     * Spawns the entities represented by this doll
     * @return a list of all the entities that were successfully spawned
     */
    public List<E> spawnEntities(Level level, T type, final int count, double x, double y, double z, ItemStack dollStack) {
        if( type.isValid() && level instanceof ServerLevel serverLevel ) {
            List<E> livings = new ArrayList<>();

            for( int i = 0; i < count; i++ ) {
                double xs = x - 0.1D + RNG.nextFloat() * 0.02D;
                double zs = z - 0.1D + RNG.nextFloat() * 0.02D;
                ItemStack newDollStack = dollStack.copyWithCount(1);

                E aleks = this.createEntity(level, type, newDollStack);
                aleks.snapTo(xs, y, zs, Mth.wrapDegrees(level.getRandom().nextFloat() * 360.0F), 0.0F);
                aleks.yHeadRot = aleks.getYRot();
                aleks.yBodyRot = aleks.getYRot();
                aleks.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(aleks.blockPosition()), EntitySpawnReason.SPAWN_ITEM_USE, null);
                Component customName = dollStack.getCustomName();
                if( customName != null ) {
                    aleks.setCustomName(customName);
                }

                if( level.addFreshEntity(aleks) ) {
                    float pitch = (RNG.nextFloat() - RNG.nextFloat()) * 0.2F + 1.0F;
                    level.playSound(null, xs, y, zs, this.getPlacementSound(), SoundSource.NEUTRAL, 1.0F, pitch);
                    livings.add(aleks);
                }
            }

            return livings;
        } else {
            return Collections.emptyList();
        }
    }

    public abstract T[] getTypes();

    public abstract ItemStack getTypeStack(T type);

    public abstract T getType(ItemStack stack);

    public abstract E createEntity(Level level, T type, ItemStack newDollStack);

    public abstract SoundEvent getPlacementSound();

    public boolean canBeResurrected(ItemStack stack, ISoldier<?> soldier) {
        return true;
    }
}
