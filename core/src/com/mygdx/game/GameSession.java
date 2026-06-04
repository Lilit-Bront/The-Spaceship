package com.mygdx.game;

import static com.mygdx.game.GameState.PLAYING;

import com.badlogic.gdx.utils.TimeUtils;

public class GameSession {
    long sessionStartTime;
    long nextTrashSpawnTime;

    public GameState state;

    long pauseStartTime;

    public void startGame() {
        sessionStartTime = TimeUtils.millis();
        state = GameState.PLAYING;
        nextTrashSpawnTime = sessionStartTime + (long) (GameSettings.STARTING_TRASH_APPEARANCE_COOL_DOWN * getTrashPeriodCoolDown());
    }

    public void pauseGame(){
        state = GameState.PAUSED;
        pauseStartTime = TimeUtils.millis();
    }
    public boolean shouldSpawnTrash() {
        if (nextTrashSpawnTime <= TimeUtils.millis()){
            nextTrashSpawnTime = TimeUtils.millis() + (long) (GameSettings.STARTING_TRASH_APPEARANCE_COOL_DOWN * getTrashPeriodCoolDown());
            return true;
        }
        return false;
    }
    public void resumeGame() {
        state = GameState.PLAYING;
        sessionStartTime += TimeUtils.millis() - pauseStartTime;
    }
    private float getTrashPeriodCoolDown(){
        return  (float) Math.exp(-0.001*(TimeUtils.millis()-sessionStartTime)/1000);
    }
}
