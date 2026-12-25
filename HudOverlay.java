package com.macc.observer.render;

import com.macc.observer.config.ModConfig;
import com.macc.observer.placement.SupportedBlock;
import com.macc.observer.rotation.RotationController;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;

import java.util.ArrayList;
import java.util.List;

public final class HudOverlay {
    private HudOverlay() {}

    public static void render(DrawContext draw) {
        MinecraftClient client = MinecraftClient.getInstance();
        ModConfig c = ModConfig.get();
        if (!c.enabled || !c.showHud || client.player == null || client.currentScreen != null
                || client.options.hudHidden) return;
        ItemStack stack = client.player.getMainHandStack();
        SupportedBlock type = SupportedBlock.of(stack);
        if (type == null || !c.allows(type)) return;

        List<String> lines = new ArrayList<>();
        lines.add(stack.getName().getString() + " | " + c.mode
                + (c.mode == ModConfig.Mode.AUTOMATIC ? " (" + c.autoRule + ")" : ""));
        if (!RotationController.serverSupported()) {
            lines.add("Server lacks this mod: vanilla placement");
        } else if (!c.smartPlacement) {
            lines.add("Smart placement OFF (vanilla)");
        } else {
            Direction d = RotationController.pending();
            if (d == null) lines.add("Facing: follows camera / aim at a block");
            else if (type == SupportedBlock.OBSERVER)
                lines.add("Detects " + name(d) + " (cyan) | Output " + name(d.getOpposite()) + " (red)");
            else lines.add((type.name().contains("PISTON") ? "Extends " : "Outputs ") + name(d) + " (green)");
        }
        lines.add("Preview " + (c.ghostPreview ? "ON" : "OFF"));

        int width = 0;
        for (String s : lines) width = Math.max(width, client.textRenderer.getWidth(s));
        int height = lines.size() * 10;
        float scale = c.hudScale;
        int screenW = (int) (draw.getScaledWindowWidth() / scale), screenH = (int) (draw.getScaledWindowHeight() / scale);
        boolean right = c.hudCorner == ModConfig.Corner.TOP_RIGHT || c.hudCorner == ModConfig.Corner.BOTTOM_RIGHT;
        boolean bottom = c.hudCorner == ModConfig.Corner.BOTTOM_LEFT || c.hudCorner == ModConfig.Corner.BOTTOM_RIGHT;
        int x = right ? screenW - width - 8 : 8;
        int y = bottom ? screenH - height - 8 : 8;

        draw.getMatrices().push();
        draw.getMatrices().scale(scale, scale, 1f);
        draw.fill(x - 4, y - 4, x + width + 4, y + height + 2, 0x90000000);
        for (String s : lines) {
            draw.drawTextWithShadow(client.textRenderer, s, x, y, 0xFFFFFF);
            y += 10;
        }
        draw.getMatrices().pop();
    }

    private static String name(Direction d) { return d.getName().toUpperCase(); }
}
