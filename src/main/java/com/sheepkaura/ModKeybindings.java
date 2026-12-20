package com.sheepkaura;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

/**
 * Key bindings for SHEEPkAURA.
 * Default toggle key: Right Shift (GLFW_KEY_RIGHT_SHIFT = 344).
 */
public class ModKeybindings {
    public static final String CATEGORY = "key.category.sheepkaura";

    public static KeyMapping toggleKey;

    public static void register() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.sheepkaura.toggle",       // translation key
            InputConstants.Type.KEYSYM,    // input type
            GLFW.GLFW_KEY_RIGHT_SHIFT,     // default key: Right Shift
            new KeyMapping.Category(CATEGORY) // category (translation key)
        ));
    }
}
