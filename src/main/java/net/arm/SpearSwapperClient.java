package net.arm;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class SpearSwapperClient implements ClientModInitializer {
    private static KeyBinding swapKeyBinding;

    @Override
    public void onInitializeClient() {
        KeyBinding.Category customCategory = KeyBinding.Category.create(
                Identifier.of("spearswapper", "general")
        );

        swapKeyBinding = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.spearswapper.swap",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                customCategory
        ));
    }

    public static KeyBinding getSwapKeyBinding() {
        return swapKeyBinding;
    }
}