/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.util;

import de.sanandrew.mods.claysoldiers.network.PacketManager;
import de.sanandrew.mods.claysoldiers.network.packet.PacketParticle;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Handles everything that is done differently on a client. The client replaces this instance with its own implementation. */
public class CommonProxy
{
    private static final double PARTICLE_RANGE = 64.0D;

    public final void spawnParticle(EnumParticle particle, Level level, double x, double y, double z) {
        this.spawnParticle(particle, level, x, y, z, ItemStack.EMPTY);
    }

    /** Spawns particles on this client or, when called on the server, on every client near the position. */
    public final void spawnParticle(EnumParticle particle, Level level, double x, double y, double z, ItemStack stack) {
        if( level instanceof ServerLevel serverLevel ) {
            PacketManager.sendToAllAround(new PacketParticle(particle, x, y, z, stack), serverLevel, x, y, z, PARTICLE_RANGE);
        } else {
            this.spawnClientParticle(particle, level, x, y, z, stack);
        }
    }

    protected void spawnClientParticle(EnumParticle particle, Level level, double x, double y, double z, ItemStack stack) { }

    public void openLexicon() { }
}
