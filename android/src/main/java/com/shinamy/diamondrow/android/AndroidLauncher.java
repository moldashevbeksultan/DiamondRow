package com.shinamy.diamondrow.android;

import android.os.Build;
import android.os.Bundle;
import android.util.Log;

import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import com.shinamy.diamondrow.DiamondGame;

/**
 * Launches the Android application and receives PlayerSettings via Intent (Lecture 7).
 */
public class AndroidLauncher extends AndroidApplication {
    private static final String TAG = "AndroidLauncher";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Lecture 7: Receiving data via Intent Extra and Serializable
        if (getIntent() != null && getIntent().hasExtra("PLAYER_SETTINGS")) {
            PlayerSettings settings;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                settings = getIntent().getSerializableExtra("PLAYER_SETTINGS", PlayerSettings.class);
            } else {
                settings = (PlayerSettings) getIntent().getSerializableExtra("PLAYER_SETTINGS");
            }
            if (settings != null) {
                Log.d(TAG, "Player Name: " + settings.getPlayerName());
                Log.d(TAG, "Difficulty: " + settings.getDifficulty());
                Log.d(TAG, "Volume: " + settings.getVolume());
            }
        }

        AndroidApplicationConfiguration configuration = new AndroidApplicationConfiguration();
        configuration.useImmersiveMode = true;
        initialize(new DiamondGame(), configuration);
    }
}
