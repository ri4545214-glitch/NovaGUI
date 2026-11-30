package dev.novagui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;

public final class NovaScreen extends Screen {
    private enum Tab { MODULES, COMBAT, EXTRAS, APPEARANCE, SETTINGS, CONFIG }
    private Tab tab = Tab.MODULES;
    private long openedAt = System.currentTimeMillis();
    private boolean dragging;
    private int dragX, dragY;
    private int panelX = 0, panelY = 0;
    private boolean initialized;

    private static final int BG = 0xF0101420;
    private static final int PANEL = 0xFF171E2D;
    private static final int PANEL_2 = 0xFF202A3D;
    private static final int TEXT = 0xFFF0F4FC;
    private static final int MUTED = 0xFF9AA8BD;

    public NovaScreen() {
        super(Component.literal("NovaGUI"));
    }

    @Override
    protected void init() {
        super.init();
        if (!initialized) {
            panelX = (width - 520) / 2;
            panelY = (height - 330) / 2;
            initialized = true;
        }
    }

    private int accent() { return NovaConfig.accent; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0x99060A12);
        if (NovaConfig.particles) drawAmbientParticles(g);

        float progress = NovaConfig.animations
                ? Math.min(1f, (System.currentTimeMillis() - openedAt) / (180f / NovaConfig.animationSpeed))
                : 1f;
        int w = (int)(520 * ease(progress));
        int h = (int)(330 * ease(progress));
        int x = panelX + (520 - w) / 2;
        int y = panelY + (330 - h) / 2;

        g.fill(x, y, x + w, y + h, BG);
        g.fill(x, y, x + w, y + 3, accent());
        g.fill(x, y + 3, x + 142, y + h, PANEL);
        g.fill(x + 142, y + 3, x + w, y + h, 0xFF111824);

        g.drawString(font, "NOVA", x + 18, y + 18, TEXT, false);
        g.drawString(font, "CLIENT  /  1.21.11", x + 18, y + 31, MUTED, false);
        drawNav(g, x, y, mouseX, mouseY);

        g.drawString(font, tabTitle(), x + 164, y + 22, TEXT, false);
        g.drawString(font, "Customize your client experience", x + 164, y + 36, MUTED, false);

