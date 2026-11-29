package com.cloudopt;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class CloudOptConfig {
    public static final String DISCORD_URL = "https://discord.gg/CloudOpt";
    public static final String DISCORD_TEXT = "discord.gg/CloudOpt";

    /** The player's original settings, saved so "Optimizer: OFF" can restore them (survives restarts). */
    public static final class Saved {
        public String graphics, clouds, particles;
        public double entityDist, fov, tilt;
        public int view, sim, maxFps;
        public boolean bob, shadows, ao, vsync;
    }

    public boolean enabled = false;
    public String profile = "PVP";
    public boolean hud = true;
    public boolean combatAware = true;
    public boolean watermark = true;
    public Saved saved = null;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static CloudOptConfig instance;

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("cloudopt.json");
    }

    public static CloudOptConfig get() {
        if (instance == null) load();
        return instance;
    }

    public static void load() {
        try {
            Path p = path();
            if (Files.exists(p)) {
                instance = GSON.fromJson(Files.readString(p), CloudOptConfig.class);
            }
        } catch (Exception ignored) {
        }
        if (instance == null) instance = new CloudOptConfig();
    }

    public static void save() {
        try {
            Files.writeString(path(), GSON.toJson(get()));
        } catch (IOException ignored) {
        }
    }

    public Profile profileEnum() {
        try {
            return Profile.valueOf(profile);
        } catch (Exception e) {
            return Profile.PVP;
        }
    }
}
