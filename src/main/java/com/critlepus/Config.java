package com.critlepus;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public static final String[] COLOR_NAMES = {"White", "Red", "Gold", "Yellow", "Green", "Aqua", "Pink"};
    public static final int[] COLORS = {0xFFFFFF, 0xFF5555, 0xFFAA00, 0xFFFF55, 0x55FF55, 0x55FFFF, 0xFF55FF};
    public static final String[] STYLE_NAMES = {"Normal", "Bold", "Italic", "Bold Italic"};

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config instance;

    // Item names to look for (case-insensitive, "contains")
    public String critName = "Critical";
    public String lepusName = "Lepus";
    public int critMax = 10;
    public int lepusSeconds = 15;

    public boolean critEnabled = true;
    public boolean lepusEnabled = true;
    public boolean playersOnly = true;
    public boolean background = true;
    public int style = 1;

    // Positions are fractions of the screen (0..1)
    public float critX = 0.02f, critY = 0.40f, critScale = 1.0f;
    public int critColor = 2;
    public float lepusX = 0.02f, lepusY = 0.48f, lepusScale = 1.0f;
    public int lepusColor = 5;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("critlepus.json");
    }

    public static Config get() {
        if (instance == null) load();
        return instance;
    }

    public static void load() {
        try {
            Path f = file();
            if (Files.exists(f)) instance = GSON.fromJson(Files.readString(f), Config.class);
        } catch (Exception ignored) {
        }
        if (instance == null) instance = new Config();
    }

    public static void save() {
        try {
            Files.writeString(file(), GSON.toJson(get()));
        } catch (Exception ignored) {
        }
    }
}
