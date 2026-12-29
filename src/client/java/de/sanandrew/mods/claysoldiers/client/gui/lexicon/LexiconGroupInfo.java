/* ******************************************************************************************************************
   * Authors:   SanAndreasP
   * Copyright: SanAndreasP
   * License:   Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
   *                http://creativecommons.org/licenses/by-nc-sa/4.0/
   *******************************************************************************************************************/
package de.sanandrew.mods.claysoldiers.client.gui.lexicon;

import de.sanandrew.mods.claysoldiers.api.CsmConstants;
import de.sanandrew.mods.claysoldiers.api.client.lexicon.ILexiconRegistry;
import de.sanandrew.mods.claysoldiers.api.client.lexicon.LexiconElement;
import de.sanandrew.mods.claysoldiers.api.client.lexicon.LexiconEntry;
import de.sanandrew.mods.claysoldiers.api.client.lexicon.LexiconGroup;
import de.sanandrew.mods.claysoldiers.util.Resources;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class LexiconGroupInfo
{
    static final String ID = "info";

    private static final String URL_MEMBERS = "https://www.curseforge.com/members/";
    private static final String URL_GITHUB = "https://github.com/SanAndreasP/ClaySoldiersMod";
    private static final String URL_CURSE = "https://www.curseforge.com/minecraft/mc-mods/clay-soldiers-mod";

    private LexiconGroupInfo() { }

    public static void register(ILexiconRegistry registry) {
        LexiconGroup group = registry.registerGroup(new LexiconGroup(CsmConstants.ID, ID, Resources.GUI_GROUPICON_INFO.resource));

        MutableComponent text = Component.empty();
        addHeadline(text, group, "version");
        addLine(text, Component.literal(getVersion()));
        addHeadline(text.append("\n"), group, "author");
        addLink(text, Component.literal("SanAndreasP"), URL_MEMBERS + "SanAndreasP");
        addLink(text, Component.literal("SilverChiren"), URL_MEMBERS + "SilverChiren");
        addLink(text, Component.literal("CliffracerX"), URL_MEMBERS + "CliffracerX");
        addHeadline(text.append("\n"), group, "credits");
        addLine(text, Component.literal("KodaichiZero (Creator)"));
        addLink(text, Component.literal("Vazkii (some rendering code)"), URL_MEMBERS + "Vazkii");
        addHeadline(text.append("\n"), group, "links");
        addLink(text, translate(group, "github"), URL_GITHUB);
        addLink(text, translate(group, "issues"), URL_GITHUB + "/issues/");
        addLink(text, translate(group, "curse"), URL_CURSE);

        group.addEntry(LexiconEntry.builder(group, ID).element(new LexiconElement.Text(text)).build());
    }

    private static String getVersion() {
        return FabricLoader.getInstance().getModContainer(CsmConstants.ID).map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse("?");
    }

    private static Component translate(LexiconGroup group, String key) {
        return Component.translatable(group.getTranslationKey() + '.' + key);
    }

    private static void addHeadline(MutableComponent text, LexiconGroup group, String key) {
        text.append("§8").append(translate(group, key)).append("§r\n");
    }

    private static void addLine(MutableComponent text, Component line) {
        text.append("  ").append(line).append("\n");
    }

    private static void addLink(MutableComponent text, Component line, String url) {
        addLine(text, Component.literal("{link:").append(line).append("|" + url + "}"));
    }
}
