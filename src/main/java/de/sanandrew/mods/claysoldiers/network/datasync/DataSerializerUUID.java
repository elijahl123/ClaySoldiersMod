/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.network.datasync;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityDataRegistry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.syncher.EntityDataSerializer;

import java.util.UUID;

public final class DataSerializerUUID
{
    public static final EntityDataSerializer<UUID> INSTANCE = EntityDataSerializer.forValueType(UUIDUtil.STREAM_CODEC);

    private DataSerializerUUID() { }

    public static void initialize() {
        FabricEntityDataRegistry.register(CsmConstants.id("uuid"), INSTANCE);
    }
}
