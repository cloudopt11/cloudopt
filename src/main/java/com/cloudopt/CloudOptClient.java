package com.cloudopt;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;

import java.net.URI;

public class CloudOptClient implements ClientModInitializer {
    private static final String CATEGORY = "key.categories.cloudopt";

    @Override
    public void onInitializeClient() {
        CloudOptConfig.load();

        KeyBinding toggleKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.cloudopt.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, CATEGORY));
        KeyBinding cycleKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.cloudopt.cycle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, CATEGORY));
        KeyBinding menuKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.cloudopt.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (toggleKey.wasPressed()) Optimizer.toggle(mc);
            while (cycleKey.wasPressed()) Optimizer.cycleProfile(mc);
            while (menuKey.wasPressed()) mc.setScreen(new CloudOptScreen(mc.currentScreen));
            Optimizer.tick(mc);
        });

        // Landing a hit on a player counts as combat
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient && entity instanceof PlayerEntity) Optimizer.markCombat();
            return ActionResult.PASS;
        });

        HudRenderCallback.EVENT.register(HudOverlay::render);

        // Title screen: Discord link + settings button, top-left
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof TitleScreen) {
                Screens.getButtons(screen).add(ButtonWidget.builder(
                        Text.literal("Discord: " + CloudOptConfig.DISCORD_TEXT),
                        b -> Util.getOperatingSystem().open(URI.create(CloudOptConfig.DISCORD_URL)))
                        .dimensions(4, 4, 150, 20).build());
                Screens.getButtons(screen).add(ButtonWidget.builder(
                        Text.literal("CloudOpt Settings"),
                        b -> client.setScreen(new CloudOptScreen(screen)))
                        .dimensions(4, 28, 150, 20).build());
            }
        });
    }
}
