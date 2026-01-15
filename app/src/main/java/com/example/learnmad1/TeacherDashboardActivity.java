package com.example.learnmad1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class TeacherDashboardActivity extends AppCompatActivity {

    // UI Elements
    private TextView welcomeText, teacherEmail, teacherId, lastLoginText;
    private TextView totalStudents, totalCourses, activeStudentsText;
    private TextView newAssignments, pendingReviews, studentQuestions;
    private CardView cardStudents, cardCourses;
    private MaterialButton btnCreateFirstCourse;
    private RecyclerView coursesRecyclerView;
    private View emptyCoursesLayout;

    // Clickable Cards
    private CardView btnAddCourse, btnViewStudents, btnAssignments, btnAnalytics;
    private TextView btnViewAllCourses;

    // Firebase
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_dashboard);

        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        currentUserId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "";

        initializeViews();
        setupClickListeners();
        loadTeacherData();
        loadDashboardStats();
        loadRecentActivity();
    }

    private void initializeViews() {
        // Text Views
        welcomeText = findViewById(R.id.welcomeText);
        teacherEmail = findViewById(R.id.teacherEmail);
        teacherId = findViewById(R.id.teacherId);
        lastLoginText = findViewById(R.id.lastLoginText);
        totalStudents = findViewById(R.id.totalStudents);
        totalCourses = findViewById(R.id.totalCourses);
        activeStudentsText = findViewById(R.id.activeStudentsText);
        newAssignments = findViewById(R.id.newAssignments);
        pendingReviews = findViewById(R.id.pendingReviews);
        studentQuestions = findViewById(R.id.studentQuestions);

        // Cards
        cardStudents = findViewById(R.id.cardStudents);
        cardCourses = findViewById(R.id.cardCourses);

        // Buttons
        btnAddCourse = findViewById(R.id.btnAddCourse);
        btnViewStudents = findViewById(R.id.btnViewStudents);
        btnAssignments = findViewById(R.id.btnAssignments);
        btnAnalytics = findViewById(R.id.btnAnalytics);
        btnViewAllCourses = findViewById(R.id.btnViewAllCourses);
        btnCreateFirstCourse = findViewById(R.id.btnCreateFirstCourse);

        // RecyclerView
        coursesRecyclerView = findViewById(R.id.coursesRecyclerView);
        emptyCoursesLayout = findViewById(R.id.emptyCoursesLayout);
        coursesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    private void setupClickListeners() {
        // Logout
        findViewById(R.id.logoutButton).setOnClickListener(v -> performLogout());

        // Stat Cards
        cardStudents.setOnClickListener(v -> openViewStudents());
        cardCourses.setOnClickListener(v -> openViewAllCourses());

        // Quick Action Cards
        btnAddCourse.setOnClickListener(v -> openAddCourse());
        btnViewStudents.setOnClickListener(v -> openViewStudents());
        btnAssignments.setOnClickListener(v -> openAssignments());
        btnAnalytics.setOnClickListener(v -> openAnalytics());

        // View All Courses
        btnViewAllCourses.setOnClickListener(v -> openViewAllCourses());

        // Create First Course
        btnCreateFirstCourse.setOnClickListener(v -> openAddCourse());
    }

    // ========== BUTTON ACTION METHODS ==========

    private void openAddCourse() {
        // For now, show a Toast. You can create AddCourseActivity later.
        Toast.makeText(this, "Add Course Feature Coming Soon!", Toast.LENGTH_SHORT).show();
        // Uncomment below when you create AddCourseActivity
        // Intent intent = new Intent(this, AddCourseActivity.class);
        // startActivity(intent);
    }

    private void openViewStudents() {
        Toast.makeText(this, "View Students Feature Coming Soon!", Toast.LENGTH_SHORT).show();
        // Intent intent = new Intent(this, ViewStudentsActivity.class);
        // startActivity(intent);
    }

    private void openViewAllCourses() {
        Toast.makeText(this, "View All Courses Feature Coming Soon!", Toast.LENGTH_SHORT).show();
        // Intent intent = new Intent(this, ViewAllCoursesActivity.class);
        // startActivity(intent);
    }

    private void openAssignments() {
        Toast.makeText(this, "Assignments Feature Coming Soon!", Toast.LENGTH_SHORT).show();
        // Intent intent = new Intent(this, AssignmentsActivity.class);
        // startActivity(intent);
    }

    private void openAnalytics() {
        Toast.makeText(this, "Analytics Feature Coming Soon!", Toast.LENGTH_SHORT).show();
        // Intent intent = new Intent(this, AnalyticsActivity.class);
        // startActivity(intent);
    }

    private void loadTeacherData() {
        String teacherName = SharedPrefManager.getInstance(this).getUserName();
        String email = SharedPrefManager.getInstance(this).getUserEmail();

        if (teacherName != null && !teacherName.isEmpty()) {
            welcomeText.setText("Welcome back, " + teacherName + "!");
        } else {
            welcomeText.setText("Welcome back, Teacher!");
        }

        if (email != null && !email.isEmpty()) {
            teacherEmail.setText(email);
        } else if (auth.getCurrentUser() != null && auth.getCurrentUser().getEmail() != null) {
            teacherEmail.setText(auth.getCurrentUser().getEmail());
        }

        // Generate short ID
        String shortId = currentUserId.length() > 8 ?
                currentUserId.substring(0, 8) : currentUserId;
        teacherId.setText("ID: " + shortId);

        // Last login time
        String currentTime = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                .format(new Date());
        lastLoginText.setText("Last login: " + currentTime);
    }

    private void loadDashboardStats() {
        // Load student count
        db.collection("students")
                .whereEqualTo("teacherId", currentUserId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    totalStudents.setText(String.valueOf(queryDocumentSnapshots.size()));
                })
                .addOnFailureListener(e -> {
                    // If collection doesn't exist, show 0
                    totalStudents.setText("0");
                });

        // Load course count
        db.collection("courses")
                .whereEqualTo("teacherId", currentUserId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int courseCount = queryDocumentSnapshots.size();
                    totalCourses.setText(String.valueOf(courseCount));

                    // Show/hide empty state
                    if (courseCount > 0) {
                        coursesRecyclerView.setVisibility(View.VISIBLE);
                        emptyCoursesLayout.setVisibility(View.GONE);
                    } else {
                        coursesRecyclerView.setVisibility(View.GONE);
                        emptyCoursesLayout.setVisibility(View.VISIBLE);
                    }
                })
                .addOnFailureListener(e -> {
                    // If collection doesn't exist, show 0
                    totalCourses.setText("0");
                    coursesRecyclerView.setVisibility(View.GONE);
                    emptyCoursesLayout.setVisibility(View.VISIBLE);
                });
    }

    private void loadRecentActivity() {
        // Load today's assignments
        db.collection("assignments")
                .whereEqualTo("teacherId", currentUserId)
                .whereEqualTo("status", "pending")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    newAssignments.setText(String.valueOf(queryDocumentSnapshots.size()));
                })
                .addOnFailureListener(e -> {
                    newAssignments.setText("0");
                });

        // Load active students today
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        Date today = calendar.getTime();

        db.collection("students")
                .whereEqualTo("teacherId", currentUserId)
                .whereGreaterThanOrEqualTo("lastActive", today)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    activeStudentsText.setText(queryDocumentSnapshots.size() + " active");
                })
                .addOnFailureListener(e -> {
                    activeStudentsText.setText("0 active");
                });

        // Set dummy data for now
        pendingReviews.setText("0");
        studentQuestions.setText("0");
    }

    private void performLogout() {
        auth.signOut();
        SharedPrefManager.getInstance(this).logout();

        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when returning to dashboard
        loadDashboardStats();
        loadRecentActivity();
    }
}