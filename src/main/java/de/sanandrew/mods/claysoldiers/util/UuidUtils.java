/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.util;

import org.jspecify.annotations.Nullable;

import java.util.UUID;

public final class UuidUtils
{
    public static final UUID EMPTY_UUID = new UUID(0L, 0L);

    private UuidUtils() { }

    public static boolean isStringUuid(@Nullable String s) {
        return parse(s) != null;
    }

    @Nullable
    public static UUID parse(@Nullable String s) {
        if( s == null || s.isEmpty() ) {
            return null;
        }

        try {
            return UUID.fromString(s);
        } catch( IllegalArgumentException ex ) {
            return null;
        }
    }

    public static boolean areUuidsEqual(@Nullable UUID first, @Nullable UUID second) {
        return first != null && first.equals(second);
    }
}
