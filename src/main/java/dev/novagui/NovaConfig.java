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
    public static boolean hudSpeed = true;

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

    public static boolean aimbot = false;
    public static boolean autoMace = false;
    public static boolean shieldBreaker = false;
    public static boolean maceAim = false;
    public static int combatRange = 6;
    public static float aimSmoothness = 0.35f;
    public static boolean extraDirection = true, extraClock = false, extraArmor = true, extraEffects = false, extraTarget = true;
    public static boolean extraKeys = false, extraWorld = false, extraSpeed = false, extraCoords = false, extraWatermark = true;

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
                hudSpeed = data.hudSpeed;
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
                aimbot = data.aimbot;
                autoMace = data.autoMace;
                shieldBreaker = data.shieldBreaker;
                maceAim = data.maceAim;
                combatRange = Math.max(3, Math.min(12, data.combatRange));
                aimSmoothness = Math.max(0.10f, Math.min(1.0f, data.aimSmoothness));
                extraDirection=data.extraDirection; extraClock=data.extraClock; extraArmor=data.extraArmor; extraEffects=data.extraEffects; extraTarget=data.extraTarget;
                extraKeys=data.extraKeys; extraWorld=data.extraWorld; extraSpeed=data.extraSpeed; extraCoords=data.extraCoords; extraWatermark=data.extraWatermark;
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
        boolean hudSpeed = NovaConfig.hudSpeed;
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
        boolean aimbot = NovaConfig.aimbot;
        boolean autoMace = NovaConfig.autoMace;
        boolean shieldBreaker = NovaConfig.shieldBreaker;
        boolean maceAim = NovaConfig.maceAim;
        int combatRange = NovaConfig.combatRange;
        float aimSmoothness = NovaConfig.aimSmoothness;
        boolean extraDirection=NovaConfig.extraDirection, extraClock=NovaConfig.extraClock, extraArmor=NovaConfig.extraArmor, extraEffects=NovaConfig.extraEffects, extraTarget=NovaConfig.extraTarget;
        boolean extraKeys=NovaConfig.extraKeys, extraWorld=NovaConfig.extraWorld, extraSpeed=NovaConfig.extraSpeed, extraCoords=NovaConfig.extraCoords, extraWatermark=NovaConfig.extraWatermark;
    }
}
