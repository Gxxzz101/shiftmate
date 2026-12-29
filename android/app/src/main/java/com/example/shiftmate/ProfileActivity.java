package com.example.shiftmate;

import android.view.Gravity;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;


public class ProfileActivity extends ShiftActivity {

    private final String[] days = {
            "Monday", "Tuesday", "Wednesday", "Thursday",
            "Friday", "Saturday", "Sunday"
    };

    private final String[] periods = {
            "Morning", "Afternoon", "Evening"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showScreen(R.layout.activity_profile, R.id.nav_profile);
        boolean[][] availability = ShiftAvailability.read(this);
        LinearLayout container = findViewById(R.id.availabilityContainer);

        LinearLayout header = addRow(container);
        addLabel(header, "");
        for (String day : days) addLabel(header, day.substring(0, 3));

        for (int period = 0; period < periods.length; period++) {
            LinearLayout row = addRow(container);
            String periodName = periods[period];
            addLabel(row, periodName.substring(0, 3));
            for (int day = 1; day <= days.length; day++) {
                int dayNumber = day;
                CheckBox cell = new CheckBox(this);
                cell.setButtonDrawable(null);
                cell.setBackgroundResource(R.drawable.shift_availability_cell);
                cell.setContentDescription(days[day - 1] + " " + periodName);
                cell.setChecked(availability[day][period]);
                cell.setText(cell.isChecked() ? "✓" : "");
                cell.setGravity(Gravity.CENTER);
                cell.setTextColor(android.graphics.Color.WHITE);
                cell.setMinimumWidth(0);
                cell.setPadding(0, 0, 0, 0);
                LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(0, dp(48), 1);
                size.setMargins(dp(2), dp(2), dp(2), dp(2));
                row.addView(cell, size);
                cell.setOnClickListener(v -> {
                    boolean checked = cell.isChecked();
                    DatabaseHelper database = new DatabaseHelper(this);
                    long saved;
                    try {
                        saved = database.setAvailability(dayNumber, periodName, checked);
                    } finally {
                        database.close();
                    }
                    if (saved == -1) {
                        cell.setChecked(!checked);
                        Toast.makeText(this, "Could not save availability.", Toast.LENGTH_SHORT).show();
                    }
                    cell.setText(cell.isChecked() ? "✓" : "");
                });
            }
        }
    }

    private LinearLayout addRow(LinearLayout container) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        container.addView(row, new LinearLayout.LayoutParams(-1, -2));
        return row;
    }

    private void addLabel(LinearLayout row, String value) {
        TextView label = new TextView(this);
        label.setText(value);
        label.setTextColor(getColor(R.color.shift_muted));
        label.setTextSize(11);
        label.setGravity(Gravity.CENTER);
        row.addView(label, new LinearLayout.LayoutParams(0, -2, 1));
    }

    private int dp(int size) {
        return Math.round(size * getResources().getDisplayMetrics().density);
    }
}
