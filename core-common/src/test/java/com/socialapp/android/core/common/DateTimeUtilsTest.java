package com.socialapp.android.core.common;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DateTimeUtilsTest {

    @Test
    public void parseToEpochMillis_handlesLaravelMicrosecondIso8601() {
        long expected = 1764663300000L; // 2025-12-02T08:15:00Z
        long parsed = DateTimeUtils.parseToEpochMillis("2025-12-02T08:15:00.000000Z");
        assertEquals(expected, parsed);
    }

    @Test
    public void parseToEpochMillis_handlesIsoWithMillisecondsAndOffset() {
        long withMillis = DateTimeUtils.parseToEpochMillis("2025-12-02T08:15:00.250Z");
        long withPlus7 = DateTimeUtils.parseToEpochMillis("2025-12-02T15:15:00+07:00");
        assertEquals(1764663300250L, withMillis);
        assertEquals(1764663300000L, withPlus7);
    }

    @Test
    public void parseToEpochMillis_handlesSqlDatetime() {
        long parsed = DateTimeUtils.parseToEpochMillis("2025-12-02 08:15:00");
        assertEquals(1764663300000L, parsed);
    }

    @Test
    public void parseToEpochMillis_handlesNullEmptyAndMalformed() {
        assertEquals(0L, DateTimeUtils.parseToEpochMillis(null));
        assertEquals(0L, DateTimeUtils.parseToEpochMillis("   "));
        assertEquals(0L, DateTimeUtils.parseToEpochMillis("not-a-timestamp"));
    }

    @Test
    public void formatRelativeTime_formatsVietnameseBucketsAndFallbackDate() {
        long now = 1_764_663_300_000L;
        assertEquals("Vừa xong", DateTimeUtils.formatRelativeTime(now - 30_000L, now));
        assertEquals("5 phút trước", DateTimeUtils.formatRelativeTime(now - 5 * 60_000L, now));
        assertEquals("3 giờ trước", DateTimeUtils.formatRelativeTime(now - 3 * 3_600_000L, now));
        assertEquals("2 ngày trước", DateTimeUtils.formatRelativeTime(now - 2 * 86_400_000L, now));

        long tenDaysAgo = now - 10 * 86_400_000L;
        String formattedOld = DateTimeUtils.formatRelativeTime(tenDaysAgo, now);
        String expectedDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                .format(new Date(tenDaysAgo));
        assertEquals(expectedDate, formattedOld);
        assertTrue(DateTimeUtils.formatRelativeTime(0L, now).isEmpty());
    }
}
