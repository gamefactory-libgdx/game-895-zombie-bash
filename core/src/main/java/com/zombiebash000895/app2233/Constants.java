package com.zombiebash000895.app2233;

public class Constants {

    // ── World dimensions ──────────────────────────────────────────────────────
    public static final float WORLD_WIDTH  = 480f;
    public static final float WORLD_HEIGHT = 854f;

    // ── Color palette (hex strings for Color.valueOf) ─────────────────────────
    public static final String COLOR_BG        = "#1A0A2E"; // Deep Crypt Purple
    public static final String COLOR_GROUND    = "#2D5016"; // Rotting Moss Green
    public static final String COLOR_DANGER    = "#8B2500"; // Dried Blood Red
    public static final String COLOR_PRIMARY   = "#C8A838"; // Grave-Lamp Gold
    public static final String COLOR_ACCENT    = "#7DFFD4"; // Ghost Teal
    public static final String COLOR_FLASH     = "#FF6B1A"; // Shovel Strike Orange

    // ── Gameplay ──────────────────────────────────────────────────────────────
    public static final int   MAX_LIVES            = 3;
    public static final int   HOLES_PER_LEVEL      = 7;
    public static final int   ROUNDS_PER_LEVEL     = 5;
    public static final float ZOMBIE_POP_DURATION  = 1.8f;   // seconds zombie stays up
    public static final float GHOST_POP_DURATION   = 1.5f;   // seconds ghost stays up
    public static final float ZOMBIE_SPAWN_INTERVAL = 1.2f;  // seconds between spawns
    public static final float SPAWN_INTERVAL_MIN   = 0.4f;   // fastest spawn interval
    public static final float SPAWN_SPEED_UP       = 0.05f;  // reduce interval each round

    // ── Scoring ───────────────────────────────────────────────────────────────
    public static final int SCORE_ZOMBIE_HIT   = 10;
    public static final int SCORE_ZOMBIE_COMBO = 5;   // bonus per combo hit
    public static final int SCORE_BOSS_ROUND   = 100;

    // ── Boss ──────────────────────────────────────────────────────────────────
    public static final int   BOSS_HP              = 3;
    public static final float BOSS_APPEAR_INTERVAL = 8f;  // every N rounds boss appears
    public static final float BOSS_VISIBLE_DURATION = 3f;

    // ── Graveyard levels ──────────────────────────────────────────────────────
    public static final int LEVEL_VILLAGE  = 0;
    public static final int LEVEL_MANSION  = 1;
    public static final int LEVEL_CRYPT    = 2;

    // ── Mansion & Crypt unlock thresholds ────────────────────────────────────
    public static final int UNLOCK_MANSION_SCORE = 200;
    public static final int UNLOCK_CRYPT_SCORE   = 500;

    // ── Button sizes ─────────────────────────────────────────────────────────
    public static final float BTN_W_MAIN   = 280f;
    public static final float BTN_H_MAIN   = 64f;
    public static final float BTN_W_STD    = 280f;
    public static final float BTN_H_STD    = 56f;
    public static final float BTN_W_SMALL  = 120f;
    public static final float BTN_H_SMALL  = 44f;
    public static final float BTN_ROUND    = 56f;

    // ── HUD ───────────────────────────────────────────────────────────────────
    public static final float HUD_HEART_SIZE = 28f;
    public static final float HUD_HEART_PAD  = 6f;
    public static final float HUD_PADDING    = 16f;

    // ── Fonts ─────────────────────────────────────────────────────────────────
    public static final String FONT_TITLE = "fonts/Skeleboom.ttf";
    public static final String FONT_BODY  = "fonts/Iomanoid.otf";

    public static final int FONT_SIZE_TITLE  = 52;
    public static final int FONT_SIZE_SCORE  = 40;
    public static final int FONT_SIZE_BODY   = 26;
    public static final int FONT_SIZE_SMALL  = 18;
    public static final int FONT_SIZE_HUD    = 22;

    // ── SharedPreferences keys ────────────────────────────────────────────────
    public static final String PREFS_NAME         = "ZombieBashPrefs";
    public static final String PREF_HIGH_SCORE    = "highScore";
    public static final String PREF_MUSIC         = "musicEnabled";
    public static final String PREF_SFX           = "sfxEnabled";
    public static final String PREF_VIBRATION     = "vibrationEnabled";
    public static final String PREF_UNLOCKED_LVLS = "unlockedLevels";
    public static final String PREF_SELECTED_LVL  = "selectedLevel";
    public static final String PREF_SKIN          = "selectedSkin";

    // ── Leaderboard ───────────────────────────────────────────────────────────
    public static final int    LEADERBOARD_SIZE   = 10;
    public static final String PREF_LB_SCORE      = "lb_score_";
    public static final String PREF_LB_NAME       = "lb_name_";
}
