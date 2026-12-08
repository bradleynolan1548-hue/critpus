package com.critlepus;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class CritLepusClient implements ClientModInitializer {
    public static final String ID = "critlepus";
    private static KeyBinding openKey;
    private static KeyBinding resetKey;

    @Override
    public void onInitializeClient() {
        Config.load();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(ID, "main"));
        openKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.critlepus.open_menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, category));
        resetKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.critlepus.reset", InputUtil.Type.KEYSYM, InputUtil.UNKNOWN_KEY.getCode(), category));

        HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS, Identifier.of(ID, "hud"),
                (ctx, tickCounter) -> {
                    if (!(MinecraftClient.getInstance().currentScreen instanceof ConfigScreen)) Hud.render(ctx);
                });

        // Count hits while holding an item named "Critical"
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!(player instanceof ClientPlayerEntity)) return ActionResult.PASS;
            Config c = Config.get();
            if (!c.critEnabled) return ActionResult.PASS;
            if (!Names.matches(player.getMainHandStack(), c.critName)) return ActionResult.PASS;
            if (c.playersOnly && !(entity instanceof PlayerEntity)) return ActionResult.PASS;
            State.registerHit(c.critMax);
            return ActionResult.PASS;
        });

        // Start the 15s timer when using an item named "Lepus"
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (!(player instanceof ClientPlayerEntity)) return ActionResult.PASS;
            Config c = Config.get();
            if (!c.lepusEnabled) return ActionResult.PASS;
            if (Names.matches(player.getStackInHand(hand), c.lepusName)) State.startLepus(c.lepusSeconds);
            return ActionResult.PASS;
        });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> State.resetAll());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> State.resetAll());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                State.resetAll();
                return;
            }
            State.tick(Config.get().critMax);
            while (resetKey.wasPressed()) State.resetAll();
            while (openKey.wasPressed()) client.setScreen(new ConfigScreen());
        });
    }
}
