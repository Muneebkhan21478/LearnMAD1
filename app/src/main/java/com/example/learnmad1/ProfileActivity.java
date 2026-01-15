package com.example.learnmad1;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileActivity extends AppCompatActivity {

    // UI Views
    private CardView editProfileButton;
    private CardView myCoursesCard, promisesCard, settingsCard, helpCard, aboutCard, logoutCard;
    private TextView profileName, profileEmail, coursesCount, daysBreakCount, levelCount;

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();

        initializeViews();
        setupClickListeners();
        loadUserData();
    }

    private void initializeViews() {
        // Profile Info
        profileName = findViewById(R.id.profileName);
        profileEmail = findViewById(R.id.profileEmail);
        coursesCount = findViewById(R.id.coursesCount);
        daysBreakCount = findViewById(R.id.daysBreakCount);
        levelCount = findViewById(R.id.levelCount);

        // Buttons
        editProfileButton = findViewById(R.id.editProfileButton);

        // Menu Cards
        myCoursesCard = findViewById(R.id.myCoursesCard);
        promisesCard = findViewById(R.id.promisesCard);
        settingsCard = findViewById(R.id.settingsCard);
        helpCard = findViewById(R.id.helpCard);
        aboutCard = findViewById(R.id.aboutCard);
        logoutCard = findViewById(R.id.logoutCard);
    }

    private void setupClickListeners() {
        // Edit Profile
        editProfileButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(ProfileActivity.this, "Edit Profile coming soon!", Toast.LENGTH_SHORT).show();
                // TODO: Implement Edit Profile Activity
            }
        });

        // My Courses
        myCoursesCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(ProfileActivity.this, "My Courses coming soon!", Toast.LENGTH_SHORT).show();
                // TODO: Implement My Courses Activity
            }
        });

        // My Promises
        promisesCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(ProfileActivity.this, "My Promises coming soon!", Toast.LENGTH_SHORT).show();
                // TODO: Implement Promises Activity
            }
        });

        // Settings
        settingsCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(ProfileActivity.this, "Settings coming soon!", Toast.LENGTH_SHORT).show();
                // TODO: Implement Settings Activity
            }
        });

        // Help & Support
        helpCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(ProfileActivity.this, "Help & Support coming soon!", Toast.LENGTH_SHORT).show();
                // TODO: Implement Help Activity
            }
        });

        // About
        aboutCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(ProfileActivity.this, "About LearnMAD coming soon!", Toast.LENGTH_SHORT).show();
                // TODO: Implement About Activity
            }
        });

        // Logout - WITH FIREBASE
        logoutCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLogoutConfirmation();
            }
        });
    }

    private void loadUserData() {
        // Check if user is logged in with Firebase
        if (currentUser != null) {
            // Get user data from Firebase
            String userName = currentUser.getDisplayName();
            String userEmail = currentUser.getEmail();

            // Set user name
            if (userName != null && !userName.isEmpty()) {
                profileName.setText(userName);
            } else {
                profileName.setText("User");
            }

            // Set user email
            if (userEmail != null) {
                profileEmail.setText(userEmail);
            } else {
                profileEmail.setText("No email available");
            }

            // Load additional data from SharedPreferences
            SharedPreferences prefs = getSharedPreferences("UserData", MODE_PRIVATE);

            // Get user level
            String userLevel = prefs.getString("user_level", "Beginner");
            String levelDisplay = prefs.getString("level_display", "Rank");
            levelCount.setText(levelDisplay);

            // Get courses completed
            int coursesCompleted = prefs.getInt("courses_completed", 0);
            coursesCount.setText(String.valueOf(coursesCompleted));

            // Get days break/streak
            int daysBreak = prefs.getInt("days_break", 0);
            daysBreakCount.setText(String.valueOf(daysBreak));

        } else {
            // User is not logged in, redirect to login
            Toast.makeText(this, "Please login first!", Toast.LENGTH_SHORT).show();
            goToLoginActivity();
        }
    }

    private void showLogoutConfirmation() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Logout");
        builder.setMessage("Are you sure you want to logout?");
        builder.setPositiveButton("Yes, Logout", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                performLogout();
            }
        });
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        builder.setIcon(android.R.drawable.ic_dialog_alert);
        builder.show();
    }

    private void performLogout() {
        // Sign out from Firebase
        mAuth.signOut();

        // Clear SharedPreferences
        clearUserData();

        // Show success message
        Toast.makeText(ProfileActivity.this, "Logged out successfully!", Toast.LENGTH_SHORT).show();

        // Navigate to LoginActivity
        goToLoginActivity();
    }

    private void clearUserData() {
        SharedPreferences prefs = getSharedPreferences("UserData", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.apply();
    }

    private void goToLoginActivity() {
        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        // Clear all activities and start fresh from Login
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Check if user is logged in
        if (mAuth.getCurrentUser() == null) {
            goToLoginActivity();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh user data when returning to profile
        currentUser = mAuth.getCurrentUser();
        loadUserData();
    }

    @Override
    public void onBackPressed() {
        // Go back to MainActivity
        super.onBackPressed();
        finish();
    }
}