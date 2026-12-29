package com.example.shiftmate;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "shiftmate.db";
    private static final int DATABASE_VERSION = 3;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE jobs (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "title TEXT NOT NULL," +
                "employer TEXT NOT NULL," +
                "hourly_rate REAL NOT NULL DEFAULT 0 CHECK(hourly_rate >= 0)," +
                "location TEXT NOT NULL," +
                "latitude REAL," +
                "longitude REAL," +
                "employment_type TEXT NOT NULL," +
                "category TEXT NOT NULL DEFAULT 'Other'," +
                "working_days TEXT NOT NULL," +
                "shift_time TEXT NOT NULL," +
                "description TEXT NOT NULL DEFAULT '')");

        db.execSQL("CREATE TABLE saved_jobs (" +
                "job_id INTEGER PRIMARY KEY," +
                "saved_at INTEGER NOT NULL," +
                "FOREIGN KEY(job_id) REFERENCES jobs(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE applications (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "job_id INTEGER NOT NULL," +
                "applied_at INTEGER NOT NULL," +
                "status TEXT NOT NULL DEFAULT 'Pending' " +
                "CHECK(status IN ('Pending','Confirmed','Completed'))," +
                "FOREIGN KEY(job_id) REFERENCES jobs(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE availability (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "day_of_week INTEGER NOT NULL CHECK(day_of_week BETWEEN 1 AND 7)," +
                "time_period TEXT NOT NULL CHECK(time_period IN ('Morning','Afternoon','Evening'))," +
                "is_available INTEGER NOT NULL DEFAULT 0 CHECK(is_available IN (0,1))," +
                "UNIQUE(day_of_week,time_period))");

        db.execSQL("CREATE INDEX idx_jobs_title ON jobs(title COLLATE NOCASE)");
        db.execSQL("CREATE INDEX idx_jobs_location ON jobs(location COLLATE NOCASE)");
        db.execSQL("CREATE INDEX idx_applications_job ON applications(job_id)");
        seedJobs(db);
    }

    private void seedJobs(SQLiteDatabase db) {
        try (Cursor existing = db.rawQuery("SELECT id FROM jobs LIMIT 1", null)) {
            if (existing.moveToFirst()) return;
        }
        addSeed(db, "Cafe Crew Member", "Brew & Co.", 12.00, "Subang Jaya",
                3.064, 101.616, "Part-time", "F&B", "Saturday, Sunday",
                "9:00 AM - 2:00 PM", "Assist with customer orders, food preparation and keeping the café tidy. Training is provided.");
        addSeed(db, "Retail Assistant", "The Campus Store", 13.50, "Sunway",
                3.067, 101.607, "Weekend", "Retail", "Saturday, Sunday",
                "2:00 PM - 8:00 PM", "Support customers, arrange merchandise and operate the point-of-sale counter.");
        addSeed(db, "Event Crew", "Klang Valley Events", 15.00, "Petaling Jaya",
                3.107, 101.606, "Temporary", "Events", "Friday, Saturday",
                "5:00 PM - 10:00 PM", "Help with event setup, guest registration and venue coordination. Suitable for entry-level applicants.");
        addSeed(db, "Mathematics Tutor", "BrightPath Learning", 25.00, "Puchong",
                3.032, 101.617, "Part-time", "Tutoring", "Wednesday, Friday",
                "4:00 PM - 7:00 PM", "Provide small-group mathematics support for secondary school students. Subject knowledge required.");
        addSeed(db, "Barista", "Daily Grind Coffee", 12.50, "Bandar Sunway",
                3.073, 101.607, "Part-time", "F&B", "Monday, Wednesday, Friday",
                "8:00 AM - 1:00 PM", "Prepare beverages, serve customers and maintain a clean workstation.");
        addSeed(db, "Promotional Assistant", "Local Market Promotions", 14.00, "Shah Alam",
                3.073, 101.518, "Temporary", "Retail", "Saturday, Sunday",
                "10:00 AM - 6:00 PM", "Assist with product demonstrations and customer enquiries at promotional events.");
    }

    private void addSeed(SQLiteDatabase db, String title, String employer, double rate,
                         String location, double latitude, double longitude, String type,
                         String category, String days, String shift, String description) {
        ContentValues values = new ContentValues();
        values.put("title", title); values.put("employer", employer);
        values.put("hourly_rate", rate); values.put("location", location);
        values.put("latitude", latitude); values.put("longitude", longitude);
        values.put("employment_type", type); values.put("category", category);
        values.put("working_days", days); values.put("shift_time", shift);
        values.put("description", description);
        db.insert("jobs", null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE jobs ADD COLUMN latitude REAL");
            db.execSQL("ALTER TABLE jobs ADD COLUMN longitude REAL");
        }
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE jobs ADD COLUMN category TEXT NOT NULL DEFAULT 'Other'");
        }
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_jobs_title ON jobs(title COLLATE NOCASE)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_jobs_location ON jobs(location COLLATE NOCASE)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_applications_job ON applications(job_id)");
        seedJobs(db);
    }

    public long insertJob(String title, String employer, double hourlyRate, String location,
                          String employmentType, String workingDays, String shiftTime,
                          String description) {
        return insertJob(title, employer, hourlyRate, location, employmentType,
                "Other", workingDays, shiftTime, description, null, null);
    }

    public long insertJob(String title, String employer, double hourlyRate, String location,
                          String employmentType, String category, String workingDays,
                          String shiftTime, String description, Double latitude, Double longitude) {
        if (isBlank(title) || isBlank(employer) || isBlank(location)
                || isBlank(employmentType) || isBlank(workingDays) || isBlank(shiftTime)
                || hourlyRate < 0 || Double.isNaN(hourlyRate) || Double.isInfinite(hourlyRate)) {
            return -1;
        }
        ContentValues values = new ContentValues();
        values.put("title", title.trim()); values.put("employer", employer.trim());
        values.put("hourly_rate", hourlyRate); values.put("location", location.trim());
        values.put("employment_type", employmentType); values.put("category", category);
        values.put("working_days", workingDays); values.put("shift_time", shiftTime);
        values.put("description", description == null ? "" : description);
        if (latitude != null && longitude != null) {
            if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) return -1;
            values.put("latitude", latitude); values.put("longitude", longitude);
        }
        return getWritableDatabase().insert("jobs", null, values);
    }

    public Cursor getAllJobs() {
        return getReadableDatabase().query("jobs", null, null, null, null, null, "title COLLATE NOCASE ASC");
    }

    public Cursor searchJobs(String keyword, String location, double minimumRate,
                             String employmentType, String category, String workingDay,
                             String shiftPeriod) {
        StringBuilder selection = new StringBuilder("hourly_rate >= ?");
        java.util.ArrayList<String> args = new java.util.ArrayList<>();
        args.add(String.valueOf(Math.max(0, minimumRate)));
        addLikeFilter(selection, args, "(title LIKE ? OR employer LIKE ? OR description LIKE ?)", keyword);
        if (!isBlank(location)) {
            selection.append(" AND location LIKE ?");
            args.add("%" + location.trim() + "%");
        }
        if (!isBlank(employmentType) && !"All".equalsIgnoreCase(employmentType)) {
            selection.append(" AND employment_type = ?");
            args.add(employmentType);
        }
        if (!isBlank(category) && !"All".equalsIgnoreCase(category)) {
            selection.append(" AND category = ?");
            args.add(category);
        }
        if (!isBlank(workingDay) && !"Any day".equalsIgnoreCase(workingDay)) {
            selection.append(" AND working_days LIKE ?");
            args.add("%" + workingDay + "%");
        }
        if ("Morning".equalsIgnoreCase(shiftPeriod)) {
            selection.append(" AND (shift_time LIKE '%Morning%' OR shift_time LIKE '%AM%')");
        } else if ("Afternoon".equalsIgnoreCase(shiftPeriod)) {
            selection.append(" AND (shift_time LIKE '%Afternoon%' OR shift_time LIKE '%12:%' " +
                    "OR shift_time LIKE '%1:% PM%' OR shift_time LIKE '%2:% PM%' " +
                    "OR shift_time LIKE '%3:% PM%' OR shift_time LIKE '%4:% PM%' " +
                    "OR shift_time LIKE '%5:% PM%')");
        } else if ("Evening".equalsIgnoreCase(shiftPeriod)) {
            selection.append(" AND (shift_time LIKE '%Evening%' OR shift_time LIKE '%6:% PM%' " +
                    "OR shift_time LIKE '%7:% PM%' OR shift_time LIKE '%8:% PM%' " +
                    "OR shift_time LIKE '%9:% PM%' OR shift_time LIKE '%10:% PM%' " +
                    "OR shift_time LIKE '%11:% PM%')");
        }
        return getReadableDatabase().query("jobs", null, selection.toString(),
                args.toArray(new String[0]), null, null, "hourly_rate DESC, title COLLATE NOCASE ASC");
    }

    private void addLikeFilter(StringBuilder selection, java.util.ArrayList<String> args,
                               String clause, String value) {
        if (!isBlank(value)) {
            selection.append(" AND ").append(clause);
            String pattern = "%" + value.trim() + "%";
            args.add(pattern); args.add(pattern); args.add(pattern);
        }
    }

    public Cursor getJobById(long jobId) {
        return getReadableDatabase().query("jobs", null, "id = ?",
                new String[]{String.valueOf(jobId)}, null, null, null);
    }

    public int updateJobHourlyRate(long jobId, double hourlyRate) {
        if (hourlyRate < 0 || Double.isNaN(hourlyRate) || Double.isInfinite(hourlyRate)) return 0;
        ContentValues values = new ContentValues(); values.put("hourly_rate", hourlyRate);
        return getWritableDatabase().update("jobs", values, "id = ?", new String[]{String.valueOf(jobId)});
    }

    public int updateJobCoordinates(long jobId, double latitude, double longitude) {
        if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) return 0;
        ContentValues values = new ContentValues(); values.put("latitude", latitude); values.put("longitude", longitude);
        return getWritableDatabase().update("jobs", values, "id = ?", new String[]{String.valueOf(jobId)});
    }

    public int deleteJob(long jobId) {
        return getWritableDatabase().delete("jobs", "id = ?", new String[]{String.valueOf(jobId)});
    }

    public long saveJob(long jobId) {
        if (!jobExists(jobId)) return -1;
        ContentValues values = new ContentValues();
        values.put("job_id", jobId); values.put("saved_at", System.currentTimeMillis());
        return getWritableDatabase().insertWithOnConflict("saved_jobs", null, values, SQLiteDatabase.CONFLICT_IGNORE);
    }

    public int removeSavedJob(long jobId) {
        return getWritableDatabase().delete("saved_jobs", "job_id = ?", new String[]{String.valueOf(jobId)});
    }

    public Cursor getSavedJobs() {
        return getReadableDatabase().rawQuery("SELECT jobs.id, jobs.title, jobs.employer, jobs.hourly_rate, " +
                "jobs.location, jobs.working_days, jobs.shift_time, saved_jobs.saved_at " +
                "FROM saved_jobs INNER JOIN jobs ON jobs.id = saved_jobs.job_id ORDER BY saved_jobs.saved_at DESC", null);
    }

    public long applyForJob(long jobId) {
        if (!jobExists(jobId) || hasActiveApplication(jobId)) return -1;
        ContentValues values = new ContentValues();
        values.put("job_id", jobId); values.put("applied_at", System.currentTimeMillis());
        values.put("status", "Pending");
        return getWritableDatabase().insert("applications", null, values);
    }

    public boolean hasActiveApplication(long jobId) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT 1 FROM applications WHERE job_id = ? AND status IN ('Pending','Confirmed') LIMIT 1",
                new String[]{String.valueOf(jobId)})) {
            return c.moveToFirst();
        }
    }

    public Cursor getApplications() {
        return getReadableDatabase().rawQuery("SELECT applications.id AS application_id, applications.job_id AS job_id, " +
                "jobs.title AS title, jobs.employer AS employer, applications.applied_at AS applied_at, " +
                "applications.status AS status FROM applications INNER JOIN jobs ON jobs.id = applications.job_id " +
                "ORDER BY applications.applied_at DESC", null);
    }

    public int updateApplicationStatus(long applicationId, String status) {
        if (!"Pending".equals(status) && !"Confirmed".equals(status) && !"Completed".equals(status)) return 0;
        ContentValues values = new ContentValues(); values.put("status", status);
        return getWritableDatabase().update("applications", values, "id = ?", new String[]{String.valueOf(applicationId)});
    }

    public int deleteApplication(long applicationId) {
        return getWritableDatabase().delete("applications", "id = ?", new String[]{String.valueOf(applicationId)});
    }

    public long setAvailability(int dayOfWeek, String timePeriod, boolean isAvailable) {
        if (dayOfWeek < 1 || dayOfWeek > 7 ||
                (!"Morning".equals(timePeriod) && !"Afternoon".equals(timePeriod) && !"Evening".equals(timePeriod))) return -1;
        ContentValues values = new ContentValues();
        values.put("day_of_week", dayOfWeek); values.put("time_period", timePeriod);
        values.put("is_available", isAvailable ? 1 : 0);
        return getWritableDatabase().insertWithOnConflict("availability", null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public Cursor getAvailability() {
        return getReadableDatabase().query("availability",
                new String[]{"day_of_week", "time_period", "is_available"},
                null, null, null, null, "day_of_week ASC, time_period ASC");
    }

    public int deleteAvailability(int dayOfWeek, String timePeriod) {
        return getWritableDatabase().delete("availability", "day_of_week = ? AND time_period = ?",
                new String[]{String.valueOf(dayOfWeek), timePeriod});
    }

    private boolean jobExists(long jobId) {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT 1 FROM jobs WHERE id = ?",
                new String[]{String.valueOf(jobId)})) { return c.moveToFirst(); }
    }

    private boolean isBlank(String value) { return value == null || value.trim().isEmpty(); }
}
