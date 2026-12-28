package pl.pvppack;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.fabricmc.loader.api.FabricLoader;

public final class Config {
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pvppack.properties");
	private static final Properties P = new Properties();

	static {
		if (Files.exists(FILE)) {
			try (var in = Files.newInputStream(FILE)) {
				P.load(in);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	public static boolean on(String key) {
		return Boolean.parseBoolean(P.getProperty(key, "true"));
	}

	public static int style() {
		try {
			return Math.floorMod(Integer.parseInt(P.getProperty("style", "0")), 4);
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	public static int hue() {
		try {
			return Math.clamp(Integer.parseInt(P.getProperty("hue", "40")), 0, 360);
		} catch (NumberFormatException e) {
			return 40;
		}
	}

	public static int color() {
		return 0xFF000000 | java.awt.Color.HSBtoRGB(hue() / 360.0F, 0.85F, 1.0F);
	}

	public static void set(String key, Object value) {
		P.setProperty(key, String.valueOf(value));
		try (var out = Files.newOutputStream(FILE)) {
			P.store(out, "PvP Pack");
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
