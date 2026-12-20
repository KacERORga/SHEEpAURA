package com.sheepkaura;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * SHEEPkAURA - Client-side Kill Aura mod for Minecraft Fabric 1.21.11.
 *
 * WARNING: This mod is intended for single-player / educational use only.
 * Using cheat mods on multiplayer servers may violate their rules and can result in bans.
 */
public class SHEEPkAURAMod implements ClientModInitializer {
    public static final String MOD_ID = "sheepkaura";
    public static final String MOD_NAME = "SHEEPkAURA";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private KillAura killAura;

    @Override
    public void onInitializeClient() {
        LOGGER.info("Initializing {} client mod...", MOD_NAME);
        LOGGER.warn("{} is intended for SINGLE-PLAYER and EDUCATIONAL use only. "
            + "Using Kill Aura on multiplayer servers may violate server rules and lead to an account ban!",
            MOD_NAME);

        // Load configuration.
        Config.getInstance().load();

        // Initialize Kill Aura module.
        killAura = new KillAura();

        // Register toggle key binding (default: Right Shift, GLFW_KEY_RIGHT_SHIFT = 344).
        ModKeybindings.register();

        // Register the client tick handler that drives the Kill Aura.
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Toggle the mod when the key is pressed.
            while (ModKeybindings.toggleKey.consumeClick()) {
                Config.getInstance().enabled = !Config.getInstance().enabled;
                Config.getInstance().save();
                LOGGER.info("Kill Aura {}!", Config.getInstance().enabled ? "ENABLED" : "DISABLED");
            }

            // Run Kill Aura logic every tick.
            killAura.tick();
        });

        LOGGER.info("{} initialized successfully. Toggle key: Right Shift ({}).",
            MOD_NAME, GLFW.GLFW_KEY_RIGHT_SHIFT);
    }
}
