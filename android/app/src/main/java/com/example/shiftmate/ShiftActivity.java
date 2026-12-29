package com.example.shiftmate;

import android.content.Intent;
import android.view.View;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.material.bottomnavigation.BottomNavigationView;

abstract class ShiftActivity extends AppCompatActivity {
    void showScreen(int layout, int selectedTab) {
        EdgeToEdge.enable(this);
        setContentView(layout);
        androidx.core.view.WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightNavigationBars(true);
        View root = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        BottomNavigationView navigation = findViewById(R.id.shiftNavigation);
        if (navigation == null) return;
        navigation.setSelectedItemId(selectedTab);
        navigation.setOnItemSelectedListener(item -> {
            int destination = item.getItemId();
            if (destination == selectedTab) return true;
            Class<?> target;
            if (destination == R.id.nav_home) target = MainActivity.class;
            else if (destination == R.id.nav_search) target = SearchActivity.class;
            else if (destination == R.id.nav_saved) target = SavedJobsActivity.class;
            else if (destination == R.id.nav_shifts) target = MyApplicationsActivity.class;
            else if (destination == R.id.nav_profile) target = ProfileActivity.class;
            else return false;

            Intent intent = new Intent(this, target);
            if (target == MainActivity.class) {
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            }
            startActivity(intent);
            if (selectedTab != R.id.nav_home) finish();
            return false;
        });
    }

    void openJob(long jobId) {
        Intent intent = new Intent(this, JobDetailsActivity.class);
        intent.putExtra("job_id", jobId);
        startActivity(intent);
    }
}
