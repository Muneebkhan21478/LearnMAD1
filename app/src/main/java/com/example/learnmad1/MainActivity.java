package com.example.learnmad1;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements CarouselAdapter.OnSlideClickListener {

    // Add this TAG for logging
    private static final String TAG = "MainActivity";

    // UI Components
    private BottomNavigationView bottomNav;
    private TextView tvUserName, tvUserStatus, tvDailyGoal, tvProgressPercentage, tvTimeSpent;
    private TextView tvCourseTitle, tvCourseProgress, tvNextLesson;
    private TextView tvViewAllCourses;
    private ProgressBar dailyProgressBar, courseProgressBar;
    private MaterialButton btnResumeLearning;
    private CardView cardPractice, cardChallenges, cardCourses, cardResources;

    // Data
    private List<SliderItem> sliderItems = new ArrayList<>();
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    // Level Selection Variable
    private String currentLevel = "beginner";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Log.d(TAG, "MainActivity onCreate started");

        try {
            // FIRST THING: Check if coming from LevelSelection
            handleLevelSelectionIntent();

            // Initialize Firebase
            auth = FirebaseAuth.getInstance();
            db = FirebaseFirestore.getInstance();

            initializeViews();
            setupUserWelcome();
            initializeSliderData();
            setupCarousel();
            setupBottomNavigation();
            setupClickListeners();
            loadUserProgress();
            animateProgressBars();

            // Show current level in status (Optional)
            showCurrentLevelStatus();

            Log.d(TAG, "MainActivity onCreate completed successfully");

        } catch (Exception e) {
            Log.e(TAG, "Error in MainActivity onCreate: " + e.getMessage(), e);
            Toast.makeText(this, "Error initializing app. Please restart.", Toast.LENGTH_LONG).show();
            // Try to recover by restarting the activity
            finish();
            startActivity(new Intent(this, MainActivity.class));
        }
    }

    private void handleLevelSelectionIntent() {
        Log.d(TAG, "handleLevelSelectionIntent called");

        try {
            Intent intent = getIntent();
            Log.d(TAG, "Intent received: " + intent);

            if (intent != null) {
                Log.d(TAG, "Intent extras: " + intent.getExtras());

                if (intent.hasExtra("SELECTED_LEVEL")) {
                    String selectedLevel = intent.getStringExtra("SELECTED_LEVEL");
                    Log.d(TAG, "Selected level from intent: " + selectedLevel);

                    if (selectedLevel != null && !selectedLevel.isEmpty()) {
                        // Save to SharedPreferences
                        SharedPrefManager.getInstance(this).saveSelectedLevel(selectedLevel);
                        Log.d(TAG, "Level saved to SharedPreferences: " + selectedLevel);

                        // Update currentLevel variable
                        currentLevel = selectedLevel;

                        // Show welcome message with selected level
                        String levelName = selectedLevel.substring(0, 1).toUpperCase() + selectedLevel.substring(1);
                        Toast.makeText(this, "Welcome! Starting with " + levelName + " level", Toast.LENGTH_LONG).show();
                        Log.d(TAG, "Toast shown for level: " + levelName);

                        // Clear the intent extras to prevent showing again on rotation
                        getIntent().removeExtra("SELECTED_LEVEL");
                    } else {
                        Log.w(TAG, "SELECTED_LEVEL extra is null or empty");
                        currentLevel = "beginner";
                    }
                } else {
                    Log.d(TAG, "No SELECTED_LEVEL extra found in intent");
                }
            } else {
                Log.w(TAG, "Intent is null");
            }

            // Always check SharedPreferences as fallback
            String savedLevel = SharedPrefManager.getInstance(this).getSelectedLevel();
            if (savedLevel != null && !savedLevel.isEmpty()) {
                currentLevel = savedLevel;
                Log.d(TAG, "Level loaded from SharedPreferences: " + savedLevel);
            } else {
                Log.d(TAG, "No level found in SharedPreferences, using default: beginner");
                currentLevel = "beginner";
            }

        } catch (Exception e) {
            Log.e(TAG, "Error in handleLevelSelectionIntent: " + e.getMessage(), e);
            // Fallback to default level
            currentLevel = "beginner";
        }
    }

    private void showCurrentLevelStatus() {
        try {
            if (tvUserStatus != null) {
                String levelName = currentLevel.substring(0, 1).toUpperCase() + currentLevel.substring(1);
                String currentStatus = tvUserStatus.getText().toString();

                if (currentStatus.contains("Level:")) {
                    tvUserStatus.setText(currentStatus.replaceFirst("Level:.*", "Level: " + levelName));
                } else {
                    tvUserStatus.setText(currentStatus + " | Level: " + levelName);
                }
                Log.d(TAG, "Level status updated in UI: " + levelName);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in showCurrentLevelStatus: " + e.getMessage());
        }
    }

    private void initializeViews() {
        Log.d(TAG, "initializeViews started");

        try {
            // Text Views
            tvUserName = findViewById(R.id.tvUserName);
            tvUserStatus = findViewById(R.id.tvUserStatus);
            tvDailyGoal = findViewById(R.id.tvDailyGoal);
            tvProgressPercentage = findViewById(R.id.tvProgressPercentage);
            tvTimeSpent = findViewById(R.id.tvTimeSpent);
            tvCourseTitle = findViewById(R.id.tvCourseTitle);
            tvCourseProgress = findViewById(R.id.tvCourseProgress);
            tvNextLesson = findViewById(R.id.tvNextLesson);
            tvViewAllCourses = findViewById(R.id.tvViewAllCourses);

            // Progress Bars
            dailyProgressBar = findViewById(R.id.dailyProgressBar);
            courseProgressBar = findViewById(R.id.courseProgressBar);

            // Buttons
            btnResumeLearning = findViewById(R.id.btnResumeLearning);

            // Cards
            cardPractice = findViewById(R.id.cardPractice);
            cardChallenges = findViewById(R.id.cardChallenges);
            cardCourses = findViewById(R.id.cardCourses);
            cardResources = findViewById(R.id.cardResources);

            // Bottom Navigation
            bottomNav = findViewById(R.id.bottom_nav);

            Log.d(TAG, "All views initialized successfully");

        } catch (Exception e) {
            Log.e(TAG, "Error in initializeViews: " + e.getMessage(), e);
            Toast.makeText(this, "Error loading UI elements", Toast.LENGTH_SHORT).show();
            throw e; // Re-throw to see the error
        }
    }

    private void setupUserWelcome() {
        try {
            String userName = SharedPrefManager.getInstance(this).getUserName();
            String userEmail = SharedPrefManager.getInstance(this).getUserEmail();

            if (userName != null && !userName.isEmpty()) {
                tvUserName.setText("Hello, " + userName + "!");

                // Set greeting based on time of day
                String greeting = getGreetingBasedOnTime();
                tvUserStatus.setText(greeting + " Ready to learn?");
            } else if (userEmail != null && !userEmail.isEmpty()) {
                String nameFromEmail = userEmail.split("@")[0];
                tvUserName.setText("Hello, " + nameFromEmail + "!");
                tvUserStatus.setText("Welcome to LearnMAD!");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in setupUserWelcome: " + e.getMessage());
            tvUserName.setText("Hello, User!");
            tvUserStatus.setText("Welcome to LearnMAD!");
        }
    }

    private String getGreetingBasedOnTime() {
        try {
            int hour = Integer.parseInt(new SimpleDateFormat("HH", Locale.getDefault()).format(new Date()));
            if (hour < 12) {
                return "Good Morning! ";
            } else if (hour < 17) {
                return "Good Afternoon! ";
            } else {
                return "Good Evening! ";
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in getGreetingBasedOnTime: " + e.getMessage());
            return "Welcome! ";
        }
    }

    private void initializeSliderData() {
        try {
            sliderItems.clear();

            // You can customize slider items based on current level
            if (currentLevel.equals("beginner")) {
                sliderItems.add(new SliderItem(
                        "UI/UX Design Fundamentals",
                        "Master modern app design patterns and principles",
                        "Start Learning",
                        Color.parseColor("#6200EE"),
                        Color.WHITE
                ));

                sliderItems.add(new SliderItem(
                        "Kotlin Development",
                        "Become a Kotlin expert for Android development",
                        "Enroll Now",
                        Color.parseColor("#9C27B0"),
                        Color.WHITE
                ));
            } else if (currentLevel.equals("intermediate")) {
                sliderItems.add(new SliderItem(
                        "Advanced Android",
                        "Deep dive into advanced concepts and APIs",
                        "Explore",
                        Color.parseColor("#673AB7"),
                        Color.WHITE
                ));

                sliderItems.add(new SliderItem(
                        "Firebase Mastery",
                        "Learn backend integration and real-time databases",
                        "Learn More",
                        Color.parseColor("#2196F3"),
                        Color.WHITE
                ));
            } else if (currentLevel.equals("advanced")) {
                sliderItems.add(new SliderItem(
                        "Clean Architecture",
                        "Master advanced app architecture patterns",
                        "Start Learning",
                        Color.parseColor("#FF5722"),
                        Color.WHITE
                ));

                sliderItems.add(new SliderItem(
                        "Performance Optimization",
                        "Optimize your apps for maximum performance",
                        "Enroll Now",
                        Color.parseColor("#009688"),
                        Color.WHITE
                ));
            }

            // Add common items
            sliderItems.add(new SliderItem(
                    "Testing & Debugging",
                    "Learn professional testing techniques",
                    "Learn More",
                    Color.parseColor("#4CAF50"),
                    Color.WHITE
            ));

            sliderItems.add(new SliderItem(
                    "App Publishing",
                    "Publish your apps to Google Play Store",
                    "Explore",
                    Color.parseColor("#FF9800"),
                    Color.WHITE
            ));

            Log.d(TAG, "Slider data initialized for level: " + currentLevel);

        } catch (Exception e) {
            Log.e(TAG, "Error in initializeSliderData: " + e.getMessage());
            // Add default items as fallback
            sliderItems.add(new SliderItem(
                    "Android Basics",
                    "Start your Android development journey",
                    "Start Learning",
                    Color.parseColor("#6200EE"),
                    Color.WHITE
            ));
        }
    }

    private void setupCarousel() {
        try {
            RecyclerView carouselRecyclerView = findViewById(R.id.carouselRecyclerView);
            CarouselAdapter adapter = new CarouselAdapter(sliderItems);
            adapter.setOnSlideClickListener(this);

            LinearLayoutManager layoutManager = new LinearLayoutManager(
                    this,
                    LinearLayoutManager.HORIZONTAL,
                    false
            );

            carouselRecyclerView.setLayoutManager(layoutManager);
            carouselRecyclerView.setAdapter(adapter);

            // Auto-scroll carousel
            autoScrollCarousel(carouselRecyclerView);

            Log.d(TAG, "Carousel setup completed");

        } catch (Exception e) {
            Log.e(TAG, "Error in setupCarousel: " + e.getMessage());
        }
    }

    private void autoScrollCarousel(final RecyclerView recyclerView) {
        try {
            final int delay = 3000; // 3 seconds
            final Handler handler = new Handler();

            final Runnable runnable = new Runnable() {
                int count = 0;
                @Override
                public void run() {
                    if (count < sliderItems.size()) {
                        recyclerView.smoothScrollToPosition(count);
                        count++;
                        if (count >= sliderItems.size()) count = 0;
                    }
                    handler.postDelayed(this, delay);
                }
            };

            handler.postDelayed(runnable, delay);
        } catch (Exception e) {
            Log.e(TAG, "Error in autoScrollCarousel: " + e.getMessage());
        }
    }

    private void setupBottomNavigation() {
        try {
            bottomNav.setOnNavigationItemSelectedListener(item -> {
                try {
                    int itemId = item.getItemId();

                    if (itemId == R.id.navigation_home) {
                        // Already on home
                        return true;

                    } else if (itemId == R.id.navigation_learn) {
                        // Show toast until LearnActivity is created
                        Toast.makeText(this, "Learn Section Coming Soon!", Toast.LENGTH_SHORT).show();
                        return true;

                    } else if (itemId == R.id.navigation_sandbox) {
                        Toast.makeText(this, "Code Sandbox Coming Soon!", Toast.LENGTH_SHORT).show();
                        return true;

                    } else if (itemId == R.id.navigation_community) {
                        Toast.makeText(this, "Community Forum Coming Soon!", Toast.LENGTH_SHORT).show();
                        return true;

                    } else if (itemId == R.id.navigation_profile) {
                        // Use try-catch in case ProfileActivity doesn't exist yet
                        try {
                            Intent intent = new Intent(this, ProfileActivity.class);
                            startActivity(intent);
                        } catch (Exception e) {
                            Toast.makeText(this, "Profile Section Coming Soon!", Toast.LENGTH_SHORT).show();
                        }
                        return true;
                    }

                    return false;
                } catch (Exception e) {
                    Log.e(TAG, "Error in bottom nav click: " + e.getMessage());
                    return false;
                }
            });

            Log.d(TAG, "Bottom navigation setup completed");

        } catch (Exception e) {
            Log.e(TAG, "Error in setupBottomNavigation: " + e.getMessage());
        }
    }

    private void setupClickListeners() {
        try {
            // Quick Access Cards - Updated with level-specific actions
            cardPractice.setOnClickListener(v -> {
                String practiceText = "Opening Practice Exercises";
                switch (currentLevel) {
                    case "beginner":
                        practiceText = "Opening Beginner Practice Exercises";
                        break;
                    case "intermediate":
                        practiceText = "Opening Intermediate Practice Exercises";
                        break;
                    case "advanced":
                        practiceText = "Opening Advanced Practice Exercises";
                        break;
                }
                Toast.makeText(this, practiceText, Toast.LENGTH_SHORT).show();
            });

            cardChallenges.setOnClickListener(v -> {
                String challengeText = "Opening Coding Challenges";
                switch (currentLevel) {
                    case "beginner":
                        challengeText = "Opening Beginner Challenges";
                        break;
                    case "intermediate":
                        challengeText = "Opening Intermediate Challenges";
                        break;
                    case "advanced":
                        challengeText = "Opening Advanced Challenges";
                        break;
                }
                Toast.makeText(this, challengeText, Toast.LENGTH_SHORT).show();
            });

            cardCourses.setOnClickListener(v -> {
                Toast.makeText(this, "Viewing All Courses", Toast.LENGTH_SHORT).show();
            });

            cardResources.setOnClickListener(v -> {
                Toast.makeText(this, "Opening Learning Resources", Toast.LENGTH_SHORT).show();
            });

            // View All Courses
            tvViewAllCourses.setOnClickListener(v -> {
                Toast.makeText(this, "Viewing All Courses", Toast.LENGTH_SHORT).show();
            });

            // Resume Learning Button - Updated with level-specific content
            btnResumeLearning.setOnClickListener(v -> {
                String resumeText = "Resuming Android Studio Basics";
                switch (currentLevel) {
                    case "beginner":
                        resumeText = "Resuming Android Studio Basics";
                        break;
                    case "intermediate":
                        resumeText = "Resuming Intermediate Android Development";
                        break;
                    case "advanced":
                        resumeText = "Resuming Advanced Android Architecture";
                        break;
                }
                Toast.makeText(this, resumeText, Toast.LENGTH_SHORT).show();
            });

            // Add option to change level from MainActivity (Optional)
            tvUserName.setOnClickListener(v -> {
                // Show current level
                String levelName = currentLevel.substring(0, 1).toUpperCase() + currentLevel.substring(1);
                Toast.makeText(this, "Current Level: " + levelName, Toast.LENGTH_SHORT).show();
            });

            Log.d(TAG, "Click listeners setup completed");

        } catch (Exception e) {
            Log.e(TAG, "Error in setupClickListeners: " + e.getMessage());
        }
    }

    private void loadUserProgress() {
        try {
            // Load progress from Firestore or SharedPreferences
            String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "";

            if (!userId.isEmpty()) {
                db.collection("users").document(userId)
                        .get()
                        .addOnSuccessListener(documentSnapshot -> {
                            if (documentSnapshot.exists()) {
                                // Load progress data
                                Long dailyProgress = documentSnapshot.getLong("dailyProgress");
                                Long totalHours = documentSnapshot.getLong("totalHours");
                                Long completedLessons = documentSnapshot.getLong("completedLessons");
                                Long streak = documentSnapshot.getLong("streak");

                                if (dailyProgress != null) {
                                    updateProgressUI(dailyProgress.intValue(),
                                            totalHours != null ? totalHours.intValue() : 0,
                                            completedLessons != null ? completedLessons.intValue() : 0,
                                            streak != null ? streak.intValue() : 0);
                                }
                            }
                        })
                        .addOnFailureListener(e -> {
                            Log.e(TAG, "Error loading user progress from Firestore: " + e.getMessage());
                        });
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in loadUserProgress: " + e.getMessage());
        }
    }

    private void updateProgressUI(int progress, int hours, int lessons, int streak) {
        try {
            // Update daily progress
            dailyProgressBar.setProgress(progress);
            tvProgressPercentage.setText(progress + "%");

            // Update time spent
            tvTimeSpent.setText(hours + " min today");

            // Update stats
            TextView statsHours = findViewById(R.id.statsHours);
            TextView statsLessons = findViewById(R.id.statsLessons);
            TextView statsStreak = findViewById(R.id.statsStreak);

            if (statsHours != null) {
                statsHours.setText(String.valueOf(hours));
            }
            if (statsLessons != null) {
                statsLessons.setText(String.valueOf(lessons));
            }
            if (statsStreak != null) {
                statsStreak.setText(String.valueOf(streak));
            }

            // Update course progress
            int courseProgress = Math.min(progress, 100);
            courseProgressBar.setProgress(courseProgress);
            tvCourseProgress.setText(courseProgress + "%");
        } catch (Exception e) {
            Log.e(TAG, "Error in updateProgressUI: " + e.getMessage());
        }
    }

    private void animateProgressBars() {
        try {
            // Animate progress bars for smooth appearance
            ObjectAnimator.ofInt(dailyProgressBar, "progress", 0, dailyProgressBar.getProgress())
                    .setDuration(1000)
                    .start();

            ObjectAnimator.ofInt(courseProgressBar, "progress", 0, courseProgressBar.getProgress())
                    .setDuration(1000)
                    .start();
        } catch (Exception e) {
            Log.e(TAG, "Error in animateProgressBars: " + e.getMessage());
        }
    }

    @Override
    public void onSlideClick(int position, SliderItem slide) {
        Toast.makeText(this, "Opening: " + slide.getTitle(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onButtonClick(int position, SliderItem slide) {
        Toast.makeText(this, "Enrolling in: " + slide.getTitle(), Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            // Refresh data when returning
            loadUserProgress();
            if (bottomNav != null) {
                bottomNav.setSelectedItemId(R.id.navigation_home);
            }

            // Check if level was changed from Profile or Settings (Optional)
            String savedLevel = SharedPrefManager.getInstance(this).getSelectedLevel();
            if (!savedLevel.equals(currentLevel)) {
                currentLevel = savedLevel;
                // Refresh UI with new level
                initializeSliderData();
                setupCarousel();
                showCurrentLevelStatus();
                Log.d(TAG, "Level changed to: " + currentLevel);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in onResume: " + e.getMessage());
        }
    }

    // Add this method to use the level in your app
    public String getCurrentLevel() {
        return currentLevel;
    }

    // Optional: Method to change level from within MainActivity
    public void changeLevel(String newLevel) {
        try {
            this.currentLevel = newLevel;
            SharedPrefManager.getInstance(this).saveSelectedLevel(newLevel);

            // Refresh UI
            initializeSliderData();
            setupCarousel();
            showCurrentLevelStatus();

            String levelName = newLevel.substring(0, 1).toUpperCase() + newLevel.substring(1);
            Toast.makeText(this, "Switched to " + levelName + " level", Toast.LENGTH_SHORT).show();
            Log.d(TAG, "Level changed to: " + newLevel);
        } catch (Exception e) {
            Log.e(TAG, "Error in changeLevel: " + e.getMessage());
        }
    }
}