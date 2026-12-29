package com.example.shiftmate;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.location.Location;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;

public class SearchActivity extends ShiftActivity {
    static final String EXTRA_MODE = "search_mode";
    static final String MODE_KEYWORD = "keyword";
    static final String MODE_NEAR = "near";
    static final String MODE_PAY = "pay";
    static final String MODE_FIT = "fit";
    private static final String STATE_FILTERS_OPEN = "filters_open";
    private static final String STATE_LATITUDE = "latitude";
    private static final String STATE_LONGITUDE = "longitude";
    private CheckBox fitsTimetable;
    private View filterPanel;
    private FusedLocationProviderClient fusedLocationClient;
    private TextView currentLocationView;
    private TextView resultsCountView;
    private EditText keywordInput, locationInput, minimumRateInput;
    private Spinner employmentSpinner, categorySpinner, daySpinner, shiftSpinner;
    private ListView jobsList;
    private ActivityResultLauncher<String[]> locationPermissionLauncher;
    private Double currentLatitude;
    private Double currentLongitude;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showScreen(R.layout.activity_search, R.id.nav_search);
        filterPanel = findViewById(R.id.filterPanel);
        fitsTimetable = findViewById(R.id.checkFitsTimetable);

        currentLocationView = findViewById(R.id.tvCurrentLocation);
        resultsCountView = findViewById(R.id.tvResultsCount);
        jobsList = findViewById(R.id.listJobs);
        keywordInput = findViewById(R.id.etKeyword);
        locationInput = findViewById(R.id.etLocation);
        minimumRateInput = findViewById(R.id.etMinimumRate);
        employmentSpinner = findViewById(R.id.spEmploymentType);
        categorySpinner = findViewById(R.id.spCategory);
        daySpinner = findViewById(R.id.spWorkingDay);
        shiftSpinner = findViewById(R.id.spShiftPeriod);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        configureSpinner(employmentSpinner, new String[]{"All", "Part-time", "Weekend", "Temporary"});
        configureSpinner(categorySpinner, new String[]{"All", "F&B", "Retail", "Events", "Tutoring", "Other"});
        configureSpinner(daySpinner, new String[]{"Any day", "Monday", "Tuesday", "Wednesday",
                "Thursday", "Friday", "Saturday", "Sunday"});
        configureSpinner(shiftSpinner, new String[]{"Any shift", "Morning", "Afternoon", "Evening"});

        locationPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(), permissions -> {
                    boolean fine = Boolean.TRUE.equals(permissions.get(Manifest.permission.ACCESS_FINE_LOCATION));
                    boolean coarse = Boolean.TRUE.equals(permissions.get(Manifest.permission.ACCESS_COARSE_LOCATION));
                    if (fine || coarse) {
                        showCurrentLocation();
                    } else {
                        currentLocationView.setText(R.string.shift_location_denied);
                        Toast.makeText(this, "Location access is optional.", Toast.LENGTH_SHORT).show();
                    }
                });

        findViewById(R.id.btnToggleFilters).setOnClickListener(v ->
                showFilters(filterPanel.getVisibility() != View.VISIBLE));
        findViewById(R.id.btnUseLocation).setOnClickListener(v -> requestLocationPermission());
        findViewById(R.id.btnApplyFilters).setOnClickListener(v -> {
            if (loadJobs()) {
                androidx.core.view.WindowInsetsControllerCompat controller =
                        androidx.core.view.ViewCompat.getWindowInsetsController(keywordInput);
                if (controller != null) controller.hide(androidx.core.view.WindowInsetsCompat.Type.ime());
                keywordInput.clearFocus();
                showFilters(false);
            }
        });
        keywordInput.setOnEditorActionListener((view, action, event) -> {
            if (action != android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) return false;
            findViewById(R.id.btnApplyFilters).performClick();
            return true;
        });
        findViewById(R.id.btnClearFilters).setOnClickListener(v -> {
            keywordInput.setText("");
            locationInput.setText("");
            minimumRateInput.setText("");
            employmentSpinner.setSelection(0);
            categorySpinner.setSelection(0);
            daySpinner.setSelection(0);
            shiftSpinner.setSelection(0);
            fitsTimetable.setChecked(false);
            loadJobs();
        });
        jobsList.setOnItemClickListener((parent, view, position, rowId) -> {
            ShiftRowAdapter.Row row = (ShiftRowAdapter.Row) parent.getItemAtPosition(position);
            if (row != null) openJob(row.id);
        });

        String mode = getIntent().getStringExtra(EXTRA_MODE);
        if (savedInstanceState != null) {
            showFilters(savedInstanceState.getBoolean(STATE_FILTERS_OPEN));
            if (savedInstanceState.containsKey(STATE_LATITUDE)) {
                currentLatitude = savedInstanceState.getDouble(STATE_LATITUDE);
                currentLongitude = savedInstanceState.getDouble(STATE_LONGITUDE);
                currentLocationView.setText(R.string.shift_nearest_first);
            }
        } else if (MODE_FIT.equals(mode)) {
            fitsTimetable.setChecked(true);
        } else if (MODE_NEAR.equals(mode)) {
            showFilters(true);
            requestLocationPermission();
        } else if (MODE_PAY.equals(mode)) {
            showFilters(true);
            minimumRateInput.requestFocus();
        } else if (MODE_KEYWORD.equals(mode)) {
            keywordInput.requestFocus();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadJobs();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putBoolean(STATE_FILTERS_OPEN, filterPanel.getVisibility() == View.VISIBLE);
        if (currentLatitude != null && currentLongitude != null) {
            state.putDouble(STATE_LATITUDE, currentLatitude);
            state.putDouble(STATE_LONGITUDE, currentLongitude);
        }
    }

    private void showFilters(boolean visible) {
        filterPanel.setVisibility(visible ? View.VISIBLE : View.GONE);
        ((android.widget.Button) findViewById(R.id.btnToggleFilters)).setText(
                visible ? R.string.shift_hide_filters : R.string.shift_filters);
    }

    private void configureSpinner(Spinner spinner, String[] values) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, values);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void requestLocationPermission() {
        boolean fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        boolean coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        if (fine || coarse) {
            showCurrentLocation();
        } else {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    private void showCurrentLocation() {
        boolean fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        boolean coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        if (!fine && !coarse) {
            currentLocationView.setText(R.string.shift_location_required);
            return;
        }

        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                .addOnSuccessListener(this, location -> {
                    if (location == null) {
                        currentLocationView.setText(R.string.shift_location_unavailable);
                        return;
                    }
                    currentLatitude = location.getLatitude();
                    currentLongitude = location.getLongitude();
                    currentLocationView.setText(R.string.shift_nearest_first);
                    loadJobs();
                })
                .addOnFailureListener(this, error -> {
                    currentLocationView.setText(R.string.shift_location_failed);
                    loadJobs();
                });
    }

    private boolean loadJobs() {
        double minimumRate = 0;
        String rateText = minimumRateInput.getText().toString().trim();
        if (!TextUtils.isEmpty(rateText)) {
            try {
                minimumRate = Double.parseDouble(rateText);
                if (minimumRate < 0 || Double.isInfinite(minimumRate) || Double.isNaN(minimumRate)) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                minimumRateInput.setError("Enter a valid non-negative amount.");
                return false;
            }
        }
        minimumRateInput.setError(null);

        ArrayList<ShiftRowAdapter.Row> rows = new ArrayList<>();
        HashMap<Long, Float> distances = new HashMap<>();
        boolean[][] availableTimes = ShiftAvailability.read(this);
        DatabaseHelper helper = new DatabaseHelper(this);
        try (Cursor cursor = helper.searchJobs(
                keywordInput.getText().toString(),
                locationInput.getText().toString(),
                minimumRate,
                String.valueOf(employmentSpinner.getSelectedItem()),
                String.valueOf(categorySpinner.getSelectedItem()),
                String.valueOf(daySpinner.getSelectedItem()),
                String.valueOf(shiftSpinner.getSelectedItem()))) {

            while (cursor.moveToNext()) {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
                String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
                String employer = cursor.getString(cursor.getColumnIndexOrThrow("employer"));
                double rate = cursor.getDouble(cursor.getColumnIndexOrThrow("hourly_rate"));
                String locationName = cursor.getString(cursor.getColumnIndexOrThrow("location"));
                String type = cursor.getString(cursor.getColumnIndexOrThrow("employment_type"));
                String category = cursor.getString(cursor.getColumnIndexOrThrow("category"));
                String days = cursor.getString(cursor.getColumnIndexOrThrow("working_days"));
                String shift = cursor.getString(cursor.getColumnIndexOrThrow("shift_time"));

                String distanceLabel = "";
                int latColumn = cursor.getColumnIndexOrThrow("latitude");
                int lonColumn = cursor.getColumnIndexOrThrow("longitude");
                if (currentLatitude != null && currentLongitude != null
                        && !cursor.isNull(latColumn) && !cursor.isNull(lonColumn)) {
                    float[] distance = new float[1];
                    Location.distanceBetween(currentLatitude, currentLongitude,
                            cursor.getDouble(latColumn), cursor.getDouble(lonColumn), distance);
                    distances.put(id, distance[0]);
                    distanceLabel = String.format(Locale.getDefault(), " • %.1f km away", distance[0] / 1000f);
                }

                boolean match = ShiftAvailability.matches(days, shift, availableTimes);
                if (fitsTimetable.isChecked() && !match) continue;
                String heading = String.format(Locale.getDefault(), "%s · RM%.2f/hr", title, rate);
                String summary = employer + " · " + locationName + "\n"
                        + type + " · " + category + "\n" + days + " · " + shift + distanceLabel;
                rows.add(new ShiftRowAdapter.Row(id, heading, summary,
                        match ? "Fits your availability" : "Check schedule",
                        match ? R.drawable.shift_mint : R.drawable.shift_neutral));
            }
        } finally {
            helper.close();
        }

        if (currentLatitude != null && currentLongitude != null) {
            rows.sort(Comparator.comparingDouble(row -> distances.getOrDefault(row.id, Float.POSITIVE_INFINITY)));
        }
        jobsList.setAdapter(new ShiftRowAdapter(this, rows));
        int count = rows.size();
        resultsCountView.setText(count == 0 ? getString(R.string.shift_no_matching_jobs)
                : getResources().getQuantityString(R.plurals.shift_matching_jobs, count, count));
        return true;
    }
}
