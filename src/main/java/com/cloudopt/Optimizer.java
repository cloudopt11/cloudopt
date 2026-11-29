package com.cloudopt;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.text.Text;

public final class Optimizer {
    private static final int COMBAT_TICKS = 100; // 5 seconds
    private static int combatTicks = 0;
    private static boolean inCombat = false;

    public static boolean inCombat() {
        return inCombat;
    }

    public static void markCombat() {
        combatTicks = COMBAT_TICKS;
    }

    public static void toggle(MinecraftClient mc) {
        if (CloudOptConfig.get().enabled) disable(mc);
        else enable(mc);
    }

    public static void enable(MinecraftClient mc) {
        CloudOptConfig c = CloudOptConfig.get();
        snapshot(mc.options);
        c.enabled = true;
        inCombat = false;
        combatTicks = 0;
        apply(mc);
        CloudOptConfig.save();
        message(mc, "CloudOpt ON - " + c.profileEnum().label);
    }

    public static void disable(MinecraftClient mc) {
        CloudOptConfig c = CloudOptConfig.get();
        restore(mc.options);
        c.enabled = false;
        inCombat = false;
        combatTicks = 0;
        mc.options.write();
        CloudOptConfig.save();
        message(mc, "CloudOpt OFF - settings restored");
    }

    public static void cycleProfile(MinecraftClient mc) {
        CloudOptConfig c = CloudOptConfig.get();
        c.profile = c.profileEnum().next().name();
        CloudOptConfig.save();
        if (c.enabled) {
            inCombat = false;
            apply(mc);
            message(mc, "CloudOpt profile: " + c.profileEnum().label);
        }
    }

    /** Called every client tick: detects combat and swaps heavy visuals off/on. */
    public static void tick(MinecraftClient mc) {
        CloudOptConfig c = CloudOptConfig.get();
        if (!c.enabled || !c.combatAware || mc.player == null) return;

        if (mc.player.hurtTime > 0) markCombat();

        if (combatTicks > 0) {
            combatTicks--;
            if (!inCombat) {
                inCombat = true;
                applyCombatOverlay(mc.options);
            }
        } else if (inCombat) {
            inCombat = false;
            apply(mc);
        }
    }

    public static void apply(MinecraftClient mc) {
        Profile p = CloudOptConfig.get().profileEnum();
        GameOptions o = mc.options;
        o.getGraphicsMode().setValue(p.graphics);
        o.getCloudRenderMode().setValue(p.clouds);
        o.getParticles().setValue(p.particles);
        o.getEntityDistanceScaling().setValue(p.entityDist);
        o.getViewDistance().setValue(p.view);
        o.getSimulationDistance().setValue(p.sim);
        o.getBobView().setValue(p.bob);
        o.getFovEffectScale().setValue(p.fov);
        o.getDamageTiltStrength().setValue(p.tilt);
        o.getEntityShadows().setValue(p.shadows);
        o.getAo().setValue(p.ao);
        o.getMaxFps().setValue(p.maxFps);
        o.getEnableVsync().setValue(p.vsync);
        o.write();
    }

    private static void applyCombatOverlay(GameOptions o) {
        o.getParticles().setValue(ParticlesMode.MINIMAL);
        o.getBobView().setValue(false);
        o.getFovEffectScale().setValue(0.0);
        o.getDamageTiltStrength().setValue(0.0);
    }

    private static void snapshot(GameOptions o) {
        CloudOptConfig c = CloudOptConfig.get();
        if (c.saved != null) return; // keep the very first (original) settings
        CloudOptConfig.Saved s = new CloudOptConfig.Saved();
        s.graphics = o.getGraphicsMode().getValue().name();
        s.clouds = o.getCloudRenderMode().getValue().name();
        s.particles = o.getParticles().getValue().name();
        s.entityDist = o.getEntityDistanceScaling().getValue();
        s.view = o.getViewDistance().getValue();
        s.sim = o.getSimulationDistance().getValue();
        s.bob = o.getBobView().getValue();
        s.fov = o.getFovEffectScale().getValue();
        s.tilt = o.getDamageTiltStrength().getValue();
        s.shadows = o.getEntityShadows().getValue();
        s.ao = o.getAo().getValue();
        s.maxFps = o.getMaxFps().getValue();
        s.vsync = o.getEnableVsync().getValue();
        c.saved = s;
        CloudOptConfig.save();
    }

    private static void restore(GameOptions o) {
        CloudOptConfig c = CloudOptConfig.get();
        CloudOptConfig.Saved s = c.saved;
        if (s == null) return;
        o.getGraphicsMode().setValue(GraphicsMode.valueOf(s.graphics));
        o.getCloudRenderMode().setValue(CloudRenderMode.valueOf(s.clouds));
        o.getParticles().setValue(ParticlesMode.valueOf(s.particles));
        o.getEntityDistanceScaling().setValue(s.entityDist);
        o.getViewDistance().setValue(s.view);
        o.getSimulationDistance().setValue(s.sim);
        o.getBobView().setValue(s.bob);
        o.getFovEffectScale().setValue(s.fov);
        o.getDamageTiltStrength().setValue(s.tilt);
        o.getEntityShadows().setValue(s.shadows);
        o.getAo().setValue(s.ao);
        o.getMaxFps().setValue(s.maxFps);
        o.getEnableVsync().setValue(s.vsync);
        c.saved = null;
    }

    private static void message(MinecraftClient mc, String text) {
        if (mc.player != null) mc.player.sendMessage(Text.literal(text), true);
    }
}
