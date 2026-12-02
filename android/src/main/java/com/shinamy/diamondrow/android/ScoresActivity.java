package com.shinamy.diamondrow.android;

import android.app.Activity;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Toast;

import com.shinamy.diamondrow.R;

/**
 * Lecture 5 & 11: ListView, Adapter, SQLite Query, Delete.
 */
public class ScoresActivity extends Activity {

    private ScoreDbHelper dbHelper;
    private ListView listViewScores;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scores);

        dbHelper = new ScoreDbHelper(this);
        listViewScores = findViewById(R.id.listViewScores);
        Button btnClearScores = findViewById(R.id.btnClearScores);

        loadScores();

        btnClearScores.setOnClickListener(v -> {
            dbHelper.clearAllScores();
            loadScores();
            Toast.makeText(ScoresActivity.this, "Барлық рекордтар өшірілді!", Toast.LENGTH_SHORT).show();
        });

        // Context Menu / Long click delete (Lecture 6 & 11)
        listViewScores.setOnItemLongClickListener((parent, view, position, id) -> {
            dbHelper.deleteScore(id);
            loadScores();
            Toast.makeText(ScoresActivity.this, "Жазба өшірілді (ID: " + id + ")", Toast.LENGTH_SHORT).show();
            return true;
        });
    }

    private void loadScores() {
        Cursor cursor = dbHelper.getAllScores();
        SimpleCursorAdapter simpleAdapter = new SimpleCursorAdapter(
                this,
                android.R.layout.simple_list_item_2,
                cursor,
                new String[]{ScoreDbHelper.COLUMN_PLAYER, ScoreDbHelper.COLUMN_SCORE},
                new int[]{android.R.id.text1, android.R.id.text2},
                0
        );
        listViewScores.setAdapter(simpleAdapter);
    }
}
