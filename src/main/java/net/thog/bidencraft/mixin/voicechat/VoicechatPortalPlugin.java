package net.thog.bidencraft.mixin.voicechat;

import net.fabricmc.loader.api.FabricLoader;
import net.thog.bidencraft.mixin.iris.IrisPortalPlugin;

public class VoicechatPortalPlugin extends IrisPortalPlugin {
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return FabricLoader.getInstance().isModLoaded("voicechat");
    }
}
