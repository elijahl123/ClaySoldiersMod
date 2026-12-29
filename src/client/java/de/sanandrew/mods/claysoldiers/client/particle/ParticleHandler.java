/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.particle;

import de.sanandrew.mods.claysoldiers.client.model.item.DollColorTint;
import de.sanandrew.mods.claysoldiers.client.renderer.world.RenderEmeraldLightning;
import de.sanandrew.mods.claysoldiers.util.EnumParticle;
import de.sanandrew.mods.claysoldiers.util.MiscUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.List;

public final class ParticleHandler
{
    private static final int DEFAULT_LIGHTNING_COLOR = 0xFF33FF33;

    private ParticleHandler() { }

    public static void spawn(EnumParticle particle, ClientLevel level, double x, double y, double z, ItemStack stack) {
        switch( particle ) {
            case ITEM_BREAK -> spawnItemBreak(x, y, z, stack);
            case CRITICAL -> spawnMoving(ParticleTypes.CRIT, 20, x, y, z);
            case HEARTS -> spawnMoving(ParticleTypes.HEART, 5, x, y, z);
            case SHOCKWAVE -> spawnShockwave(x, y, z);
            case FIREWORK -> {
                FireworkExplosion explosion = stack.get(DataComponents.FIREWORK_EXPLOSION);
                if( explosion != null ) {
                    level.createFireworks(x, y, z, 0.0D, 0.0D, 0.0D, List.of(explosion), true);
                }
            }
            case LIGHTNING -> {
                int color = stack.isEmpty() ? DEFAULT_LIGHTNING_COLOR : CommonColors.TEXTURE_TINT_COLORS.pick(MiscUtils.getColor(stack, Items.CONCRETE_POWDER));
                RenderEmeraldLightning.INSTANCE.add(level, new Vec3(x, y, z), color);
            }
        }
    }

    @Nullable
    private static Particle create(ParticleOptions options, double x, double y, double z, double speedX, double speedY, double speedZ) {
        return Minecraft.getInstance().particleEngine.createParticle(options, x, y, z, speedX, speedY, speedZ);
    }

    private static void spawnMoving(ParticleOptions options, int count, double x, double y, double z) {
        for( int i = 0; i < count; i++ ) {
            create(options, x, y, z, MiscUtils.RNG.randomFloat() * 0.5D, 0.0D, MiscUtils.RNG.randomFloat() * 0.5D);
        }
    }

    private static void spawnShockwave(double x, double y, double z) {
        ParticleOptions options = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.QUARTZ_BLOCK.defaultBlockState());
        for( int i = 0; i < 75; i++ ) {
            double speedX = MiscUtils.RNG.randomGaussian() * 0.15D;
            double speedY = MiscUtils.RNG.randomGaussian() * 0.15D;
            double speedZ = MiscUtils.RNG.randomGaussian() * 0.15D;
            Particle particle = create(options, x, y, z, speedX, speedY, speedZ);
            if( particle != null ) {
                particle.setParticleSpeed(speedX, speedY, speedZ);
            }
        }
    }

    private static void spawnItemBreak(double x, double y, double z, ItemStack stack) {
        if( stack.isEmpty() ) {
            return;
        }

        ParticleOptions options = new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(stack));
        int color = DollColorTint.getColor(stack, 0);
        for( int i = 0; i < 20; i++ ) {
            Vec3 direction = new Vec3(MiscUtils.RNG.randomGaussian(), MiscUtils.RNG.randomGaussian(), MiscUtils.RNG.randomGaussian()).normalize();
            Vec3 speed = direction.scale((MiscUtils.RNG.randomFloat() + MiscUtils.RNG.randomFloat() + 1.0D) * 0.06D);

            Particle particle = create(options, x, y, z, speed.x, speed.y + 0.1D, speed.z);
            if( particle instanceof SingleQuadParticle quadParticle ) {
                quadParticle.setColor(ARGB.redFloat(color), ARGB.greenFloat(color), ARGB.blueFloat(color));
            }
        }
    }
}
