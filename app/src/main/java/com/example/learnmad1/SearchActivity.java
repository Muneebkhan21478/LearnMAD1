package com.example.learnmad1;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SearchActivity extends AppCompatActivity {

    private EditText etSearch;
    private ImageView btnBack, btnClear;
    private RecyclerView rvSuggestions, rvRecommendations, rvRecent;
    private List<String> suggestions = new ArrayList<>();
    private List<String> recommendations = new ArrayList<>();
    private List<String> recentSearches = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        initializeViews();
        setupData();
        setupListeners();
    }

    private void initializeViews() {
        etSearch = findViewById(R.id.etSearch);
        btnBack = findViewById(R.id.btnBack);
        btnClear = findViewById(R.id.btnClear);

        rvSuggestions = findViewById(R.id.rvSuggestions);
        rvRecommendations = findViewById(R.id.rvRecommendations);
        rvRecent = findViewById(R.id.rvRecent);
    }

    private void setupData() {
        // Suggestions (auto-complete)
        suggestions = Arrays.asList(
                "Android Studio Basics",
                "Kotlin Programming",
                "Java for Android",
                "Material Design",
                "RecyclerView Tutorial",
                "Room Database",
                "Retrofit API",
                "Firebase Authentication",
                "MVVM Architecture",
                "Coroutines",
                "LiveData",
                "ViewModel",
                "Navigation Component",
                "Jetpack Compose",
                "UI/UX Design"
        );

        // Recommendations (popular topics)
        recommendations = Arrays.asList(
                "🔥 Beginner Android Course",
                "📱 Build a Todo App",
                "🎨 Material Design Guidelines",
                "⚡ Kotlin Crash Course",
                "💾 SQLite Database",
                "🌐 REST API Integration",
                "🔐 Firebase Auth & Database",
                "📊 MVVM Pattern Explained",
                "🔄 LiveData & ViewModel",
                "🧩 Jetpack Components"
        );

        // Recent searches (from SharedPreferences or DB)
        recentSearches = new ArrayList<>(Arrays.asList(
                "RecyclerView",
                "API Integration",
                "Room Database"
        ));

        // Setup adapters
        setupRecyclerView(rvSuggestions, suggestions);
        setupRecyclerView(rvRecommendations, recommendations);
        setupRecyclerView(rvRecent, recentSearches);
    }

    private void setupRecyclerView(RecyclerView recyclerView, List<String> data) {
        SearchAdapter adapter = new SearchAdapter(data, query -> {
            // When item clicked, set it in search box
            etSearch.setText(query);
            performSearch(query);
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupListeners() {
        // Back button
        btnBack.setOnClickListener(v -> onBackPressed());

        // Clear search text
        btnClear.setOnClickListener(v -> {
            etSearch.setText("");
            btnClear.setVisibility(View.GONE);
        });

        // Search text change listener
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                btnClear.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                filterSuggestions(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Keyboard search/enter action
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                performSearch(etSearch.getText().toString());
                return true;
            }
            return false;
        });

        // Focus search field when activity starts
        etSearch.requestFocus();
    }

    private void filterSuggestions(String query) {
        if (query.isEmpty()) {
            rvSuggestions.setVisibility(View.GONE);
            return;
        }

        List<String> filtered = new ArrayList<>();
        for (String suggestion : suggestions) {
            if (suggestion.toLowerCase().contains(query.toLowerCase())) {
                filtered.add(suggestion);
            }
        }

        SearchAdapter adapter = new SearchAdapter(filtered, this::performSearch);
        rvSuggestions.setAdapter(adapter);
        rvSuggestions.setVisibility(filtered.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void performSearch(String query) {
        if (query.trim().isEmpty()) {
            Toast.makeText(this, "Please enter a search term", Toast.LENGTH_SHORT).show();
            return;
        }

        // Hide keyboard - FIXED: Added WindowManager import
        etSearch.clearFocus();
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);

        // Show search results (you'll implement this later)
        Toast.makeText(this, "Searching for: " + query, Toast.LENGTH_SHORT).show();

        // Add to recent searches
        if (!recentSearches.contains(query)) {
            recentSearches.add(0, query);
            setupRecyclerView(rvRecent, recentSearches);
        }
    }
}