package com.example.learnmad1;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    // UI Views
    private ImageView btnClose;
    private TextView tabLogin, tabSignup, txtForgotPassword;
    private LinearLayout loginForm, signupForm;
    private EditText etLoginEmail, etLoginPassword, etSignupName, etSignupEmail, etSignupPassword;
    private CardView btnLoginSubmit, btnSignupSubmit;
    private CardView btnGoogle, btnGitHub;
    private ImageView btnShowPassword;
    private ProgressBar progressBarSignup; // Add this

    // Role Selection Views
    private Spinner roleSpinner;

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    // Role selection
    private String selectedRole = "";

    // UI State Variables
    private boolean isLoginTab = true;
    private boolean isPasswordVisible = false;
    private boolean isSignupInProgress = false; // Add this flag

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        Log.d("LOGIN", "Activity created");

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initializeViews();
        setupRoleSpinner();
        setupClickListeners();

        // Set initial tab state
        setActiveTab(isLoginTab);

        // Check if user is already logged in
        checkCurrentUser();
    }

    private void initializeViews() {
        Log.d("INIT", "Initializing views");

        try {
            // Initialize all UI components
            btnClose = findViewById(R.id.btnClose);
            tabLogin = findViewById(R.id.tabLogin);
            tabSignup = findViewById(R.id.tabSignup);
            txtForgotPassword = findViewById(R.id.txtForgotPassword);
            loginForm = findViewById(R.id.loginForm);
            signupForm = findViewById(R.id.signupForm);

            etLoginEmail = findViewById(R.id.etLoginEmail);
            etLoginPassword = findViewById(R.id.etLoginPassword);
            etSignupName = findViewById(R.id.etSignupName);
            etSignupEmail = findViewById(R.id.etSignupEmail);
            etSignupPassword = findViewById(R.id.etSignupPassword);

            btnLoginSubmit = findViewById(R.id.btnLoginSubmit);
            btnSignupSubmit = findViewById(R.id.btnSignupSubmit);
            btnGoogle = findViewById(R.id.btnGoogle);
            btnGitHub = findViewById(R.id.btnGitHub);
            btnShowPassword = findViewById(R.id.btnShowPassword);

            // Initialize spinner
            roleSpinner = findViewById(R.id.roleSpinner);

            // Initialize progress bar - Add this in your XML layout
            progressBarSignup = findViewById(R.id.progressBarSignup);
            if (progressBarSignup != null) {
                progressBarSignup.setVisibility(View.GONE);
            }

        } catch (Exception e) {
            Log.e("INIT", "Error initializing views: " + e.getMessage());
        }
    }

    private void setupRoleSpinner() {
        Log.d("ROLE_SETUP", "Setting up role spinner");

        try {
            // Create custom adapter with dark text color for spinner and white for dropdown
            ArrayAdapter<CharSequence> adapter = new ArrayAdapter<CharSequence>(
                    this,
                    android.R.layout.simple_spinner_item,
                    getResources().getStringArray(R.array.user_roles)
            ) {
                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    View view = super.getView(position, convertView, parent);
                    if (view instanceof TextView) {
                        TextView textView = (TextView) view;
                        textView.setTextColor(Color.parseColor("#333333"));
                        textView.setTextSize(16);
                        textView.setBackgroundColor(Color.TRANSPARENT);
                    }
                    return view;
                }

                @Override
                public View getDropDownView(int position, View convertView, ViewGroup parent) {
                    View view = super.getDropDownView(position, convertView, parent);
                    if (view instanceof TextView) {
                        TextView textView = (TextView) view;
                        textView.setTextColor(Color.WHITE);
                        textView.setBackgroundColor(Color.parseColor("#424242"));
                        textView.setTextSize(16);
                        textView.setPadding(16, 16, 16, 16);
                        view.setBackgroundResource(0);
                    }
                    return view;
                }
            };

            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            roleSpinner.setAdapter(adapter);
            roleSpinner.setSelection(0);

            // Set item selected listener
            roleSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    String selected = parent.getItemAtPosition(position).toString();
                    Log.d("ROLE_SELECTED", "Selected: " + selected + ", Position: " + position);

                    if (view != null && view instanceof TextView) {
                        TextView textView = (TextView) view;
                        textView.setTextColor(Color.parseColor("#333333"));
                    }

                    if (position > 0) {
                        selectedRole = selected.toLowerCase();
                        Toast.makeText(LoginActivity.this,
                                selected + " role selected",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        selectedRole = "";
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                    selectedRole = "";
                }
            });

            roleSpinner.setPopupBackgroundResource(android.R.color.darker_gray);

        } catch (Exception e) {
            Log.e("ROLE_SETUP", "Error setting up role spinner: " + e.getMessage());
            Toast.makeText(this, "Error setting up role selection", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupClickListeners() {
        // Close button
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        // Tab switching
        tabLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isLoginTab) {
                    isLoginTab = true;
                    setActiveTab(true);
                }
            }
        });

        tabSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isLoginTab) {
                    isLoginTab = false;
                    setActiveTab(false);
                }
            }
        });

        // Login button
        btnLoginSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etLoginEmail.getText().toString().trim();
                String password = etLoginPassword.getText().toString().trim();

                if (validateLogin(email, password)) {
                    loginUser(email, password);
                }
            }
        });

        // Signup button - FIXED VERSION WITH PROPER LOADING STATE
        btnSignupSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isSignupInProgress) {
                    Toast.makeText(LoginActivity.this, "Signup in progress...", Toast.LENGTH_SHORT).show();
                    return;
                }

                final String name = etSignupName.getText().toString().trim();
                final String email = etSignupEmail.getText().toString().trim();
                final String password = etSignupPassword.getText().toString().trim();

                // Get role directly from spinner (not from variable)
                String spinnerText = roleSpinner.getSelectedItem().toString();
                final String userRole;

                if (spinnerText.equals("Select Role") || spinnerText.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Please select a role", Toast.LENGTH_SHORT).show();
                    return;
                } else {
                    userRole = spinnerText.toLowerCase();
                }

                // Log for debugging
                Log.d("SIGNUP_DEBUG", "Starting signup for: " + email);
                Log.d("SIGNUP_DEBUG", "Role selected: " + userRole);
                Log.d("SIGNUP_DEBUG", "Spinner text: " + spinnerText);

                if (validateSignup(name, email, password)) {
                    // Start signup process
                    startSignupProcess(name, email, password, userRole);
                }
            }
        });

        // Forgot password
        txtForgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etLoginEmail.getText().toString().trim();
                if (TextUtils.isEmpty(email)) {
                    Toast.makeText(LoginActivity.this,
                            "Please enter your email first",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                mAuth.sendPasswordResetEmail(email)
                        .addOnCompleteListener(new OnCompleteListener<Void>() {
                            @Override
                            public void onComplete(@NonNull Task<Void> task) {
                                if (task.isSuccessful()) {
                                    Toast.makeText(LoginActivity.this,
                                            "Password reset email sent",
                                            Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(LoginActivity.this,
                                            "Failed to send reset email",
                                            Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
            }
        });

        // Show/hide password
        btnShowPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isPasswordVisible = !isPasswordVisible;
                if (isPasswordVisible) {
                    etLoginPassword.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
                    btnShowPassword.setColorFilter(Color.parseColor("#6200EE"));
                } else {
                    etLoginPassword.setInputType(android.text.InputType.TYPE_CLASS_TEXT |
                            android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
                    btnShowPassword.clearColorFilter();
                }
                etLoginPassword.setSelection(etLoginPassword.getText().length());
            }
        });
    }

    private void startSignupProcess(final String name, final String email, final String password, final String role) {
        // Set loading state
        isSignupInProgress = true;
        btnSignupSubmit.setEnabled(false);
        btnSignupSubmit.setAlpha(0.5f);

        if (progressBarSignup != null) {
            progressBarSignup.setVisibility(View.VISIBLE);
        }

        Log.d("SIGNUP_PROCESS", "Creating Firebase user...");

        // Step 1: Create Firebase Auth user
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (user != null) {
                                Log.d("SIGNUP_PROCESS", "Firebase user created: " + user.getUid());

                                // Step 2: Update user profile with name
                                UserProfileChangeRequest profileUpdates =
                                        new UserProfileChangeRequest.Builder()
                                                .setDisplayName(name)
                                                .build();

                                user.updateProfile(profileUpdates)
                                        .addOnCompleteListener(new OnCompleteListener<Void>() {
                                            @Override
                                            public void onComplete(@NonNull Task<Void> task) {
                                                if (task.isSuccessful()) {
                                                    Log.d("SIGNUP_PROCESS", "Profile updated, saving to Firestore");
                                                    // Step 3: Save to Firestore
                                                    saveUserToFirestore(user, name, email, role);
                                                } else {
                                                    // Profile update failed, but user is created
                                                    Log.e("SIGNUP_PROCESS", "Profile update failed: " + task.getException());
                                                    // Still save to Firestore
                                                    saveUserToFirestore(user, name, email, role);
                                                }
                                            }
                                        });
                            }
                        } else {
                            // Signup failed
                            resetSignupState();
                            Toast.makeText(LoginActivity.this,
                                    "Signup failed: " + task.getException().getMessage(),
                                    Toast.LENGTH_SHORT).show();
                            Log.e("SIGNUP_PROCESS", "Firebase auth failed: " + task.getException());
                        }
                    }
                });
    }

    private void saveUserToFirestore(FirebaseUser user, String name, String email, String role) {
        String userId = user.getUid();

        Log.d("FIRESTORE_SAVE", "Saving to Firestore - Role: " + role + ", UserId: " + userId);

        // Create user data object
        Map<String, Object> userData = new HashMap<>();
        userData.put("userId", userId);
        userData.put("name", name);
        userData.put("email", email);
        userData.put("role", role);
        userData.put("createdAt", FieldValue.serverTimestamp());

        // CRITICAL FIX: Save to BOTH collections for redundancy
        // Save to users collection (main)
        db.collection("users").document(userId)
                .set(userData)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Log.d("FIRESTORE_SAVE", "Saved to users collection");

                        // Also save to role-specific collection
                        if (role.equals("teacher")) {
                            db.collection("teachers").document(userId).set(userData)
                                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                                        @Override
                                        public void onSuccess(Void aVoid) {
                                            completeSignupProcess(userId, email, name, role);
                                        }
                                    })
                                    .addOnFailureListener(new OnFailureListener() {
                                        @Override
                                        public void onFailure(@NonNull Exception e) {
                                            Log.e("FIRESTORE_SAVE", "Failed to save to teachers collection: " + e.getMessage());
                                            // Still complete signup since main user is saved
                                            completeSignupProcess(userId, email, name, role);
                                        }
                                    });
                        } else {
                            db.collection("students").document(userId).set(userData)
                                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                                        @Override
                                        public void onSuccess(Void aVoid) {
                                            completeSignupProcess(userId, email, name, role);
                                        }
                                    })
                                    .addOnFailureListener(new OnFailureListener() {
                                        @Override
                                        public void onFailure(@NonNull Exception e) {
                                            Log.e("FIRESTORE_SAVE", "Failed to save to students collection: " + e.getMessage());
                                            completeSignupProcess(userId, email, name, role);
                                        }
                                    });
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e("FIRESTORE_SAVE", "Failed to save to users collection: " + e.getMessage());
                        resetSignupState();
                        Toast.makeText(LoginActivity.this,
                                "Failed to save user data. Please try again.",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void completeSignupProcess(String userId, String email, String name, String role) {
        Log.d("SIGNUP_COMPLETE", "Signup complete - Role: " + role);

        // Save to SharedPreferences
        SharedPrefManager.getInstance(LoginActivity.this)
                .saveUserData(userId, email, name, role);

        // Navigate to appropriate dashboard
        navigateToDashboard(role);
    }

    private void navigateToDashboard(String role) {
        Log.d("NAVIGATION", "Navigating to dashboard - Role: " + role);

        // Reset signup state
        resetSignupState();

        Intent intent;

        if (role.equals("teacher")) {
            intent = new Intent(LoginActivity.this, TeacherDashboardActivity.class);
            Toast.makeText(this, "Welcome Teacher!", Toast.LENGTH_SHORT).show();
            Log.d("NAVIGATION", "Starting TeacherDashboardActivity");
        } else {
            intent = new Intent(LoginActivity.this, LevelSelectionActivity.class);
            Toast.makeText(this, "Welcome Student!", Toast.LENGTH_SHORT).show();
            Log.d("NAVIGATION", "Starting LevelSelectionActivity");
        }

        // Clear all activities and start new
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void resetSignupState() {
        isSignupInProgress = false;
        btnSignupSubmit.setEnabled(true);
        btnSignupSubmit.setAlpha(1f);

        if (progressBarSignup != null) {
            progressBarSignup.setVisibility(View.GONE);
        }
    }

    // Login user
    private void loginUser(String email, String password) {
        btnLoginSubmit.setEnabled(false);
        btnLoginSubmit.setAlpha(0.7f);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (user != null) {
                                // Check user role from Firestore and navigate
                                checkUserRoleAndNavigate(user.getUid(), user.getEmail());
                            }
                        } else {
                            btnLoginSubmit.setEnabled(true);
                            btnLoginSubmit.setAlpha(1f);
                            Toast.makeText(LoginActivity.this,
                                    "Login failed: " + task.getException().getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    // Check user role from Firestore collections - UPDATED TO CHECK "users" COLLECTION FIRST
    private void checkUserRoleAndNavigate(String userId, String email) {
        // FIRST: Check in unified users collection
        db.collection("users").document(userId).get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                            DocumentSnapshot document = task.getResult();
                            String role = document.getString("role");
                            String name = document.getString("name");
                            if (name == null) name = "User";

                            Log.d("LOGIN_ROLE", "Found role in users collection: " + role);

                            // Save to SharedPreferences
                            SharedPrefManager.getInstance(LoginActivity.this)
                                    .saveUserData(userId, email, name, role);

                            // Navigate based on role
                            navigateAfterLogin(role, userId, email, name);
                        } else {
                            // Fallback: Check in separate collections
                            checkLegacyCollections(userId, email);
                        }
                    }
                });
    }

    private void checkLegacyCollections(String userId, String email) {
        // Check students collection
        db.collection("students").document(userId).get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                            DocumentSnapshot document = task.getResult();
                            String name = document.getString("name");
                            if (name == null) name = "User";

                            // Save to SharedPreferences
                            SharedPrefManager.getInstance(LoginActivity.this)
                                    .saveUserData(userId, email, name, "student");

                            // Navigate to student dashboard
                            Intent intent = new Intent(LoginActivity.this, LevelSelectionActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        } else {
                            // Not a student, check teachers
                            checkTeacherCollection(userId, email);
                        }
                    }
                });
    }

    private void checkTeacherCollection(String userId, String email) {
        db.collection("teachers").document(userId).get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                            DocumentSnapshot document = task.getResult();
                            String name = document.getString("name");
                            if (name == null) name = "User";

                            // Save to SharedPreferences
                            SharedPrefManager.getInstance(LoginActivity.this)
                                    .saveUserData(userId, email, name, "teacher");

                            // Navigate to teacher dashboard
                            Intent intent = new Intent(LoginActivity.this, TeacherDashboardActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        } else {
                            // Not a teacher, check admins
                            checkAdminCollection(userId, email);
                        }
                    }
                });
    }

    private void checkAdminCollection(String userId, String email) {
        db.collection("admins").document(userId).get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        btnLoginSubmit.setEnabled(true);
                        btnLoginSubmit.setAlpha(1f);

                        if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                            DocumentSnapshot document = task.getResult();
                            String name = document.getString("name");
                            if (name == null) name = "User";

                            // Save to SharedPreferences
                            SharedPrefManager.getInstance(LoginActivity.this)
                                    .saveUserData(userId, email, name, "admin");

                            // Navigate to admin dashboard
                            Intent intent = new Intent(LoginActivity.this, AdminDashboardActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        } else {
                            // User not found in any collection
                            Toast.makeText(LoginActivity.this,
                                    "User not found in database",
                                    Toast.LENGTH_SHORT).show();
                            // Sign out since data is inconsistent
                            mAuth.signOut();
                        }
                    }
                });
    }

    private void navigateAfterLogin(String role, String userId, String email, String name) {
        Intent intent;

        if (role.equals("admin")) {
            intent = new Intent(LoginActivity.this, AdminDashboardActivity.class);
        } else if (role.equals("teacher")) {
            intent = new Intent(LoginActivity.this, TeacherDashboardActivity.class);
        } else {
            intent = new Intent(LoginActivity.this, LevelSelectionActivity.class);
        }

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    // ==================== HELPER METHODS ====================

    private void checkCurrentUser() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            // Already logged in, get role from SharedPreferences
            String role = SharedPrefManager.getInstance(this).getUserRole();
            if (role == null || role.isEmpty()) {
                // If no role in SharedPreferences, check Firestore
                checkUserRoleAndNavigate(currentUser.getUid(), currentUser.getEmail());
            } else {
                // Navigate based on stored role
                Log.d("CURRENT_USER", "User already logged in with role: " + role);
                navigateAfterLogin(role, currentUser.getUid(), currentUser.getEmail(),
                        SharedPrefManager.getInstance(this).getUserName());
            }
        }
    }

    private void setActiveTab(boolean isLogin) {
        if (isLogin) {
            tabLogin.setBackgroundColor(Color.parseColor("#6200EE"));
            tabLogin.setTextColor(Color.WHITE);
            tabLogin.setElevation(4f);
            tabSignup.setBackgroundColor(Color.TRANSPARENT);
            tabSignup.setTextColor(Color.parseColor("#666666"));
            tabSignup.setElevation(0f);
            loginForm.setVisibility(View.VISIBLE);
            signupForm.setVisibility(View.GONE);
        } else {
            tabSignup.setBackgroundColor(Color.parseColor("#6200EE"));
            tabSignup.setTextColor(Color.WHITE);
            tabSignup.setElevation(4f);
            tabLogin.setBackgroundColor(Color.TRANSPARENT);
            tabLogin.setTextColor(Color.parseColor("#666666"));
            tabLogin.setElevation(0f);
            loginForm.setVisibility(View.GONE);
            signupForm.setVisibility(View.VISIBLE);
        }
    }

    private boolean validateLogin(String email, String password) {
        if (TextUtils.isEmpty(email)) {
            etLoginEmail.setError("Email required");
            return false;
        }
        if (TextUtils.isEmpty(password)) {
            etLoginPassword.setError("Password required");
            return false;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etLoginEmail.setError("Valid email required");
            return false;
        }
        return true;
    }

    private boolean validateSignup(String name, String email, String password) {
        if (TextUtils.isEmpty(name)) {
            etSignupName.setError("Name required");
            return false;
        }
        if (TextUtils.isEmpty(email)) {
            etSignupEmail.setError("Email required");
            return false;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etSignupEmail.setError("Valid email required");
            return false;
        }
        if (TextUtils.isEmpty(password)) {
            etSignupPassword.setError("Password required");
            return false;
        }
        if (password.length() < 6) {
            etSignupPassword.setError("Password must be 6+ characters");
            return false;
        }
        return true;
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}