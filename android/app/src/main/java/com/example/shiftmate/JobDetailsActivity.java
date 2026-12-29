package com.example.shiftmate;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;


public class JobDetailsActivity extends ShiftActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showScreen(R.layout.activity_job_details, 0);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        long jobId = getIntent().getLongExtra("job_id", -1);

        if (jobId == -1) {
            Toast.makeText(this, "Job information is missing.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView titleView = findViewById(R.id.tvJobTitle);
        TextView employerView = findViewById(R.id.tvEmployer);
        TextView rateView = findViewById(R.id.tvHourlyRate);
        TextView locationView = findViewById(R.id.tvLocation);
        TextView typeView = findViewById(R.id.tvEmploymentType);
        TextView daysView = findViewById(R.id.tvWorkingDays);
        TextView timeView = findViewById(R.id.tvShiftTime);
        TextView descriptionView = findViewById(R.id.tvDescription);
        Button saveButton = findViewById(R.id.btnSaveJob);
        Button applyButton = findViewById(R.id.btnApplyNow);

        DatabaseHelper databaseHelper = new DatabaseHelper(this);

        try (Cursor cursor = databaseHelper.getJobById(jobId)) {
            if (!cursor.moveToFirst()) {
                Toast.makeText(this, "Job not found.", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            titleView.setText(cursor.getString(cursor.getColumnIndexOrThrow("title")));
            employerView.setText(cursor.getString(cursor.getColumnIndexOrThrow("employer")));
            rateView.setText(getString(R.string.shift_pay_per_hour,
                    cursor.getDouble(cursor.getColumnIndexOrThrow("hourly_rate"))));
            locationView.setText(cursor.getString(cursor.getColumnIndexOrThrow("location")));
            typeView.setText(cursor.getString(
                    cursor.getColumnIndexOrThrow("employment_type")));
            String days = cursor.getString(cursor.getColumnIndexOrThrow("working_days"));
            String shift = cursor.getString(cursor.getColumnIndexOrThrow("shift_time"));
            daysView.setText(getString(R.string.shift_days_value, days));
            timeView.setText(getString(R.string.shift_time_value, shift));
            TextView match = findViewById(R.id.tvDetailMatch);
            boolean fits = ShiftAvailability.matches(days, shift, ShiftAvailability.read(this));
            match.setText(fits ? R.string.shift_fits_your_timetable : R.string.shift_compare_your_timetable);
            match.setBackgroundResource(fits ? R.drawable.shift_amber : R.drawable.shift_neutral);
            descriptionView.setText(cursor.getString(
                    cursor.getColumnIndexOrThrow("description")));
            applyButton.setEnabled(!databaseHelper.hasActiveApplication(jobId));
            if (!applyButton.isEnabled()) {
                applyButton.setText(R.string.shift_applied);
            }
        } finally {
            databaseHelper.close();
        }

        saveButton.setOnClickListener(v -> {
            DatabaseHelper saveHelper = new DatabaseHelper(this);
            long result = saveHelper.saveJob(jobId);
            saveHelper.close();

            if (result == -1) {
                Toast.makeText(this,
                        "Could not save. This job may already be saved.",
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Job saved.", Toast.LENGTH_SHORT).show();
            }
        });
        applyButton.setOnClickListener(v -> {
            DatabaseHelper applicationHelper = new DatabaseHelper(this);
            long applicationId;

            try {
                applicationId = applicationHelper.applyForJob(jobId);
            } finally {
                applicationHelper.close();
            }

            if (applicationId == -1) {
                Toast.makeText(this,
                        "Application could not be saved.",
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this,
                        "Application submitted.",
                        Toast.LENGTH_SHORT).show();
                applyButton.setEnabled(false);
                applyButton.setText(R.string.shift_applied);
            }
        });
    }
}
