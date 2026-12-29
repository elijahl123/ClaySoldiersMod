/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.gui.lexicon;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.config.CsmConfig;

import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

import java.net.URI;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Converts texts with links like <tt>{link:Shown Text|groupId:entryId}</tt> into components and styles which can be clicked. */
final class LexiconText
{
    static final Identifier CLICK_ENTRY = CsmConstants.id("lexicon_entry");

    private static final int COLOR_LINK = 0x0080FF;
    private static final int COLOR_LINK_VISITED = 0x808080;
    private static final Pattern LINK = Pattern.compile("\\{link:([^|}]*)\\|([^}]*)}");
    private static final Pattern FORMATTING = Pattern.compile("§.");
    private static final FontDescription UNIFORM_FONT = new FontDescription.Resource(Identifier.withDefaultNamespace("uniform"));

    private LexiconText() { }

    static Style getBaseStyle() {
        return CsmConfig.Lexicon.lexiconForceUnicode ? Style.EMPTY.withFont(UNIFORM_FONT) : Style.EMPTY;
    }

    static Component withBaseStyle(Component text) {
        return Component.empty().setStyle(getBaseStyle()).append(text);
    }

    static Component parse(Component text, Predicate<String> isVisited) {
        MutableComponent result = Component.empty().setStyle(getBaseStyle());
        String raw = text.getString();
        Matcher matcher = LINK.matcher(raw);
        int end = 0;
        while( matcher.find() ) {
            result.append(raw.substring(end, matcher.start()));
            result.append(Component.literal(matcher.group(1)).withStyle(getLinkStyle(matcher.group(2), isVisited)));
            end = matcher.end();
        }

        return result.append(raw.substring(end));
    }

    private static Style getLinkStyle(String target, Predicate<String> isVisited) {
        Style style = Style.EMPTY.withUnderlined(true);
        if( target.startsWith("https://") ) {
            return style.withColor(COLOR_LINK).withClickEvent(new ClickEvent.OpenUrl(URI.create(target)));
        }

        return style.withColor(isVisited.test(target) ? COLOR_LINK_VISITED : COLOR_LINK)
                    .withClickEvent(new ClickEvent.Custom(CLICK_ENTRY, Optional.of(StringTag.valueOf(target))));
    }

    /** @return the text without any links and formatting codes, used for the search. */
    static String getPlainText(Component text) {
        return FORMATTING.matcher(LINK.matcher(text.getString()).replaceAll("$1")).replaceAll("");
    }
}
