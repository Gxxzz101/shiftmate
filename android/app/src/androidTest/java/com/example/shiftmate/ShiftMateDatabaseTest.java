package com.example.shiftmate;

import android.content.Context;
import android.database.Cursor;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ShiftMateDatabaseTest {
    private Context context;
    private DatabaseHelper helper;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        context.deleteDatabase("shiftmate.db");
        helper = new DatabaseHelper(context);
    }

    @After
    public void tearDown() {
        if (helper != null) helper.close();
        context.deleteDatabase("shiftmate.db");
    }

    @Test
    public void databaseSeedsUsableJobListings() {
        try (Cursor jobs = helper.getAllJobs()) {
            assertTrue("Sample jobs should be available on first launch", jobs.getCount() >= 5);
            assertTrue(jobs.moveToFirst());
            assertNotNull(jobs.getString(jobs.getColumnIndexOrThrow("title")));
        }
    }

    @Test
    public void searchFiltersByKeywordAndMinimumHourlyRate() {
        try (Cursor jobs = helper.searchJobs("Barista", "", 12.0,
                "All", "All", "Any day", "Any shift")) {
            assertEquals(1, jobs.getCount());
            assertTrue(jobs.moveToFirst());
            assertTrue(jobs.getString(jobs.getColumnIndexOrThrow("title")).contains("Barista"));
        }
    }

    @Test
    public void savedJobCanBeCreatedReadAndDeleted() {
        long jobId = firstJobId();
        assertTrue(helper.saveJob(jobId) > 0);
        assertEquals("Duplicate saves should be ignored", -1, helper.saveJob(jobId));
        try (Cursor saved = helper.getSavedJobs()) {
            assertEquals(1, saved.getCount());
        }
        assertEquals(1, helper.removeSavedJob(jobId));
        try (Cursor saved = helper.getSavedJobs()) {
            assertEquals(0, saved.getCount());
        }
    }

    @Test
    public void applicationCanBeSubmittedAndStatusUpdated() {
        long jobId = firstJobId();
        long applicationId = helper.applyForJob(jobId);
        assertTrue(applicationId > 0);
        assertEquals("A second active application must be blocked", -1, helper.applyForJob(jobId));
        assertEquals(1, helper.updateApplicationStatus(applicationId, "Confirmed"));
        try (Cursor applications = helper.getApplications()) {
            assertTrue(applications.moveToFirst());
            assertEquals("Confirmed", applications.getString(
                    applications.getColumnIndexOrThrow("status")));
        }
    }

    @Test
    public void invalidAvailabilityIsRejectedAndValidAvailabilityIsUpserted() {
        assertEquals(-1, helper.setAvailability(8, "Morning", true));
        assertTrue(helper.setAvailability(6, "Morning", true) > 0);
        assertTrue(helper.setAvailability(6, "Morning", false) > 0);
        try (Cursor availability = helper.getAvailability()) {
            assertEquals(1, availability.getCount());
            assertTrue(availability.moveToFirst());
            assertEquals(0, availability.getInt(
                    availability.getColumnIndexOrThrow("is_available")));
        }
    }

    private long firstJobId() {
        try (Cursor jobs = helper.getAllJobs()) {
            assertTrue(jobs.moveToFirst());
            return jobs.getLong(jobs.getColumnIndexOrThrow("id"));
        }
    }
}
