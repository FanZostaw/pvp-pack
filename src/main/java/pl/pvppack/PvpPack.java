package pl.pvppack;

import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;

public class PvpPack implements ClientModInitializer {
	private static final int WHITE = 0xFFFFFFFF;
	private static Player target;
	private static long targetUntil;

	@Override
	public void onInitializeClient() {
		KeyMapping menu = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.pvppack.menu",
			InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (menu.consumeClick()) {
				client.gui.setScreen(new MenuScreen());
			}
		});

		AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			if (level.isClientSide() && !player.isSpectator() && entity instanceof Player victim) {
				target = victim;
				targetUntil = System.currentTimeMillis() + 8000;
				if (Config.on("effect")) {
					SimpleParticleType[] types = {ParticleTypes.CRIT, ParticleTypes.TOTEM_OF_UNDYING,
						ParticleTypes.HEART, ParticleTypes.FLAME};
					SimpleParticleType type = types[Config.style()];
					for (int i = 0; i < 20; i++) {
						level.addParticle(type,
							victim.getX() + (Math.random() - 0.5), victim.getY() + Math.random() * 1.8,
							victim.getZ() + (Math.random() - 0.5),
							(Math.random() - 0.5) * 0.4, Math.random() * 0.3, (Math.random() - 0.5) * 0.4);
					}
				}
				if (Config.on("sound")) {
					Minecraft.getInstance().getSoundManager()
						.play(SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.4F, 0.6F));
				}
			}
			return InteractionResult.PASS;
		});

		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
			Identifier.fromNamespaceAndPath("pvppack", "hud"), PvpPack::hud);
	}

	public static String hearts(LivingEntity entity) {
		return String.format("%.1f❤", (entity.getHealth() + entity.getAbsorptionAmount()) / 2.0F);
	}

	private static void hud(GuiGraphicsExtractor g, DeltaTracker delta) {
		Minecraft mc = Minecraft.getInstance();
		Player me = mc.player;
		if (me == null) return;

		if (Config.on("info")) {
			var info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(me.getUUID());
			g.text(mc.font, "FPS: " + mc.getFps() + "  Ping: " + (info == null ? 0 : info.getLatency()) + " ms", 4, 4, WHITE);
			g.text(mc.font, "XYZ: " + me.getBlockX() + " " + me.getBlockY() + " " + me.getBlockZ(), 4, 15, WHITE);
		}

		if (Config.on("armor")) {
			int y = 30;
			for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
				ItemStack stack = me.getItemBySlot(slot);
				if (stack.isEmpty()) continue;
				g.item(stack, 4, y);
				if (stack.isDamageableItem()) {
					g.text(mc.font, String.valueOf(stack.getMaxDamage() - stack.getDamageValue()), 24, y + 4, WHITE);
				}
				y += 18;
			}
		}

		if (Config.on("items")) {
			int x = g.guiWidth() / 2 + 100;
			for (Item item : new Item[] {Items.GOLDEN_APPLE, Items.TOTEM_OF_UNDYING, Items.ENDER_PEARL}) {
				int count = 0;
				for (int i = 0; i < me.getInventory().getContainerSize(); i++) {
					ItemStack stack = me.getInventory().getItem(i);
					if (stack.is(item)) count += stack.getCount();
				}
				g.item(new ItemStack(item), x, g.guiHeight() - 20);
				g.text(mc.font, String.valueOf(count), x + 17, g.guiHeight() - 12, WHITE);
				x += 34;
			}
		}

		// Tylko ostatnio uderzony gracz, przez 8 sekund i tylko gdy go widzisz
		if (Config.on("target") && target != null && System.currentTimeMillis() < targetUntil
				&& target.isAlive() && target.level() == me.level() && me.hasLineOfSight(target)) {
			card(g, mc, target);
		}
	}

	private static void card(GuiGraphicsExtractor g, Minecraft mc, Player p) {
		int x = g.guiWidth() / 2 - 65;
		int y = 28;
		g.fill(x, y, x + 130, y + 30, 0xC0101010);
		g.text(mc.font, p.getName().getString(), x + 6, y + 6, WHITE);
		String hp = String.valueOf((int) Math.ceil(p.getHealth() + p.getAbsorptionAmount()));
		g.text(mc.font, hp, x + 124 - mc.font.width(hp), y + 6, Config.color());
		float part = Math.min(1.0F, p.getHealth() / Math.max(1.0F, p.getMaxHealth()));
		g.fill(x + 6, y + 20, x + 124, y + 24, 0xFF404040);
		g.fill(x + 6, y + 20, x + 6 + (int) (118 * part), y + 24, Config.color());

		int ix = x;
		for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND}) {
			ItemStack stack = p.getItemBySlot(slot);
			if (!stack.isEmpty()) {
				g.item(stack, ix, y - 18);
				ix += 18;
			}
		}
	}
}
