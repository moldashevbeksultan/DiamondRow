package com.shinamy.diamondrow.android;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.ToggleButton;
import android.widget.Toast;

import com.shinamy.diamondrow.R;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Lectures 3, 4, 6, 7, 8, 12, 13:
 * Activity Lifecycle, UI Widgets (EditText, CheckBox, ToggleButton, RadioButton, SeekBar, Date/Time Pickers),
 * Options Menu, Dialogs, Intents, MediaPlayer, File Storage.
 */
public class MainActivity extends Activity {
    private static final String TAG = "MainActivity";
    private static final String PREF_FILE_NAME = "player_config.txt";

    private EditText editPlayerName;
    private CheckBox checkSound;
    private ToggleButton toggleMode;
    private RadioGroup radioGroupDifficulty;
    private SeekBar seekBarVolume;
    private TextView textVolumeLabel;
    private TextView textSelectedDateTime;

    private String selectedDateTime = "Анықталмаған";
    private MediaPlayer mediaPlayer;
    private ScoreDbHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Log.d(TAG, "onCreate called");

        dbHelper = new ScoreDbHelper(this);

        editPlayerName = findViewById(R.id.editPlayerName);
        checkSound = findViewById(R.id.checkSound);
        toggleMode = findViewById(R.id.toggleMode);
        radioGroupDifficulty = findViewById(R.id.radioGroupDifficulty);
        seekBarVolume = findViewById(R.id.seekBarVolume);
        textVolumeLabel = findViewById(R.id.textVolumeLabel);
        textSelectedDateTime = findViewById(R.id.textSelectedDateTime);

        Button btnPickDate = findViewById(R.id.btnPickDate);
        Button btnPickTime = findViewById(R.id.btnPickTime);
        Button btnStartGame = findViewById(R.id.btnStartGame);
        Button btnLeaderboard = findViewById(R.id.btnLeaderboard);
        Button btnAbout = findViewById(R.id.btnAbout);

        // Lecture 4: SeekBar progress listener
        seekBarVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                textVolumeLabel.setText("Музыка дыбысы: " + progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Lecture 4 & 8: DatePickerDialog
        btnPickDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            new DatePickerDialog(MainActivity.this, (view, year, month, dayOfMonth) -> {
                selectedDateTime = dayOfMonth + "." + (month + 1) + "." + year + " " + selectedDateTime.split(" ")[0];
                textSelectedDateTime.setText("Сеанс уақыты: " + selectedDateTime);
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        // Lecture 4 & 8: TimePickerDialog
        btnPickTime.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            new TimePickerDialog(MainActivity.this, (view, hourOfDay, minute) -> {
                String timeStr = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
                String datePart = selectedDateTime.contains(" ") ? selectedDateTime.split(" ")[1] : "Күн таңдалмаған";
                selectedDateTime = timeStr + " " + datePart;
                textSelectedDateTime.setText("Сеанс уақыты: " + selectedDateTime);
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show();
        });

        // Lecture 12: MediaPlayer
        try {
            mediaPlayer = MediaPlayer.create(this, Settings.System.DEFAULT_NOTIFICATION_URI);
            if (mediaPlayer != null) {
                mediaPlayer.setLooping(true);
            }
        } catch (Exception e) {
            Log.e(TAG, "MediaPlayer init error", e);
        }

        // Lecture 13: Read from internal file storage
        loadSettingsFromFile();

        // Lecture 7: Intent & Serializable settings
        btnStartGame.setOnClickListener(v -> {
            String rawName = editPlayerName.getText().toString().trim();
            final String name = rawName.isEmpty() ? "Ойыншы" : rawName;
            boolean sound = checkSound.isChecked();
            boolean timed = toggleMode.isChecked();

            int selectedId = radioGroupDifficulty.getCheckedRadioButtonId();
            RadioButton radioDiff = findViewById(selectedId);
            String difficulty = radioDiff != null ? radioDiff.getText().toString() : "Оңай";

            int volume = seekBarVolume.getProgress();

            // Save settings to internal file (Lecture 13)
            saveSettingsToFile(name);

            // Add a sample score to SQLite (Lecture 10, 11)
            String currentDate = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Calendar.getInstance().getTime());
            dbHelper.insertScore(name, 150, currentDate);

            PlayerSettings settings = new PlayerSettings(name, sound, timed, difficulty, volume, selectedDateTime);

            // Intent to launch AndroidLauncher (LibGDX game)
            Intent intent = new Intent(MainActivity.this, AndroidLauncher.class);
            intent.putExtra("PLAYER_SETTINGS", settings);
            startActivity(intent);

            Toast.makeText(MainActivity.this, "Қош келдіңіз, " + name + "!", Toast.LENGTH_SHORT).show();
        });

        // Lecture 5 & 11: Launch ScoresActivity
        btnLeaderboard.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ScoresActivity.class);
            startActivity(intent);
        });

        // Lecture 8: AlertDialog
        btnAbout.setOnClickListener(v -> new AlertDialog.Builder(MainActivity.this)
                .setTitle("Diamond Row туралы")
                .setMessage("Бұл қосымша Android пәнінің лекция тақырыптары негізінде жасалған: Activity, Intent, SQLite, Dialogs, Multimedia, Fragments, 2D/3D графика.")
                .setPositiveButton("Жабу", (dialog, which) -> dialog.dismiss())
                .show());
    }

    // Lecture 13: FileOutputStream
    private void saveSettingsToFile(String name) {
        try {
            FileOutputStream fos = openFileOutput(PREF_FILE_NAME, MODE_PRIVATE);
            fos.write(name.getBytes());
            fos.close();
        } catch (IOException e) {
            Log.e(TAG, "Error saving file", e);
        }
    }

    // Lecture 13: FileInputStream
    private void loadSettingsFromFile() {
        try {
            FileInputStream fis = openFileInput(PREF_FILE_NAME);
            byte[] buffer = new byte[fis.available()];
            int bytesRead = fis.read(buffer);
            fis.close();
            if (bytesRead > 0) {
                String savedName = new String(buffer);
                if (!savedName.isEmpty()) {
                    editPlayerName.setText(savedName);
                }
            }
        } catch (IOException e) {
            Log.e(TAG, "No saved settings file found", e);
        }
    }

    // Lecture 6: Options Menu
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "Басты бет (Home)");
        menu.add(0, 2, 1, "Рекордтар (Scores)");
        menu.add(0, 3, 2, "Шығу (Exit)");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == 1) {
            Toast.makeText(this, "Басты беттесіз", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == 2) {
            startActivity(new Intent(this, ScoresActivity.class));
            return true;
        } else if (id == 3) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Lecture 3: Activity Lifecycle Methods
    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart called");
        if (mediaPlayer != null && checkSound.isChecked()) {
            try { mediaPlayer.start(); } catch (Exception ignored) {}
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume called");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause called");
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop called");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy called");
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
