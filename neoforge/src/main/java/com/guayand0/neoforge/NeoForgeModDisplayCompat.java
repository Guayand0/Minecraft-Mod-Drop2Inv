package com.guayand0.neoforge;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NeoForgeModDisplayCompat {
    private static final Logger LOGGER = LoggerFactory.getLogger(NeoForgeModDisplayCompat.class);

    private NeoForgeModDisplayCompat() {
    }

    public static void registerIfAvailable(ModContainer container) {
        if (!FMLEnvironment.getDist().isClient()) {
            return;
        }
        try {
            Class.forName("net.neoforged.neoforge.client.gui.modlist.ModDisplayInfo", false,
                    NeoForgeModDisplayCompat.class.getClassLoader());
            ModernDisplay.register(container);
        } catch (ClassNotFoundException ignored) {
            // Older NeoForge versions use the metadata in neoforge.mods.toml.
        } catch (LinkageError error) {
            LOGGER.warn("Using the default NeoForge mod information screen", error);
        }
    }

    private static final class ModernDisplay {
        private static void register(ModContainer container) {
            container.registerExtensionPoint(
                    net.neoforged.neoforge.client.gui.modlist.ModDisplayInfo.class,
                    new Drop2InvModDisplayInfo(container));
        }
    }
}
