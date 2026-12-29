package com.example.shiftmate;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.google.android.material.tabs.TabLayout;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.TimeZone;

public class MyApplicationsActivity extends ShiftActivity {
    private static final String[] TAB_LABELS = {"Applied", "Confirmed", "Done"};
    private static final String[] STATUSES = {"Pending", "Confirmed", "Completed"};
    private static final String STATE_TAB = "application_tab";
    private TabLayout tabs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showScreen(R.layout.activity_my_applications, R.id.nav_shifts);
        tabs = findViewById(R.id.statusTabs);
        tabs.setTabMode(TabLayout.MODE_FIXED);
        for (String label : TAB_LABELS) tabs.addTab(tabs.newTab().setText(label));
        if (savedInstanceState != null) {
            tabs.selectTab(tabs.getTabAt(savedInstanceState.getInt(STATE_TAB)));
        }
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) { showApplications(tab.getPosition()); }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        showApplications(tabs.getSelectedTabPosition());
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt(STATE_TAB, tabs.getSelectedTabPosition());
    }

    private void showApplications(int tab) {
        ArrayList<ShiftRowAdapter.Row> applications = new ArrayList<>();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        formatter.setTimeZone(TimeZone.getTimeZone("Asia/Kuala_Lumpur"));
        DatabaseHelper database = new DatabaseHelper(this);
        try (Cursor cursor = database.getApplications()) {
            while (cursor.moveToNext()) {
                String status = cursor.getString(cursor.getColumnIndexOrThrow("status"));
                if (!STATUSES[tab].equals(status)) continue;
                long id = cursor.getLong(cursor.getColumnIndexOrThrow("application_id"));
                String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
                String employer = cursor.getString(cursor.getColumnIndexOrThrow("employer"));
                String date = formatter.format(cursor.getLong(cursor.getColumnIndexOrThrow("applied_at")));
                int badge = tab == 0 ? R.drawable.shift_amber
                        : tab == 1 ? R.drawable.shift_mint : R.drawable.shift_neutral;
                applications.add(new ShiftRowAdapter.Row(id, title, employer + " · Applied " + date,
                        status, badge));
            }
        } finally {
            database.close();
        }

        View empty = findViewById(R.id.tvEmptyApplications);
        ListView list = findViewById(R.id.listApplications);
        empty.setVisibility(applications.isEmpty() ? View.VISIBLE : View.GONE);
        list.setAdapter(new ShiftRowAdapter(this, applications));
        list.setOnItemClickListener((parent, view, position, rowId) ->
                updateStatus(applications.get(position).id));
    }

    private void updateStatus(long applicationId) {
        new AlertDialog.Builder(this)
                .setTitle("Update application status")
                .setItems(STATUSES, (dialog, which) -> {
                    DatabaseHelper database = new DatabaseHelper(this);
                    int updated;
                    try {
                        updated = database.updateApplicationStatus(applicationId, STATUSES[which]);
                    } finally {
                        database.close();
                    }
                    if (updated == 0) {
                        Toast.makeText(this, "Application was not found.", Toast.LENGTH_SHORT).show();
                    } else if (tabs.getSelectedTabPosition() == which) {
                        showApplications(which);
                    } else {
                        tabs.selectTab(tabs.getTabAt(which));
                    }
                }).show();
    }
}
