package com.zombiebash000895.app2233.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.zombiebash000895.app2233.Constants;
import com.zombiebash000895.app2233.MainGame;
import com.zombiebash000895.app2233.UiFactory;

public class TutorialScreen implements Screen {

    private static final String BG           = "ui/tutorial.png";
    private static final String ZOMBIE_SPRITE = "sprites/character/Pawn_Idle.png";
    private static final String GHOST_SPRITE  = "sprites/character/Archer_Idle.png";
    private static final String BOSS_SPRITE   = "sprites/character/Warrior_Idle.png";

    private final MainGame game;
    private Stage stage;
    private StretchViewport viewport;

    public TutorialScreen(MainGame game) {
        this.game = game;

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }
        if (!game.manager.isLoaded(ZOMBIE_SPRITE)) {
            game.manager.load(ZOMBIE_SPRITE, Texture.class);
            game.manager.finishLoading();
        }
        if (!game.manager.isLoaded(GHOST_SPRITE)) {
            game.manager.load(GHOST_SPRITE, Texture.class);
            game.manager.finishLoading();
        }
        if (!game.manager.isLoaded(BOSS_SPRITE)) {
            game.manager.load(BOSS_SPRITE, Texture.class);
            game.manager.finishLoading();
        }

        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        stage = new Stage(viewport, game.batch);

        buildUI();
        registerInput();

        game.playMusic("sounds/music/music_menu.ogg");
    }

    private void buildUI() {
        TextButton.TextButtonStyle rectStyle  = UiFactory.makeRectStyle(game.manager, game.fontBody);
        TextButton.TextButtonStyle roundStyle = UiFactory.makeRoundStyle(game.manager, game.fontBody);

        Color gold   = Color.valueOf(Constants.COLOR_PRIMARY);
        Color accent = Color.valueOf(Constants.COLOR_ACCENT);
        Color danger = Color.valueOf(Constants.COLOR_DANGER);
        Color dark   = Color.valueOf(Constants.COLOR_BG);
        Color white  = Color.WHITE;

        // HOW TO PLAY title — libgdxY = 854 - 40 - 60 = 754
        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontTitle, gold);
        Label titleLbl = new Label("HOW TO PLAY", titleStyle);
        titleLbl.setSize(360f, 60f);
        titleLbl.setPosition((Constants.WORLD_WIDTH - 360f) / 2f, 754f);
        titleLbl.setAlignment(Align.center);
        stage.addActor(titleLbl);

        Label.LabelStyle bodyStyle  = new Label.LabelStyle(game.fontBody, white);
        Label.LabelStyle smallStyle = new Label.LabelStyle(game.fontSmall, white);

        // ── Row 1: Zombie ─────────────────────────────────────────────────────
        // Illustration — libgdxY = 854 - 120 - 110 = 624
        Image zombieImg = new Image(game.manager.get(ZOMBIE_SPRITE, Texture.class));
        zombieImg.setSize(90f, 90f);
        zombieImg.setPosition(30f, 634f);
        zombieImg.setColor(gold);
        stage.addActor(zombieImg);

        // Label — libgdxY = 854 - 140 - 70 = 644
        Label zombieLbl = new Label("TAP ZOMBIE = POINTS\n+" + Constants.SCORE_ZOMBIE_HIT + " pts each", bodyStyle);
        zombieLbl.setSize(270f, 80f);
        zombieLbl.setPosition(145f, 644f);
        zombieLbl.setAlignment(Align.left | Align.center);
        stage.addActor(zombieLbl);

        // ── Row 2: Ghost ──────────────────────────────────────────────────────
        // Illustration — libgdxY = 854 - 310 - 110 = 434
        Image ghostImg = new Image(game.manager.get(GHOST_SPRITE, Texture.class));
        ghostImg.setSize(90f, 90f);
        ghostImg.setPosition(30f, 444f);
        ghostImg.setColor(accent);
        stage.addActor(ghostImg);

        // Label — libgdxY = 854 - 330 - 70 = 454
        Label ghostLbl = new Label("AVOID GHOSTS!\nTapping a ghost\ncosts 1 LIFE", bodyStyle);
        ghostLbl.setSize(270f, 90f);
        ghostLbl.setPosition(145f, 444f);
        ghostLbl.setAlignment(Align.left | Align.center);
        stage.addActor(ghostLbl);

        // ── Row 3: Boss ───────────────────────────────────────────────────────
        // Illustration — libgdxY = 854 - 500 - 110 = 244
        Image bossImg = new Image(game.manager.get(BOSS_SPRITE, Texture.class));
        bossImg.setSize(90f, 90f);
        bossImg.setPosition(30f, 254f);
        bossImg.setColor(danger);
        stage.addActor(bossImg);

        // Label — libgdxY = 854 - 520 - 70 = 264
        Label bossLbl = new Label("BOSS APPEARS!\nNeeds " + Constants.BOSS_HP + " HITS to defeat\n+100 pts bonus", bodyStyle);
        bossLbl.setSize(270f, 90f);
        bossLbl.setPosition(145f, 254f);
        bossLbl.setAlignment(Align.left | Align.center);
        stage.addActor(bossLbl);

        // Combo tip
        Label.LabelStyle tipStyle = new Label.LabelStyle(game.fontSmall, Color.valueOf(Constants.COLOR_FLASH));
        Label tipLbl = new Label("COMBO: Hit zombies consecutively for bonus points!", tipStyle);
        tipLbl.setSize(400f, 40f);
        tipLbl.setPosition((Constants.WORLD_WIDTH - 400f) / 2f, 170f);
        tipLbl.setAlignment(Align.center);
        stage.addActor(tipLbl);

        // GOT IT button — libgdxY = 854 - 700 - 64 = 90
        TextButton gotItBtn = UiFactory.makeButton("GOT IT!", rectStyle,
                Constants.BTN_W_MAIN, Constants.BTN_H_MAIN);
        gotItBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_MAIN) / 2f, 90f);
        gotItBtn.setColor(gold);
        gotItBtn.getLabel().setColor(dark);
        gotItBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playClick();
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(gotItBtn);

        // BACK button — libgdxY = 854 - 20 - 44 = 790
        TextButton backBtn = UiFactory.makeButton("BACK", roundStyle,
                Constants.BTN_W_SMALL, Constants.BTN_H_SMALL);
        backBtn.setPosition(20f, 790f);
        backBtn.setColor(accent);
        backBtn.getLabel().setColor(dark);
        backBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playBack();
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(backBtn);
    }

    private void registerInput() {
        Gdx.input.setInputProcessor(new com.badlogic.gdx.InputMultiplexer(
            stage,
            new com.badlogic.gdx.InputAdapter() {
                @Override public boolean keyDown(int keycode) {
                    if (keycode == Input.Keys.BACK) {
                        playBack();
                        game.setScreen(new MainMenuScreen(game));
                        return true;
                    }
                    return false;
                }
            }
        ));
    }

    private void playClick() {
        if (game.sfxEnabled)
            game.manager.get("sounds/sfx/sfx_button_click.ogg", Sound.class).play(1.0f);
    }

    private void playBack() {
        if (game.sfxEnabled)
            game.manager.get("sounds/sfx/sfx_button_back.ogg", Sound.class).play(1.0f);
    }

    @Override public void show() {
        registerInput();
        game.playMusic("sounds/music/music_menu.ogg");
    }

    @Override public void render(float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.setColor(Color.WHITE);
        game.batch.begin();
        game.batch.draw(game.manager.get(BG, Texture.class),
                0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.batch.end();

        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}
    @Override public void dispose() { stage.dispose(); }
}
