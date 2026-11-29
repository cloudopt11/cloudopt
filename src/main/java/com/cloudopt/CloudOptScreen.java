package com.cloudopt;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.net.URI;

public class CloudOptScreen extends Screen {
    private final Screen parent;
    private ButtonWidget optimizerBtn, profileBtn, combatBtn, hudBtn, watermarkBtn;

    public CloudOptScreen(Screen parent) {
        super(Text.literal("CloudOpt"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int w = 220, x = width / 2 - w / 2, y = height / 4, gap = 24;
        CloudOptConfig c = CloudOptConfig.get();

        optimizerBtn = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> {
            Optimizer.toggle(client);
            refresh();
        }).dimensions(x, y, w, 20).build());

        profileBtn = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> {
            Optimizer.cycleProfile(client);
            refresh();
        }).dimensions(x, y + gap, w, 20).build());

        combatBtn = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> {
            c.combatAware = !c.combatAware;
            CloudOptConfig.save();
            refresh();
        }).dimensions(x, y + gap * 2, w, 20).build());

        hudBtn = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> {
            c.hud = !c.hud;
            CloudOptConfig.save();
            refresh();
        }).dimensions(x, y + gap * 3, w, 20).build());

        watermarkBtn = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> {
            c.watermark = !c.watermark;
            CloudOptConfig.save();
            refresh();
        }).dimensions(x, y + gap * 4, w, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Join our Discord: " + CloudOptConfig.DISCORD_TEXT),
                b -> Util.getOperatingSystem().open(URI.create(CloudOptConfig.DISCORD_URL)))
                .dimensions(x, y + gap * 5 + 6, w, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(x, y + gap * 6 + 6, w, 20).build());

        refresh();
    }

    private void refresh() {
        CloudOptConfig c = CloudOptConfig.get();
        optimizerBtn.setMessage(Text.literal("Optimizer: " + (c.enabled ? "ON" : "OFF")));
        profileBtn.setMessage(Text.literal("Profile: " + c.profileEnum().label));
        combatBtn.setMessage(Text.literal("Combat-aware visuals: " + (c.combatAware ? "ON" : "OFF")));
        hudBtn.setMessage(Text.literal("Performance HUD: " + (c.hud ? "ON" : "OFF")));
        watermarkBtn.setMessage(Text.literal("Discord tag on HUD: " + (c.watermark ? "ON" : "OFF")));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("CloudOpt"), width / 2, height / 4 - 28, 0xFFFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(CloudOptConfig.DISCORD_TEXT), width / 2, height / 4 - 16, 0xFF7FD4FF);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
