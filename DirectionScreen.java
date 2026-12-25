package com.macc.observer.gui;

import com.macc.observer.rotation.RotationController;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.Direction;

public class DirectionScreen extends Screen {
    public DirectionScreen() { super(Text.literal("Select facing (observer: detection face)")); }

    @Override
    protected void init() {
        Direction[] all = Direction.values();
        for (int i = 0; i < all.length; i++) {
            Direction d = all[i];
            String label = (d == RotationController.manual() ? "> " : "") + d.getName().toUpperCase();
            addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
                RotationController.set(d);
                close();
            }).dimensions(width / 2 - 104 + (i % 2) * 108, height / 2 - 34 + (i / 2) * 24, 100, 20).build());
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 52, 0xFFFFFF);
    }

    @Override
    public boolean shouldPause() { return false; }
}
