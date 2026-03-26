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
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.zombiebash000895.app2233.Constants;
import com.zombiebash000895.app2233.MainGame;
import com.zombiebash000895.app2233.UiFactory;

public class BossGuideScreen implements Screen {

    private static final String BG = "ui/boss_guide.png";

    private final MainGame game;
    private Stage stage;
    private StretchViewport viewport;

    public BossGuideScreen(MainGame game) {
        this.game = game;

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }

        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        stage = new Stage(viewport, game.batch);

        buildUI();
        registerInput();

        game.playMusic("sounds/music/music_menu.ogg");
    }

    private void buildUI() {
        TextButton.TextButtonStyle rectStyle = UiFactory.makeRectStyle(game.manager, game.fontBody);
        TextButton.TextButtonStyle roundStyle = UiFactory.makeRoundStyle(game.manager, game.fontBody);

        Color gold   = Color.valueOf(Constants.COLOR_PRIMARY);
        Color danger = Color.valueOf(Constants.COLOR_DANGER);
        Color accent = Color.valueOf(Constants.COLOR_ACCENT);
        Color dark   = Color.valueOf(Constants.COLOR_BG);

        // BOSS GUIDE title — libgdxY = 854 - 60 - 70 = 724
        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontTitle, danger);
        Label titleLbl = new Label("BOSS GUIDE", titleStyle);
        titleLbl.setSize(360f, 70f);
        titleLbl.setPosition((Constants.WORLD_WIDTH - 360f) / 2f, 724f);
        titleLbl.setAlignment(Align.center);
        stage.addActor(titleLbl);

        // HIT instructions panel — libgdxY = 854 - 220 - 180 = 454
        Label.LabelStyle bodyStyle  = new Label.LabelStyle(game.fontBody,  gold);
        Label.LabelStyle smallStyle = new Label.LabelStyle(game.fontSmall, Color.WHITE);

        Label hit1 = new Label("HIT 1 — Boss appears from hole", bodyStyle);
        hit1.setSize(380f, 50f);
        hit1.setPosition((Constants.WORLD_WIDTH - 380f) / 2f, 584f);
        hit1.setAlignment(Align.center);
        stage.addActor(hit1);

        Label hit2 = new Label("HIT 2 — Boss gets angry, moves faster", bodyStyle);
        hit2.setSize(380f, 50f);
        hit2.setPosition((Constants.WORLD_WIDTH - 380f) / 2f, 524f);
        hit2.setAlignment(Align.center);
        stage.addActor(hit2);

        Label hit3 = new Label("HIT 3 — Boss defeated!", bodyStyle);
        hit3.setSize(380f, 50f);
        hit3.setPosition((Constants.WORLD_WIDTH - 380f) / 2f, 464f);
        hit3.setAlignment(Align.center);
        stage.addActor(hit3);

        // Boss description — libgdxY = 854 - 420 - 120 = 314
        Label.LabelStyle descStyle = new Label.LabelStyle(game.fontBody, accent);
        Label descLbl = new Label(
                "The boss pops up from any hole.\nTap it QUICKLY before it retreats!\nDefeat the boss to complete the level.",
                descStyle);
        descLbl.setSize(380f, 120f);
        descLbl.setPosition((Constants.WORLD_WIDTH - 380f) / 2f, 314f);
        descLbl.setAlignment(Align.center);
        stage.addActor(descLbl);

        // Warning text — libgdxY = 854 - 560 - 60 = 234
        Label.LabelStyle warnStyle = new Label.LabelStyle(game.fontBody, Color.valueOf(Constants.COLOR_FLASH));
        Label warnLbl = new Label("WARNING: Tapping ghosts costs a LIFE!", warnStyle);
        warnLbl.setSize(360f, 60f);
        warnLbl.setPosition((Constants.WORLD_WIDTH - 360f) / 2f, 234f);
        warnLbl.setAlignment(Align.center);
        stage.addActor(warnLbl);

        // START GAME button — libgdxY = 854 - 650 - 64 = 140
        TextButton startBtn = UiFactory.makeButton("START GAME", rectStyle,
                Constants.BTN_W_MAIN, Constants.BTN_H_MAIN);
        startBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_MAIN) / 2f, 140f);
        startBtn.setColor(gold);
        startBtn.getLabel().setColor(dark);
        startBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playClick();
                game.setScreen(new GraveyardSelectScreen(game));
            }
        });
        stage.addActor(startBtn);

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
