package com.aurora.cosmetics.render;

import java.util.ArrayList;
import java.util.List;

import com.aurora.cosmetics.Cosmetic;
import com.aurora.cosmetics.CosmeticConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/** Draws the enabled cosmetics on YOUR player model only. */
public final class CosmeticLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
	private static final Identifier WHITE = Identifier.fromNamespaceAndPath("auroracosmetics", "textures/misc/white.png");
	private static final Identifier COIN = Identifier.fromNamespaceAndPath("auroracosmetics", "textures/misc/coin.png");

	public CosmeticLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
		super(parent);
	}

	@Override
	public void submit(PoseStack matrices, SubmitNodeCollector queue, int light, AvatarRenderState state, float yRot, float xRot) {
		if (state.isInvisible) return;
		LocalPlayer me = Minecraft.getInstance().player;
		if (me == null) return;

		// Only decorate the local player (render states of other players are skipped).
		double dx = state.x - me.getX();
		double dy = state.y - me.getY();
		double dz = state.z - me.getZ();
		if (dx * dx + dy * dy + dz * dz > 4.0) return;

		final List<Cosmetic> head = new ArrayList<>();
		final List<Cosmetic> body = new ArrayList<>();
		boolean coin = false;
		for (Cosmetic c : Cosmetic.values()) {
			if (!CosmeticConfig.get(c).enabled) continue;
			if (c == Cosmetic.GOLD_COIN) coin = true;
			if (c.slot == Cosmetic.Slot.HEAD) head.add(c);
			else body.add(c);
		}
		if (head.isEmpty() && body.isEmpty()) return;

		final float t = state.ageInTicks;
		final int full = LightTexture.FULL_BRIGHT;
		final int normal = light;
		var white = RenderTypes.armorCutoutNoCull(WHITE);

		if (!head.isEmpty()) {
			matrices.pushPose();
			matrices.mulPose(Axis.YP.rotationDegrees(yRot));
			matrices.mulPose(Axis.XP.rotationDegrees(xRot));
			matrices.scale(1.0f, -1.0f, 1.0f); // head space: y up, origin at the neck
			queue.order(0).submitCustomGeometry(matrices, white, (pose, vc) -> {
				Painter p = new Painter(vc, pose.pose(), full);
				for (Cosmetic c : head) {
					p.light = c.glow ? full : normal;
					Art.draw(c, p, CosmeticConfig.get(c), t);
				}
			});
			matrices.popPose();
		}

		if (!body.isEmpty()) {
			matrices.pushPose();
			matrices.translate(0.0f, 1.501f, 0.0f);
			matrices.scale(1.0f, -1.0f, 1.0f); // body space: y up, origin at the feet
			queue.order(0).submitCustomGeometry(matrices, white, (pose, vc) -> {
				Painter p = new Painter(vc, pose.pose(), full);
				for (Cosmetic c : body) {
					p.light = c.glow ? full : normal;
					Art.draw(c, p, CosmeticConfig.get(c), t);
				}
			});
			if (coin) {
				final CosmeticConfig.Entry ce = CosmeticConfig.get(Cosmetic.GOLD_COIN);
				queue.order(0).submitCustomGeometry(matrices, RenderTypes.armorCutoutNoCull(COIN), (pose, vc) -> {
					Painter p = new Painter(vc, pose.pose(), full);
					Art.coinFaces(p, ce.primary & 0xFFFFFF, ce.size, t);
				});
			}
			matrices.popPose();
		}
	}
}
