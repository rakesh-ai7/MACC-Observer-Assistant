package com.macc.observer;

import com.macc.observer.keybind.Keybinds;
import com.macc.observer.placement.PlacementOverride;
import com.macc.observer.preview.PreviewManager;
import com.macc.observer.render.GhostRenderer;
import com.macc.observer.render.HudOverlay;
import com.macc.observer.rotation.RotationController;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

public final class MaccObserverClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Keybinds.register();
        PlacementOverride.client = RotationController::pending;
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> RotationController.reset());
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            Keybinds.tick(client);
            PreviewManager.tick(client);
        });
        WorldRenderEvents.AFTER_ENTITIES.register(GhostRenderer::render);
        HudRenderCallback.EVENT.register((draw, tickCounter) -> HudOverlay.render(draw));
    }
}
