package com.mygdx.game.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.ScreenUtils;

import manager.AudioManager;
import manager.ContactManager;

import com.mygdx.game.GameResources;
import com.mygdx.game.GameSession;
import com.mygdx.game.GameSettings;
import com.mygdx.game.GameState;
import com.mygdx.game.MyGdxGame;

import java.util.ArrayList;

import components.ButtonView;
import components.ImageView;
import components.LiveView;
import components.MovingBackgroundView;
import components.TextView;
import objects.BulletObject;
import objects.ShipObject;
import objects.TrashObject;

public class GameScreen implements Screen {
    MyGdxGame myGdxGame;
    World world;
    ShipObject shipObject;
    GameSession gameSession;
    ArrayList<TrashObject> trashArray;
    ArrayList<BulletObject> bulletArray;
    TextView scoreTextView;
    TextView pauseText;

    ContactManager contactManager;

    ImageView topBlackoutView;
    ImageView fullBlackoutView;

    MovingBackgroundView backgroundView;

    LiveView liveView;

    ButtonView homeButton;
    ButtonView continueButton;
    ButtonView pauseButton;

    AudioManager backgroundMusic;
    AudioManager shootSound;
    AudioManager explosionSound;


    public GameScreen(MyGdxGame myGdxGame) {
        this.myGdxGame = myGdxGame;
        trashArray = new ArrayList<>();
        bulletArray = new ArrayList<>();

        contactManager = new ContactManager(myGdxGame.world);
        scoreTextView = new TextView(myGdxGame.commonWhiteFont, 50, 1215);
        pauseText = new TextView(myGdxGame.largeWhiteFont, 290, 854, "Pause");
        liveView = new LiveView(305, 1215);

        backgroundMusic = new AudioManager();
        shootSound = new AudioManager();
        explosionSound = new AudioManager();

        topBlackoutView = new ImageView(0, 1180, GameResources.BLACKOUT_TOP_IMG_PATH);
        fullBlackoutView = new ImageView(0, 0, GameResources.BLACKOUT_FULL_IMG_PATH);

        backgroundView = new MovingBackgroundView(GameResources.BACKGROUND_IMG_PATH);
        gameSession = new GameSession();
        shipObject = new ShipObject(
                GameResources.SHIP_IMG_PATH,
                GameSettings.SCREEN_WIDTH / 2, 150,
                GameSettings.SHIP_WIDTH, GameSettings.SHIP_HEIGHT,
                myGdxGame.world
        );
        pauseButton = new ButtonView(
                605, 1200,
                46, 54,
                GameResources.PAUSE_IMG_PATH
        );

        continueButton = new ButtonView(
                400, 700,
                200, 60,
                myGdxGame.commonBlackFont,
                GameResources.BACKGROUND_BUTTON_IMG_PATH,
                "Continue"
        );

        homeButton = new ButtonView(
                150, 700,
                200, 60,
                myGdxGame.commonBlackFont,
                GameResources.BACKGROUND_BUTTON_IMG_PATH,
                "Home"
        );

    }

    @Override
    public void show() {
        gameSession.startGame();
    }

    @Override
    public void render(float delta) {
        myGdxGame.stepWorld();

        if (gameSession.state == GameState.PLAYING) {
            if (gameSession.shouldSpawnTrash()) {
                TrashObject trashObject = new TrashObject(
                        GameResources.TRASH_IMG_PATH,
                        GameSettings.TRASH_WIDTH,
                        GameSettings.TRASH_HEIGHT,
                        myGdxGame.world
                );
                trashArray.add(trashObject);
            }

            if (shipObject.needToShoot()) {
                BulletObject laserBullet = new BulletObject(
                        GameResources.BULLET_IMG_PATH,
                        shipObject.getX(), shipObject.getY() + shipObject.height / 2,
                        GameSettings.BULLET_WIDTH, GameSettings.BULLET_HEIGHT,
                        myGdxGame.world
                );
                myGdxGame.audioManager.shootSound.play();
                bulletArray.add(laserBullet);
            }
        }

        if (!shipObject.isAlive()) {
            System.out.println("Game over");
        }

        updateTrash();
        backgroundView.move();
        liveView.setLeftLives(shipObject.getLiveLeft());
        scoreTextView.setText("Score: " + 100);
        updateBullet();
        handleInput();
        draw();
        if (myGdxGame.audioManager.isSoundOn) myGdxGame.audioManager.shootSound.play();
    }

    private void handleInput() {

        if (Gdx.input.isTouched()) {
            myGdxGame.touch = myGdxGame.camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));
        } else {
        }

        switch (gameSession.state) {
            case PLAYING:
                if (Gdx.input.isTouched() && pauseButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                    gameSession.pauseGame();
                }

                if (Gdx.input.isTouched()) {
                    shipObject.move(myGdxGame.touch);
                }
                break;
            case PAUSED:
                if (continueButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                    gameSession.resumeGame();
                }
                if (homeButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                    myGdxGame.setScreen(myGdxGame.menuScreen);
                }
                break;

        }
    }

    private void draw() {

        myGdxGame.camera.update();
        myGdxGame.batch.setProjectionMatrix(myGdxGame.camera.combined);
        ScreenUtils.clear(Color.CLEAR);


        myGdxGame.batch.begin();

        backgroundView.draw(myGdxGame.batch);
        for (TrashObject trash : trashArray) trash.draw(myGdxGame.batch);
        for (BulletObject bullet : bulletArray) bullet.draw(myGdxGame.batch);
        topBlackoutView.draw(myGdxGame.batch);
        liveView.draw(myGdxGame.batch);
        shipObject.draw(myGdxGame.batch);
        scoreTextView.draw(myGdxGame.batch);

        if (gameSession.state == GameState.PAUSED) {
            fullBlackoutView.draw(myGdxGame.batch);
            pauseText.draw(myGdxGame.batch);
            continueButton.draw(myGdxGame.batch);
            homeButton.draw(myGdxGame.batch);
        }
        pauseButton.draw(myGdxGame.batch);

        myGdxGame.batch.end();
    }

    private void updateTrash() {
        for (int i = 0; i < trashArray.size(); i++) {

            boolean hasToBeDestroyed = !trashArray.get(i).isAlive() || !trashArray.get(i).isInFrame();

            if (!trashArray.get(i).isAlive()) {
                myGdxGame.audioManager.explosionSound.play(0.2f);
            }

            if (hasToBeDestroyed) {
                myGdxGame.world.destroyBody(trashArray.get(i).body);
                trashArray.remove(i--);
            }
        }
    }

    private void updateBullet() {
        for (int i = 0; i < bulletArray.size(); i++) {
            if (bulletArray.get(i).hasToBeDestroyed()) {
                myGdxGame.world.destroyBody(bulletArray.get(i).body);
                bulletArray.remove(i--);
            }
        }
    }

    @Override
    public void resize(int width, int height) {

    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {

    }

    @Override
    public void dispose() {

    }
}
