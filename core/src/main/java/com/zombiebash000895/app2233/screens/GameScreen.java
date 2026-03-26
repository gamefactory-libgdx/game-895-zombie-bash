package com.zombiebash000895.app2233.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.zombiebash000895.app2233.Constants;
import com.zombiebash000895.app2233.MainGame;
import com.zombiebash000895.app2233.UiFactory;

public class GameScreen implements Screen {

    // ── Hole layout — 7 holes in 3-2-2 grid ──────────────────────────────────
    private static final int   NUM_HOLES = 7;
    // Center X of each hole (world units)
    private static final float[] HOLE_CX = {80f, 240f, 400f, 155f, 325f, 80f, 400f};
    // Center Y of each hole (world units, 0=bottom)
    private static final float[] HOLE_CY = {220f, 220f, 220f, 365f, 365f, 495f, 495f};
    private static final float HOLE_TAP_RADIUS = 60f;  // tap detection radius around hole
    private static final float SPRITE_W = 70f;
    private static final float SPRITE_H = 80f;

    // ── Hole states ───────────────────────────────────────────────────────────
    private static final int STATE_EMPTY  = 0;
    private static final int STATE_ZOMBIE = 1;
    private static final int STATE_GHOST  = 2;
    private static final int STATE_BOSS   = 3;

    // ── Asset paths ───────────────────────────────────────────────────────────
    private static final String ZOMBIE_TEX = "sprites/character/Pawn_Idle.png";
    private static final String GHOST_TEX  = "sprites/character/Archer_Idle.png";
    private static final String BOSS_TEX   = "sprites/character/Warrior_Idle.png";
    private static final String LIFE_TEX   = "sprites/ui/lifes.png";

    // ── Background depends on selected level ──────────────────────────────────
    private static final String[] LEVEL_BG = {
            "ui/village.png",   // LEVEL_VILLAGE = 0
            "ui/mansion.png",   // LEVEL_MANSION = 1
            "ui/crypt.png"      // LEVEL_CRYPT   = 2
    };

    // ── Game state ────────────────────────────────────────────────────────────
    private int   score;
    private int   lives;
    private int   combo;
    private int   round;          // 1–5 normal, 6 = boss round
    private int   zombiesHit;     // hits this round
    private int   zombiesTarget;  // target hits to complete round
    private int   bossHp;
    private boolean bossRound;
    private boolean gameOver;
    private boolean levelComplete;

    // ── Hole arrays ───────────────────────────────────────────────────────────
    private final int[]   holeState = new int[NUM_HOLES];
    private final float[] holeTimer = new float[NUM_HOLES];
    private final float[] popOffset = new float[NUM_HOLES]; // animation: 0=hidden, 1=fully visible

    // ── Timers ────────────────────────────────────────────────────────────────
    private float spawnTimer;
    private float roundTransitionTimer;   // pause between rounds
    private boolean roundTransitioning;

    // ── Flash feedback ────────────────────────────────────────────────────────
    private float hitFlashTimer;      // brief red flash on miss/ghost tap
    private float comboFlashTimer;
    private int   lastCombo;

    // ── libGDX ────────────────────────────────────────────────────────────────
    private final MainGame game;
    private OrthographicCamera camera;
    private StretchViewport viewport;
    private Stage  hudStage;
    private ShapeRenderer shapeRenderer;
    private String bgPath;

    // ── HUD labels (updated each frame) ──────────────────────────────────────
    private Label scoreLbl;
    private Label roundLbl;
    private Label comboLbl;
    private Label bossHpLbl;

