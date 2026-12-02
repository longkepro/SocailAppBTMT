package com.socialapp.android.core.common;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Parses Laravel ISO-8601 / SQL timestamps and formats Vietnamese relative display times.
 * Safe for Android API 24+ and pure JVM unit tests.
 */
public final class DateTimeUtils {

    private static final long MINUTE_MS = 60_000L;
    private static final long HOUR_MS = 60L * MINUTE_MS;
    private static final long DAY_MS = 24L * HOUR_MS;
    private static final long WEEK_MS = 7L * DAY_MS;

    private static final ThreadLocal<SimpleDateFormat> ISO_BASE_UTC = ThreadLocal.withInitial(() -> {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        sdf.setLenient(false);
        return sdf;
    });

    private static final ThreadLocal<SimpleDateFormat> SQL_UTC = ThreadLocal.withInitial(() -> {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        sdf.setLenient(false);
        return sdf;
    });

    private static final ThreadLocal<SimpleDateFormat> DISPLAY_DATE = ThreadLocal.withInitial(() -> {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        sdf.setLenient(false);
        return sdf;
    });

    private DateTimeUtils() {
    }

    public static long parseToEpochMillis(@Nullable String rawTimestamp) {
        if (rawTimestamp == null) {
            return 0L;
        }
        String trimmed = rawTimestamp.trim();
        if (trimmed.isEmpty()) {
            return 0L;
        }

        if (trimmed.contains("T")) {
            return parseIso8601(trimmed);
        }

        try {
            Date date = SQL_UTC.get().parse(trimmed);
            return date != null ? date.getTime() : 0L;
        } catch (ParseException e) {
            return 0L;
        }
    }

    private static long parseIso8601(@NonNull String iso) {
        String core = iso;
        long tzOffsetMs = 0L;

        if (core.endsWith("Z") || core.endsWith("z")) {
            core = core.substring(0, core.length() - 1);
        } else {
            int tIndex = core.indexOf('T');
            int plusIdx = core.indexOf('+', tIndex);
            int minusIdx = core.indexOf('-', tIndex);
            int tzIdx = plusIdx >= 0 ? plusIdx : minusIdx;
            if (tzIdx > 0) {
                String tzPart = core.substring(tzIdx);
                core = core.substring(0, tzIdx);
                tzOffsetMs = parseTimezoneOffsetMillis(tzPart);
                if (tzOffsetMs == Long.MIN_VALUE) {
                    return 0L;
                }
            }
        }

        long millisPart = 0L;
        int dotIdx = core.indexOf('.');
        if (dotIdx > 0) {
            String frac = core.substring(dotIdx + 1);
            core = core.substring(0, dotIdx);
            millisPart = parseFractionalMillis(frac);
            if (millisPart < 0L) {
                return 0L;
            }
        }

        try {
            Date date = ISO_BASE_UTC.get().parse(core);
            if (date == null) {
                return 0L;
            }
            return date.getTime() + millisPart - tzOffsetMs;
        } catch (ParseException e) {
            return 0L;
        }
    }

    private static long parseTimezoneOffsetMillis(@NonNull String tzPart) {
        try {
            int sign = tzPart.charAt(0) == '-' ? -1 : 1;
            String digits = tzPart.substring(1).replace(":", "");
            if (digits.length() == 2) {
                int hours = Integer.parseInt(digits);
                return sign * hours * HOUR_MS;
            }
            if (digits.length() == 4) {
                int hours = Integer.parseInt(digits.substring(0, 2));
                int mins = Integer.parseInt(digits.substring(2, 4));
                return sign * (hours * HOUR_MS + mins * MINUTE_MS);
            }
            return Long.MIN_VALUE;
        } catch (RuntimeException e) {
            return Long.MIN_VALUE;
        }
    }

    private static long parseFractionalMillis(@NonNull String frac) {
        if (frac.isEmpty()) {
            return 0L;
        }
        StringBuilder threeDigits = new StringBuilder(3);
        for (int i = 0; i < 3; i++) {
            if (i < frac.length()) {
                char c = frac.charAt(i);
                if (!Character.isDigit(c)) {
                    return -1L;
                }
                threeDigits.append(c);
            } else {
                threeDigits.append('0');
            }
        }
        for (int i = 3; i < frac.length(); i++) {
            if (!Character.isDigit(frac.charAt(i))) {
                return -1L;
            }
        }
        return Long.parseLong(threeDigits.toString());
    }

    @NonNull
    public static String formatRelativeTime(long epochMillis, long nowMillis) {
        if (epochMillis <= 0L) {
            return "";
        }
        long diff = Math.max(0L, nowMillis - epochMillis);
        if (diff < MINUTE_MS) {
            return "Vừa xong";
        }
        if (diff < HOUR_MS) {
            return (diff / MINUTE_MS) + " phút trước";
        }
        if (diff < DAY_MS) {
            return (diff / HOUR_MS) + " giờ trước";
        }
        if (diff < WEEK_MS) {
            return (diff / DAY_MS) + " ngày trước";
        }
        return DISPLAY_DATE.get().format(new Date(epochMillis));
    }

    @NonNull
    public static String formatRelativeTime(@Nullable String rawTimestamp) {
        long millis = parseToEpochMillis(rawTimestamp);
        if (millis <= 0L) {
            return "";
        }
        return formatRelativeTime(millis, System.currentTimeMillis());
    }
}
