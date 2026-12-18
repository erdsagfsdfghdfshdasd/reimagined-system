package com.aurora.cosmetics;

import org.lwjgl.glfw.GLFW;

import com.aurora.cosmetics.render.CosmeticLayer;
import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;

public final class AuroraClient implements ClientModInitializer {
	private static final KeyMapping.Category CATEGORY =
			KeyMapping.Category.register(Identifier.fromNamespaceAndPath("auroracosmetics", "main"));
	private static final KeyMapping OPEN_MENU = KeyBindingHelper.registerKeyBinding(
			new KeyMapping("key.auroracosmetics.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY));

	@Override
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public void onInitializeClient() {
		CosmeticConfig.load();

		LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
			if (entityRenderer instanceof AvatarRenderer) {
				registrationHelper.register(new CosmeticLayer((AvatarRenderer) entityRenderer));
			}
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (OPEN_MENU.consumeClick()) {
				if (client.player != null && client.screen == null) {
					client.setScreen(new CosmeticsScreen());
				}
			}
		});
	}
}
