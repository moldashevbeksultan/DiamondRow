package com.shinamy.diamondrow.android;

import java.io.Serializable;

/**
 * Lecture 7: Серияландыру (Serializable) - передача данных между Activity через Intent.
 */
public class PlayerSettings implements Serializable {
    private static final long serialVersionUID = 1L;

    private String playerName;
    private boolean soundEnabled;
    private boolean timedMode;
    private String difficulty;
    private int volume;
    private String sessionTime;

    public PlayerSettings(String playerName, boolean soundEnabled, boolean timedMode, String difficulty, int volume, String sessionTime) {
        this.playerName = playerName;
        this.soundEnabled = soundEnabled;
        this.timedMode = timedMode;
        this.difficulty = difficulty;
        this.volume = volume;
        this.sessionTime = sessionTime;
    }

    public String getPlayerName() {
        return playerName;
    }

    public boolean isSoundEnabled() {
        return soundEnabled;
    }

    public boolean isTimedMode() {
        return timedMode;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public int getVolume() {
        return volume;
    }

    public String getSessionTime() {
        return sessionTime;
    }
}
