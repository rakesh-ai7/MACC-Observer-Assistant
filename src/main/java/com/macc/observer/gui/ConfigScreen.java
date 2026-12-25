package com.macc.observer.gui;

import com.macc.observer.config.ModConfig;
import com.macc.observer.placement.SupportedBlock;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.Direction;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class ConfigScreen extends Screen {
    private final Screen parent;
    private int index;

    public ConfigScreen(Screen parent) {
        super(Text.literal("MACC Observer Assistant"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        index = 0;
        ModConfig c = ModConfig.get();
        toggle("Mod", () -> c.enabled, v -> c.enabled = v);
        toggle("Smart place", () -> c.smartPlacement, v -> c.smartPlacement = v);
        toggle("Ghost", () -> c.ghostPreview, v -> c.ghostPreview = v);
        toggle("Messages", () -> c.notifications, v -> c.notifications = v);
        toggle("HUD", () -> c.showHud, v -> c.showHud = v);
        button(() -> "" + c.mode, () -> c.mode = next(c.mode, ModConfig.Mode.values()));
        button(() -> "Default: " + c.defaultDirection.getName(),
                () -> c.defaultDirection = next(c.defaultDirection, Direction.values()));
        button(() -> "Auto: " + c.autoRule, () -> c.autoRule = next(c.autoRule, ModConfig.AutoRule.values()));
        button(() -> "Scroll steps: " + c.scrollNotches, () -> c.scrollNotches = c.scrollNotches % 4 + 1);
        slider("Opacity", 0.1f, 0.9f, c.ghostOpacity, v -> c.ghostOpacity = v);
        toggle("Outline", () -> c.outline, v -> c.outline = v);
        toggle("Arrow", () -> c.arrow, v -> c.arrow = v);
        slider("Distance", 1f, 6f, c.previewDistance, v -> c.previewDistance = v);
        button(() -> "" + c.hudCorner, () -> c.hudCorner = next(c.hudCorner, ModConfig.Corner.values()));
        slider("HUD scale", 0.5f, 2f, c.hudScale, v -> c.hudScale = v);
        toggle("Debug log", () -> c.debugLogging, v -> c.debugLogging = v);
        for (SupportedBlock b : SupportedBlock.values()) {
            toggle(b.block.getName().getString(), () -> !c.disabledBlocks.contains(b), v -> {
                if (v) c.disabledBlocks.remove(b); else c.disabledBlocks.add(b);
            });
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(width / 2 - 60, 180, 120, 20).build());
    }

    private static <T> T next(T value, T[] all) {
        for (int i = 0; i < all.length; i++) if (all[i] == value) return all[(i + 1) % all.length];
        return all[0];
    }

    private int x() { return width / 2 - 156 + (index % 3) * 105; }
    private int y() { return 24 + (index / 3) * 22; }

    private void toggle(String label, Supplier<Boolean> get, Consumer<Boolean> set) {
        button(() -> label + ": " + (get.get() ? "ON" : "OFF"), () -> set.accept(!get.get()));
    }

    private void button(Supplier<String> label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label.get()), b -> {
            action.run();
            b.setMessage(Text.literal(label.get()));
        }).dimensions(x(), y(), 102, 20).build());
        index++;
    }

    private void slider(String label, float min, float max, float start, Consumer<Float> set) {
        SliderWidget widget = new SliderWidget(x(), y(), 102, 20, Text.empty(), (start - min) / (max - min)) {
            { updateMessage(); }
            private float real() { return min + (float) value * (max - min); }
            @Override protected void updateMessage() {
                setMessage(Text.literal(label + ": " + String.format("%.1f", real())));
            }
            @Override protected void applyValue() { set.accept(real()); }
        };
        addDrawableChild(widget);
        index++;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 10, 0xFFFFFF);
    }

    @Override
    public void close() {
        ModConfig.save();
        client.setScreen(parent);
    }
}