    public GameScreen(MainGame game) {
        this.game  = game;
        this.bgPath = LEVEL_BG[MathUtils.clamp(game.selectedLevel, 0, 2)];

        // Load assets
        loadAssets();

        // Init camera / viewport / stage
        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        hudStage = new Stage(viewport, game.batch);

        // Init game state
        resetGame();

        // Build HUD
        buildHud();

        registerInput();
        game.playMusic("sounds/music/music_gameplay.ogg");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Asset loading
    // ─────────────────────────────────────────────────────────────────────────

    private void loadAssets() {
        String[] toLoad = {bgPath, ZOMBIE_TEX, GHOST_TEX, BOSS_TEX, LIFE_TEX};
        for (String path : toLoad) {
            if (!game.manager.isLoaded(path)) {
                game.manager.load(path, Texture.class);
            }
        }
        game.manager.finishLoading();
        shapeRenderer = new ShapeRenderer();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Game state initialisation
    // ─────────────────────────────────────────────────────────────────────────

    private void resetGame() {
        score         = 0;
        lives         = Constants.MAX_LIVES;
        combo         = 0;
        round         = 1;
        zombiesHit    = 0;
        zombiesTarget = zombiesTargetForRound(round);
        bossHp        = Constants.BOSS_HP;
        bossRound     = false;
        gameOver      = false;
        levelComplete  = false;

        for (int i = 0; i < NUM_HOLES; i++) {
            holeState[i] = STATE_EMPTY;
            holeTimer[i] = 0f;
            popOffset[i] = 0f;
        }

        spawnTimer           = Constants.ZOMBIE_SPAWN_INTERVAL;
        roundTransitionTimer = 0f;
        roundTransitioning   = false;
        hitFlashTimer        = 0f;
        comboFlashTimer      = 0f;
        lastCombo            = 0;
    }

    private int zombiesTargetForRound(int r) {
        return 6 + r * 2;   // R1=8, R2=10, R3=12, R4=14, R5=16
    }

    private float spawnIntervalForRound(int r) {
        float interval = Constants.ZOMBIE_SPAWN_INTERVAL - (r - 1) * Constants.SPAWN_SPEED_UP;
        return Math.max(interval, Constants.SPAWN_INTERVAL_MIN);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // HUD construction
    // ─────────────────────────────────────────────────────────────────────────

    private void buildHud() {
        TextButton.TextButtonStyle roundStyle = UiFactory.makeRoundStyle(game.manager, game.fontHud);

        Color gold   = Color.valueOf(Constants.COLOR_PRIMARY);
        Color accent = Color.valueOf(Constants.COLOR_ACCENT);
        Color dark   = Color.valueOf(Constants.COLOR_BG);

        // PAUSE button — top-right
        // libgdxY = 854 - 20 - 44 = 790
        TextButton pauseBtn = UiFactory.makeButton("||", roundStyle,
                Constants.BTN_ROUND, Constants.BTN_ROUND);
        pauseBtn.setPosition(Constants.WORLD_WIDTH - Constants.BTN_ROUND - 16f, 790f);
        pauseBtn.setColor(gold);
        pauseBtn.getLabel().setColor(dark);
        pauseBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                if (game.sfxEnabled)
                    game.manager.get("sounds/sfx/sfx_button_click.ogg", Sound.class).play(1.0f);
                game.setScreen(new PauseScreen(game, GameScreen.this));
            }
        });
        hudStage.addActor(pauseBtn);

        // SCORE label — top-center, libgdxY ~796
        Label.LabelStyle hudStyle = new Label.LabelStyle(game.fontHud, gold);
        scoreLbl = new Label("SCORE: 0", hudStyle);
        scoreLbl.setSize(200f, 44f);
        scoreLbl.setPosition((Constants.WORLD_WIDTH - 200f) / 2f, 796f);
        scoreLbl.setAlignment(Align.center);
        hudStage.addActor(scoreLbl);

        // ROUND label — below score, libgdxY ~748
        Label.LabelStyle roundStyle2 = new Label.LabelStyle(game.fontSmall, accent);
        roundLbl = new Label("ROUND 1 / 5", roundStyle2);
        roundLbl.setSize(180f, 36f);
        roundLbl.setPosition((Constants.WORLD_WIDTH - 180f) / 2f, 748f);
        roundLbl.setAlignment(Align.center);
        hudStage.addActor(roundLbl);

        // COMBO label — below round
        Label.LabelStyle comboStyle = new Label.LabelStyle(game.fontSmall, Color.valueOf(Constants.COLOR_FLASH));
        comboLbl = new Label("", comboStyle);
        comboLbl.setSize(180f, 36f);
        comboLbl.setPosition((Constants.WORLD_WIDTH - 180f) / 2f, 710f);
        comboLbl.setAlignment(Align.center);
        hudStage.addActor(comboLbl);

        // BOSS HP label (hidden until boss round)
        Label.LabelStyle bossStyle = new Label.LabelStyle(game.fontBody, Color.valueOf(Constants.COLOR_DANGER));
        bossHpLbl = new Label("", bossStyle);
        bossHpLbl.setSize(300f, 44f);
        bossHpLbl.setPosition((Constants.WORLD_WIDTH - 300f) / 2f, 670f);
        bossHpLbl.setAlignment(Align.center);
        hudStage.addActor(bossHpLbl);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Input
    // ─────────────────────────────────────────────────────────────────────────

    private void registerInput() {
        Gdx.input.setInputProcessor(new InputMultiplexer(
            hudStage,
            new InputAdapter() {
                @Override public boolean keyDown(int keycode) {
                    if (keycode == Input.Keys.BACK) {
                        game.setScreen(new MainMenuScreen(game));
                        return true;
                    }
                    return false;
                }
            }
        ));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Game update
    // ─────────────────────────────────────────────────────────────────────────

    private void update(float delta) {
        if (gameOver || levelComplete) return;

        hitFlashTimer   = Math.max(0f, hitFlashTimer   - delta);
        comboFlashTimer = Math.max(0f, comboFlashTimer - delta);

        // Round transition pause
        if (roundTransitioning) {
            roundTransitionTimer -= delta;
            if (roundTransitionTimer <= 0f) {
                roundTransitioning = false;
                advanceRound();
            }
            return;
        }

        // Update hole timers and pop animation
        for (int i = 0; i < NUM_HOLES; i++) {
            if (holeState[i] != STATE_EMPTY) {
                holeTimer[i] -= delta;
                // Pop-up animation: first 0.2s slide in, last 0.2s slide out
                float duration = (holeState[i] == STATE_GHOST)
                        ? Constants.GHOST_POP_DURATION : Constants.ZOMBIE_POP_DURATION;
                if (holeTimer[i] > duration - 0.2f) {
                    // Sliding up
                    popOffset[i] = 1f - (holeTimer[i] - (duration - 0.2f)) / 0.2f;
                } else if (holeTimer[i] < 0.2f) {
                    // Sliding down
                    popOffset[i] = Math.max(0f, holeTimer[i] / 0.2f);
                } else {
                    popOffset[i] = 1f;
                }

                if (holeTimer[i] <= 0f) {
                    // Timed out
                    if (holeState[i] == STATE_ZOMBIE) {
                        combo = 0; // missed zombie breaks combo
                    }
                    holeState[i] = STATE_EMPTY;
                    popOffset[i] = 0f;
                }
            } else {
                popOffset[i] = 0f;
            }
        }

        // Handle touch input for hole tapping
        if (Gdx.input.justTouched()) {
            Vector3 tp = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            camera.unproject(tp);
            checkHoleTap(tp.x, tp.y);
        }

        // Spawn logic
        if (!bossRound) {
            spawnTimer -= delta;
            if (spawnTimer <= 0f) {
                spawnCreature();
                spawnTimer = spawnIntervalForRound(round);
            }
        }

        // Update HUD
        scoreLbl.setText("SCORE: " + score);
        if (!bossRound) {
            roundLbl.setText("ROUND " + round + " / " + Constants.ROUNDS_PER_LEVEL
                    + "  (" + zombiesHit + "/" + zombiesTarget + ")");
        } else {
            roundLbl.setText("BOSS ROUND!");
            bossHpLbl.setText("BOSS HP: " + bossHp + " / " + Constants.BOSS_HP);
        }
        comboLbl.setText(combo >= 2 ? "COMBO x" + combo + "!" : "");
        if (!bossRound) bossHpLbl.setText("");
    }

    private void checkHoleTap(float wx, float wy) {
        for (int i = 0; i < NUM_HOLES; i++) {
            if (holeState[i] == STATE_EMPTY) continue;
            if (popOffset[i] < 0.3f) continue; // not visible enough to tap

            float spriteTopY = HOLE_CY[i] + SPRITE_H * popOffset[i];
            float spriteMidY = HOLE_CY[i] + SPRITE_H * popOffset[i] * 0.5f;

            float dx = wx - HOLE_CX[i];
            float dy = wy - spriteMidY;
            if (dx * dx + dy * dy <= HOLE_TAP_RADIUS * HOLE_TAP_RADIUS) {
                handleHoleTap(i);
                return;
            }
        }
    }

    private void handleHoleTap(int i) {
        int state = holeState[i];

        if (state == STATE_ZOMBIE) {
            // Hit zombie
            combo++;
            int pts = Constants.SCORE_ZOMBIE_HIT + Math.max(0, combo - 1) * Constants.SCORE_ZOMBIE_COMBO;
            score += pts;
            zombiesHit++;
            holeState[i] = STATE_EMPTY;
            popOffset[i] = 0f;
            comboFlashTimer = 0.5f;
            playHit();
            vibrate(40);

            // Check round complete
            if (zombiesHit >= zombiesTarget) {
                startRoundTransition();
            }

        } else if (state == STATE_GHOST) {
            // Hit ghost — lose a life
            lives--;
            combo = 0;
            holeState[i] = STATE_EMPTY;
            popOffset[i] = 0f;
            hitFlashTimer = 0.4f;
            playHit();
            vibrate(100);

            if (lives <= 0) {
                triggerGameOver();
            }

        } else if (state == STATE_BOSS) {
            // Hit boss
            bossHp--;
            holeState[i] = STATE_EMPTY;
            popOffset[i] = 0f;
            score += Constants.SCORE_ZOMBIE_HIT * 2;
            playHit();
            vibrate(60);

            if (bossHp <= 0) {
                score += Constants.SCORE_BOSS_ROUND;
                triggerLevelComplete();
            } else {
                // Boss retreats then comes back faster
                spawnTimer = 1.0f; // re-appear soon
            }
        }
    }

    private void spawnCreature() {
        // Find empty holes
        int emptyCount = 0;
        int[] emptyIdx = new int[NUM_HOLES];
        for (int i = 0; i < NUM_HOLES; i++) {
            if (holeState[i] == STATE_EMPTY) emptyIdx[emptyCount++] = i;
        }
        if (emptyCount == 0) return;

        int chosen = emptyIdx[MathUtils.random(emptyCount - 1)];

        // Ghost probability: 15% base + 3% per round
        float ghostChance = 0.15f + (round - 1) * 0.03f;
        boolean isGhost = MathUtils.random() < ghostChance;

        if (isGhost) {
            holeState[chosen] = STATE_GHOST;
            holeTimer[chosen] = Constants.GHOST_POP_DURATION;
        } else {
            holeState[chosen] = STATE_ZOMBIE;
            holeTimer[chosen] = Constants.ZOMBIE_POP_DURATION;
        }
        popOffset[chosen] = 0f;
    }

    private void spawnBoss() {
        // Clear all holes first, then spawn boss in random hole
        for (int i = 0; i < NUM_HOLES; i++) {
            holeState[i] = STATE_EMPTY;
            popOffset[i] = 0f;
        }
        int chosen = MathUtils.random(NUM_HOLES - 1);
        holeState[chosen] = STATE_BOSS;
        holeTimer[chosen] = Constants.BOSS_VISIBLE_DURATION;
        popOffset[chosen] = 0f;
        spawnTimer = Constants.BOSS_VISIBLE_DURATION + 1.0f;
    }

    private void startRoundTransition() {
        // Clear all holes
        for (int i = 0; i < NUM_HOLES; i++) {
            holeState[i] = STATE_EMPTY;
            popOffset[i] = 0f;
        }
        roundTransitioning   = true;
        roundTransitionTimer = 1.5f; // 1.5s pause between rounds
        if (game.sfxEnabled)
            game.manager.get("sounds/sfx/sfx_level_complete.ogg", Sound.class).play(0.7f);
    }

    private void advanceRound() {
        if (round >= Constants.ROUNDS_PER_LEVEL) {
            // All normal rounds done — start boss round
            bossRound  = true;
            bossHp     = Constants.BOSS_HP;
            spawnBoss();
        } else {
            round++;
            zombiesHit    = 0;
            zombiesTarget = zombiesTargetForRound(round);
            spawnTimer    = spawnIntervalForRound(round);
        }
    }

    private void triggerGameOver() {
        gameOver = true;
        if (game.sfxEnabled)
            game.manager.get("sounds/sfx/sfx_game_over.ogg", Sound.class).play(1.0f);
        // Short delay then transition handled in render()
    }

    private void triggerLevelComplete() {
        levelComplete = true;
        if (game.sfxEnabled)
            game.manager.get("sounds/sfx/sfx_level_complete.ogg", Sound.class).play(1.0f);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Rendering
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    public void render(float delta) {
        update(delta);

        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // ── Background ────────────────────────────────────────────────────────
        game.batch.setColor(Color.WHITE);
        game.batch.begin();
        game.batch.draw(game.manager.get(bgPath, Texture.class),
                0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.batch.end();

        // ── Hole dark ovals ───────────────────────────────────────────────────
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0f, 0f, 0f, 0.7f);
        for (int i = 0; i < NUM_HOLES; i++) {
            shapeRenderer.ellipse(HOLE_CX[i] - 38f, HOLE_CY[i] - 16f, 76f, 32f);
        }
        shapeRenderer.end();

        // ── Zombie / Ghost / Boss sprites ─────────────────────────────────────
        game.batch.setColor(Color.WHITE);
        game.batch.begin();

        Texture zombieTex = game.manager.get(ZOMBIE_TEX, Texture.class);
        Texture ghostTex  = game.manager.get(GHOST_TEX,  Texture.class);
        Texture bossTex   = game.manager.get(BOSS_TEX,   Texture.class);

        for (int i = 0; i < NUM_HOLES; i++) {
            if (holeState[i] == STATE_EMPTY) continue;
            float visibleH = SPRITE_H * popOffset[i];
            if (visibleH < 2f) continue;

            float drawX = HOLE_CX[i] - SPRITE_W / 2f;
            float drawY = HOLE_CY[i] - 10f; // base slightly below hole center

            Texture tex;
            Color tint;
            if (holeState[i] == STATE_ZOMBIE) {
                tex  = zombieTex;
                tint = Color.valueOf(Constants.COLOR_GROUND);  // green-tinted zombie
            } else if (holeState[i] == STATE_GHOST) {
                tex  = ghostTex;
                tint = Color.valueOf(Constants.COLOR_ACCENT);   // teal ghost
            } else { // BOSS
                tex  = bossTex;
                tint = Color.valueOf(Constants.COLOR_DANGER);   // red boss
            }

            // Clip sprite to only show the "popped up" portion
            int srcH = (int)(tex.getHeight() * popOffset[i]);
            if (srcH < 1) continue;

            game.batch.setColor(tint);
            // Draw from bottom of texture upward
            game.batch.draw(tex,
                    drawX, drawY,
                    SPRITE_W, visibleH,
                    0, 0, tex.getWidth(), srcH,
                    false, false);
        }

        // ── Lives display ─────────────────────────────────────────────────────
        Texture lifeTex = game.manager.get(LIFE_TEX, Texture.class);
        game.batch.setColor(Color.WHITE);
        float heartX = Constants.HUD_PADDING;
        float heartY = Constants.WORLD_HEIGHT - Constants.HUD_PADDING - Constants.HUD_HEART_SIZE;
        for (int i = 0; i < Constants.MAX_LIVES; i++) {
            Color c = (i < lives) ? Color.valueOf(Constants.COLOR_DANGER) : new Color(0.3f, 0.3f, 0.3f, 1f);
            game.batch.setColor(c);
            game.batch.draw(lifeTex,
                    heartX + i * (Constants.HUD_HEART_SIZE + Constants.HUD_HEART_PAD),
                    heartY,
                    Constants.HUD_HEART_SIZE, Constants.HUD_HEART_SIZE);
        }

        game.batch.setColor(Color.WHITE);
        game.batch.end();

        // ── Hit flash overlay ─────────────────────────────────────────────────
        if (hitFlashTimer > 0f) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            float alpha = hitFlashTimer * 1.5f;
            shapeRenderer.setColor(0.8f, 0f, 0f, Math.min(0.35f, alpha));
            shapeRenderer.rect(0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
            shapeRenderer.end();
            Gdx.gl.glDisable(GL20.GL_BLEND);
        }

        // ── HUD stage ─────────────────────────────────────────────────────────
        hudStage.act(delta);
        hudStage.draw();

        // ── Round transition overlay ──────────────────────────────────────────
        if (roundTransitioning) {
            drawCenteredText("ROUND " + round + " COMPLETE!", Color.valueOf(Constants.COLOR_PRIMARY), 500f);
        }
        if (bossRound && !levelComplete) {
            // Boss round title already shown via roundLbl
        }

        // ── Level complete overlay ────────────────────────────────────────────
        if (levelComplete) {
            drawCenteredText("LEVEL COMPLETE!", Color.valueOf(Constants.COLOR_ACCENT), 500f);
            // Transition after short delay — use render timer
            if (hitFlashTimer <= 0f) {
                hitFlashTimer = 2.0f; // reuse as transition timer
            }
            hitFlashTimer -= delta;
            if (hitFlashTimer < 0f) {
                game.setScreen(new GameOverScreen(game, score, combo));
            }
        }

        // ── Game over transition ──────────────────────────────────────────────
        if (gameOver) {
            drawCenteredText("GAME OVER!", Color.valueOf(Constants.COLOR_DANGER), 500f);
            if (comboFlashTimer <= 0f) {
                comboFlashTimer = 2.0f; // reuse as transition timer
            }
            comboFlashTimer -= delta;
            if (comboFlashTimer < 0f) {
                game.setScreen(new GameOverScreen(game, score, combo));
            }
        }
    }

    private void drawCenteredText(String text, Color color, float y) {
        game.batch.setColor(Color.WHITE);
        game.batch.begin();
        game.fontTitle.setColor(color);
        game.fontTitle.draw(game.batch, text,
                0, y,
                Constants.WORLD_WIDTH, Align.center, false);
        game.batch.end();
    }

    // ─────────────────────────────────────────────────────────────────────────

    private void playHit() {
        if (game.sfxEnabled)
            game.manager.get("sounds/sfx/sfx_hit.ogg", Sound.class).play(1.0f);
    }

    private void vibrate(int ms) {
        if (game.vibrationEnabled) {
            try { Gdx.input.vibrate(ms); } catch (Exception ignored) {}
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Screen lifecycle
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    public void show() {
        registerInput();
        game.playMusic("sounds/music/music_gameplay.ogg");
    }

    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override
    public void dispose() {
        hudStage.dispose();
        shapeRenderer.dispose();
    }
}
