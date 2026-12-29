package com.example.shiftmate;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends ShiftActivity {
    private static final String TAG = "ShiftMateLifecycle";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.Theme_ShiftMate);
        super.onCreate(savedInstanceState);
        showScreen(R.layout.activity_main, R.id.nav_home);

        findViewById(R.id.btnSearch).setOnClickListener(v -> openSearch(SearchActivity.MODE_KEYWORD));
        findViewById(R.id.btnNear).setOnClickListener(v -> openSearch(SearchActivity.MODE_NEAR));
        findViewById(R.id.btnPay).setOnClickListener(v -> openSearch(SearchActivity.MODE_PAY));
        findViewById(R.id.btnFit).setOnClickListener(v -> openSearch(SearchActivity.MODE_FIT));
    }

    private void openSearch(String mode) {
        Intent intent = new Intent(this, SearchActivity.class);
        intent.putExtra(SearchActivity.EXTRA_MODE, mode);
        startActivity(intent);
    }

    private void showRecommendedJobs() {
        LinearLayout container = findViewById(R.id.recommendedJobs);
        container.removeAllViews();
        DatabaseHelper database = new DatabaseHelper(this);
        boolean[][] availability = ShiftAvailability.read(this);
        ArrayList<View> matches = new ArrayList<>();
        ArrayList<View> otherJobs = new ArrayList<>();
        try (Cursor jobs = database.getAllJobs()) {
            while (jobs.moveToNext()) {
                long id = jobs.getLong(jobs.getColumnIndexOrThrow("id"));
                String title = jobs.getString(jobs.getColumnIndexOrThrow("title"));
                String employer = jobs.getString(jobs.getColumnIndexOrThrow("employer"));
                String days = jobs.getString(jobs.getColumnIndexOrThrow("working_days"));
                String shift = jobs.getString(jobs.getColumnIndexOrThrow("shift_time"));
                String location = jobs.getString(jobs.getColumnIndexOrThrow("location"));
                double rate = jobs.getDouble(jobs.getColumnIndexOrThrow("hourly_rate"));
                boolean fits = ShiftAvailability.matches(days, shift, availability);
                ArrayList<View> group = fits ? matches : otherJobs;
                if (group.size() >= 3) continue;

                View card = getLayoutInflater().inflate(R.layout.item_recommended_job, container, false);
                ((TextView) card.findViewById(R.id.tvCardTitle)).setText(title);
                ((TextView) card.findViewById(R.id.tvCardEmployer)).setText(getString(R.string.shift_employer_and_location, employer, location));
                ((TextView) card.findViewById(R.id.tvCardSummary)).setText(String.format(
                        Locale.getDefault(), "RM%.2f/hr · %s\n%s", rate, days, shift));
                TextView match = card.findViewById(R.id.tvCardMatch);
                match.setText(fits ? R.string.shift_fits_your_timetable : R.string.shift_check_your_timetable);
                if (fits) {
                    match.setBackgroundResource(R.drawable.shift_amber);
                    int inset = Math.round(6 * getResources().getDisplayMetrics().density);
                    match.setPadding(inset, inset, inset, inset);
                }
                card.setOnClickListener(v -> openJob(id));
                Button quickApply = card.findViewById(R.id.btnQuickApply);
                boolean applied = database.hasActiveApplication(id);
                quickApply.setEnabled(!applied);
                if (applied) quickApply.setText(R.string.shift_applied);
                quickApply.setOnClickListener(v -> confirmApplication(id, title));
                group.add(card);
            }
        } finally {
            database.close();
        }
        matches.addAll(otherJobs);
        for (int i = 0; i < Math.min(3, matches.size()); i++) container.addView(matches.get(i));
        if (matches.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(R.string.shift_no_jobs);
            container.addView(empty);
        }
    }

    private void confirmApplication(long jobId, String title) {
        new AlertDialog.Builder(this)
                .setTitle("Apply for " + title + "?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Apply", (dialog, which) -> {
                    DatabaseHelper database = new DatabaseHelper(this);
                    long application;
                    try {
                        application = database.applyForJob(jobId);
                    } finally {
                        database.close();
                    }
                    Toast.makeText(this, application >= 0 ? "Application submitted."
                            : "Application could not be saved.", Toast.LENGTH_SHORT).show();
                    showRecommendedJobs();
                }).show();
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "MainActivity: onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "MainActivity: onResume");
        showRecommendedJobs();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "MainActivity: onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "MainActivity: onStop");
    }
}
