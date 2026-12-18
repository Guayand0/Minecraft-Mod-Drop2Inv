package com.guayand0.forge.mixin;

import net.minecraft.client.resources.language.I18n;
import net.minecraftforge.forgespi.language.IModInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "net.minecraftforge.client.gui.ModListScreen", remap = false)
public abstract class ModListScreenMixin {
    @Redirect(
            method = "updateCache",
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/forgespi/language/IModInfo;getDescription()Ljava/lang/String;"),
            remap = false
    )
    private String drop2inv$localizeDescription(IModInfo info) {
        String description = info.getDescription();
        if (!"drop2inv".equals(info.getModId())) {
            return description;
        }
        int linksStart = description.indexOf('\n');
        return I18n.get("drop2inv.mod_description") + (linksStart < 0 ? "" : description.substring(linksStart));
    }
}
