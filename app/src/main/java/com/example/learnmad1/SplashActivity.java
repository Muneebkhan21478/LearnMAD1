package com.example.learnmad1;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class SplashActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private Handler handler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        handler = new Handler();

        // Wait 2 seconds then check user status
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                checkUserStatus();
            }
        }, 2000);
    }

    private void checkUserStatus() {
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser != null) {
            // User is logged in, check their role
            checkUserRoleAndNavigate(currentUser.getUid());
        } else {
            // No user logged in, go to Landing Page
            startActivity(new Intent(SplashActivity.this, LandingPageActivity.class));
            finish();
        }
    }

    private void checkUserRoleAndNavigate(String userId) {
        // First check SharedPreferences (fast)
        if (SharedPrefManager.getInstance(this).isLoggedIn()) {
            String role = SharedPrefManager.getInstance(this).getUserRole();
            navigateBasedOnRole(role);
            return;
        }

        // If not in SharedPreferences, check Firestore
        db.collection("users").document(userId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        String role = "student"; // Default
                        String email = "";
                        String name = "User";

                        if (document.exists()) {
                            role = document.getString("role");
                            email = document.getString("email");
                            name = document.getString("name");
                            if (role == null) role = "student";
                            if (name == null) name = "User";
                        }

                        // Save to SharedPreferences for next time
                        SharedPrefManager.getInstance(this)
                                .saveUserData(userId, email, name, role);

                        navigateBasedOnRole(role);
                    } else {
                        // If Firestore fails, default to student
                        navigateBasedOnRole("student");
                    }
                });
    }

    private void navigateBasedOnRole(String role) {
        Intent intent;

        if (role.equals("admin")) {
            intent = new Intent(SplashActivity.this, AdminDashboardActivity.class);
        } else {
            intent = new Intent(SplashActivity.this, LevelSelectionActivity.class);
        }

        // Clear all previous activities
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
        }
    }
}