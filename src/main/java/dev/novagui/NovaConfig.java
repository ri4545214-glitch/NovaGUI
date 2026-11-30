package dev.novagui;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class NovaConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("novagui.json");

    public static int accent = 0xFF3296FF;
    public static String preset = "Blue";
    public static boolean animations = true;
    public static boolean particles = true;
    public static boolean blur = false;
    public static float animationSpeed = 1.0f;
    public static boolean hud = true;
    public static boolean sprint = false;
    public static boolean fullbright = false;

    public static boolean esp = false;
    public static boolean espPlayers = true;
    public static boolean espMobs = true;
    public static boolean esp2d = true;
    public static boolean esp3d = false;
    public static boolean espGlow = true;
    public static boolean espNames = true;
    public static boolean espThemeColor = true;
    public static boolean espIgnoreInvisible = true;
    public static int espRange = 64;

    private NovaConfig() {}

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(new Data(), writer);
            }
        } catch (Exception exception) {
            System.err.println("[NovaGUI] Could not save config: " + exception.getMessage());
        }
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader reader = Files.newBufferedReader(FILE)) {
            Data data = GSON.fromJson(reader, Data.class);
            if (data != null) {
                accent = data.accent;
                preset = data.preset == null ? "Custom" : data.preset;
                animations = data.animations;
                particles = data.particles;
                blur = data.blur;
                animationSpeed = Math.max(0.25f, Math.min(2.5f, data.animationSpeed));
                hud = data.hud;
                sprint = data.sprint;
                fullbright = data.fullbright;
                esp = data.esp;
                espPlayers = data.espPlayers;
                espMobs = data.espMobs;
                esp2d = data.esp2d;
                esp3d = data.esp3d;
                espGlow = data.espGlow;
                espNames = data.espNames;
                espThemeColor = data.espThemeColor;
                espIgnoreInvisible = data.espIgnoreInvisible;
                espRange = Math.max(8, Math.min(128, data.espRange));
            }
        } catch (Exception exception) {
            System.err.println("[NovaGUI] Could not load config: " + exception.getMessage());
        }
    }

    private static final class Data {
        int accent = NovaConfig.accent;
        String preset = NovaConfig.preset;
        boolean animations = NovaConfig.animations;
        boolean particles = NovaConfig.particles;
        boolean blur = NovaConfig.blur;
        float animationSpeed = NovaConfig.animationSpeed;
        boolean hud = NovaConfig.hud;
        boolean sprint = NovaConfig.sprint;
        boolean fullbright = NovaConfig.fullbright;
        boolean esp = NovaConfig.esp;
        boolean espPlayers = NovaConfig.espPlayers;
        boolean espMobs = NovaConfig.espMobs;
        boolean esp2d = NovaConfig.esp2d;
        boolean esp3d = NovaConfig.esp3d;
        boolean espGlow = NovaConfig.espGlow;
        boolean espNames = NovaConfig.espNames;
        boolean espThemeColor = NovaConfig.espThemeColor;
        boolean espIgnoreInvisible = NovaConfig.espIgnoreInvisible;
        int espRange = NovaConfig.espRange;
    }
}
