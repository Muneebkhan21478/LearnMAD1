package com.example.learnmad1;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class LevelSelectionActivity extends AppCompatActivity {

    private static final String TAG = "LevelSelectionActivity";

    private CardView cardBeginner, cardIntermediate, cardAdvanced;
    private CardView btnBeginnerSelect, btnIntermediateSelect, btnAdvancedSelect;
    private String selectedLevel = "";
    private boolean levelSelected = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_level_selection);

        Log.d(TAG, "LevelSelectionActivity started");

        try {
            initializeViews();
            setupClickListeners();
        } catch (Exception e) {
            Log.e(TAG, "Error in LevelSelectionActivity: " + e.getMessage(), e);
            Toast.makeText(this, "Error loading level selection", Toast.LENGTH_SHORT).show();
            // Go back to prevent crash
            finish();
        }
    }

    private void initializeViews() {
        Log.d(TAG, "Initializing views");

        cardBeginner = findViewById(R.id.cardBeginner);
        cardIntermediate = findViewById(R.id.cardIntermediate);
        cardAdvanced = findViewById(R.id.cardAdvanced);
        btnBeginnerSelect = findViewById(R.id.btnBeginnerSelect);
        btnIntermediateSelect = findViewById(R.id.btnIntermediateSelect);
        btnAdvancedSelect = findViewById(R.id.btnAdvancedSelect);

        Log.d(TAG, "Views initialized: " +
                "cardBeginner=" + (cardBeginner != null) + ", " +
                "cardIntermediate=" + (cardIntermediate != null) + ", " +
                "cardAdvanced=" + (cardAdvanced != null));
    }

    private void setupClickListeners() {
        Log.d(TAG, "Setting up click listeners");

        // BEGINNER
        cardBeginner.setOnClickListener(v -> {
            Log.d(TAG, "Beginner card clicked");
            selectLevel("beginner");
        });

        btnBeginnerSelect.setOnClickListener(v -> {
            Log.d(TAG, "Beginner select button clicked");
            selectLevel("beginner");
        });

        // INTERMEDIATE
        cardIntermediate.setOnClickListener(v -> {
            Log.d(TAG, "Intermediate card clicked");
            selectLevel("intermediate");
        });

        btnIntermediateSelect.setOnClickListener(v -> {
            Log.d(TAG, "Intermediate select button clicked");
            selectLevel("intermediate");
        });

        // ADVANCED
        cardAdvanced.setOnClickListener(v -> {
            Log.d(TAG, "Advanced card clicked");
            selectLevel("advanced");
        });

        btnAdvancedSelect.setOnClickListener(v -> {
            Log.d(TAG, "Advanced select button clicked");
            selectLevel("advanced");
        });
    }

    private void selectLevel(String level) {
        Log.d(TAG, "selectLevel called with: " + level);

        // Prevent multiple selections
        if (levelSelected) {
            Log.d(TAG, "Level already selected, ignoring");
            return;
        }

        levelSelected = true;
        selectedLevel = level;

        try {
            // Capitalize first letter for display
            String levelName = level.substring(0, 1).toUpperCase() + level.substring(1);

            // Show toast
            Toast.makeText(this, levelName + " level selected!", Toast.LENGTH_SHORT).show();
            Log.d(TAG, "Toast shown for level: " + levelName);

            // Highlight selected card
            highlightSelectedCard(level);

            // Save to SharedPreferences
            saveSelectedLevel(level);

            // Navigate to MainActivity immediately
            goToMainActivity(level);

        } catch (Exception e) {
            Log.e(TAG, "Error in selectLevel: " + e.getMessage(), e);
            Toast.makeText(this, "Error selecting level", Toast.LENGTH_SHORT).show();
            levelSelected = false; // Reset to allow retry
        }
    }

    private void highlightSelectedCard(String level) {
        try {
            // Reset all cards to white
            cardBeginner.setCardBackgroundColor(getResources().getColor(android.R.color.white));
            cardIntermediate.setCardBackgroundColor(getResources().getColor(android.R.color.white));
            cardAdvanced.setCardBackgroundColor(getResources().getColor(android.R.color.white));

            // Highlight selected card
            switch (level) {
                case "beginner":
                    cardBeginner.setCardBackgroundColor(0xFFF3E5F5); // Light purple
                    break;
                case "intermediate":
                    cardIntermediate.setCardBackgroundColor(0xFFF3E5F5); // Light purple
                    break;
                case "advanced":
                    cardAdvanced.setCardBackgroundColor(0xFFF3E5F5); // Light purple
                    break;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error highlighting card: " + e.getMessage());
        }
    }

    private void saveSelectedLevel(String level) {
        try {
            // Save to SharedPreferences
            SharedPrefManager.getInstance(this).saveSelectedLevel(level);
            Log.d(TAG, "Level saved to SharedPreferences: " + level);
        } catch (Exception e) {
            Log.e(TAG, "Error saving level to SharedPreferences: " + e.getMessage());
        }
    }

    private void goToMainActivity(String level) {
        Log.d(TAG, "Navigating to MainActivity with level: " + level);

        try {
            Intent intent = new Intent(LevelSelectionActivity.this, MainActivity.class);

            // Pass the selected level as an extra
            intent.putExtra("SELECTED_LEVEL", level);

            // Clear back stack and start fresh
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);

            Log.d(TAG, "Starting MainActivity with intent flags");
            startActivity(intent);
            Log.d(TAG, "MainActivity started, finishing LevelSelectionActivity");
            finish(); // Close this activity

        } catch (Exception e) {
            Log.e(TAG, "Error starting MainActivity: " + e.getMessage(), e);
            Toast.makeText(this, "Error starting app", Toast.LENGTH_SHORT).show();
            // Try to recover by restarting the activity
            finish();
            startActivity(new Intent(this, LevelSelectionActivity.class));
        }
    }

    @Override
    public void onBackPressed() {
        Log.d(TAG, "Back pressed, selectedLevel: " + selectedLevel);

        // Prevent going back without selecting a level
        if (!selectedLevel.isEmpty()) {
            super.onBackPressed();
        } else {
            Toast.makeText(this, "Please select a level to continue", Toast.LENGTH_SHORT).show();
        }
    }
}