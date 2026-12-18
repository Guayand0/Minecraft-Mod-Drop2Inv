package com.guayand0.neoforge;

import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.modlist.DefaultModDisplayInfo;

import java.net.URI;

public final class Drop2InvModDisplayInfo extends DefaultModDisplayInfo {
    public Drop2InvModDisplayInfo(ModContainer container) {
        super(container);
    }

    @Override
    public Component description() {
        return Component.translatableWithFallback("neoforge.screen.mods.info.description.drop2inv",
                        "Send drops from blocks, entities, containers and defeated mobs directly to your inventory.")
                .append("\n\n")
                .append(link("Modrinth", "https://modrinth.com/mod/drop2inv"))
                .append("\n")
                .append(link("Github", "https://github.com/Guayand0/Minecraft-Mod-Drop2Inv"))
                .append("\n")
                .append(link("Website", "https://www.guayando.dev/projects/minecraft/mods/drop2inv/"))
                .append("\n")
                .append(link("Discord", "https://discord.com/invite/vjZ6ZvZFkv"));
    }

    private static Component link(String label, String url) {
        return Component.literal(label).withStyle(style -> style
                .withUnderlined(true)
                .withClickEvent(new ClickEvent.OpenUrl(URI.create(url))));
    }
}
