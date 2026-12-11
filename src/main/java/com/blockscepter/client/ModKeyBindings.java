package com.blockscepter.client;

import com.blockscepter.BlockScepter;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

public class ModKeyBindings {
    public static KeyMapping TRANSFORM_KEYBINDING;
    public static KeyMapping SCEPTER_SUB_FUNC_KEYBINDING;

    public static void register(RegisterKeyMappingsEvent event){
        TRANSFORM_KEYBINDING = new KeyMapping(
                "key.blockscepter.transform_key",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                "category.blockscepter.keys"
        );
        event.register(TRANSFORM_KEYBINDING);
        SCEPTER_SUB_FUNC_KEYBINDING = new KeyMapping(
                "key.blockscepter.scepter_sub_function_key",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_GRAVE_ACCENT,
                "category.blockscepter.keys"
        );
        event.register(SCEPTER_SUB_FUNC_KEYBINDING);

        BlockScepter.LOGGER.info("Mod KeyBindings Registered.");
    }
}
