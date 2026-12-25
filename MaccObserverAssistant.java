package com.macc.observer;

import com.macc.observer.config.ModConfig;
import com.macc.observer.network.FacingPayload;
import com.macc.observer.placement.PlacementOverride;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MaccObserverAssistant implements ModInitializer {
    public static final String ID = "macc_observer_assistant";
    public static final Logger LOG = LoggerFactory.getLogger(ID);

    @Override
    public void onInitialize() {
        ModConfig.load();
        PayloadTypeRegistry.playC2S().register(FacingPayload.ID, FacingPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(FacingPayload.ID, (payload, context) ->
                PlacementOverride.setServer(context.player().getUuid(), payload.direction()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                PlacementOverride.setServer(handler.player.getUuid(), -1));
    }

    public static void debug(String message) {
        if (ModConfig.get().debugLogging) LOG.info("[debug] {}", message);
    }
}