        switch (tab) {
            case MODULES -> drawModules(g, x, y, mouseX, mouseY);
            case COMBAT -> drawCombat(g, x, y, mouseX, mouseY);
            case EXTRAS -> drawExtras(g, x, y);
            case APPEARANCE -> drawAppearance(g, x, y, mouseX, mouseY);
            case SETTINGS -> drawSettings(g, x, y, mouseX, mouseY);
            case CONFIG -> drawConfig(g, x, y, mouseX, mouseY);
        }
        g.drawString(font, "RIGHT SHIFT  •  CLOSE", x + 350, y + 310, MUTED, false);
    }

    private float ease(float t) { return 1f - (1f - t) * (1f - t) * (1f - t); }

    private String tabTitle() {
        return switch (tab) {
            case MODULES -> "Modules";
            case COMBAT -> "Combat";
            case EXTRAS -> "Extra modules";
            case APPEARANCE -> "Appearance";
            case SETTINGS -> "Settings";
            case CONFIG -> "Configuration";
        };
    }

    private void drawNav(GuiGraphics g, int x, int y, int mx, int my) {
        String[] names = {"Modules", "Combat", "Extras", "Appearance", "Settings", "Config"};
        Tab[] tabs = Tab.values();
        for (int i = 0; i < names.length; i++) {
            int yy = y + 65 + i * 31;
            boolean active = tab == tabs[i];
            if (active || inside(mx, my, x + 10, yy - 5, 122, 25)) {
                g.fill(x + 10, yy - 5, x + 132, yy + 20, active ? 0xFF29364C : PANEL_2);
                if (active) g.fill(x + 10, yy - 5, x + 13, yy + 20, accent());
            }
            g.drawString(font, names[i], x + 23, yy + 3, active ? TEXT : MUTED, false);
        }
        g.fill(x + 15, y + 285, x + 127, y + 286, 0xFF303A4B);
        g.drawString(font, "NovaGUI  v1.0.0", x + 18, y + 297, MUTED, false);
    }


    private void drawAmbientParticles(GuiGraphics g) {
        long t = System.currentTimeMillis();
        for (int i = 0; i < 24; i++) {
            int px = (int)((i * 97L + (t / 45L) * (1 + i % 3)) % Math.max(1, width));
            int py = (int)((i * 53L + (t / 70L) * (1 + i % 2)) % Math.max(1, height));
            int alpha = 35 + (int)(25 * (0.5 + 0.5 * Math.sin(t / 500.0 + i)));
            g.fill(px, py, px + 2, py + 2, (alpha << 24) | (accent() & 0x00FFFFFF));
        }
    }

    private void drawExtras(GuiGraphics g, int x, int y) {
        g.drawString(font, "VISUAL & QUALITY-OF-LIFE MODULES", x + 164, y + 49, MUTED, false);
        String[] names = {"Direction HUD", "World clock", "Armor status", "Effect count", "Target info",
                "Keystrokes", "World info", "Motion readout", "Extra coordinates", "Animated watermark"};
        boolean[] values = {NovaConfig.extraDirection, NovaConfig.extraClock, NovaConfig.extraArmor,
                NovaConfig.extraEffects, NovaConfig.extraTarget, NovaConfig.extraKeys, NovaConfig.extraWorld,
                NovaConfig.extraSpeed, NovaConfig.extraCoords, NovaConfig.extraWatermark};
        for (int i = 0; i < names.length; i++) {
            int col = i / 5, row = i % 5;
            int bx = x + 164 + col * 164, by = y + 66 + row * 43;
            g.fill(bx, by, bx + 154, by + 35, PANEL);
            g.drawString(font, names[i], bx + 7, by + 12, TEXT, false);
            boolean on = values[i];
            g.fill(bx + 119, by + 10, bx + 145, by + 25, on ? accent() : 0xFF3B4658);
            g.fill(bx + (on ? 135 : 121), by + 12, bx + (on ? 143 : 129), by + 23, 0xFFFFFFFF);
        }
        g.drawString(font, "10 extra modules • saved automatically", x + 164, y + 292, MUTED, false);
    }

    private void drawCombat(GuiGraphics g, int x, int y, int mx, int my) {
        g.drawString(font, "VISUALS", x + 164, y + 48, MUTED, false);
        g.drawString(font, "COMBAT ASSIST", x + 330, y + 48, MUTED, false);

        drawSmallToggle(g, x + 164, y + 62, "Entity ESP", NovaConfig.esp, mx, my, 10);
        drawSmallToggle(g, x + 164, y + 96, "Players", NovaConfig.espPlayers, mx, my, 11);
        drawSmallToggle(g, x + 164, y + 130, "Mobs", NovaConfig.espMobs, mx, my, 12);
        drawSmallToggle(g, x + 164, y + 164, "2D boxes", NovaConfig.esp2d, mx, my, 13);
        drawSmallToggle(g, x + 164, y + 198, "3D boxes", NovaConfig.esp3d, mx, my, 14);
        drawSmallToggle(g, x + 164, y + 232, "Fancy glow", NovaConfig.espGlow, mx, my, 15);

        drawSmallToggle(g, x + 330, y + 62, "Aimbot", NovaConfig.aimbot, mx, my, 20);
        drawSmallToggle(g, x + 330, y + 96, "Auto mace", NovaConfig.autoMace, mx, my, 21);
        drawSmallToggle(g, x + 330, y + 130, "Shield breaker", NovaConfig.shieldBreaker, mx, my, 22);
        drawSmallToggle(g, x + 330, y + 164, "Mace aim", NovaConfig.maceAim, mx, my, 23);
        drawSmallToggle(g, x + 330, y + 198, "Theme color", NovaConfig.espThemeColor, mx, my, 24);
        drawSmallToggle(g, x + 330, y + 232, "Ignore invisible", NovaConfig.espIgnoreInvisible, mx, my, 25);

        g.drawString(font, "ESP " + NovaConfig.espRange, x + 164, y + 273, TEXT, false);
        g.fill(x + 236, y + 266, x + 258, y + 287, PANEL_2);
        g.drawString(font, "-", x + 244, y + 272, TEXT, false);
        g.fill(x + 264, y + 266, x + 286, y + 287, PANEL_2);
        g.drawString(font, "+", x + 271, y + 272, TEXT, false);

        g.drawString(font, "Target " + NovaConfig.combatRange, x + 330, y + 273, TEXT, false);
        g.drawString(font, "Fair-play guard auto-disables restricted modules on servers", x + 164, y + 298, MUTED, false);
        g.fill(x + 414, y + 266, x + 436, y + 287, PANEL_2);
        g.drawString(font, "-", x + 422, y + 272, TEXT, false);
        g.fill(x + 442, y + 266, x + 464, y + 287, PANEL_2);
        g.drawString(font, "+", x + 449, y + 272, TEXT, false);
    }

    private void drawSmallToggle(GuiGraphics g, int x, int y, String title, boolean enabled, int mx, int my, int id) {
        g.fill(x, y, x + 156, y + 30, PANEL);
        g.drawString(font, title, x + 8, y + 10, TEXT, false);
        g.fill(x + 125, y + 8, x + 148, y + 22, enabled ? accent() : 0xFF3B4658);
        g.fill(x + (enabled ? 138 : 127), y + 10, x + (enabled ? 146 : 135), y + 20, 0xFFFFFFFF);
    }

    private void drawModules(GuiGraphics g, int x, int y, int mx, int my) {
        drawToggle(g, x + 164, y + 68, "HUD", "FPS, coordinates, health and hunger", NovaConfig.hud, mx, my, 0);
        drawToggle(g, x + 164, y + 119, "Sprint", "Auto-sprint while moving forward", NovaConfig.sprint, mx, my, 1);
        drawToggle(g, x + 164, y + 170, "Fullbright", "Set gamma to maximum while enabled", NovaConfig.fullbright, mx, my, 2);
        drawToggle(g, x + 164, y + 221, "Speed HUD", "Show live movement speed in blocks/sec", NovaConfig.hudSpeed, mx, my, 3);
        int active = (NovaConfig.hud ? 1 : 0) + (NovaConfig.sprint ? 1 : 0)
                + (NovaConfig.fullbright ? 1 : 0) + (NovaConfig.hudSpeed ? 1 : 0);
        g.drawString(font, "ACTIVE OPTIONS  " + active + " / 4", x + 164, y + 281, MUTED, false);
    }

    private void drawToggle(GuiGraphics g, int x, int y, String title, String desc, boolean enabled, int mx, int my, int id) {
        g.fill(x, y, x + 326, y + 42, PANEL);
        g.drawString(font, title, x + 12, y + 8, TEXT, false);
        g.drawString(font, desc, x + 12, y + 22, MUTED, false);
        int sx = x + 282, sy = y + 13;
        g.fill(sx, sy, sx + 32, sy + 16, enabled ? accent() : 0xFF3B4658);
        g.fill(sx + (enabled ? 18 : 2), sy + 2, sx + (enabled ? 30 : 14), sy + 14, 0xFFFFFFFF);
    }

    private void drawAppearance(GuiGraphics g, int x, int y, int mx, int my) {
        g.drawString(font, "ACCENT COLOR", x + 164, y + 66, MUTED, false);
        drawColorWheel(g, x + 248, y + 148, 65, mx, my);
        g.fill(x + 164, y + 244, x + 198, y + 266, accent());
        g.drawString(font, String.format("#%06X", accent() & 0xFFFFFF), x + 207, y + 251, TEXT, false);
        g.drawString(font, "Click the wheel to choose a color", x + 164, y + 282, MUTED, false);
        String[] presets = {"Blue", "Purple", "Red", "Green", "Orange", "Pink"};
        for (int i = 0; i < presets.length; i++) {
            int px = x + 164 + (i % 3) * 108;
            int py = y + 82 + (i / 3) * 28;
            int c = presetColor(i);
            g.fill(px, py, px + 96, py + 21, PANEL_2);
            g.fill(px + 5, py + 5, px + 16, py + 16, c);
            g.drawString(font, presets[i], px + 22, py + 7, TEXT, false);
        }
    }

    private int presetColor(int i) {
        return switch (i) {
            case 0 -> 0xFF3296FF; case 1 -> 0xFF9B6BFF; case 2 -> 0xFFFF5364;
            case 3 -> 0xFF35D18A; case 4 -> 0xFFFFA34D; default -> 0xFFFF70B8;
        };
    }

    private void drawColorWheel(GuiGraphics g, int cx, int cy, int radius, int mx, int my) {
        for (int yy = -radius; yy <= radius; yy++) {
            for (int xx = -radius; xx <= radius; xx++) {
                double d = Math.sqrt(xx * xx + yy * yy);
                if (d <= radius) {
                    float hue = (float)((Math.atan2(yy, xx) / (Math.PI * 2) + 1) % 1);
                    float sat = (float)(d / radius);
                    int rgb = Color.HSBtoRGB(hue, sat, 1f) | 0xFF000000;
                    g.fill(cx + xx, cy + yy, cx + xx + 1, cy + yy + 1, rgb);
                }
            }
        }
        g.fill(cx - 4, cy - 4, cx + 5, cy + 5, 0xFFFFFFFF);
        g.fill(cx - 2, cy - 2, cx + 3, cy + 3, accent());
    }

    private void drawSettings(GuiGraphics g, int x, int y, int mx, int my) {
        drawSetting(g, x, y, "GUI animations", "Smooth opening and transitions", NovaConfig.animations, 0, mx, my);
        drawSetting(g, x, y, "Particles", "Decorative interface particles", NovaConfig.particles, 1, mx, my);
        drawSetting(g, x, y, "Background blur", "Enable the optional blur effect", NovaConfig.blur, 2, mx, my);
        g.drawString(font, "Animation speed", x + 164, y + 244, TEXT, false);
        g.drawString(font, String.format("%.2fx", NovaConfig.animationSpeed), x + 420, y + 244, MUTED, false);
        g.fill(x + 164, y + 263, x + 466, y + 268, PANEL_2);
        g.fill(x + 164, y + 263, x + 164 + (int)(302 * ((NovaConfig.animationSpeed - .25f) / 2.25f)), y + 268, accent());
    }

    private void drawSetting(GuiGraphics g, int x, int y, String title, String desc, boolean value, int id, int mx, int my) {
        int yy = y + 68 + id * 52;
        g.fill(x + 164, yy, x + 490, yy + 42, PANEL);
        g.drawString(font, title, x + 176, yy + 8, TEXT, false);
        g.drawString(font, desc, x + 176, yy + 22, MUTED, false);
        int sx = x + 446, sy = yy + 13;
        g.fill(sx, sy, sx + 32, sy + 16, value ? accent() : 0xFF3B4658);
        g.fill(sx + (value ? 18 : 2), sy + 2, sx + (value ? 30 : 14), sy + 14, 0xFFFFFFFF);
    }

    private void drawConfig(GuiGraphics g, int x, int y, int mx, int my) {
        g.fill(x + 164, y + 70, x + 490, y + 124, PANEL);
        g.drawString(font, "Default profile", x + 178, y + 83, TEXT, false);
        g.drawString(font, "novagui.json", x + 178, y + 99, MUTED, false);
        g.fill(x + 164, y + 145, x + 310, y + 177, accent());
        g.drawString(font, "SAVE CONFIG", x + 195, y + 157, 0xFFFFFFFF, false);
        g.fill(x + 326, y + 145, x + 490, y + 177, PANEL_2);
        g.drawString(font, "RESET DEFAULTS", x + 351, y + 157, TEXT, false);
        g.drawString(font, "Configuration is stored in .minecraft/config/", x + 164, y + 210, MUTED, false);
        g.drawString(font, "Your settings load automatically next launch.", x + 164, y + 226, MUTED, false);
    }

    private boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        double mouseX = click.x(), mouseY = click.y();
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        int x = panelX, y = panelY;
        if (inside(mouseX, mouseY, x, y, 520, 42)) {
            dragging = true; dragX = (int)mouseX - panelX; dragY = (int)mouseY - panelY; return true;
        }
        for (int i = 0; i < 6; i++) {
            if (inside(mouseX, mouseY, x + 10, y + 60 + i * 31, 122, 31)) {
                tab = Tab.values()[i]; return true;
            }
        }

        if (tab == Tab.EXTRAS) {
            if (inside(mouseX,mouseY,x+164,y+66,154,35)) NovaConfig.extraDirection=!NovaConfig.extraDirection;
            if (inside(mouseX,mouseY,x+164,y+109,154,35)) NovaConfig.extraClock=!NovaConfig.extraClock;
            if (inside(mouseX,mouseY,x+164,y+152,154,35)) NovaConfig.extraArmor=!NovaConfig.extraArmor;
            if (inside(mouseX,mouseY,x+164,y+195,154,35)) NovaConfig.extraEffects=!NovaConfig.extraEffects;
            if (inside(mouseX,mouseY,x+164,y+238,154,35)) NovaConfig.extraTarget=!NovaConfig.extraTarget;
            if (inside(mouseX,mouseY,x+328,y+66,154,35)) NovaConfig.extraKeys=!NovaConfig.extraKeys;
            if (inside(mouseX,mouseY,x+328,y+109,154,35)) NovaConfig.extraWorld=!NovaConfig.extraWorld;
            if (inside(mouseX,mouseY,x+328,y+152,154,35)) NovaConfig.extraSpeed=!NovaConfig.extraSpeed;
            if (inside(mouseX,mouseY,x+328,y+195,154,35)) NovaConfig.extraCoords=!NovaConfig.extraCoords;
            if (inside(mouseX,mouseY,x+328,y+238,154,35)) NovaConfig.extraWatermark=!NovaConfig.extraWatermark;
            NovaConfig.save();
        } else if (tab == Tab.COMBAT) {
            if (inside(mouseX, mouseY, x + 164, y + 62, 156, 30)) NovaConfig.esp = !NovaConfig.esp;
            if (inside(mouseX, mouseY, x + 164, y + 96, 156, 30)) NovaConfig.espPlayers = !NovaConfig.espPlayers;
            if (inside(mouseX, mouseY, x + 164, y + 130, 156, 30)) NovaConfig.espMobs = !NovaConfig.espMobs;
            if (inside(mouseX, mouseY, x + 164, y + 164, 156, 30)) NovaConfig.esp2d = !NovaConfig.esp2d;
            if (inside(mouseX, mouseY, x + 164, y + 198, 156, 30)) NovaConfig.esp3d = !NovaConfig.esp3d;
            if (inside(mouseX, mouseY, x + 164, y + 232, 156, 30)) NovaConfig.espGlow = !NovaConfig.espGlow;

            if (inside(mouseX, mouseY, x + 330, y + 62, 156, 30)) NovaConfig.aimbot = !NovaConfig.aimbot;
            if (inside(mouseX, mouseY, x + 330, y + 96, 156, 30)) NovaConfig.autoMace = !NovaConfig.autoMace;
            if (inside(mouseX, mouseY, x + 330, y + 130, 156, 30)) NovaConfig.shieldBreaker = !NovaConfig.shieldBreaker;
            if (inside(mouseX, mouseY, x + 330, y + 164, 156, 30)) NovaConfig.maceAim = !NovaConfig.maceAim;
            if (inside(mouseX, mouseY, x + 330, y + 198, 156, 30)) NovaConfig.espThemeColor = !NovaConfig.espThemeColor;
            if (inside(mouseX, mouseY, x + 330, y + 232, 156, 30)) NovaConfig.espIgnoreInvisible = !NovaConfig.espIgnoreInvisible;

            if (inside(mouseX, mouseY, x + 236, y + 266, 22, 21)) NovaConfig.espRange = Math.max(8, NovaConfig.espRange - 8);
            if (inside(mouseX, mouseY, x + 264, y + 266, 22, 21)) NovaConfig.espRange = Math.min(128, NovaConfig.espRange + 8);
            if (inside(mouseX, mouseY, x + 414, y + 266, 22, 21)) NovaConfig.combatRange = Math.max(3, NovaConfig.combatRange - 1);
            if (inside(mouseX, mouseY, x + 442, y + 266, 22, 21)) NovaConfig.combatRange = Math.min(12, NovaConfig.combatRange + 1);
            NovaConfig.save();
        } else if (tab == Tab.MODULES) {
            if (inside(mouseX, mouseY, x + 164, y + 68, 326, 42)) NovaConfig.hud = !NovaConfig.hud;
            if (inside(mouseX, mouseY, x + 164, y + 119, 326, 42)) NovaConfig.sprint = !NovaConfig.sprint;
            if (inside(mouseX, mouseY, x + 164, y + 170, 326, 42)) NovaConfig.fullbright = !NovaConfig.fullbright;
            if (inside(mouseX, mouseY, x + 164, y + 221, 326, 42)) NovaConfig.hudSpeed = !NovaConfig.hudSpeed;
            NovaConfig.save();
        } else if (tab == Tab.APPEARANCE) {
            String[] names = {"Blue", "Purple", "Red", "Green", "Orange", "Pink"};
            for (int i = 0; i < 6; i++) {
                int px = x + 164 + (i % 3) * 108, py = y + 82 + (i / 3) * 28;
                if (inside(mouseX, mouseY, px, py, 96, 21)) {
                    NovaConfig.accent = presetColor(i); NovaConfig.preset = names[i]; NovaConfig.save(); return true;
                }
            }
            int cx = x + 248, cy = y + 148;
            int dx = (int)mouseX - cx, dy = (int)mouseY - cy;
            if (dx * dx + dy * dy <= 65 * 65) {
                float hue = (float)((Math.atan2(dy, dx) / (Math.PI * 2) + 1) % 1);
                float sat = Math.min(1f, (float)Math.sqrt(dx * dx + dy * dy) / 65f);
                NovaConfig.accent = Color.HSBtoRGB(hue, sat, 1f) | 0xFF000000;
                NovaConfig.preset = "Custom"; NovaConfig.save(); return true;
            }
        } else if (tab == Tab.SETTINGS) {
            if (inside(mouseX, mouseY, x + 164, y + 68, 326, 42)) NovaConfig.animations = !NovaConfig.animations;
            if (inside(mouseX, mouseY, x + 164, y + 120, 326, 42)) NovaConfig.particles = !NovaConfig.particles;
            if (inside(mouseX, mouseY, x + 164, y + 172, 326, 42)) NovaConfig.blur = !NovaConfig.blur;
            if (inside(mouseX, mouseY, x + 164, y + 252, 302, 24)) {
                NovaConfig.animationSpeed = Math.max(.25f, Math.min(2.5f, .25f + ((float)mouseX - (x + 164)) / 302f * 2.25f));
            }
            NovaConfig.save();
        } else if (tab == Tab.CONFIG) {
            if (inside(mouseX, mouseY, x + 164, y + 145, 146, 32)) NovaConfig.save();
            if (inside(mouseX, mouseY, x + 326, y + 145, 164, 32)) {
                NovaConfig.accent = 0xFF3296FF; NovaConfig.preset = "Blue";
                NovaConfig.animations = true; NovaConfig.particles = true; NovaConfig.blur = false;
                NovaConfig.animationSpeed = 1f; NovaConfig.hud = true; NovaConfig.sprint = false; NovaConfig.fullbright = false; NovaConfig.hudSpeed = true;
                NovaConfig.esp = false; NovaConfig.espPlayers = true; NovaConfig.espMobs = true; NovaConfig.esp2d = true; NovaConfig.esp3d = false; NovaConfig.espGlow = true; NovaConfig.espThemeColor = true; NovaConfig.espIgnoreInvisible = true; NovaConfig.espRange = 64;
                NovaConfig.aimbot = false; NovaConfig.autoMace = false; NovaConfig.shieldBreaker = false; NovaConfig.maceAim = false; NovaConfig.combatRange = 6; NovaConfig.aimSmoothness = 0.35f;
                NovaConfig.extraDirection=true; NovaConfig.extraClock=false; NovaConfig.extraArmor=true; NovaConfig.extraEffects=false; NovaConfig.extraTarget=true;
                NovaConfig.extraKeys=false; NovaConfig.extraWorld=false; NovaConfig.extraSpeed=false; NovaConfig.extraCoords=false; NovaConfig.extraWatermark=true;
                NovaConfig.save();
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent click, double offsetX, double offsetY) {
        if (dragging) {
            double mouseX = click.x() + offsetX, mouseY = click.y() + offsetY;
            panelX = Math.max(0, Math.min(width - 520, (int)mouseX - this.dragX));
            panelY = Math.max(0, Math.min(height - 330, (int)mouseY - this.dragY));
            return true;
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent click) {
        dragging = false;
        return super.mouseReleased(click);
    }

    @Override
    public boolean keyPressed(KeyEvent keyEvent) {
        if (keyEvent.key() == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        return super.keyPressed(keyEvent);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void onClose() {
        NovaConfig.save();
        super.onClose();
    }
}
