package com.example.shiftmate;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import android.widget.Toast;

import java.util.ArrayList;

public class SavedJobsActivity extends ShiftActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showScreen(R.layout.activity_saved_jobs, R.id.nav_saved);

        TextView emptyMessage = findViewById(R.id.tvEmptySavedJobs);
        ListView savedJobsList = findViewById(R.id.listSavedJobs);

        ArrayList<ShiftRowAdapter.Row> jobItems = new ArrayList<>();
        DatabaseHelper databaseHelper = new DatabaseHelper(this);

        try {
            try (Cursor cursor = databaseHelper.getSavedJobs()) {
                while (cursor.moveToNext()) {
                    long jobId = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
                    String title = cursor.getString(
                            cursor.getColumnIndexOrThrow("title")
                    );
                    String employer = cursor.getString(
                            cursor.getColumnIndexOrThrow("employer")
                    );
                    double hourlyRate = cursor.getDouble(
                            cursor.getColumnIndexOrThrow("hourly_rate")
                    );

                    jobItems.add(new ShiftRowAdapter.Row(jobId, title,
                            employer + " · RM" + hourlyRate + "/hour", "", 0));
                }
            }
        } finally {
            databaseHelper.close();
        }

        if (jobItems.isEmpty()) {
            emptyMessage.setVisibility(View.VISIBLE);
            savedJobsList.setVisibility(View.GONE);
        } else {
            emptyMessage.setVisibility(View.GONE);
            savedJobsList.setVisibility(View.VISIBLE);

            savedJobsList.setAdapter(new ShiftRowAdapter(this, jobItems));
            savedJobsList.setOnItemClickListener((parent, view, position, rowId) ->
                    openJob(jobItems.get(position).id));
            savedJobsList.setOnItemLongClickListener((parent, view, position, rowId) -> {
                long selectedJobId = jobItems.get(position).id;

                new AlertDialog.Builder(this)
                        .setTitle("Remove saved job?")
                        .setMessage("Remove this job from your saved jobs?")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Remove", (dialog, which) -> {
                            DatabaseHelper removeHelper = new DatabaseHelper(this);
                            int removedRows;

                            try {
                                removedRows = removeHelper.removeSavedJob(selectedJobId);
                            } finally {
                                removeHelper.close();
                            }

                            if (removedRows > 0) {
                                Toast.makeText(this, "Job removed.", Toast.LENGTH_SHORT).show();
                                recreate();
                            } else {
                                Toast.makeText(this, "Saved job was not found.", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .show();

                return true;
            });
        }
    }
}
