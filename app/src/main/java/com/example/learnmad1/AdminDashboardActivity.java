package com.example.learnmad1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

// Import the SharedPrefManager class
import com.example.learnmad1.SharedPrefManager;  // Add this line

public class AdminDashboardActivity extends AppCompatActivity {

    private TextView totalStudentsCount, activeCoursesCount, revenueAmount, welcomeText;
    private ImageView logoutButton;
    private Button manageUsersCard, manageCoursesCard, analyticsCard, settingsCard;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // Show welcome message
        Toast.makeText(this, "Welcome to Admin Dashboard!", Toast.LENGTH_SHORT).show();

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initializeViews();
        setupListeners();
        loadDashboardData();
    }

    private void initializeViews() {
        // Get all views from XML
        welcomeText = findViewById(R.id.welcomeText);
        totalStudentsCount = findViewById(R.id.totalStudentsCount);
        activeCoursesCount = findViewById(R.id.activeCoursesCount);
        revenueAmount = findViewById(R.id.revenueAmount);
        logoutButton = findViewById(R.id.logoutButton);

        // Action buttons
        manageUsersCard = findViewById(R.id.manageUsersCard);
        manageCoursesCard = findViewById(R.id.manageCoursesCard);
        analyticsCard = findViewById(R.id.analyticsCard);
        settingsCard = findViewById(R.id.settingsCard);

        // Set welcome text
        String adminName = SharedPrefManager.getInstance(this).getUserName();
        if (adminName.isEmpty()) adminName = "Admin";
        welcomeText.setText("Welcome, " + adminName + "!");
    }

    private void setupListeners() {
        // Logout button
        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performLogout();
            }
        });

        // Admin action buttons
        manageUsersCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(AdminDashboardActivity.this,
                        "Manage Users - Coming Soon",
                        Toast.LENGTH_SHORT).show();
            }
        });

        manageCoursesCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(AdminDashboardActivity.this,
                        "Manage Courses - Coming Soon",
                        Toast.LENGTH_SHORT).show();
            }
        });

        analyticsCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(AdminDashboardActivity.this,
                        "Analytics - Coming Soon",
                        Toast.LENGTH_SHORT).show();
            }
        });

        settingsCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(AdminDashboardActivity.this,
                        "Settings - Coming Soon",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadDashboardData() {
        // Load total students from Firestore
        db.collection("users")
                .whereEqualTo("role", "student")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot snapshot = task.getResult();
                        if (snapshot != null) {
                            totalStudentsCount.setText(String.valueOf(snapshot.size()));
                        }
                    } else {
                        totalStudentsCount.setText("0");
                    }
                });

        // Set placeholder values for now
        activeCoursesCount.setText("12");
        revenueAmount.setText("$2,850");
    }

    private void performLogout() {
        mAuth.signOut();
        // Use logout() instead of clear() for better user data management
        SharedPrefManager.getInstance(this).logout();

        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        // Optional: Ask for confirmation
        new android.app.AlertDialog.Builder(this)
                .setTitle("Exit Admin Panel")
                .setMessage("Do you want to exit admin dashboard?")
                .setPositiveButton("Exit", (dialog, which) -> finish())
                .setNegativeButton("Stay", null)
                .show();
    }
}