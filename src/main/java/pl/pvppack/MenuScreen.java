package pl.pvppack;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
	private static final String[] TABS = {"Gracze", "Walka", "HUD"};
	private static final String[][][] OPTIONS = {
		{{"hearts", "Serca nad graczami"}, {"target", "Karta przeciwnika"}},
		{{"effect", "Efekt trafienia"}, {"sound", "Dźwięk trafienia"}},
		{{"armor", "Twoja zbroja"}, {"items", "Licznik przedmiotów"}, {"info", "FPS / ping / XYZ"}}
	};
	private static final String[] STYLES = {"Krytyki", "Totem", "Serduszka", "Ogień"};
	private static int tab;

	public MenuScreen() {
		super(Component.literal("PvP Pack"));
	}

	@Override
	protected void init() {
		int left = width / 2 - 154;
		for (int i = 0; i < TABS.length; i++) {
			int index = i;
			String name = (i == tab ? "§b§l" : "§7") + TABS[i];
			addRenderableWidget(Button.builder(Component.literal(name), button -> {
				tab = index;
				rebuildWidgets();
			}).bounds(left + i * 104, 30, 100, 20).build());
		}

		int n = 0;
		for (String[] option : OPTIONS[tab]) {
			addRenderableWidget(Button.builder(label(option), button -> {
				Config.set(option[0], !Config.on(option[0]));
				button.setMessage(label(option));
			}).bounds(left + (n % 2) * 156, 58 + (n / 2) * 24, 152, 20).build());
			n++;
		}

		int y = 58 + ((n + 1) / 2) * 24;
		if (tab == 0) {
			addRenderableWidget(new HueSlider(left, y, 308));
		} else if (tab == 1) {
			addRenderableWidget(Button.builder(styleLabel(), button -> {
				Config.set("style", (Config.style() + 1) % STYLES.length);
				button.setMessage(styleLabel());
			}).bounds(left, y, 308, 20).build());
		}
		addRenderableWidget(Button.builder(Component.literal("Gotowe"), button -> onClose())
			.bounds(width / 2 - 75, y + 34, 150, 20).build());
	}

	private static Component label(String[] option) {
		return Component.literal(option[1] + "  " + (Config.on(option[0]) ? "§a●" : "§8●"));
	}

	private static Component styleLabel() {
		return Component.literal("Styl efektu: " + STYLES[Config.style()]);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		graphics.fill(width / 2 - 162, 6, width / 2 + 162, 160, 0xD0181818);
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		graphics.centeredText(font, title, width / 2, 14, Config.color());
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private static class HueSlider extends AbstractSliderButton {
		HueSlider(int x, int y, int width) {
			super(x, y, width, 20, Component.empty(), Config.hue() / 360.0);
			updateMessage();
		}

		@Override
		protected void updateMessage() {
			setMessage(Component.literal("Kolor karty: " + Config.hue() + "°"));
		}

		@Override
		protected void applyValue() {
			Config.set("hue", (int) Math.round(value * 360));
		}
	}
}
