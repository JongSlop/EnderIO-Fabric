package com.enderio.base.client.input;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import com.enderio.EnderIO;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

public class KeyBindings {
    public static final KeyMapping MODE_CHANGE = new KeyMapping(
        "keybinding.enderio.probe_mode",
        InputConstants.Type.KEYSYM,
        InputConstants.KEY_Y,
        "keybinding.enderio.category"
    );
    
    public static void register() {
        KeyBindingHelper.registerKeyBinding(MODE_CHANGE);
    }
}
