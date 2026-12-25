package com.macc.observer.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.macc.observer.MaccObserverAssistant;
import com.macc.observer.placement.SupportedBlock;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.math.Direction;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.Set;

public final class ModConfig {
    public enum Mode { MANUAL, AUTOMATIC }
    public enum AutoRule { SURFACE, CAMERA, TOWARD_PLAYER }
    public enum Corner { TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT }

    public boolean enabled = true, smartPlacement = true, ghostPreview = true, notifications = true,
            showHud = true, outline = true, arrow = true, debugLogging = false;
    public Mode mode = Mode.MANUAL;
    public AutoRule autoRule = AutoRule.SURFACE;
    public Direction defaultDirection = Direction.NORTH;
    public Corner hudCorner = Corner.TOP_LEFT;
    public int scrollNotches = 1;
    public float ghostOpacity = 0.5f, hudScale = 1f, previewDistance = 5f;
    public Set<SupportedBlock> disabledBlocks = new HashSet<>();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static ModConfig instance = new ModConfig();

    public static ModConfig get() { return instance; }

    public boolean allows(SupportedBlock block) { return enabled && !disabledBlocks.contains(block); }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve(MaccObserverAssistant.ID + ".json");
    }

    public static void load() {
        Path path = file();
        if (!Files.exists(path)) { save(); return; }
        try {
            ModConfig read = GSON.fromJson(Files.readString(path), ModConfig.class);
            if (read != null) instance = read;
            instance.sanitize();
        } catch (Exception e) {
            MaccObserverAssistant.LOG.warn("Config unreadable; backing it up and using defaults", e);
            try {
                Files.move(path, path.resolveSibling(path.getFileName() + ".bak"), StandardCopyOption.REPLACE_EXISTING);
            } catch (Exception ignored) { }
            instance = new ModConfig();
            save();
        }
    }

    public static void save() {
        try {
            Files.writeString(file(), GSON.toJson(instance));
        } catch (Exception e) {
            MaccObserverAssistant.LOG.warn("Could not save config", e);
        }
    }

    private void sanitize() {
        if (mode == null) mode = Mode.MANUAL;
        if (autoRule == null) autoRule = AutoRule.SURFACE;
        if (defaultDirection == null) defaultDirection = Direction.NORTH;
        if (hudCorner == null) hudCorner = Corner.TOP_LEFT;
        if (disabledBlocks == null) disabledBlocks = new HashSet<>();
        disabledBlocks.remove(null);
        scrollNotches = Math.clamp(scrollNotches, 1, 4);
        ghostOpacity = Math.clamp(ghostOpacity, 0.1f, 0.9f);
        hudScale = Math.clamp(hudScale, 0.5f, 2f);
        previewDistance = Math.clamp(previewDistance, 1f, 6f);
    }
}
