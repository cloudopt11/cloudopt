package com.cloudopt;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;

import java.util.Arrays;

public final class HudOverlay {
    private static final int SAMPLES = 300;
    private static final long[] frameNanos = new long[SAMPLES];
    private static int idx = 0, filled = 0, sinceCalc = 0;
    private static long last = 0;
    private static int onePercentLow = 0;

    private static final int WHITE = 0xFFFFFFFF;
    private static final int SKY = 0xFF7FD4FF;
    private static final int RED = 0xFFFF6B6B;

    public static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        CloudOptConfig c = CloudOptConfig.get();

        long now = System.nanoTime();
        if (last != 0) {
            frameNanos[idx] = now - last;
            idx = (idx + 1) % SAMPLES;
            filled = Math.min(filled + 1, SAMPLES);
            if (++sinceCalc >= 30) {
                sinceCalc = 0;
                calcOnePercentLow();
            }
        }
        last = now;

        if (mc.options.hudHidden || mc.player == null) return;

        int x = 4, y = 4, step = 10;

        if (c.hud) {
            ctx.drawTextWithShadow(mc.textRenderer, "FPS " + mc.getCurrentFps() + "  (1% low " + onePercentLow + ")", x, y, WHITE);
            y += step;

            PlayerListEntry entry = mc.getNetworkHandler() == null ? null
                    : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            String ping = entry == null ? "--" : entry.getLatency() + " ms";
            ctx.drawTextWithShadow(mc.textRenderer, "Ping " + ping, x, y, WHITE);
            y += step;

            String state = c.enabled ? c.profileEnum().label + (Optimizer.inCombat() ? "  [COMBAT]" : "") : "OFF";
            ctx.drawTextWithShadow(mc.textRenderer, "CloudOpt: " + state, x, y, Optimizer.inCombat() ? RED : SKY);
        }

        if (c.watermark) {
            int h = mc.getWindow().getScaledHeight();
            ctx.drawTextWithShadow(mc.textRenderer, CloudOptConfig.DISCORD_TEXT, 4, h - 12, SKY);
        }
    }

    private static void calcOnePercentLow() {
        if (filled < 30) return;
        long[] copy = Arrays.copyOf(frameNanos, filled);
        Arrays.sort(copy);
        int worst = Math.max(1, filled / 100);
        long sum = 0;
        for (int i = filled - worst; i < filled; i++) sum += copy[i];
        double avgWorst = sum / (double) worst;
        onePercentLow = avgWorst <= 0 ? 0 : (int) Math.round(1_000_000_000.0 / avgWorst);
    }
}
