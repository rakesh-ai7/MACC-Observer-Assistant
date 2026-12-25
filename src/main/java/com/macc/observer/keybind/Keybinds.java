package com.macc.observer.keybind;

import com.macc.observer.config.ModConfig;
import com.macc.observer.gui.ConfigScreen;
import com.macc.observer.gui.DirectionScreen;
import com.macc.observer.rotation.RotationController;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class Keybinds {
    private static KeyBinding toggle, next, prev, vanilla, ghost, mode, modifier, selector, config;
    private static double scrolled;

    private Keybinds() {}

    private static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding("key.macc_observer_assistant." + name,
                InputUtil.Type.KEYSYM, code, "category.macc_observer_assistant"));
    }

    public static void register() {
        toggle = key("toggle", GLFW.GLFW_KEY_V);
        next = key("next", GLFW.GLFW_KEY_RIGHT_BRACKET);
        prev = key("prev", GLFW.GLFW_KEY_LEFT_BRACKET);
        vanilla = key("vanilla", GLFW.GLFW_KEY_B);
        ghost = key("ghost", GLFW.GLFW_KEY_G);
        mode = key("mode", GLFW.GLFW_KEY_H);
        modifier = key("modifier", GLFW.GLFW_KEY_LEFT_ALT);
        selector = key("selector", GLFW.GLFW_KEY_R);
        config = key("config", GLFW.GLFW_KEY_K);
    }

    public static void tick(MinecraftClient client) {
        ModConfig c = ModConfig.get();
        while (config.wasPressed()) client.setScreen(new ConfigScreen(null));
        while (selector.wasPressed()) if (c.enabled) client.setScreen(new DirectionScreen());
        while (toggle.wasPressed()) {
            c.smartPlacement = !c.smartPlacement;
            changed("Smart placement " + (c.smartPlacement ? "ON" : "OFF"));
        }
        while (vanilla.wasPressed()) {
            c.smartPlacement = false;
            changed("Vanilla placement restored");
        }
        while (ghost.wasPressed()) {
            c.ghostPreview = !c.ghostPreview;
            changed("Ghost preview " + (c.ghostPreview ? "ON" : "OFF"));
        }
        while (mode.wasPressed()) {
            c.mode = c.mode == ModConfig.Mode.MANUAL ? ModConfig.Mode.AUTOMATIC : ModConfig.Mode.MANUAL;
            changed("Mode " + c.mode);
        }
        while (next.wasPressed()) if (c.enabled) RotationController.rotate(1);
        while (prev.wasPressed()) if (c.enabled) RotationController.rotate(-1);
    }

    private static void changed(String message) {
        ModConfig.save();
        RotationController.notify(message);
    }

    public static boolean scroll(long window, double amount) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (window != client.getWindow().getHandle() || client.currentScreen != null || client.player == null
                || modifier == null || !modifier.isPressed()
                || !RotationController.active(client.player.getMainHandStack())) return false;
        scrolled += amount;
        if (Math.abs(scrolled) >= ModConfig.get().scrollNotches) {
            RotationController.rotate(scrolled > 0 ? -1 : 1);
            scrolled = 0;
        }
        return true;
    }
}
