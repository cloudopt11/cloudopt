package com.cloudopt;

import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;

public enum Profile {
    //            label        graphics            clouds               particles               entDist view sim  bob    fov  tilt shadows ao     maxFps vsync
    PVP("PvP",         GraphicsMode.FAST,  CloudRenderMode.OFF,  ParticlesMode.MINIMAL,   0.75, 10, 6, false, 0.0, 0.0, false, false, 260, false),
    DONUT("DonutSMP",  GraphicsMode.FAST,  CloudRenderMode.OFF,  ParticlesMode.DECREASED, 0.75, 8,  5, false, 0.5, 0.5, false, true,  260, false),
    BALANCED("Balanced", GraphicsMode.FANCY, CloudRenderMode.FAST, ParticlesMode.DECREASED, 1.0,  12, 8, true,  1.0, 1.0, true,  true,  144, false),
    POTATO("Potato",   GraphicsMode.FAST,  CloudRenderMode.OFF,  ParticlesMode.MINIMAL,   0.5,  6,  5, false, 0.0, 0.0, false, false, 260, false);

    public final String label;
    public final GraphicsMode graphics;
    public final CloudRenderMode clouds;
    public final ParticlesMode particles;
    public final double entityDist;
    public final int view, sim;
    public final boolean bob;
    public final double fov, tilt;
    public final boolean shadows, ao;
    public final int maxFps;
    public final boolean vsync;

    Profile(String label, GraphicsMode graphics, CloudRenderMode clouds, ParticlesMode particles,
            double entityDist, int view, int sim, boolean bob, double fov, double tilt,
            boolean shadows, boolean ao, int maxFps, boolean vsync) {
        this.label = label;
        this.graphics = graphics;
        this.clouds = clouds;
        this.particles = particles;
        this.entityDist = entityDist;
        this.view = view;
        this.sim = sim;
        this.bob = bob;
        this.fov = fov;
        this.tilt = tilt;
        this.shadows = shadows;
        this.ao = ao;
        this.maxFps = maxFps;
        this.vsync = vsync;
    }

    public Profile next() {
        Profile[] all = values();
        return all[(ordinal() + 1) % all.length];
    }
}
